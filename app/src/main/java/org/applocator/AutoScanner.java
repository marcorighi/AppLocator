package org.applocator;

import static org.applocator.UiText.tr;

import android.graphics.Rect;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import android.view.accessibility.AccessibilityNodeInfo;
import android.accessibilityservice.AccessibilityService;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** Bounded, explicitly initiated scan of the Motorola launcher. No gesture injection. */
final class AutoScanner {
    private static final String PKG="com.motorola.launcher3", TAG="AppLocatorV012";
    private static final int FORWARD=AccessibilityNodeInfo.ACTION_SCROLL_FORWARD;
    private static final int BACKWARD=AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD;
    private static final int MAX_PAGES=40, MAX_FOLDERS=160, MAX_FOLDER_PAGES=30;
    private final AccessibilityService service;
    private final Handler handler=new Handler(Looper.getMainLooper());
    private final Runnable tick=this::pollSafely;
    private boolean running;
    private android.os.PowerManager.WakeLock screenLock;
    private long deadline, stepDeadline;
    private String state, previous, stableKey, pageKey, folderKey;
    private int stableCount, rewindCount, folderIndex, folderPageCount, appCount, dockCount;
    private final List<Page> pages=new ArrayList<>();
    private final List<Item> dockItems=new ArrayList<>();
    private final List<Folder> folders=new ArrayList<>();
    private final Set<String> seenPages=new HashSet<>(), seenFolderPages=new HashSet<>();
    private String result=tr("Nessuna scansione automatica");
    AutoScanner(AccessibilityService s){service=s;}
    boolean running(){return running;}
    String result(){return result;}
    boolean start(){
        if(running)return false;
        pages.clear();dockItems.clear();folders.clear();seenPages.clear();seenFolderPages.clear();
        rewindCount=folderIndex=folderPageCount=appCount=dockCount=0;
        running=true;deadline=SystemClock.uptimeMillis()+240000;
        result=tr("Scansione automatica in corso; non toccare la Home.");
        if(!report("AUTO START max=240s",true)){
            running=false;result=tr("INCOMPLETE: impossibile salvare il rapporto diagnostico");return false;
        }
        try{
            android.os.PowerManager pm=(android.os.PowerManager)service.getSystemService(android.content.Context.POWER_SERVICE);
            if(pm==null||!pm.isInteractive()){finish(false,tr("schermo non attivo"));return false;}
            screenLock=pm.newWakeLock(android.os.PowerManager.SCREEN_DIM_WAKE_LOCK,"AppLocator:ScanScreen");
            screenLock.setReferenceCounted(false);screenLock.acquire(245000L);
            report("AUTO SCREEN_LOCK acquired max=245s",false);
        }catch(RuntimeException ex){finish(false,tr("mantenimento schermo non disponibile"));return false;}
        if(!service.performGlobalAction(AccessibilityService.GLOBAL_ACTION_HOME)){finish(false,tr("HOME non disponibile"));return false;}
        enter("REWIND",null,700);return true;
    }
    void cancel(String reason){if(running)finish(false,reason);}
    private void finish(boolean ok,String reason){
        running=false;handler.removeCallbacks(tick);
        if(screenLock!=null){try{if(screenLock.isHeld())screenLock.release();}catch(RuntimeException ignored){}finally{screenLock=null;}}
        report("AUTO SCREEN_LOCK released",false);
        int done=0;for(Folder f:folders)if(f.complete)done++;
        if(ok && done!=folders.size()){ok=false;reason=tr("cartelle non tutte lette");}
        if(ok){
            try{saveIndex();}catch(Exception e){ok=false;reason=tr("salvataggio indice fallito: ")+e.getClass().getSimpleName();}
        }
        result=(ok?"PASS":"INCOMPLETE")+" "+reason+" pages="+pages.size()+" folders="+folders.size()+" folders_read="+done+" dock_folders="+dockCount+" folder_apps="+appCount;
        if(!report("AUTO END "+result,false))result+=tr("; ERRORE salvataggio rapporto");
        if(ok){try{service.startActivity(new android.content.Intent(service,MainActivity.class).addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK|android.content.Intent.FLAG_ACTIVITY_CLEAR_TOP|android.content.Intent.FLAG_ACTIVITY_SINGLE_TOP));}catch(RuntimeException ignored){}}
    }
    private void saveIndex() throws Exception {
        org.json.JSONObject data=new org.json.JSONObject();
        data.put("schema",1);data.put("updated",System.currentTimeMillis());
        android.util.DisplayMetrics dm=new android.util.DisplayMetrics();
        ((android.view.WindowManager)service.getSystemService(android.content.Context.WINDOW_SERVICE)).getDefaultDisplay().getRealMetrics(dm);
        data.put("width",dm.widthPixels);data.put("height",dm.heightPixels);
        org.json.JSONArray pp=new org.json.JSONArray();for(Page page:pages)pp.put(encodeItems(page.items));data.put("pages",pp);
        data.put("dock",encodeItems(dockItems));
        org.json.JSONArray ff=new org.json.JSONArray();for(Folder f:folders){org.json.JSONObject o=new org.json.JSONObject();o.put("key",f.icon.key());o.put("page",f.page);o.put("children",encodeItems(f.children));ff.put(o);}data.put("folders",ff);
        ScanIndex.save(service,data);
    }
    private static org.json.JSONArray encodeItems(List<Item> items) throws org.json.JSONException {
        org.json.JSONArray a=new org.json.JSONArray();for(Item i:items){org.json.JSONObject o=new org.json.JSONObject();o.put("key",i.key());o.put("type",i.type);o.put("label",i.label);o.put("left",i.bounds.left);o.put("top",i.bounds.top);o.put("right",i.bounds.right);o.put("bottom",i.bounds.bottom);a.put(o);}return a;
    }
    private boolean report(String line,boolean reset){
        Log.i(TAG,line);
        return ScanReport.record(service,line,reset);
    }
    private void enter(String next,String old,long delay){
        state=next;previous=old;stableKey=null;stableCount=0;
        stepDeadline=SystemClock.uptimeMillis()+6500;
        if(!report("AUTO STATE "+next+" pages="+pages.size()+" folder_index="+folderIndex+" rewind="+rewindCount,false)){
            finish(false,tr("errore salvataggio rapporto"));return;
        }
        handler.postDelayed(tick,delay);
    }
    private void again(){handler.postDelayed(tick,300);}
    private static String text(CharSequence x){return x==null?"":x.toString();}
    private static boolean action(AccessibilityNodeInfo n,int id){for(AccessibilityNodeInfo.AccessibilityAction a:n.getActionList())if(a.getId()==id)return true;return false;}
    private static String norm(String x){return x.trim().toLowerCase(Locale.ROOT);}
    static final class Item {
        final String type,label;final Rect bounds;final int zone;
        Item(String t,String l,Rect b,int z){type=t;label=l;bounds=new Rect(b);zone=z;}
        String key(){return zone+":"+type+":"+label.length()+":"+label+":"+bounds.flattenToString();}
    }
    private static final class Folder {
        final Item icon;final int page;final List<Item> children=new ArrayList<>();boolean complete;
        Folder(Item i,int p){icon=i;page=p;}
    }
    private static final class Page {
        final List<Item> items;Page(List<Item> i){items=new ArrayList<>(i);}
    }
    /** Nodes are valid only during the current poll. Every acquired child is recycled. */
    static final class Snapshot {
        final List<AccessibilityNodeInfo> owned=new ArrayList<>();
        final List<Item> workspace=new ArrayList<>(),dock=new ArrayList<>(),content=new ArrayList<>();
        final List<AccessibilityNodeInfo> folderNodes=new ArrayList<>();
        final List<Item> folderItems=new ArrayList<>();
        AccessibilityNodeInfo ws,fc;String name="";int visited;boolean truncated;
        void close(){for(int i=owned.size()-1;i>=0;i--)owned.get(i).recycle();}
        void walk(AccessibilityNodeInfo n,int z,int depth){
            if(depth>60||visited>=10000){truncated=true;return;}
            if(!n.isVisibleToUser()||!PKG.equals(text(n.getPackageName())))return;
            visited++;
            String id=text(n.getViewIdResourceName()),cls=text(n.getClassName()),desc=text(n.getContentDescription()).trim(),label=text(n.getText()).trim();
            if(id.equals(PKG+":id/workspace")){z=1;ws=n;}
            if(id.equals(PKG+":id/hotseat"))z=2;
            if(id.equals(PKG+":id/folder_content")){z=3;fc=n;}
            if(id.equals(PKG+":id/folder_name"))name=label;
            String folderLabel=FolderLabels.parse(desc);String type=null;
            if(z!=0&&folderLabel!=null){type="folder";label=folderLabel;}
            else if(z!=0&&cls.contains("LauncherAppWidgetHostView")){type="widget";label=desc;}
            else if(z!=0&&cls.equals("android.widget.TextView")&&n.isClickable()&&!label.isEmpty())type="app";
            if(type!=null){
                Rect b=new Rect();n.getBoundsInScreen(b);
                if(!b.isEmpty()){
                    Item i=new Item(type,label,b,z);
                    (z==1?workspace:z==2?dock:content).add(i);
                    if(type.equals("folder")&&z!=3&&n.isClickable()&&!label.isEmpty()&&action(n,AccessibilityNodeInfo.ACTION_CLICK)){folderNodes.add(n);folderItems.add(i);}
                }
                return; // a folder's child label is not an app
            }
            for(int i=0;i<n.getChildCount();i++){AccessibilityNodeInfo c=n.getChild(i);if(c!=null){owned.add(c);walk(c,z,depth+1);}}
        }
        String key(List<Item> items){List<String> keys=new ArrayList<>();for(Item i:items)keys.add(i.key());Collections.sort(keys);return keys.toString();}
        String pageKey(){return key(workspace);}
        String folderKey(){return name+":"+key(content);}
        AccessibilityNodeInfo findFolder(Item item){AccessibilityNodeInfo match=null;for(int i=0;i<folderItems.size();i++){if(item.key().equals(folderItems.get(i).key())){if(match!=null)return null;match=folderNodes.get(i);}}return match;}
    }
    /** Bound unexpected runtime/initialization errors without leaking the wake lock. */
    private void pollSafely(){
        try { poll(); }
        catch(RuntimeException | LinkageError error){
            Log.e(TAG,"AUTO POLL ERROR",error);
            if(running){
                Throwable cause=error.getCause();
                String reason="poll error: "+error.getClass().getSimpleName()
                    +(cause==null?"":" / "+cause.getClass().getSimpleName());
                finish(false,reason);
            }
        }
    }
    private void poll(){
        if(!running)return;
        long now=SystemClock.uptimeMillis();
        android.os.PowerManager pm=(android.os.PowerManager)service.getSystemService(android.content.Context.POWER_SERVICE);
        if(pm==null||!pm.isInteractive()){finish(false,tr("schermo spento"));return;}
        if(now>=deadline){finish(false,tr("timeout globale"));return;}
        AccessibilityNodeInfo root=service.getRootInActiveWindow();
        if(root==null||!PKG.equals(text(root.getPackageName()))){
            if(root!=null)root.recycle();
            if(!state.equals("REWIND")||now>=stepDeadline){finish(false,tr("launcher non attivo"));return;}
            again();return;
        }
        Snapshot s=new Snapshot();
        try{
            s.walk(root,0,0);
            if(s.truncated){finish(false,tr("gerarchia troncata"));return;}
            if(now>=stepDeadline){finish(false,tr("timeout stato ")+state);return;}
            boolean expectFolder=state.equals("FOLDER")||state.equals("FOLDER_NEXT");
            if(expectFolder&&s.fc==null){again();return;}
            if(!expectFolder&&(s.ws==null||s.fc!=null)){again();return;}
            String key=expectFolder?s.folderKey():s.pageKey();
            if(previous!=null&&previous.equals(key)){again();return;}
            if(!key.equals(stableKey)){stableKey=key;stableCount=1;again();return;}
            if(++stableCount<3){again();return;}
            switch(state){
                case "REWIND":
                    if(rewindCount>=MAX_PAGES){finish(false,tr("limite pagine indietro"));break;}
                    if(action(s.ws,BACKWARD)&&s.ws.performAction(BACKWARD)){rewindCount++;enter("REWIND",key,800);}
                    else beginPage(s);
                    break;
                case "PAGE_NEXT":beginPage(s);break;
                case "FOLDER":case "FOLDER_NEXT":readFolder(s);break;
                case "RETURN":
                    if(!s.pageKey().equals(pageKey)){finish(false,tr("pagina di ritorno diversa"));break;}
                    folderIndex++;openNext(s);break;
                default:finish(false,tr("stato non valido"));
            }
        }catch(RuntimeException e){finish(false,tr("eccezione ")+e.getClass().getSimpleName());}
        finally{s.close();root.recycle();}
    }
    private void beginPage(Snapshot s){
        pageKey=s.pageKey();
        if(pages.size()>=MAX_PAGES||!seenPages.add(pageKey)){finish(false,tr("limite o pagina indistinguibile"));return;}
        pages.add(new Page(s.workspace));
        folderIndex=folders.size();
        for(Item i:s.workspace)if(i.type.equals("folder"))folders.add(new Folder(i,pages.size()));
        if(pages.size()==1){dockItems.addAll(s.dock);for(Item i:s.dock)if(i.type.equals("folder")){folders.add(new Folder(i,0));dockCount++;}}
        if(!report("AUTO PAGE "+pages.size()+" items="+s.workspace.size()+" new_folders="+(folders.size()-folderIndex)+" dock_folders="+dockCount,false)){
            finish(false,tr("errore salvataggio rapporto"));return;
        }
        if(folders.size()>MAX_FOLDERS){finish(false,tr("limite cartelle"));return;}
        openNext(s);
    }
    private void openNext(Snapshot s){
        if(folderIndex>=folders.size()){
            if(action(s.ws,FORWARD)&&s.ws.performAction(FORWARD))enter("PAGE_NEXT",s.pageKey(),800);
            else finish(true,tr("fine azioni scorrimento (verificare conteggi)"));
            return;
        }
        Folder f=folders.get(folderIndex);
        AccessibilityNodeInfo n=s.findFolder(f.icon);
        if(n==null){finish(false,tr("cartella non identificata univocamente"));return;}
        seenFolderPages.clear();folderPageCount=0;
        if(!n.performAction(AccessibilityNodeInfo.ACTION_CLICK)){finish(false,tr("azione apertura rifiutata"));return;}
        enter("FOLDER",null,650);
    }
    private void readFolder(Snapshot s){
        Folder f=folders.get(folderIndex);
        if(s.name.isEmpty()||!norm(s.name).equals(norm(f.icon.label))){finish(false,tr("nome cartella inatteso"));return;}
        folderKey=s.folderKey();
        if(++folderPageCount>MAX_FOLDER_PAGES||!seenFolderPages.add(folderKey)){finish(false,tr("limite o sottopagina indistinguibile"));return;}
        for(Item i:s.content)if(i.type.equals("app")){f.children.add(i);appCount++;}
        if(action(s.fc,FORWARD)&&s.fc.performAction(FORWARD)){enter("FOLDER_NEXT",folderKey,650);return;}
        if(f.children.isEmpty()){finish(false,tr("cartella senza app rilevabili"));return;}
        f.complete=true;
        if(!report("AUTO FOLDER "+(folderIndex+1)+" apps="+f.children.size()+" subpages="+folderPageCount+" total_apps="+appCount,false)){
            finish(false,tr("errore salvataggio rapporto"));return;
        }
        if(!service.performGlobalAction(AccessibilityService.GLOBAL_ACTION_BACK)){finish(false,tr("chiusura cartella rifiutata"));return;}
        enter("RETURN",null,650);
    }
}
