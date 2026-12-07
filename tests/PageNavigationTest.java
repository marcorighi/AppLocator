package org.applocator;
import java.util.*;
public final class PageNavigationTest {
    static PageNavigation.Signature sig(String[] all,String... anchors){return new PageNavigation.Signature(Arrays.asList(all),Arrays.asList(anchors));}
    static void check(boolean b){if(!b)throw new AssertionError();}
    public static void main(String[] args){
        var p1=sig(new String[]{"joplin","widget1"},"widget1");
        var p2=sig(new String[]{"folder1","folder2"},"folder1","folder2");
        var p3=sig(new String[]{"widget2","widget3"},"widget2","widget3");
        var pages=Arrays.asList(p1,p2,p3);
        check(PageNavigation.identify(pages,p2)==1);
        check(PageNavigation.direction(1,0)==-1);
        check(PageNavigation.direction(0,2)==1);
        check(PageNavigation.direction(2,2)==0);
        check(PageNavigation.identify(pages,sig(new String[]{"folder1","folder2","transient"},"folder1","folder2"))==1);
        check(PageNavigation.identify(pages,sig(new String[]{"unknown"}))==-1);
        check(PageNavigation.identify(Arrays.asList(p1,p1),p1)==-1);
        check(PageNavigation.identify(Arrays.asList(p1,sig(new String[]{"other","widget1"},"widget1")),sig(new String[]{"new","widget1"},"widget1"))==-1);
        check(PageNavigation.expected(0,0)&&!PageNavigation.expected(1,0));
        System.out.println("PASS: PageNavigationTest (9 assertions)");
    }
}
