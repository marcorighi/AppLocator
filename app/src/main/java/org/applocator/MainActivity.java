package org.applocator;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ComponentName;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.drawable.Drawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.WindowInsets;
import android.widget.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.text.DateFormat;
import java.util.*;
import java.util.concurrent.TimeUnit;

public final class MainActivity extends Activity {
    private LauncherIndex index;
    private TextView status, count;
    private EditText query;
    private Button refresh;
    private Spinner filter;
    private BaseAdapter adapter;
    private final ArrayList<LauncherIndex.Entry> shown=new ArrayList<>();
    private long updated;
    private boolean stale;
    private boolean scanning, refreshPending;
    @Override public void onCreate(Bundle state){
        super.onCreate(state);
        LinearLayout root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);
        int pad=(int)(16*getResources().getDisplayMetrics().density);
        root.setPadding(pad,pad,pad,pad);
        TextView title=new TextView(this);title.setText("AppLocator V011");title.setTextSize(24);root.addView(title);
        status=new TextView(this);root.addView(status);
        refresh=new Button(this);refresh.setText("Aggiorna indice");root.addView(refresh);
        LinearLayout searchRow=new LinearLayout(this);
        searchRow.setOrientation(LinearLayout.HORIZONTAL);
        searchRow.setGravity(Gravity.CENTER_VERTICAL);
        query=new EditText(this);query.setSingleLine(true);query.setHint("Cerca anche parte del nome");query.setTextSize(TypedValue.COMPLEX_UNIT_PX,query.getTextSize()*1.10f);
        searchRow.addView(query,new LinearLayout.LayoutParams(0,-2,1));
        ImageButton clearQuery=new ImageButton(this);
        clearQuery.setImageResource(R.drawable.ic_clear_search);
        clearQuery.setColorFilter(query.getCurrentTextColor());
        clearQuery.setScaleType(ImageView.ScaleType.CENTER);
        clearQuery.setContentDescription(getString(R.string.clear_search));
        clearQuery.setTooltipText(getString(R.string.clear_search));
        clearQuery.setFocusable(true);
        clearQuery.setFocusableInTouchMode(false);
        clearQuery.setPadding(0,0,0,0);
        TypedValue ripple=new TypedValue();
        if(getTheme().resolveAttribute(android.R.attr.selectableItemBackgroundBorderless,ripple,true)&&ripple.resourceId!=0)
            clearQuery.setBackgroundResource(ripple.resourceId);
        clearQuery.setVisibility(View.INVISIBLE);
        searchRow.addView(clearQuery,new LinearLayout.LayoutParams(dp(52),dp(52)));
        root.addView(searchRow,new LinearLayout.LayoutParams(-1,-2));
        filter=new Spinner(this);ArrayAdapter<String> filters=new ArrayAdapter<>(this,android.R.layout.simple_spinner_item,new String[]{"Tutte le applicazioni","Dentro le cartelle","Fuori dalle cartelle","Pacchetti con più icone","Non localizzate"});filters.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);filter.setAdapter(filters);root.addView(filter);
        count=new TextView(this);root.addView(count);
        ListView list=new ListView(this);adapter=new AppRows();list.setAdapter(adapter);root.addView(list,new LinearLayout.LayoutParams(-1,0,1));
        setContentView(root);
        if(android.os.Build.VERSION.SDK_INT>=30){root.setOnApplyWindowInsetsListener((v,insets)->{android.graphics.Insets bars=insets.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout());v.setPadding(pad+bars.left,pad+bars.top,pad+bars.right,pad+bars.bottom);return insets;});root.requestApplyInsets();}
        query.addTextChangedListener(new TextWatcher(){
            public void beforeTextChanged(CharSequence s,int start,int c,int a){}
            public void onTextChanged(CharSequence s,int start,int before,int c){
                // Preserve the reserved width so the text field does not jump.
                clearQuery.setVisibility(s.length()==0?View.INVISIBLE:View.VISIBLE);
                render();
            }
            public void afterTextChanged(Editable e){}
        });
        clearQuery.setOnClickListener(v->{
            query.getText().clear(); // TextWatcher updates both the list and the button.
            list.setSelection(0);
        });
        filter.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener(){public void onItemSelected(AdapterView<?> parent,android.view.View v,int pos,long id){render();}public void onNothingSelected(AdapterView<?> parent){}});
        list.setOnItemClickListener((parent,view,pos,id)->{if(pos>=0&&pos<shown.size())highlightEntry(shown.get(pos));});
        list.setOnItemLongClickListener((parent,view,pos,id)->{
            if(pos>=0&&pos<shown.size()){actions(shown.get(pos));return true;}
            return false;
        });
        refresh.setOnClickListener(v->scan());
        query.setSaveEnabled(true);
    }
    @Override protected void onResume(){
        super.onResume();
        scan();
    }
    private void scan(){
        if(isFinishing()||isDestroyed())return;
        // A resumed activity needs a fresh snapshot, even if a previous scan is still running.
        if(scanning){refreshPending=true;return;}
        scanning=true;
        refresh.setEnabled(false);status.setText("Lettura del launcher in corso…");
        new Thread(()->{
            File dump=null;Process proc=null;
            try{
                dump=File.createTempFile("launcher-", ".txt",getCacheDir());
                proc=new ProcessBuilder("/system/bin/dumpsys","-t","15","activity","com.motorola.launcher3","--all").redirectErrorStream(true).redirectOutput(dump).start();
                if(!proc.waitFor(25,TimeUnit.SECONDS))throw new IOException("Timeout del launcher.");
                if(proc.exitValue()!=0)throw new IOException("dumpsys: codice "+proc.exitValue());
                if(dump.length()>32L*1024*1024)throw new IOException("Dump troppo grande.");
                LauncherIndex next;
                try(BufferedReader r=new BufferedReader(new InputStreamReader(new FileInputStream(dump),StandardCharsets.UTF_8))){next=LauncherIndex.parse(r);}
                runOnUiThread(()->{if(isFinishing()||isDestroyed())return;index=next;updated=System.currentTimeMillis();stale=false;finishScan();});
            }catch(Exception e){String msg=e.getMessage();runOnUiThread(()->{if(isFinishing()||isDestroyed())return;stale=true;finishScan();if(!scanning)status.setText("Aggiornamento fallito: "+msg+"\n"+(index==null?"Controllare i permessi DUMP e accesso utilizzo.":"Risultati precedenti, non aggiornati."));});}
            finally{if(proc!=null&&proc.isAlive())proc.destroyForcibly();if(dump!=null)dump.delete();}
        },"launcher-index").start();
    }
    private void finishScan(){
        scanning=false;
        if(refreshPending){refreshPending=false;scan();render();return;}
        refresh.setEnabled(true);render();
    }
    private void render(){
        if(index==null)return;
        if(refresh.isEnabled()&&!stale)status.setText(index.apps+" icone app · "+index.folders+" cartelle · "+index.pages.size()+" pagine\nAggiornato: "+DateFormat.getDateTimeInstance().format(new Date(updated))+(index.unresolved>0?" · "+index.unresolved+" non risolte":""));
        String q=LauncherIndex.normalize(query.getText().toString().trim());int mode=filter.getSelectedItemPosition();
        Map<String,Integer> totals=new HashMap<>();for(var e:index.entries)for(var i:e.locations)totals.merge(i.user+":"+i.pkg,1,Integer::sum);
        shown.clear();
        TreeMap<Integer,ArrayList<LauncherIndex.Entry>> ranked=new TreeMap<>();
        for(var e:index.entries){
            boolean inner=false,outer=false,dup=false,unknown=e.locations.isEmpty();StringBuilder where=new StringBuilder();
            for(var i:e.locations){var f=index.items.get(i.container);inner|=f!=null&&f.type.equals("FOLDER");outer|=i.container==-100||i.container==-101;unknown|=i.container!=-100&&i.container!=-101&&(f==null||!f.type.equals("FOLDER"));dup|=totals.getOrDefault(i.user+":"+i.pkg,0)>1;if(where.length()>0)where.append("\n");where.append(index.describe(i));}
            if(where.length()==0)where.append("Nessuna icona rilevata nella Home o nel dock");
            if((mode==1&&!inner)||(mode==2&&!outer)||(mode==3&&!dup)||(mode==4&&!unknown))continue;
            int score=LauncherIndex.searchScore(q,e.title,e.pkg,where.toString());
            if(score<0)continue;
            ranked.computeIfAbsent(score,k->new ArrayList<>()).add(e);
        }
        for(var group:ranked.values())shown.addAll(group);
        adapter.notifyDataSetChanged();count.setText(shown.size()+" risultati");
    }
    private int dp(float value){return Math.round(value*getResources().getDisplayMetrics().density);}
    /** Use the actual activity icon, then the package icon, then a generic fallback. */
    private Drawable iconFor(LauncherIndex.Entry e){
        PackageManager pm=getPackageManager();
        if(!e.locations.isEmpty()){
            var item=e.locations.get(0);
            if(item.user!=0)return pm.getDefaultActivityIcon();
            try{
                ComponentName component=ComponentName.unflattenFromString(item.flatComponent());
                if(component!=null)return pm.getActivityIcon(component);
            }catch(PackageManager.NameNotFoundException|SecurityException ignored){}
        }
        try{return pm.getApplicationIcon(e.pkg);}
        catch(PackageManager.NameNotFoundException|SecurityException ignored){return pm.getDefaultActivityIcon();}
    }
    private static final class RowViews {
        final ImageView icon;
        final TextView name;
        RowViews(ImageView icon,TextView name){this.icon=icon;this.name=name;}
    }
    private final class AppRows extends BaseAdapter {
        public int getCount(){return shown.size();}
        public LauncherIndex.Entry getItem(int position){return shown.get(position);}
        public long getItemId(int position){return position;}
        @Override public View getView(int position,View convertView,ViewGroup parent){
            RowViews views;
            if(convertView==null){
                LinearLayout row=new LinearLayout(MainActivity.this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(Gravity.CENTER_VERTICAL);
                row.setLayoutParams(new AbsListView.LayoutParams(-1,-2));
                row.setMinimumHeight(dp(72));
                row.setPaddingRelative(dp(8),dp(14),dp(8),dp(14));
                ImageView icon=new ImageView(MainActivity.this);
                icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
                icon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
                LinearLayout.LayoutParams iconParams=new LinearLayout.LayoutParams(dp(40),dp(40));
                iconParams.setMarginEnd(dp(16));
                row.addView(icon,iconParams);
                TextView name=(TextView)getLayoutInflater().inflate(android.R.layout.simple_list_item_1,parent,false);
                // Use the previous row's resolved text size, including the system font scale.
                name.setTextSize(TypedValue.COMPLEX_UNIT_PX,name.getTextSize()*1.10f);
                name.setMinHeight(0);
                name.setMinimumHeight(0);
                name.setPadding(0,0,0,0);
                name.setGravity(Gravity.START|Gravity.CENTER_VERTICAL);
                name.setSingleLine(false);
                name.setMaxLines(Integer.MAX_VALUE);
                name.setEllipsize(null);
                row.addView(name,new LinearLayout.LayoutParams(0,-2,1));
                views=new RowViews(icon,name);row.setTag(views);convertView=row;
            }else{views=(RowViews)convertView.getTag();}
            LauncherIndex.Entry entry=getItem(position);
            views.name.setText(entry.title);
            views.icon.setImageDrawable(iconFor(entry));
            return convertView;
        }
    }
    /** Short tap: locate the actual Home icon immediately, asking only if ambiguous. */
    private void highlightEntry(LauncherIndex.Entry e){
        LauncherIndex snapshot=index;
        if(snapshot==null||stale||scanning){Toast.makeText(this,"Attendi l’aggiornamento dell’indice o aggiornalo di nuovo.",Toast.LENGTH_LONG).show();return;}
        LinkedHashMap<Integer,HomeMap> unique=new LinkedHashMap<>();
        LinkedHashMap<Integer,String> descriptions=new LinkedHashMap<>();
        for(var i:e.locations){
            HomeMap m=HomeMap.of(snapshot,i);
            if(m!=null){unique.putIfAbsent(m.target.id,m);descriptions.putIfAbsent(m.target.id,snapshot.describe(i));}
        }
        ArrayList<HomeMap> maps=new ArrayList<>(unique.values());
        if(maps.isEmpty()){
            new AlertDialog.Builder(this).setTitle(e.title).setMessage("Nessuna posizione evidenziabile sulla Home.")
                .setPositiveButton("Dettagli",(d,w)->details(e)).setNegativeButton("Chiudi",null).show();return;
        }
        if(maps.size()==1){highlight(snapshot,maps.get(0));return;}
        new AlertDialog.Builder(this).setTitle("Scegli collocazione")
            .setItems(descriptions.values().toArray(new String[0]),(d,n)->highlight(snapshot,maps.get(n)))
            .setNegativeButton("Annulla",null).show();
    }
    /** A consumed long press never also triggers the short-tap locator. */
    private void actions(LauncherIndex.Entry e){
        new AlertDialog.Builder(this).setTitle(e.title)
            .setItems(new String[]{"Evidenzia sulla Home","Esegui app","Mappa e dettagli"},(d,n)->{
                if(n==0)highlightEntry(e);
                else if(n==1)launch(e);
                else details(e);
            }).setNegativeButton("Annulla",null).show();
    }
    private void details(LauncherIndex.Entry e){
        StringBuilder text=new StringBuilder(e.pkg);for(var i:e.locations)text.append("\n\n").append(index.describe(i));
        if(e.locations.isEmpty())text.append("\n\nNessuna collocazione nel modello.");
        AlertDialog.Builder b=new AlertDialog.Builder(this).setTitle(e.title).setMessage(text).setNegativeButton("Chiudi",null);
        if(!e.locations.isEmpty())b.setPositiveButton("Apri app",(dialog,which)->launch(e));
        LauncherIndex snapshot=index;
        ArrayList<HomeMap> maps=new ArrayList<>();ArrayList<String> choices=new ArrayList<>();
        for(var i:e.locations){HomeMap m=HomeMap.of(snapshot,i);if(m!=null){maps.add(m);choices.add(snapshot.describe(i));}}
        if(!maps.isEmpty())b.setNeutralButton("Mostra mappa",(dialog,which)->{
            if(maps.size()==1)showMap(snapshot,e,maps.get(0),choices.get(0));
            else new AlertDialog.Builder(this).setTitle("Scegli collocazione").setItems(choices.toArray(new String[0]),(d,n)->showMap(snapshot,e,maps.get(n),choices.get(n))).setNegativeButton("Annulla",null).show();
        });
        b.show();
    }
    private void showMap(LauncherIndex snapshot,LauncherIndex.Entry e,HomeMap map,String description){
        LinearLayout content=new LinearLayout(this);content.setOrientation(LinearLayout.VERTICAL);
        int pad=(int)(16*getResources().getDisplayMetrics().density);content.setPadding(pad,pad,pad,pad);
        TextView info=new TextView(this);info.setText(description+(stale||snapshot!=index?"\nIndice non aggiornato":""));content.addView(info);
        TextView legend=new TextView(this);legend.setText("\nIn verde: "+HomeMap.label(map.target)+" · "+(map.dockOnly?"Dock":"Home e dock")+"\nSchema, non schermata reale");content.addView(legend);
        content.addView(new HomeMapView(this,map),new LinearLayout.LayoutParams(-1,-2));
        ScrollView scroll=new ScrollView(this);scroll.addView(content);
        new AlertDialog.Builder(this).setTitle(e.title).setView(scroll).setNegativeButton("Chiudi",null).setPositiveButton("Apri app",(dialog,which)->launch(e)).setNeutralButton("Evidenzia sulla Home",(dialog,which)->highlight(snapshot,map)).show();
    }
    private void highlight(LauncherIndex snapshot,HomeMap map){
        if(stale||snapshot!=index||!refresh.isEnabled()){Toast.makeText(this,"Aggiorna prima l’indice.",Toast.LENGTH_LONG).show();return;}
        var target=map.target;
        String name=HomeMap.label(target);
        if(name.equals("(senza nome)")||target.user!=0){Toast.makeText(this,"Icona senza nome o profilo non supportato.",Toast.LENGTH_LONG).show();return;}
        int same=0;
        for(var i:snapshot.items.values())if(i.container==target.container && (i.type.equals("APP")||i.type.equals("FOLDER")) && LauncherIndex.normalize(i.title).equals(LauncherIndex.normalize(target.title)))same++;
        if(same!=1){Toast.makeText(this,"Nome ambiguo: utilizza la mappa.",Toast.LENGTH_LONG).show();return;}
        if(!getPreferences(MODE_PRIVATE)
                .getBoolean("accessibility_consent_v1",false)){
            new AlertDialog.Builder(this)
                .setTitle("Accessibilità: informativa e consenso")
                .setMessage(
                    "Per evidenziare una app o una cartella, "
                    + "AppLocator usa il servizio di accessibilità "
                    + "per leggere nomi, descrizioni e posizioni "
                    + "degli elementi della Home Motorola. "
                    + "Può tornare alla Home, scorrere le pagine "
                    + "e mostrare un contorno temporaneo.\n\n"
                    + "Questi dati sono elaborati localmente "
                    + "durante una ricerca richiesta dall'utente. "
                    + "Non vengono inviati in rete o condivisi. "
                    + "Le icone non vengono spostate.\n\n"
                    + "La funzione è facoltativa. Puoi usare "
                    + "la ricerca e la mappa senza abilitarla. "
                    + "Puoi disattivare il servizio in qualsiasi "
                    + "momento nelle impostazioni di accessibilità."
                )
                .setNegativeButton("Non acconsento",null)
                .setPositiveButton("Acconsento",(d,w)->{
                    getPreferences(MODE_PRIVATE).edit()
                        .putBoolean("accessibility_consent_v1",true)
                        .apply();

                    if(LocateService.available()){
                        highlight(snapshot,map);
                    }else{
                        startActivity(new Intent(
                            android.provider.Settings
                                .ACTION_ACCESSIBILITY_SETTINGS
                        ));
                    }
                }).show();
            return;
        }

        if(!LocateService.available()){
            new AlertDialog.Builder(this).setTitle("Attiva il servizio di accessibilità")
                .setMessage("Funzione sperimentale e facoltativa. AppLocator legge solo la Home Motorola durante la ricerca richiesta e mostra un contorno temporaneo. Non usa Internet né sposta icone. Attiva AppLocator nelle impostazioni di accessibilità, poi torna qui e ripeti la richiesta.")
                .setNegativeButton("Annulla",null).setPositiveButton("Impostazioni",(d,w)->startActivity(new Intent(android.provider.Settings.ACTION_ACCESSIBILITY_SETTINGS))).show();return;
        }
        LocateService.locate(name,target.type.equals("FOLDER"),map.dockOnly,snapshot.pages.size());
    }
    private void launch(LauncherIndex.Entry e){
        if(e.locations.isEmpty()){Toast.makeText(this,"Componente di avvio non disponibile nell’indice.",Toast.LENGTH_LONG).show();return;}
        try{var item=e.locations.get(0);if(item.user!=0 || !android.os.Process.myUserHandle().equals(android.os.UserHandle.getUserHandleForUid(0)))throw new IllegalStateException("Profilo utente diverso");ComponentName c=ComponentName.unflattenFromString(item.flatComponent());if(c==null)throw new IllegalStateException("Componente non valido");Intent intent=new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER).setComponent(c).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);startActivity(intent);}catch(Exception ex){Toast.makeText(this,"Impossibile aprire l’app: "+ex.getMessage(),Toast.LENGTH_LONG).show();}
    }
}
