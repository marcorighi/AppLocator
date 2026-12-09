package org.applocator;

import static org.applocator.UiText.tr;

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
        updateLanguage();
        LinearLayout root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);
        int pad=(int)(16*getResources().getDisplayMetrics().density);
        root.setPadding(pad,pad,pad,pad);
        LinearLayout header=new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);header.setGravity(Gravity.CENTER_VERTICAL);
        TextView title=new TextView(this);title.setTextColor(0xff606060);title.setText("AppLocator");title.setTextSize(24);
        title.setTypeface(null,android.graphics.Typeface.BOLD);
        header.addView(title,new LinearLayout.LayoutParams(0,-2,1));
        TextView version=new TextView(this);version.setTextColor(0xff606060);version.setText("V013");version.setTextSize(12);
        header.addView(version,new LinearLayout.LayoutParams(-2,-2));
        TextView more=new TextView(this);more.setTextColor(0xff606060);more.setText("⋮");more.setTextSize(26);
        more.setGravity(Gravity.CENTER);more.setContentDescription(tr("Altre opzioni"));
        more.setFocusable(true);more.setOnClickListener(v->showMenu(more));
        header.addView(more,new LinearLayout.LayoutParams(dp(48),dp(48)));
        root.addView(header);buildLanguageBar(root);
        status=new TextView(this);status.setTextColor(0xff606060);root.addView(status);
        refresh=new Button(this);refresh.setText(tr("Aggiorna indice"));root.addView(refresh);
        LinearLayout searchRow=new LinearLayout(this);
        searchRow.setOrientation(LinearLayout.HORIZONTAL);
        searchRow.setGravity(Gravity.CENTER_VERTICAL);
        query=new EditText(this);query.setSingleLine(true);query.setHint(tr("Cerca anche parte del nome"));query.setTextSize(TypedValue.COMPLEX_UNIT_PX,query.getTextSize()*1.10f);
        searchRow.addView(query,new LinearLayout.LayoutParams(0,-2,1));
        ImageButton clearQuery=new ImageButton(this);
        clearQuery.setImageResource(R.drawable.ic_clear_search);
        clearQuery.setColorFilter(query.getCurrentTextColor());
        clearQuery.setScaleType(ImageView.ScaleType.CENTER);
        clearQuery.setContentDescription(tr("Cancella ricerca"));
        clearQuery.setTooltipText(tr("Cancella ricerca"));
        clearQuery.setFocusable(true);
        clearQuery.setFocusableInTouchMode(false);
        clearQuery.setPadding(0,0,0,0);
        TypedValue ripple=new TypedValue();
        if(getTheme().resolveAttribute(android.R.attr.selectableItemBackgroundBorderless,ripple,true)&&ripple.resourceId!=0)
            clearQuery.setBackgroundResource(ripple.resourceId);
        clearQuery.setVisibility(View.INVISIBLE);
        searchRow.addView(clearQuery,new LinearLayout.LayoutParams(dp(52),dp(52)));
        root.addView(searchRow,new LinearLayout.LayoutParams(-1,-2));
        filter=new Spinner(this);ArrayAdapter<String> filters=new ArrayAdapter<>(this,android.R.layout.simple_spinner_item,new String[]{tr("Tutte le applicazioni"),tr("Dentro le cartelle"),tr("Fuori dalle cartelle"),tr("Pacchetti con più icone"),tr("Non localizzate / non identificate")});filters.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);filter.setAdapter(filters);root.addView(filter);
        count=new TextView(this);count.setTextColor(0xff606060);root.addView(count);
        ListView list=new ListView(this);adapter=new AppRows();list.setAdapter(adapter);root.addView(list,new LinearLayout.LayoutParams(-1,0,1));
        setContentView(root);
        // The activity uses a light theme; keep status icons readable at API 26+.
        root.setBackgroundColor(0xfff7f7f7);
        View decor=getWindow().getDecorView();
        decor.setSystemUiVisibility(decor.getSystemUiVisibility() | View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        if(android.os.Build.VERSION.SDK_INT>=30){
            decor.post(()->{
                android.view.WindowInsetsController controller=getWindow().getInsetsController();
                if(controller!=null)controller.setSystemBarsAppearance(
                    android.view.WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS,
                    android.view.WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS);
            });
        }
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
        refresh.setOnLongClickListener(v->{confirmDeleteIndex();return true;});
        query.setSaveEnabled(true);
        if(state!=null){
            query.setText(state.getString("current_query",""));
            filter.setSelection(Math.max(0,Math.min(4,state.getInt("current_filter",0))));
        }
    }
    @Override protected void onResume(){
        super.onResume();
        if(LocateService.scanRunning())LocateService.cancelScan();
        scanning=false;refresh.setEnabled(true);
        try{
            ScanIndex.Loaded loaded=ScanIndex.load(this);index=loaded==null?null:loaded.index;updated=loaded==null?0:loaded.updated;
            String report=ScanReport.read(this).trim();String last=report.isEmpty()?"":report.substring(report.lastIndexOf('\n')+1);
            stale=!last.isEmpty()&&!last.contains("AUTO END PASS");
            if(index==null){shown.clear();adapter.notifyDataSetChanged();count.setText(UiText.quantity(0,"result"));status.setText(tr("Premi Aggiorna indice per la scansione iniziale.")+(stale?"\n"+last:""));}
            else {render();if(stale)status.setText(tr("Indice precedente: ultima scansione non confermata.\n")+last);}
        }catch(Exception e){index=null;shown.clear();adapter.notifyDataSetChanged();count.setText(UiText.quantity(0,"result"));status.setText(tr("Indice non leggibile. Avvia una nuova scansione."));}
    }
    private static final String[] LANG_CODES = {"it", "en", "fr", "de", "es", "pt"};
    private static final String[] LANG_NAMES = {"🇮🇹 Italiano", "🇬🇧 English", "🇫🇷 Français", "🇩🇪 Deutsch", "🇪🇸 Español", "🇵🇹 Português"};
    private static final String[] LANG_SHORT = {"🇮🇹 ITA", "🇬🇧 ENG", "🇫🇷 FRA", "🇩🇪 DEU", "🇪🇸 ESP", "🇵🇹 POR"};

    private android.content.SharedPreferences languagePrefs(){
        return getSharedPreferences("language_settings", MODE_PRIVATE);
    }
    private String[] preferredLanguages(){
        return UiText.preferences(languagePrefs().getString("first", "it"),
                                  languagePrefs().getString("second", "en"));
    }
    private void updateLanguage(){
        AppLocatorApplication.applyLanguage(this);
    }
    private void chooseLanguage(String mode){
        if(mode.equals(UiText.mode())) return;
        languagePrefs().edit().putString("mode", mode).apply();
        updateLanguage();
        recreate();
    }
    private String shortLanguage(String code){
        for(int i=0;i<LANG_CODES.length;i++) if(LANG_CODES[i].equals(code))return LANG_SHORT[i];
        return "🌐 Auto";
    }
    private android.graphics.drawable.GradientDrawable rounded(int fill, int stroke, int radius){
        android.graphics.drawable.GradientDrawable bg = new android.graphics.drawable.GradientDrawable();
        bg.setColor(fill); bg.setCornerRadius(dp(radius));
        if(stroke!=0)bg.setStroke(dp(1),stroke);
        return bg;
    }
    private void buildLanguageBar(LinearLayout root){
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(dp(3),dp(3),dp(3),dp(3));
        row.setBackground(rounded(0xfff0eef9,0xffded8ed,24));
        String[] fav=preferredLanguages();
        for(String code:new String[]{"auto",fav[0],fav[1]}){
            boolean selected=code.equals(UiText.mode());
            TextView choice=new TextView(this);
            choice.setText(shortLanguage(code));
            choice.setTextSize(14);choice.setGravity(Gravity.CENTER);
            choice.setTypeface(null,android.graphics.Typeface.BOLD);
            choice.setTextColor(selected?0xffffffff:0xff30294a);
            choice.setBackground(rounded(selected?0xff5845b0:0xfff0eef9,0,20));
            choice.setMinHeight(dp(48));choice.setPadding(dp(2),0,dp(2),0);
            choice.setSelected(selected);choice.setFocusable(true);
            choice.setContentDescription(code.equals("auto")?"Auto":LANG_NAMES[java.util.Arrays.asList(LANG_CODES).indexOf(code)]);
            choice.setOnClickListener(v->chooseLanguage(code));
            row.addView(choice,new LinearLayout.LayoutParams(0,-2,1));
        }
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);
        lp.setMargins(0,dp(6),0,dp(8)); root.addView(row,lp);
    }
    private void showLanguageChoices(){
        ArrayList<String> selected=new ArrayList<>(Arrays.asList(preferredLanguages()));
        LinearLayout panel=new LinearLayout(this);panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(18),dp(8),dp(18),dp(8));
        TextView hint=new TextView(this);
        hint.setText(tr("Scegli due lingue per la barra. Auto segue la lingua Android; se non supportata, usa l’inglese."));
        hint.setPadding(0,0,0,dp(8));panel.addView(hint);
        ScrollView scroll=new ScrollView(this);scroll.addView(panel);
        AlertDialog dialog=new AlertDialog.Builder(this).setTitle(tr("Lingue preferite"))
                .setView(scroll).setNegativeButton(tr("Annulla"),null)
                .setPositiveButton(tr("Salva"),(d,w)->{
                    if(selected.size()!=2)return;
                    String mode=UiText.mode();
                    if(!mode.equals("auto")&&!selected.contains(mode))mode="auto";
                    languagePrefs().edit().putString("first",selected.get(0))
                        .putString("second",selected.get(1)).putString("mode",mode).apply();
                    updateLanguage();recreate();
                }).create();
        for(int i=0;i<LANG_CODES.length;i++){
            final String code=LANG_CODES[i];
            CheckBox box=new CheckBox(this);box.setText(LANG_NAMES[i]);
            box.setMinHeight(dp(48));box.setChecked(selected.contains(code));
            box.setOnCheckedChangeListener((button,checked)->{
                if(checked&&!selected.contains(code)){
                    if(selected.size()>=2){button.setChecked(false);
                        Toast.makeText(this,tr("Massimo due lingue."),Toast.LENGTH_SHORT).show();return;}
                    selected.add(code);
                }else if(!checked)selected.remove(code);
                if(dialog.isShowing())dialog.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(selected.size()==2);
            });
            panel.addView(box);
        }
        dialog.show();dialog.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(selected.size()==2);
    }
    private void openExternal(String uri){
        try{
            String action=uri.startsWith("mailto:")?Intent.ACTION_SENDTO:Intent.ACTION_VIEW;
            startActivity(new Intent(action,android.net.Uri.parse(uri)));
        }catch(android.content.ActivityNotFoundException|SecurityException ex){
            Toast.makeText(this,tr("Nessuna applicazione disponibile per aprire il collegamento."),Toast.LENGTH_LONG).show();
        }
    }
    private void showText(String heading,String message){
        TextView body=new TextView(this);body.setText(message);body.setTextSize(16);
        body.setPadding(dp(18),dp(12),dp(18),dp(12));body.setTextIsSelectable(true);
        ScrollView scroll=new ScrollView(this);scroll.addView(body);
        new AlertDialog.Builder(this).setTitle(heading).setView(scroll)
            .setPositiveButton(tr("Chiudi"),null).show();
    }
    private void showMenu(View anchor){
        PopupMenu popup=new PopupMenu(this,anchor);
        String[] items={"Lingua","Guida all’utilizzo","Impostazioni accessibilità",
            "Informativa sulla privacy","Segnala un problema","Codice sorgente",
            "Informazioni e licenza","Elimina indice locale"};
        for(int i=0;i<items.length;i++)popup.getMenu().add(0,i,i,tr(items[i]));
        popup.setOnMenuItemClickListener(item->{
            switch(item.getItemId()){
                case 0:showLanguageChoices();break;
                case 1:showText(tr("Guida all’utilizzo"),tr("Aggiorna l’indice dopo avere modificato la Home. Cerca anche una parte del nome. Un tocco breve evidenzia l’app o la cartella; una pressione lunga apre le azioni per la mappa, i dettagli e l’avvio. Il pulsante X cancella la ricerca. Per interrompere una scansione, torna in AppLocator o blocca lo schermo. I nomi delle app e delle cartelle non vengono tradotti."));break;
                case 2:startActivity(new Intent(android.provider.Settings.ACTION_ACCESSIBILITY_SETTINGS));break;
                case 3:showPrivacy();break;
                case 4:showReport();break;
                case 5:openExternal("https://github.com/marcorighi/AppLocator");break;
                case 6:showAbout();break;
                case 7:confirmDeleteIndex();break;
                default:return false;
            }
            return true;
        });popup.show();
    }
    private void showReport(){
        String address="marco.righi@gmail.com";
        new AlertDialog.Builder(this).setTitle(tr("Segnala un problema")).setMessage(address+"\nhttps://github.com/marcorighi/AppLocator/issues")
            .setNeutralButton("GitHub",(d,w)->openExternal("https://github.com/marcorighi/AppLocator/issues"))
            .setPositiveButton("Email",(d,w)->openExternal("mailto:"+address+"?subject=AppLocator"))
            .setNegativeButton(tr("Chiudi"),null).show();
    }
    private void showAbout(){
        String message="AppLocator 0.0.13\nMarco Righi\nGPL-3.0-only\n\n"+
            tr("Progetto personale indipendente.")+"\n\n"+tr("Contatto")+": marco.righi@gmail.com\n"+
            "ORCID: 0000-0002-1448-0960\nConcept DOI: 10.5281/zenodo.24689799";
        showText(tr("Informazioni e licenza"),message);
    }
    private void showPrivacy(){
        StringBuilder text=new StringBuilder();
        try(BufferedReader reader=new BufferedReader(new InputStreamReader(
                getAssets().open("privacy_"+UiText.language()+".txt"),StandardCharsets.UTF_8))){
            String line;while((line=reader.readLine())!=null)text.append(line.replaceFirst("^#{1,6} ","")).append('\n');
        }catch(IOException e){text.append(tr("Informativa non disponibile."));}
        showText(tr("Informativa sulla privacy"),text.toString());
    }
    private void confirmDeleteIndex(){
        new AlertDialog.Builder(this).setTitle(tr("Elimina indice locale?"))
            .setMessage(tr("Verranno eliminati nomi e coordinate salvati da AppLocator."))
            .setPositiveButton(tr("Elimina"),(d,w)->{LocateService.cancelScan();ScanIndex.clear(this);index=null;shown.clear();adapter.notifyDataSetChanged();count.setText(UiText.quantity(0,"result"));status.setText(tr("Indice eliminato. Premi Aggiorna indice."));})
            .setNegativeButton(tr("Annulla"),null).show();
    }
    @Override protected void onSaveInstanceState(Bundle state){
        state.putString("current_query",query.getText().toString());
        state.putInt("current_filter",filter.getSelectedItemPosition());
        super.onSaveInstanceState(state);
    }

    private boolean ensureConsent(){
        if(!getPreferences(MODE_PRIVATE).getBoolean("accessibility_consent_v012",false)){
            new AlertDialog.Builder(this).setTitle(tr("Accessibilità: informativa e consenso"))
                .setMessage(tr("AppLocator legge nomi, coordinate e cartelle della Home Motorola. Durante la scansione richiesta torna alla Home, scorre le pagine e apre e chiude le cartelle. Non sposta icone e non apre le applicazioni. L’indice è salvato solo nell’area privata del telefono, senza Internet o condivisione. Puoi eliminarlo tenendo premuto Aggiorna indice e puoi disattivare il servizio nelle impostazioni. Senza consenso la scansione non è disponibile."))
                .setNegativeButton(tr("Non acconsento"),null).setPositiveButton(tr("Acconsento"),(d,w)->{getPreferences(MODE_PRIVATE).edit().putBoolean("accessibility_consent_v012",true).apply();if(!LocateService.available())startActivity(new Intent(android.provider.Settings.ACTION_ACCESSIBILITY_SETTINGS));else status.setText(tr("Consenso acquisito. Premi Aggiorna indice."));}).show();return false;
        }
        if(!LocateService.available()){
            new AlertDialog.Builder(this).setTitle(tr("Attiva accessibilità")).setMessage(tr("Attiva AppLocator nelle impostazioni, poi torna e premi Aggiorna indice.")).setNegativeButton(tr("Annulla"),null).setPositiveButton(tr("Impostazioni"),(d,w)->startActivity(new Intent(android.provider.Settings.ACTION_ACCESSIBILITY_SETTINGS))).show();return false;
        }
        return true;
    }
    private void scan(){
        if(!ensureConsent())return;
        new AlertDialog.Builder(this).setTitle(tr("Aggiorna indice"))
            .setMessage(tr("La Home verrà esplorata automaticamente per un massimo di 4 minuti. Non toccare lo schermo durante la scansione. Per interrompere, torna in AppLocator oppure blocca lo schermo. L'indice precedente viene sostituito soltanto se la scansione termina correttamente."))
            .setNegativeButton(tr("Annulla"),null).setPositiveButton(tr("Avvia"),(d,w)->{
                scanning=true;refresh.setEnabled(false);status.setText(tr("Scansione in corso…"));
                if(!LocateService.startScan()){scanning=false;refresh.setEnabled(true);status.setText(tr("Scansione non avviata. Controlla il servizio di accessibilità."));}
            }).show();
    }
    private void render(){
        if(index==null)return;
        if(refresh.isEnabled()&&!stale)status.setText(UiText.quantity(index.apps,"app")+" · "+UiText.quantity(index.folders,"folder")+" · "+UiText.quantity(index.pages.size(),"page")+tr("\nAggiornato: ")+DateFormat.getDateTimeInstance(DateFormat.DEFAULT,DateFormat.DEFAULT,Locale.forLanguageTag(UiText.language())).format(new Date(updated))+(index.unresolved>0?" · "+UiText.quantity(index.unresolved,"unresolved"):""));
        String q=LauncherIndex.normalize(query.getText().toString().trim());int mode=filter.getSelectedItemPosition();
        Map<String,Integer> totals=new HashMap<>();for(var e:index.entries)for(var i:e.locations)if(!i.pkg.isEmpty())totals.merge(i.user+":"+i.pkg,1,Integer::sum);
        shown.clear();
        TreeMap<Integer,ArrayList<LauncherIndex.Entry>> ranked=new TreeMap<>();
        for(var e:index.entries){
            boolean inner=false,outer=false,dup=false,unknown=e.locations.isEmpty();StringBuilder where=new StringBuilder();
            for(var i:e.locations){var f=index.items.get(i.container);inner|=f!=null&&f.type.equals("FOLDER");outer|=i.container==-100||i.container==-101;unknown|=i.container!=-100&&i.container!=-101&&(f==null||!f.type.equals("FOLDER"));dup|=!i.pkg.isEmpty()&&totals.getOrDefault(i.user+":"+i.pkg,0)>1;if(where.length()>0)where.append("\n");where.append(index.describe(i));}
            if(where.length()==0)where.append(tr("Nessuna posizione associata univocamente nella Home o nel dock"));
            if((mode==1&&!inner)||(mode==2&&!outer)||(mode==3&&!dup)||(mode==4&&!unknown))continue;
            int score=LauncherIndex.searchScore(q,e.title,e.pkg,where.toString());
            if(score<0)continue;
            ranked.computeIfAbsent(score,k->new ArrayList<>()).add(e);
        }
        for(var group:ranked.values())shown.addAll(group);
        adapter.notifyDataSetChanged();count.setText(UiText.quantity(shown.size(),"result"));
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
        if(snapshot==null||stale||scanning){Toast.makeText(this,tr("Attendi l’aggiornamento dell’indice o aggiornalo di nuovo."),Toast.LENGTH_LONG).show();return;}
        LinkedHashMap<Integer,HomeMap> unique=new LinkedHashMap<>();
        LinkedHashMap<Integer,String> descriptions=new LinkedHashMap<>();
        for(var i:e.locations){
            HomeMap m=HomeMap.of(snapshot,i);
            if(m!=null){unique.putIfAbsent(m.target.id,m);descriptions.putIfAbsent(m.target.id,snapshot.describe(i));}
        }
        ArrayList<HomeMap> maps=new ArrayList<>(unique.values());
        if(maps.isEmpty()){
            new AlertDialog.Builder(this).setTitle(e.title).setMessage(tr("Nessuna posizione evidenziabile sulla Home."))
                .setPositiveButton(tr("Dettagli"),(d,w)->details(e)).setNegativeButton(tr("Chiudi"),null).show();return;
        }
        if(maps.size()==1){highlight(snapshot,maps.get(0));return;}
        new AlertDialog.Builder(this).setTitle(tr("Scegli collocazione"))
            .setItems(descriptions.values().toArray(new String[0]),(d,n)->highlight(snapshot,maps.get(n)))
            .setNegativeButton(tr("Annulla"),null).show();
    }
    /** A consumed long press never also triggers the short-tap locator. */
    private void actions(LauncherIndex.Entry e){
        new AlertDialog.Builder(this).setTitle(e.title)
            .setItems(new String[]{tr("Evidenzia sulla Home"),tr("Esegui app"),tr("Mappa e dettagli")},(d,n)->{
                if(n==0)highlightEntry(e);
                else if(n==1)launch(e);
                else details(e);
            }).setNegativeButton(tr("Annulla"),null).show();
    }
    private void details(LauncherIndex.Entry e){
        StringBuilder text=new StringBuilder(e.pkg.isEmpty()?tr("Componente non identificato univocamente"):e.pkg);for(var i:e.locations)text.append("\n\n").append(index.describe(i));
        if(e.locations.isEmpty())text.append(tr("\n\nNessuna collocazione nel modello."));
        AlertDialog.Builder b=new AlertDialog.Builder(this).setTitle(e.title).setMessage(text).setNegativeButton(tr("Chiudi"),null);
        if(!e.locations.isEmpty())b.setPositiveButton(tr("Apri app"),(dialog,which)->launch(e));
        LauncherIndex snapshot=index;
        ArrayList<HomeMap> maps=new ArrayList<>();ArrayList<String> choices=new ArrayList<>();
        for(var i:e.locations){HomeMap m=HomeMap.of(snapshot,i);if(m!=null){maps.add(m);choices.add(snapshot.describe(i));}}
        if(!maps.isEmpty())b.setNeutralButton(tr("Mostra mappa"),(dialog,which)->{
            if(maps.size()==1)showMap(snapshot,e,maps.get(0),choices.get(0));
            else new AlertDialog.Builder(this).setTitle(tr("Scegli collocazione")).setItems(choices.toArray(new String[0]),(d,n)->showMap(snapshot,e,maps.get(n),choices.get(n))).setNegativeButton(tr("Annulla"),null).show();
        });
        b.show();
    }
    private void showMap(LauncherIndex snapshot,LauncherIndex.Entry e,HomeMap map,String description){
        LinearLayout content=new LinearLayout(this);content.setOrientation(LinearLayout.VERTICAL);
        int pad=(int)(16*getResources().getDisplayMetrics().density);content.setPadding(pad,pad,pad,pad);
        TextView info=new TextView(this);info.setText(description+(stale||snapshot!=index?tr("\nIndice non aggiornato"):""));content.addView(info);
        TextView legend=new TextView(this);legend.setText(tr("\nIn verde: ")+HomeMap.label(map.target)+" · "+(map.dockOnly?"Dock":tr("Home e dock"))+tr("\nSchema, non schermata reale"));content.addView(legend);
        content.addView(new HomeMapView(this,map),new LinearLayout.LayoutParams(-1,-2));
        ScrollView scroll=new ScrollView(this);scroll.addView(content);
        new AlertDialog.Builder(this).setTitle(e.title).setView(scroll).setNegativeButton(tr("Chiudi"),null).setPositiveButton(tr("Apri app"),(dialog,which)->launch(e)).setNeutralButton(tr("Evidenzia sulla Home"),(dialog,which)->highlight(snapshot,map)).show();
    }
    private void highlight(LauncherIndex snapshot,HomeMap map){
        if(stale||snapshot!=index||!refresh.isEnabled()){Toast.makeText(this,tr("Aggiorna prima l’indice."),Toast.LENGTH_LONG).show();return;}
        var target=map.target;
        String name=HomeMap.label(target);
        if((target.title.isEmpty()||target.title.equals("null"))||target.user!=0){Toast.makeText(this,tr("Icona senza nome o profilo non supportato."),Toast.LENGTH_LONG).show();return;}
        int same=0;
        for(var i:snapshot.items.values())if(i.container==target.container && (i.type.equals("APP")||i.type.equals("FOLDER")) && LauncherIndex.normalize(i.title).equals(LauncherIndex.normalize(target.title)))same++;
        if(same!=1){Toast.makeText(this,tr("Nome ambiguo: utilizza la mappa."),Toast.LENGTH_LONG).show();return;}
        if(!ensureConsent())return;
        LocateService.locate(snapshot,target);
    }
    private void launch(LauncherIndex.Entry e){
        if(e.locations.isEmpty()||e.locations.get(0).flatComponent().isEmpty()){Toast.makeText(this,tr("Componente di avvio non identificato univocamente."),Toast.LENGTH_LONG).show();return;}
        try{var item=e.locations.get(0);if(item.user!=0 || !android.os.Process.myUserHandle().equals(android.os.UserHandle.getUserHandleForUid(0)))throw new IllegalStateException(tr("Profilo utente diverso"));ComponentName c=ComponentName.unflattenFromString(item.flatComponent());if(c==null)throw new IllegalStateException(tr("Componente non valido"));Intent intent=new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER).setComponent(c).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);new AlertDialog.Builder(this).setTitle(tr("Aprire l’app associata?")).setMessage(tr("Associazione per etichetta, non verificata dal launcher:\n")+e.title+"\n"+c.getPackageName()).setNegativeButton(tr("Annulla"),null).setPositiveButton(tr("Apri"),(d,w)->{try{startActivity(intent);}catch(RuntimeException ex){Toast.makeText(this,tr("Impossibile aprire l’app."),Toast.LENGTH_LONG).show();}}).show();}catch(Exception ex){Toast.makeText(this,tr("Impossibile aprire l’app: ")+ex.getMessage(),Toast.LENGTH_LONG).show();}
    }
}
