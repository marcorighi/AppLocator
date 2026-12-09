package org.applocator;

import static org.applocator.UiText.tr;

import java.io.*;
import java.text.Normalizer;
import java.util.*;
import java.util.regex.*;

/** Read-only parser for Motorola Launcher3's authoritative item ID map. */
public final class LauncherIndex {
    private static final Pattern ITEM = Pattern.compile("^ItemInfo\\(id=(\\d+) type=(\\w+) container=(-?\\d+) targetComponent=(\\S+) screen=(-?\\d+) cell\\((-?\\d+),(-?\\d+)\\) .*? rank=(-?\\d+) user=UserHandle\\{(\\d+)\\} title=(.*)\\)$");
    private static final Pattern SPAN = Pattern.compile(" cell\\(-?\\d+,-?\\d+\\) span\\((\\d+),(\\d+)\\)");
    private static final Pattern GRID = Pattern.compile("^(inv\\.numRows|inv\\.numColumns|numShownHotseatIcons):\\s*(\\d+)$");
    private static final Pattern PAGE = Pattern.compile("^Homescreen (\\d+)$");
    private static final Pattern CATALOG = Pattern.compile("^title=\"(.*?)\" bitmapIcon=\\S+ componentName=(\\S+)$");
    public static final class Item {
        public final int id, container, screen, x, y, rank, user, spanX, spanY;
        public final String type, component, title, pkg;
        public final int left,top,right,bottom;
        Item(int id,String type,int container,int screen,int x,int y,int rank,String title,String flat,int left,int top,int right,int bottom){
            this.id=id;this.type=type;this.container=container;this.screen=screen;this.x=x;this.y=y;this.rank=rank;this.user=0;this.spanX=1;this.spanY=1;
            this.title=title;this.component=flat.isEmpty()?"":"ComponentInfo{"+flat+"}";this.pkg=flat.contains("/")?flat.substring(0,flat.indexOf('/')):"";
            this.left=left;this.top=top;this.right=right;this.bottom=bottom;
        }
        public boolean hasBounds(){return left>=0&&top>=0&&right>left&&bottom>top;}
        Item(Matcher m) {
            left=top=right=bottom=-1;
            id=num(m,1); type=m.group(2); container=num(m,3); component=m.group(4);
            screen=num(m,5); x=num(m,6); y=num(m,7); rank=num(m,8); user=num(m,9);
            Matcher span=SPAN.matcher(m.group());
            if(span.find()){spanX=Integer.parseInt(span.group(1));spanY=Integer.parseInt(span.group(2));}else{spanX=1;spanY=1;}
            String t=m.group(10);
            if (type.equals("APP")) t=t.replaceFirst(" supportsMultiInstance=.*$", "");
            if (type.equals("FOLDER")) t=t.replaceFirst("; labelState=.*$", "");
            title=t.trim();
            pkg=component.startsWith("ComponentInfo{") && component.contains("/") ? component.substring(14,component.indexOf('/')) : "";
        }
        private static int num(Matcher m,int n){return Integer.parseInt(m.group(n));}
        public String flatComponent(){return component.startsWith("ComponentInfo{") && component.endsWith("}") ? component.substring(14,component.length()-1) : "";}
    }
    public static final class Entry {
        public final String title, pkg;
        public final List<Item> locations=new ArrayList<>();
        Entry(String title,String pkg){this.title=title;this.pkg=pkg;}
    }
    public final Map<Integer,Item> items=new LinkedHashMap<>();
    public final List<Integer> pages=new ArrayList<>();
    public final List<Entry> entries=new ArrayList<>();
    public int gridRows,gridColumns,dockColumns;
    public int screenWidth,screenHeight;
    public int apps,folders,widgets,inside,home,dock,duplicates,unplaced,unresolved;
    public static LauncherIndex parse(Reader input) throws IOException {
        LauncherIndex result=new LauncherIndex();
        BufferedReader br=new BufferedReader(input);
        Map<String,String> catalog=new LinkedHashMap<>();
        boolean map=false, ended=false; int maps=0; String line;
        while((line=br.readLine())!=null){
            String s=line.trim();
            Matcher g=GRID.matcher(s);
            if(g.matches()){int v=Integer.parseInt(g.group(2));if(g.group(1).equals("inv.numRows"))result.gridRows=v;else if(g.group(1).equals("inv.numColumns"))result.gridColumns=v;else result.dockColumns=v;}
            Matcher p=PAGE.matcher(s);
            if(p.matches()) {int v=Integer.parseInt(p.group(1)); if(!result.pages.contains(v))result.pages.add(v);}
            Matcher c=CATALOG.matcher(s);
            if(c.matches())catalog.put(c.group(2)+"\u0000"+c.group(1),c.group(1));
            if(s.equals("---- items id map")){maps++; if(maps>1)throw new IOException(tr("Più modelli nel dump: aggiornamento non applicato."));map=true;continue;}
            if(!map)continue;
            if(s.equals("shortcut counts")){map=false;ended=true;continue;}
            if(s.isEmpty())continue;
            Matcher m=ITEM.matcher(s);
            if(!m.matches())throw new IOException(tr("Record non riconosciuto nella mappa ID."));
            Item i=new Item(m); if(result.items.put(i.id,i)!=null)throw new IOException(tr("ID duplicato: ")+i.id);
        }
        if(maps!=1 || !ended || result.items.isEmpty())throw new IOException(tr("Modello assente o incompleto. Aprire la Home Motorola e riprovare."));
        Map<String,Entry> byComponent=new LinkedHashMap<>(); Set<String> placedPackages=new HashSet<>(); Map<String,Integer> packageCount=new HashMap<>();
        for(Item i:result.items.values()){
            if(i.type.equals("FOLDER")){result.folders++;continue;}
            if(i.type.equals("WIDGET")){result.widgets++;continue;}
            if(!i.type.equals("APP"))continue;
            if(i.pkg.isEmpty())throw new IOException(tr("Componente applicazione non riconosciuto."));
            result.apps++; placedPackages.add(i.pkg); packageCount.merge(i.user+":"+i.pkg,1,Integer::sum);
            if(i.container==-100)result.home++; else if(i.container==-101)result.dock++; else if(result.items.containsKey(i.container)&&result.items.get(i.container).type.equals("FOLDER"))result.inside++;else result.unresolved++;
            String key=i.user+":"+i.component;
            Entry e=byComponent.get(key);if(e==null){e=new Entry(i.title,i.pkg);byComponent.put(key,e);}
            e.locations.add(i);
        }
        if(result.apps==0)throw new IOException(tr("Nessuna app nella mappa ID."));
        for(int count:packageCount.values())if(count>1)result.duplicates++;
        result.entries.addAll(byComponent.values());
        for(Map.Entry<String,String> c:catalog.entrySet()){
            String pkg=c.getKey().split("\u0000",2)[0];
            if(!placedPackages.contains(pkg)){result.entries.add(new Entry(c.getValue(),pkg));result.unplaced++;}
        }
        result.entries.sort(Comparator.comparing(e->normalize(e.title)));
        return result;
    }
    /** Search key only: preserve every original title and launcher identity. */
    public static String normalize(String s){
        String decomposed=Normalizer.normalize(s.toLowerCase(Locale.ROOT),Normalizer.Form.NFD);
        StringBuilder key=new StringBuilder(decomposed.length());
        for(int i=0;i<decomposed.length();){
            int cp=decomposed.codePointAt(i); i+=Character.charCount(cp);
            int type=Character.getType(cp);
            if(type==Character.NON_SPACING_MARK||type==Character.COMBINING_SPACING_MARK||type==Character.ENCLOSING_MARK)continue;
            switch(cp){
                case 'ß': key.append("ss");break;
                case 'œ': key.append("oe");break;
                case 'æ': key.append("ae");break;
                case 'ø': key.append('o');break;
                case 'ł': key.append('l');break;
                default: key.appendCodePoint(cp);
            }
        }
        return key.toString();
    }
    /** Exact substring first; allow one edit in a title substring for queries >= 4 characters. */
    public static int searchScore(String query,String title,String pkg,String location){
        String q=normalize(query.trim()), t=normalize(title), p=normalize(pkg), l=normalize(location);
        if(q.isEmpty() || t.equals(q))return 0;
        if(t.startsWith(q))return 1;
        if(t.contains(q))return 2;
        if(p.contains(q))return 3;
        if(l.contains(q))return 4;
        if(q.length()>=4 && fuzzySubstring(q,t))return 5;
        return -1;
    }
    private static boolean fuzzySubstring(String q,String t){
        // Levenshtein distance to any contiguous substring, with free prefix/suffix in t.
        int[] prev=new int[t.length()+1], cur=new int[t.length()+1];
        for(int i=1;i<=q.length();i++){
            cur[0]=i;
            for(int j=1;j<=t.length();j++)cur[j]=Math.min(Math.min(prev[j]+1,cur[j-1]+1),prev[j-1]+(q.charAt(i-1)==t.charAt(j-1)?0:1));
            int[] tmp=prev;prev=cur;cur=tmp;
        }
        for(int d:prev)if(d<=1)return true;
        return false;
    }
    public String page(int id){int n=pages.indexOf(id);return n<0?tr("Schermata ID ")+id:tr("Pagina ")+(n+1)+tr(" di ")+pages.size();}
    private String position(Item i){
        if(i.container==-101&&i.hasBounds())return tr("Dock · posizione nella mappa");
        if(i.container==-101)return tr("Dock, posizione ")+(i.x>=0?Integer.toString(i.x+1):tr("non disponibile"));
        if(i.container==-100&&i.hasBounds())return page(i.screen)+tr(" · posizione nella mappa");
        if(i.container==-100)return page(i.screen)+(i.x>=0&&i.y>=0?tr(", riga ")+(i.y+1)+tr(", colonna ")+(i.x+1):tr(", coordinate non disponibili"));
        return tr("Contenitore ")+i.container+tr(" (posizione non verificata)");
    }
    public String describe(Item i){
        if(i.container==-100||i.container==-101)return tr("Fuori dalle cartelle · ")+position(i);
        Item f=items.get(i.container);
        if(f==null||!f.type.equals("FOLDER"))return position(i);
        return tr("Cartella: ")+(f.title.isEmpty()?tr("(senza nome)"):f.title)+"\n"+position(f)+(i.hasBounds()?tr("\nOrdine di scansione: "):tr("\nOrdine interno: "))+(i.rank>=0?Integer.toString(i.rank+1):tr("non disponibile"));
    }
}
