package org.applocator;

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
    private Outline overlay;
    private Rect lastBounds;
    private final Runnable tick=this::poll;
    @Override protected void onServiceConnected(){super.onServiceConnected();instance=this;wm=(WindowManager)getSystemService(WINDOW_SERVICE);}
    public static boolean available(){return instance!=null;}
    public static void locate(String name,boolean folder,boolean dock,int pages){
        LocateService s=instance;if(s!=null)s.begin(name,folder,dock,pages);
    }
    private void begin(String name,boolean isFolder,boolean isDock,int pages){
        stop();target=name;folder=isFolder;dock=isDock;seenHome=false;backwards=false;
        remaining=Math.min(20,Math.max(0,2*(pages-1)));deadline=SystemClock.uptimeMillis()+30000;nextScroll=SystemClock.uptimeMillis()+1600;
        if(!performGlobalAction(GLOBAL_ACTION_HOME)){stop();toast("Impossibile tornare alla Home.");return;}
        toast("Ricerca di "+name+". Se necessario scorri le pagine a mano.");handler.postDelayed(tick,500);
    }
    @Override public void onAccessibilityEvent(AccessibilityEvent event) { /* polling only while a user request is active */ }
    @Override public void onInterrupt(){stop();}
    @Override public boolean onUnbind(android.content.Intent intent){stop();if(instance==this)instance=null;return super.onUnbind(intent);}
    @Override public void onDestroy(){stop();if(instance==this)instance=null;super.onDestroy();}
    private void toast(String s){Toast.makeText(this,s,Toast.LENGTH_SHORT).show();}
    private void stop(){handler.removeCallbacks(tick);target=null;highlightUntil=0;lastBounds=null;removeOutline();}
    private void removeOutline(){if(overlay!=null){try{wm.removeView(overlay);}catch(RuntimeException ignored){}overlay=null;}}
    private void poll(){
        if(target==null)return;
        long now=SystemClock.uptimeMillis();
        if(now>=deadline || (highlightUntil>0&&now>=highlightUntil)){boolean missed=highlightUntil==0;stop();if(missed)toast("Icona non individuata: usa la mappa di AppLocator.");return;}
        AccessibilityNodeInfo root=getRootInActiveWindow();
        if(root==null||!PKG.contentEquals(root.getPackageName()==null?"":root.getPackageName())){
            if(seenHome){stop();return;}handler.postDelayed(tick,350);return;
        }
        seenHome=true;
        List<AccessibilityNodeInfo> areas=root.findAccessibilityNodeInfosByViewId(PKG+":id/"+(dock?"hotseat":"workspace"));
        ArrayList<Rect> found=new ArrayList<>();
        AccessibilityNodeInfo workspace=null;
        for(AccessibilityNodeInfo area:areas){if(!area.isVisibleToUser())continue;workspace=area;collect(area,found,0);}
        if(found.size()==1){
            Rect b=found.get(0);
            if(highlightUntil==0){try{showOutline(b);highlightUntil=SystemClock.uptimeMillis()+HIGHLIGHT_MS;lastBounds=new Rect(b);}catch(RuntimeException ex){stop();toast("Sovrapposizione non disponibile.");return;}}
            else if(!b.equals(lastBounds)){stop();return;}
        }else if(highlightUntil!=0){stop();return;}
        else if(!dock&&remaining>0&&workspace!=null&&now>=nextScroll){
            // Only the launcher workspace's explicit accessibility scroll action, never a gesture.
            int action=backwards?AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD:AccessibilityNodeInfo.ACTION_SCROLL_FORWARD;
            boolean moved=workspace.performAction(action);
            if(!moved&&!backwards){backwards=true;action=AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD;moved=workspace.performAction(action);}
            if(moved){remaining--;nextScroll=now+1200;}else remaining=0;
        }
        long nextDeadline=highlightUntil>0?Math.min(deadline,highlightUntil):deadline;
        handler.postDelayed(tick,Math.max(0,Math.min(350,nextDeadline-SystemClock.uptimeMillis())));
    }
    private boolean match(CharSequence s){
        if(s==null)return false;
        String t=LauncherIndex.normalize(s.toString().trim()), n=LauncherIndex.normalize(target.trim());
        if(t.equals(n))return true;
        return folder&&(t.equals("cartella: "+n)||t.equals("cartella "+n)||t.equals("folder: "+n)||t.equals("folder "+n)||t.equals(n+", cartella")||t.equals(n+", folder"));
    }
    private void collect(AccessibilityNodeInfo node,List<Rect> found,int depth){
        if(depth>25||!node.isVisibleToUser())return;
        if(match(node.getText())||match(node.getContentDescription())){
            AccessibilityNodeInfo clickable=node;
            if(!clickable.isClickable()){AccessibilityNodeInfo parent=node.getParent();if(parent!=null&&parent.isClickable())clickable=parent;else clickable=null;}
            if(clickable!=null){Rect b=new Rect();clickable.getBoundsInScreen(b);Rect screen=new Rect();rootBounds(node,screen);
                if(!b.isEmpty()&&screen.contains(b)&&b.width()<screen.width()/2&&b.height()<screen.height()/2&&!found.contains(b))found.add(b);}
        }
        for(int i=0;i<node.getChildCount();i++){AccessibilityNodeInfo child=node.getChild(i);if(child!=null)collect(child,found,depth+1);}
    }
    private void rootBounds(AccessibilityNodeInfo node,Rect b){
        android.util.DisplayMetrics metrics=new android.util.DisplayMetrics();wm.getDefaultDisplay().getRealMetrics(metrics);b.set(0,0,metrics.widthPixels,metrics.heightPixels);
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
