package org.applocator;

import static org.applocator.UiText.tr;

import java.util.*;

/** A read-only, schematic map. Never derives Home coordinates from a folder child. */
public final class HomeMap {
    public final LauncherIndex.Item target;
    public final int columns, rows, dockColumns;
    public final boolean dockOnly;
    public final int screenWidth,screenHeight;
    public boolean pixelMode(){return screenWidth>0&&screenHeight>0;}
    public final List<LauncherIndex.Item> home, dock;
    private HomeMap(LauncherIndex index, LauncherIndex.Item target) {
        this.target=target;
        screenWidth=index.screenWidth;screenHeight=index.screenHeight;
        dockOnly=target.container==-101;
        columns=index.gridColumns; rows=index.gridRows; dockColumns=index.dockColumns;
        home=new ArrayList<>(); dock=new ArrayList<>();
        for(var item:index.items.values()) {
            if(item.container==-101 && (pixelMode()?item.hasBounds():fits(item,dockColumns,1)))dock.add(item);
            if(!dockOnly && item.container==-100 && item.screen==target.screen && (pixelMode()?item.hasBounds():fits(item,columns,rows)))home.add(item);
        }
    }
    static boolean fits(LauncherIndex.Item i,int columns,int rows){
        return columns>0&&columns<=20&&rows>0&&rows<=20&&i.x>=0&&i.y>=0&&i.spanX>0&&i.spanY>0&&i.x<columns&&i.y<rows&&i.spanX<=columns-i.x&&i.spanY<=rows-i.y;
    }
    public static HomeMap of(LauncherIndex index,LauncherIndex.Item item){
        if(item==null)return null;
        if(item.container!=-100&&item.container!=-101){
            item=index.items.get(item.container);
            if(item==null||!item.type.equals("FOLDER"))return null;
        }
        if(index.screenWidth>0&&index.screenHeight>0&&item.hasBounds())return new HomeMap(index,item);
        if(item.container==-101 && fits(item,index.dockColumns,1))return new HomeMap(index,item);
        if(item.container==-100 && fits(item,index.gridColumns,index.gridRows))return new HomeMap(index,item);
        return null;
    }
    public static String label(LauncherIndex.Item item){
        if(item.type.equals("WIDGET")){
            if(item.hasBounds())return "Widget"+(item.title.isEmpty()?"":" · "+item.title);
            if(item.pkg.equals("no.nrk.yr"))return "Widget · Yr";
            if(item.pkg.equals("com.google.android.calendar"))return "Widget · Calendar";
            return "Widget"+(item.pkg.isEmpty()?"":" · "+item.pkg);
        }
        return item.title.isEmpty()||item.title.equals("null")?tr("(senza nome)"):item.title;
    }
}
