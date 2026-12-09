package org.applocator;

import java.util.regex.Pattern;
import java.util.regex.Matcher;

/** Recognize known folder descriptors; actual launcher localization is device-dependent. */
public final class FolderLabels {
    private FolderLabels(){}
    private static final int FLAGS=Pattern.CASE_INSENSITIVE|Pattern.UNICODE_CASE;
    private static final Pattern PREFIX=Pattern.compile("^(?:cartella|folder|dossier|ordner|carpeta|pasta)[\\s\\p{Z}]*:[\\s\\p{Z}]*(.*)$",FLAGS);
    private static final Pattern SUFFIX=Pattern.compile(",[\\s\\p{Z}]*\\p{Nd}+(?:[\\s\\p{Z}]+(?:o più|or more|ou plus|oder mehr|o más|ou mais))?[\\s\\p{Z}]+(?:element[oi]|items?|éléments?|elemente?n?|eintr(?:ag|äge)|elementos?|iten[s]?|itens)[\\s\\p{Z}]*$",FLAGS);
    public static String parse(String description){
        Matcher match=PREFIX.matcher(description);if(!match.matches())return null;
        return SUFFIX.matcher(match.group(1)).replaceFirst("").trim();
    }
}
