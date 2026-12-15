import java.nio.file.*;
import java.util.*;
import javax.tools.*;
import com.sun.source.util.JavacTask;
public class ParseSources {
 public static void main(String[] args) throws Exception {
  var compiler=ToolProvider.getSystemJavaCompiler();
  var diagnostics=new DiagnosticCollector<JavaFileObject>();
  try(var manager=compiler.getStandardFileManager(diagnostics,null,null);var paths=Files.walk(Path.of(args[0]))) {
   var sources=paths.filter(p->p.toString().endsWith(".java")).toList();
   var task=(JavacTask)compiler.getTask(null,manager,diagnostics,List.of("--release","17","-proc:none"),null,manager.getJavaFileObjectsFromPaths(sources));
   task.parse();
   long errors=diagnostics.getDiagnostics().stream().filter(d->d.getKind()==Diagnostic.Kind.ERROR).count();
   diagnostics.getDiagnostics().forEach(System.out::println);
   System.out.printf("Java 17 syntax: %d files, %d parse errors%n",sources.size(),errors);
   if(errors>0) System.exit(1);
  }
 }
}
