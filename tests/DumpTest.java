import org.applocator.LauncherIndex;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.List;
public class DumpTest {
 static void check(boolean ok,String msg){if(!ok)throw new AssertionError(msg);}
 static void reject(String text)throws Exception{
  try{LauncherIndex.parse(new StringReader(text));}catch(IOException expected){return;}
  throw new AssertionError("Invalid model accepted");
 }
 public static void main(String[] args)throws Exception{
  String text=Files.readString(Path.of(args[0]),StandardCharsets.UTF_8);
  var x=LauncherIndex.parse(new StringReader(text));
  check(x.apps==4&&x.folders==1&&x.widgets==1&&x.inside==1&&x.home==2&&x.dock==1,"counts");
  check(x.duplicates==1&&x.unresolved==0&&x.unplaced==1&&x.entries.size()==4,"index counts");
  check(x.pages.equals(List.of(7,13)),"page order");
  var alpha=x.entries.stream().filter(e->e.title.equals("AlphaTool")).findFirst().orElseThrow();
  check(alpha.locations.size()==2&&x.describe(alpha.locations.get(0)).contains("Cartella: Tools"),"folder and duplicate");
  reject(text+"\n"+text);reject(text.replace("shortcut counts",""));
  reject(text.replace("id=5 type=APP","id=2 type=APP"));
  System.out.println("DumpTest PASS");
 }
}
