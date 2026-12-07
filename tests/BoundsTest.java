package org.applocator;

/** Synthetic geometry test; does not use a device dump. */
public class BoundsTest {
    static void check(boolean b,String message){if(!b)throw new AssertionError(message);}
    public static void main(String[] args){
        LauncherIndex x=new LauncherIndex();x.screenWidth=1080;x.screenHeight=2400;x.pages.add(1);x.pages.add(2);x.pages.add(3);
        LauncherIndex.Item f=new LauncherIndex.Item(1,"FOLDER",-100,2,-1,-1,0,"Example","",44,141,292,457);
        LauncherIndex.Item child=new LauncherIndex.Item(2,"APP",1,2,-1,-1,0,"Sample","org.example/.Main",98,894,319,1172);
        LauncherIndex.Item dock=new LauncherIndex.Item(3,"FOLDER",-101,0,0,-1,0,"Dock","",44,2105,292,2341);
        LauncherIndex.Item dchild=new LauncherIndex.Item(4,"APP",3,0,-1,-1,0,"Other","",98,894,319,1172);
        LauncherIndex.Item widget=new LauncherIndex.Item(5,"WIDGET",-100,2,-1,-1,0,"Weather","",292,141,788,773);
        for(LauncherIndex.Item i:new LauncherIndex.Item[]{f,child,dock,dchild,widget})x.items.put(i.id,i);
        HomeMap m=HomeMap.of(x,child);check(m.pixelMode()&&m.target.id==1&&m.home.size()==2&&m.dock.size()==1,"folder geometry");
        check(m.target.left==44&&m.target.top==141,"parent bounds, not child bounds");
        check(HomeMap.of(x,dchild).dockOnly,"dock child");
        check(x.describe(child).contains("Pagina 2 di 3")&&x.describe(child).contains("Ordine di scansione"),"description");
        check(dchild.flatComponent().isEmpty()&&dchild.pkg.isEmpty(),"no invented component");
        check("org.example/.Main".equals(child.flatComponent()),"resolved component");
        System.out.println("BoundsTest PASS");
    }
}
