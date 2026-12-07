package org.applocator;

import java.util.*;

/** Page identity from observed positions. No guesses for ambiguous pages. */
final class PageNavigation {
    static final class Signature {
        final Set<String> all, anchors;
        Signature(Collection<String> all,Collection<String> anchors){
            this.all=new HashSet<>(all);this.anchors=new HashSet<>(anchors);
        }
    }
    // Prefer exact whole-page matches. Folder/widget anchors tolerate transient labels.
    static int identify(List<Signature> pages,Signature current){
        int hit=-1;
        for(int i=0;i<pages.size();i++)if(pages.get(i).all.equals(current.all)){
            if(hit!=-1)return -1;hit=i;
        }
        if(hit!=-1)return hit;
        if(current.anchors.isEmpty())return -1;
        for(int i=0;i<pages.size();i++)if(pages.get(i).anchors.equals(current.anchors)){
            if(hit!=-1)return -1;hit=i;
        }
        return hit;
    }
    static int direction(int current,int target){return Integer.compare(target,current);}
    static boolean expected(int current,int next){return current==next;}
}
