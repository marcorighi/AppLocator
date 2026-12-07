package org.applocator;

import android.content.Context;
import android.util.AtomicFile;
import android.util.Log;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/** Private diagnostic journal. Only fixed state names and aggregate counts. */
final class ScanReport {
    private static final String TAG="AppLocatorV012";
    private static AtomicFile file(Context c){return new AtomicFile(new File(c.getFilesDir(),"scan-report.txt"));}
    static synchronized String read(Context c){
        AtomicFile f=file(c);
        if(!f.getBaseFile().exists()&&!new File(f.getBaseFile().getPath()+".bak").exists())return "";
        try{return new String(f.readFully(),StandardCharsets.UTF_8);}
        catch(IOException e){Log.e(TAG,"REPORT read error",e);return "";}
    }
    static synchronized boolean record(Context c,String line,boolean reset){
        String stamp=new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS",Locale.ROOT).format(new Date());
        String data=(reset?"":read(c))+stamp+" "+line+"\n";
        if(data.length()>64000)data="[Earlier diagnostic entries omitted]\n"+data.substring(data.length()-60000);
        AtomicFile f=file(c);FileOutputStream out=null;
        try{out=f.startWrite();out.write(data.getBytes(StandardCharsets.UTF_8));f.finishWrite(out);return true;}
        catch(IOException|RuntimeException e){if(out!=null)f.failWrite(out);Log.e(TAG,"REPORT write error",e);return false;}
    }
}
