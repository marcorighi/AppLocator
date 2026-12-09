package org.applocator;

import static org.applocator.UiText.tr;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.content.ComponentName;
import android.util.AtomicFile;
import org.json.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

/** Private snapshot of observed labels and coordinates, with conservative component resolution. */
final class ScanIndex {
    private static AtomicFile file(Context c){return new AtomicFile(new File(c.getFilesDir(),"launcher-index-v012.json"));}
    static void save(Context c,JSONObject data) throws IOException {
        try{new Builder(c).build(data);}catch(JSONException e){throw new IOException(tr("Indice non valido"),e);}
        byte[] bytes=data.toString().getBytes(StandardCharsets.UTF_8);
        if(bytes.length>8*1024*1024)throw new IOException(tr("Indice troppo grande"));
        AtomicFile f=file(c);FileOutputStream out=null;
        try{out=f.startWrite();out.write(bytes);f.finishWrite(out);}catch(IOException|RuntimeException e){if(out!=null)f.failWrite(out);throw e;}
    }
    static void clear(Context c){file(c).delete();}
    static final class Loaded {
        final LauncherIndex index;final long updated;
        Loaded(LauncherIndex i,long t){index=i;updated=t;}
    }
    private static final class Candidate {
        final String label,flat,pkg;
        Candidate(String l,ComponentName n){label=l;flat=n.flattenToString();pkg=n.getPackageName();}
    }
    private static final class Builder {
        final LauncherIndex index=new LauncherIndex();
        final Map<String,List<Candidate>> labels=new HashMap<>();
        final Map<String,Candidate> candidates=new LinkedHashMap<>();
        final Map<String,LauncherIndex.Entry> entries=new LinkedHashMap<>();
        final Map<String,Integer> folderIds=new HashMap<>(), packageCounts=new HashMap<>();
        int nextId=1;
        Builder(Context c){
            PackageManager pm=c.getPackageManager();
            for(ResolveInfo ri:pm.queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER),0)){
                if(ri.activityInfo==null||!ri.activityInfo.enabled)continue;
                CharSequence raw=ri.loadLabel(pm);if(raw==null||raw.toString().trim().isEmpty())continue;
                Candidate a=new Candidate(raw.toString().trim(),new ComponentName(ri.activityInfo.packageName,ri.activityInfo.name));
                if(candidates.putIfAbsent(a.flat,a)==null)labels.computeIfAbsent(a.label,k->new ArrayList<>()).add(a);
            }
        }
        String folderKey(int page,String key){return page+"\u0000"+key;}
        void addItems(JSONArray items,int page,int container) throws JSONException,IOException {
            for(int j=0;j<items.length();j++){
                JSONObject o=items.getJSONObject(j);String type=o.getString("type").toUpperCase(Locale.ROOT),label=o.getString("label");
                if(!Arrays.asList("APP","FOLDER","WIDGET").contains(type))throw new IOException(tr("Tipo non riconosciuto"));
                if(container>=0&&!type.equals("APP"))throw new IOException(tr("Contenuto cartella non previsto"));
                int left=o.getInt("left"),top=o.getInt("top"),right=o.getInt("right"),bottom=o.getInt("bottom");
                if(left<0||top<0||right<=left||bottom<=top||right>index.screenWidth||bottom>index.screenHeight)throw new IOException(tr("Coordinate fuori schermo"));
                Candidate a=null;if(type.equals("APP")){List<Candidate> m=labels.get(label.trim());if(m!=null&&m.size()==1)a=m.get(0);}
                int id=nextId++;
                LauncherIndex.Item i=new LauncherIndex.Item(id,type,container,page,container==-101?j:-1,-1,j,label,a==null?"":a.flat,left,top,right,bottom);
                index.items.put(id,i);
                if(type.equals("FOLDER")){
                    index.folders++;String k=folderKey(page,o.getString("key"));if(folderIds.put(k,id)!=null)throw new IOException(tr("Cartella ambigua"));
                }else if(type.equals("WIDGET")){index.widgets++;}
                else {
                    index.apps++;if(container==-100)index.home++;else if(container==-101)index.dock++;else index.inside++;
                    if(a!=null)packageCounts.merge(a.pkg,1,Integer::sum);else index.unresolved++;
                    String key=a==null?"unknown:"+id:a.flat;
                    LauncherIndex.Entry e=entries.get(key);if(e==null){e=new LauncherIndex.Entry(label,a==null?"":a.pkg);entries.put(key,e);}e.locations.add(i);
                }
            }
        }
        Loaded build(JSONObject data) throws JSONException,IOException {
            if(data.getInt("schema")!=1)throw new IOException(tr("Formato indice non riconosciuto"));
            index.screenWidth=data.getInt("width");index.screenHeight=data.getInt("height");
            if(index.screenWidth<=0||index.screenHeight<=0||index.screenWidth>20000||index.screenHeight>20000)throw new IOException(tr("Dimensioni non valide"));
            JSONArray pp=data.getJSONArray("pages");if(pp.length()==0||pp.length()>40)throw new IOException(tr("Numero pagine non valido"));
            for(int p=0;p<pp.length();p++){index.pages.add(p+1);addItems(pp.getJSONArray(p),p+1,-100);}
            addItems(data.getJSONArray("dock"),0,-101);
            JSONArray ff=data.getJSONArray("folders");Set<Integer> covered=new HashSet<>();
            for(int k=0;k<ff.length();k++){
                JSONObject f=ff.getJSONObject(k);int page=f.getInt("page");Integer id=folderIds.get(folderKey(page,f.getString("key")));
                if(id==null||!covered.add(id))throw new IOException(tr("Associazione cartella non valida"));
                addItems(f.getJSONArray("children"),page,id);
            }
            if(covered.size()!=folderIds.size())throw new IOException(tr("Cartelle incomplete"));
            for(int count:packageCounts.values())if(count>1)index.duplicates++;
            for(Candidate a:candidates.values())if(!entries.containsKey(a.flat)){entries.put(a.flat,new LauncherIndex.Entry(a.label,a.pkg));index.unplaced++;}
            index.entries.addAll(entries.values());index.entries.sort(Comparator.comparing(e->LauncherIndex.normalize(e.title)));
            return new Loaded(index,data.getLong("updated"));
        }
    }
    static Loaded load(Context c) throws IOException,JSONException {
        AtomicFile f=file(c);byte[] bytes;
        try{bytes=f.readFully();}catch(FileNotFoundException e){return null;}
        if(bytes.length>8*1024*1024)throw new IOException(tr("Indice troppo grande"));
        return new Builder(c).build(new JSONObject(new String(bytes,StandardCharsets.UTF_8)));
    }
}
