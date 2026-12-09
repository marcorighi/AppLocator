package org.applocator;
public final class UnicodePluralTest {
    private static int cases=0;
    private static void eq(Object expected,Object actual){cases++;if(!expected.equals(actual))throw new AssertionError(expected+" != "+actual);}
    public static void main(String[] args){
        String[][] keys={{"Mobilità","mobilita"},{"École","ecole"},{"Bücher","bucher"},{"Música","musica"},{"Comunicação","comunicacao"},{"Straße","strasse"},{"STRAẞE","strasse"},{"Cœur","coeur"},{"Æther","aether"},{"España","espana"},{"Øresund","oresund"},{"Łódź","lodz"},{"E\u0301cole","ecole"},{"日本語","日本語"},{"😀","😀"},{"",""}};
        for(String[] pair:keys){eq(pair[1],LauncherIndex.normalize(pair[0]));eq(0,LauncherIndex.searchScore(pair[1],pair[0],"",""));}
        eq(5,LauncherIndex.searchScore("jpli","Joplin","",""));
        eq(5,LauncherIndex.searchScore("strase","Straße","",""));
        eq(-1,LauncherIndex.searchScore("zzzz","Straße","",""));
        String[] langs={"it","en","fr","de","es","pt"};
        String[][] single={{"risultato","icona app","cartella","pagina","icona senza componente univoco"},{"result","app icon","folder","page","icon without a unique component"},{"résultat","icône d’app","dossier","page","icône sans composant unique"},{"Ergebnis","App-Symbol","Ordner","Seite","Symbol ohne eindeutige Komponente"},{"resultado","icono de app","carpeta","página","icono sin componente único"},{"resultado","ícone de app","pasta","página","ícone sem componente único"}};
        String[][] plural={{"risultati","icone app","cartelle","pagine","icone senza componente univoco"},{"results","app icons","folders","pages","icons without a unique component"},{"résultats","icônes d’apps","dossiers","pages","icônes sans composant unique"},{"Ergebnisse","App-Symbole","Ordner","Seiten","Symbole ohne eindeutige Komponente"},{"resultados","iconos de apps","carpetas","páginas","iconos sin componente único"},{"resultados","ícones de apps","pastas","páginas","ícones sem componente único"}};
        String[] kinds={"result","app","folder","page","unresolved"};
        for(int i=0;i<langs.length;i++){
            UiText.configure(langs[i],"en");
            for(int j=0;j<kinds.length;j++)for(int n:new int[]{0,1,2,319}){
                String word=(n==1||(i==2&&n==0))?single[i][j]:plural[i][j];
                eq(n+" "+word,UiText.quantity(n,kinds[j]));
            }
        }
        UiText.configure("auto","ja");eq("1 result",UiText.quantity(1,"result"));
        System.out.println("UnicodePluralTest PASS ("+cases+" assertions)");
    }
}
