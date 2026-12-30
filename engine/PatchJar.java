import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.zip.*;

/** java PatchJar.java in.jar classes-dir out.jar: in.jar with the compiled classes put over its own. */
public class PatchJar {
    public static void main(String[] args) throws IOException {
        Path classes = Path.of(args[1]);
        Map<String, Path> changed = new TreeMap<>();
        try (var files = Files.walk(classes)) {
            files.filter(Files::isRegularFile).forEach(f -> changed.put(classes.relativize(f).toString().replace('\\', '/'), f));
        }
        Set<String> seen = new HashSet<>(), replaced = new HashSet<>();
        try (var in = new ZipInputStream(Files.newInputStream(Path.of(args[0])));
             var out = new ZipOutputStream(Files.newOutputStream(Path.of(args[2])))) {
            for (ZipEntry e; (e = in.getNextEntry()) != null; ) {
                // The engine's jar holds some names twice; the first one is the one Java loads.
                if (!seen.add(e.getName())) continue;
                out.putNextEntry(new ZipEntry(e.getName()));
                Path own = changed.get(e.getName());
                if (own == null) in.transferTo(out);
                else { Files.copy(own, out); replaced.add(e.getName()); }
                out.closeEntry();
            }
            // Classes the engine has none of are new helpers of a changed one; a changed one must have been there.
            for (var c : changed.entrySet()) {
                if (replaced.contains(c.getKey())) continue;
                if (!c.getKey().contains("$")) throw new IOException("the engine has no " + c.getKey() + " to replace");
                out.putNextEntry(new ZipEntry(c.getKey()));
                Files.copy(c.getValue(), out);
                out.closeEntry();
            }
        }
    }
}
