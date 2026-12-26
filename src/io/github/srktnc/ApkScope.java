package io.github.srktnc;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.zip.*;

/** Read APK central-directory metadata without extracting or running its contents. */
public final class ApkScope {
  private ApkScope() {}
  public record Item(String path, String group, long bytes, long raw) {}
  public record Report(long apk, long raw, List<Item> items) {
    public String json() {
      var rows = new StringJoiner(",");
      for (var item : items)
        rows.add("{\"path\":" + quote(item.path) + ",\"group\":" + quote(item.group)
            + ",\"bytes\":" + item.bytes + ",\"raw\":" + item.raw + "}");
      return "{\"apk\":" + apk + ",\"raw\":" + raw + ",\"items\":[" + rows + "]}";
    }
  }
  private static String quote(String s) {
    var b = new StringBuilder("\"");
    for (char c : s.toCharArray()) {
      if (c == '"' || c == '\\')
        b.append('\\').append(c);
      else if (c < ' ' || c == '<' || c == '>' || c == '&' || c == 0x2028 || c == 0x2029)
        b.append(String.format("\\u%04x", (int) c));
      else
        b.append(c);
    }
    return b.append('"').toString();
  }
  private static String group(String name) {
    if (name.startsWith("lib/") && name.endsWith(".so")) {
      var parts = name.split("/", 3);
      if (parts.length == 3)
        return "Native / " + parts[1];
    }
    if (name.startsWith("assets/"))
      return "Assets";
    if (name.startsWith("res/") || name.equals("resources.arsc"))
      return "Resources";
    if (name.endsWith(".dex"))
      return "DEX";
    if (name.startsWith("META-INF/"))
      return "Metadata";
    return "Other";
  }
  public static Report inspect(Path input) throws IOException {
    long raw = 0;
    var entries = new ArrayList<Item>();
    try (var zip = new ZipFile(input.toFile())) {
      if (zip.getEntry("AndroidManifest.xml") == null)
        throw new IOException("No AndroidManifest.xml at archive root");
      var iter = zip.entries();
      while (iter.hasMoreElements()) {
        var e = iter.nextElement();
        if (e.isDirectory())
          continue;
        if (e.getSize() < 0 || e.getCompressedSize() < 0)
          throw new IOException("Unknown entry size");
        raw = Math.addExact(raw, e.getSize());
        entries.add(new Item(e.getName(), group(e.getName()), e.getCompressedSize(), e.getSize()));
      }
    }
    entries.sort(Comparator.comparingLong(Item::bytes).reversed().thenComparing(Item::path));
    return new Report(Files.size(input), raw, List.copyOf(entries));
  }
  public static void main(String[] args) {
    if (args.length < 1 || args.length > 2) {
      System.err.println("Usage: java -jar srktnc-apkscope.jar app.apk [report.html|report.json]");
      System.exit(2);
    }
    try {
      String data = inspect(Path.of(args[0])).json();
      if (args.length == 1) {
        System.out.println(data);
        return;
      }
      if (args[1].endsWith(".html")) {
        try (var stream = ApkScope.class.getResourceAsStream("/index.html")) {
          if (stream == null)
            throw new IOException("Missing report template");
          data = new String(stream.readAllBytes(), StandardCharsets.UTF_8)
                     .replace("/*REPORT*/null", data);
        }
      }
      Files.writeString(Path.of(args[1]), data, StandardOpenOption.CREATE_NEW);
    } catch (IOException | ArithmeticException | IllegalArgumentException e) {
      System.err.println(e.getMessage());
      System.exit(2);
    }
  }
}
