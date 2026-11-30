import org.applocator.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
public class MapTest {
 static void check(boolean ok,String msg){if(!ok)throw new AssertionError(msg);}
 public static void main(String[] args)throws Exception{
  var x=LauncherIndex.parse(new FileReader(args[0],StandardCharsets.UTF_8));
  check(x.gridRows==5&&x.gridColumns==4&&x.dockColumns==3,"grid");
  var a=HomeMap.of(x,x.items.get(2));check(a.target.id==1&&a.target.screen==13&&a.target.x==2&&a.target.y==1&&!a.dockOnly,"folder target");
  check(a.home.size()==2&&a.dock.size()==1,"page and dock");
  var b=HomeMap.of(x,x.items.get(3));check(b.target.id==3&&b.home.stream().anyMatch(i->i.type.equals("WIDGET")&&i.spanX==2&&i.spanY==2),"widget");
  var c=HomeMap.of(x,x.items.get(4));check(c.dockOnly&&c.home.isEmpty()&&c.target.x==1,"dock");
  check(HomeMap.of(x,null)==null,"unplaced");
  System.out.println("MapTest PASS");
 }
}
