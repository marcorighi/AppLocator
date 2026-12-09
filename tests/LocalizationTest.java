package org.applocator;

import java.util.Arrays;

public final class LocalizationTest {
    private static void check(boolean ok,String message){if(!ok)throw new AssertionError(message);}
    public static void main(String[] args){
        String[] codes={"it","en","fr","de","es","pt"};
        String[] expected={"Aggiorna indice","Refresh index","Actualiser l’index","Index aktualisieren","Actualizar índice","Atualizar índice"};
        for(int i=0;i<codes.length;i++){
            UiText.configure("auto",codes[i]);check(UiText.language().equals(codes[i]),"auto "+codes[i]);
            check(UiText.tr("Aggiorna indice").equals(expected[i]),"translation "+codes[i]);
            UiText.configure(codes[i],"ja");check(UiText.language().equals(codes[i]),"forced "+codes[i]);
            check(UiText.tr("Aggiorna indice").equals(expected[i]),"forced translation "+codes[i]);
            check(UiText.allTranslated(codes[i]),"coverage "+codes[i]);
        }
        UiText.configure("auto","nl");check(UiText.language().equals("en"),"unsupported fallback");
        check(Arrays.equals(UiText.preferences("fr","pt"),new String[]{"fr","pt"}),"favorites");
        check(Arrays.equals(UiText.preferences("fr","fr"),new String[]{"it","en"}),"duplicate favorites");
        check(UiText.validMode("de",new String[]{"fr","pt"}).equals("auto"),"removed favorite fallback");
        check(UiText.validMode("pt",new String[]{"fr","pt"}).equals("pt"),"valid favorite");
        String[] descriptions={"Cartella: Test, 3 elementi","Folder: Test, 3 items","Dossier : Test, 3 éléments","Ordner: Test, 3 Elemente","Carpeta: Test, 3 elementos","Pasta: Test, 3 itens"};
        for(String d:descriptions)check("Test".equals(FolderLabels.parse(d)),d);
        check(FolderLabels.parse("Ordinary app") == null,"non-folder");
        check("Test, archive".equals(FolderLabels.parse("Folder: Test, archive")),"preserve label");
        System.out.println("LocalizationTest PASS (six languages, fallback, preferences, synthetic folder labels)");
    }
}
