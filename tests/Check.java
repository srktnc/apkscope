import io.github.srktnc.ApkScope;
import java.nio.file.*;
import java.util.zip.*;

class Check {
  static void write(Path file, String... names) throws Exception {
    try (var z = new ZipOutputStream(Files.newOutputStream(file))) {
      for (String n : names) {
        z.putNextEntry(new ZipEntry(n));
        z.write(new byte[2048]);
        z.closeEntry();
      }
    }
  }
  public static void main(String[] args) throws Exception {
    Path f = Files.createTempFile("scope", ".apk");
    try {
      write(f, "classes.dex");
      try {
        ApkScope.inspect(f);
        throw new AssertionError();
      } catch (java.io.IOException ok) {
      }
      write(f, "AndroidManifest.xml", "assets/</script>\".png", "lib/arm64-v8a/libdemo.so",
          "classes2.dex");
      var r = ApkScope.inspect(f);
      if (r.raw() != 8192 || r.items().size() != 4 || r.json().contains("</script>")
          || !r.json().contains("Native / arm64-v8a") || !r.json().contains("DEX"))
        throw new AssertionError(r);
      if (r.items().stream().anyMatch(x -> x.bytes() >= x.raw()))
        throw new AssertionError();
      System.out.println("Archive checks passed");
    } finally {
      Files.delete(f);
    }
  }
}
