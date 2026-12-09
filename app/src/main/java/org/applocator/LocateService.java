package org.applocator;

import static org.applocator.UiText.tr;

import android.accessibilityservice.AccessibilityService;
import android.graphics.*;
import android.os.*;
import android.view.*;
import android.view.accessibility.*;
import android.widget.Toast;
import java.util.*;

/** Optional, user-initiated live locator. No click, drag, network or persistent data. */
public final class LocateService extends AccessibilityService {
    private static final long HIGHLIGHT_MS=1667;
    private static final String PKG="com.motorola.launcher3";
    private static LocateService instance;
    private final Handler handler=new Handler(Looper.getMainLooper());
    private String target;
    private boolean folder,dock,backwards,seenHome;
    private long deadline,highlightUntil,nextScroll;
    private int remaining;
    private WindowManager wm;
    private AutoScanner scanner;
    private Outline overlay;
    private Rect lastBounds;
    private final Runnable tick=this::poll;
    @Override protected void onServiceConnected(){super.onServiceConnected();if(scanner!=null)scanner.cancel(tr("riconnessione"));instance=this;wm=(WindowManager)getSystemService(WINDOW_SERVICE);scanner=new AutoScanner(this);}
    public static boolean available(){return instance!=null;}
    static boolean scanRunning(){return instance!=null&&instance.scanner!=null&&instance.scanner.running();}
    static boolean startScan(){LocateService s=instance;if(s==null||s.scanner==null||s.scanner.running())return false;s.stop();return s.scanner.start();}
    static void cancelScan(){if(scanRunning())instance.scanner.cancel(tr("utente"));}
    public static void locate(LauncherIndex index,LauncherIndex.Item item){
        LocateService s=instance;if(s!=null&&!scanRunning())s.begin(index,item);
    }
    private LauncherIndex.Item selected;
    private List<PageNavigation.Signature> signatures;
    private int targetPage,stablePage,stableReads,expectedPage;
    private long moveDeadline;
    private static String key(String type,String label,Rect b){return type.toUpperCase(Locale.ROOT)+":"+label.trim()+":"+b.flattenToString();}
    private static PageNavigation.Signature indexedPage(LauncherIndex index,int page){
        List<String> all=new ArrayList<>(),anchors=new ArrayList<>();
        for(LauncherIndex.Item i:index.items.values())if(i.container==-100&&i.screen==page&&i.hasBounds()){
            String k=key(i.type,i.title,new Rect(i.left,i.top,i.right,i.bottom));all.add(k);
            if(!i.type.equals("APP"))anchors.add(k);
        }
        return new PageNavigation.Signature(all,anchors);
    }
    private static PageNavigation.Signature livePage(AutoScanner.Snapshot snapshot){
        List<String> all=new ArrayList<>(),anchors=new ArrayList<>();
        for(AutoScanner.Item i:snapshot.workspace){String k=key(i.type,i.label,i.bounds);all.add(k);if(!i.type.equals("app"))anchors.add(k);}
        return new PageNavigation.Signature(all,anchors);
    }
    private void begin(LauncherIndex index,LauncherIndex.Item item){
        stop();
        if(!item.hasBounds()){toast(tr("Coordinate non disponibili. Aggiorna l’indice."));return;}
        selected=item;target=item.title;folder=item.type.equals("FOLDER");dock=item.container==-101;
        signatures=new ArrayList<>();for(int p:index.pages)signatures.add(indexedPage(index,p));
        targetPage=dock?-1:index.pages.indexOf(item.screen);
        if(!dock&&targetPage<0){stop();toast(tr("Pagina non disponibile. Aggiorna l’indice."));return;}
        seenHome=false;stablePage=-2;stableReads=0;expectedPage=-1;moveDeadline=0;
        remaining=Math.max(0,signatures.size()-1);
        deadline=SystemClock.uptimeMillis()+60000;nextScroll=SystemClock.uptimeMillis()+1200;
        if(!performGlobalAction(GLOBAL_ACTION_HOME)){stop();toast(tr("Impossibile tornare alla Home."));return;}
        handler.postDelayed(tick,500);
    }
    @Override public void onAccessibilityEvent(AccessibilityEvent event) { /* polling only while a user request is active */ }
    @Override public void onInterrupt(){stop();if(scanner!=null)scanner.cancel("onInterrupt");}
    @Override public boolean onUnbind(android.content.Intent intent){stop();if(scanner!=null)scanner.cancel("onUnbind");if(instance==this)instance=null;return super.onUnbind(intent);}
    @Override public void onDestroy(){stop();if(scanner!=null)scanner.cancel("onDestroy");if(instance==this)instance=null;super.onDestroy();}
    private void toast(String s){Toast.makeText(this,s,Toast.LENGTH_SHORT).show();}
    private void stop(){handler.removeCallbacks(tick);target=null;selected=null;signatures=null;highlightUntil=0;lastBounds=null;removeOutline();}
    private void removeOutline(){if(overlay!=null){try{wm.removeView(overlay);}catch(RuntimeException ignored){}overlay=null;}}
    private void failLocate(String reason){android.util.Log.i("AppLocatorV012","LOCATE INCOMPLETE "+reason);stop();toast(reason);}
    private void poll(){
        if(selected==null)return;
        long now=SystemClock.uptimeMillis();
        if(highlightUntil>0&&now>=highlightUntil){stop();return;}
        if(now>=deadline){failLocate(tr("Icona non individuata. Aggiorna l’indice."));return;}
        AccessibilityNodeInfo root=getRootInActiveWindow();
        if(root==null||!PKG.contentEquals(root.getPackageName()==null?"":root.getPackageName())){
            if(root!=null)root.recycle();
            if(seenHome){stop();return;}handler.postDelayed(tick,350);return;
        }
        seenHome=true;
        AutoScanner.Snapshot s=new AutoScanner.Snapshot();
        try{
            s.walk(root,0,0);
            if(s.truncated){failLocate(tr("Gerarchia incompleta."));return;}
            if(s.ws==null||s.fc!=null){if(highlightUntil>0){stop();return;}handler.postDelayed(tick,350);return;}
            int current=dock?-1:PageNavigation.identify(signatures,livePage(s));
            if(!dock&&expectedPage>=0&&now>=moveDeadline){failLocate(tr("Cambio di pagina non confermato. Aggiorna l’indice."));return;}
            if(current!=stablePage){stablePage=current;stableReads=1;}else stableReads++;
            if(!dock&&(current<0||stableReads<3||(expectedPage>=0&&current!=expectedPage))){
                if(highlightUntil>0){stop();return;}
                handler.postDelayed(tick,350);return;
            }
            expectedPage=-1;
            if(!dock&&current!=targetPage){
                if(highlightUntil>0){stop();return;}
                if(now<nextScroll){handler.postDelayed(tick,350);return;}
                int direction=PageNavigation.direction(current,targetPage);
                int action=direction<0?AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD:AccessibilityNodeInfo.ACTION_SCROLL_FORWARD;
                if(remaining<=0||!s.ws.performAction(action)){failLocate(tr("Scorrimento non disponibile. Usa la mappa."));return;}
                remaining--;expectedPage=current+direction;moveDeadline=now+6500;nextScroll=now+1200;stableReads=0;
                android.util.Log.i("AppLocatorV012","LOCATE MOVE current="+(current+1)+" target="+(targetPage+1)+" direction="+(direction<0?"BACKWARD":"FORWARD"));
                handler.postDelayed(tick,700);return;
            }
            Rect expected=new Rect(selected.left,selected.top,selected.right,selected.bottom);
            int matches=0;
            for(AutoScanner.Item i:(dock?s.dock:s.workspace))if(i.type.equalsIgnoreCase(selected.type)&&LauncherIndex.normalize(i.label.trim()).equals(LauncherIndex.normalize(selected.title.trim()))&&i.bounds.equals(expected))matches++;
            if(matches!=1){failLocate(tr("Posizione cambiata o ambigua. Aggiorna l’indice."));return;}
            if(highlightUntil==0){showOutline(expected);highlightUntil=SystemClock.uptimeMillis()+HIGHLIGHT_MS;lastBounds=new Rect(expected);android.util.Log.i("AppLocatorV012","LOCATE PASS page="+(dock?"dock":Integer.toString(current+1)));}
            handler.postDelayed(tick,Math.max(0,Math.min(350,highlightUntil-SystemClock.uptimeMillis())));
        }catch(RuntimeException e){failLocate(tr("Evidenziazione non disponibile."));}
        finally{s.close();root.recycle();}
    }
    private void showOutline(Rect bounds){
        removeOutline();overlay=new Outline(bounds);
        WindowManager.LayoutParams lp=new WindowManager.LayoutParams(-1,-1,WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE|WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,PixelFormat.TRANSLUCENT);
        lp.gravity=Gravity.TOP|Gravity.LEFT;wm.addView(overlay,lp);
    }
    private final class Outline extends View {
        final Rect bounds;final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);final long start=SystemClock.uptimeMillis();
        Outline(Rect b){super(LocateService.this);bounds=new Rect(b);setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);}
        @Override protected void onDraw(Canvas c){super.onDraw(c);int[] pos=new int[2];getLocationOnScreen(pos);RectF r=new RectF(bounds);r.offset(-pos[0],-pos[1]);float d=getResources().getDisplayMetrics().density;r.inset(3*d,3*d);
            paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(7*d);paint.setColor(Color.rgb(0,90,30));c.drawRoundRect(r,12*d,12*d,paint);paint.setStrokeWidth(4*d);paint.setColor(Color.rgb(80,255,110));paint.setAlpha(((SystemClock.uptimeMillis()-start)/350)%2==0?255:80);c.drawRoundRect(r,12*d,12*d,paint);postInvalidateDelayed(150);}
    }
}
