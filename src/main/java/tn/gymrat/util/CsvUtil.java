package tn.gymrat.util;

import java.io.BufferedWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

public final class CsvUtil {
    private CsvUtil() {}

    public static <T> Path export(Path file, List<T> rows, List<String> headers, List<Function<T, String>> mappers) throws Exception {
        try (BufferedWriter bw = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            bw.write(String.join(";", headers));
            bw.newLine();

                        List<String> lines = rows.stream()
                    .map(r -> mappers.stream()
                            .map(fn -> safe(fn.apply(r)))
                            .collect(Collectors.joining(";")))
                    .collect(Collectors.toList());

            for (String line : lines) {
                bw.write(line);
                bw.newLine();
            }
        }
        return file;
    }

    private static String safe(String v) {
        if (v == null) return "";
        String s = v.replace(";", ",");
        if (s.contains("\n") || s.contains("\r")) s = s.replace("\n", " ").replace("\r", " ");
        return s;
    }
}
