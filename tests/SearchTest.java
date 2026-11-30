import org.applocator.LauncherIndex;
import java.io.*;
import java.nio.charset.StandardCharsets;
public class SearchTest {
 static void expect(String q,String title,String pkg,String location,int expected){int got=LauncherIndex.searchScore(q,title,pkg,location);if(got!=expected)throw new AssertionError(q+": "+got+" != "+expected);}
 public static void main(String[] args)throws Exception{
  for(String q:new String[]{"alpatool","alphxtool","alpphatool"})expect(q,"AlphaTool","","",5);
  expect("ALPHATOOL","AlphaTool","","",0);expect("ALPHA","AlphaTool","","",1);expect("tool","AlphaTool","","",2);
  expect("beta","Other","example.beta", "",3);expect("tools","Other","example.other","Tools",4);
  expect("mobilita","Mobilità","","",0);expect("zzzz","AlphaTool","","",-1);expect("alpz","Beta","","",-1);
  expect("","AlphaTool","","",0);expect("aht","AlphaTool","","",-1);
  var x=LauncherIndex.parse(new FileReader(args[0],StandardCharsets.UTF_8));
  var alpha=x.entries.stream().filter(e->e.title.equals("AlphaTool")).findFirst().orElseThrow();
  expect("tools",alpha.title,alpha.pkg,x.describe(alpha.locations.get(0)),4);
  System.out.println("SearchTest PASS");
 }
}
