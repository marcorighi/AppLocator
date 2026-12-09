package org.applocator;

/** Host-side regression cases, including explicit Unicode whitespace and digits. */
public final class FolderLabelsRegressionTest {
    private static void expect(String description, String expected) {
        String actual = FolderLabels.parse(description);
        if (!java.util.Objects.equals(actual, expected))
            throw new AssertionError(description + ": expected " + expected + ", got " + actual);
    }
    public static void main(String[] args) {
        expect("Cartella: Mappe, 11 elementi", "Mappe");
        expect("FOLDER: Tools, 1 item", "Tools");
        expect("Dossier\u00a0: École, 3\u00a0éléments", "École");
        expect("Ordner: Bücher, 5 Elemente", "Bücher");
        expect("Carpeta: Música, 4 elementos", "Música");
        expect("Pasta: Ação, 2 itens", "Ação");
        expect("Folder: Test, \u0663 items", "Test");
        expect("Folder: Test, 3 or more items", "Test");
        expect("Cartella: Test, 3 o più elementi", "Test");
        expect("Folder: Test, archive", "Test, archive");
        expect("Unrelated app", null);
        System.out.println("FolderLabelsRegressionTest PASS (11 cases)");
    }
}
