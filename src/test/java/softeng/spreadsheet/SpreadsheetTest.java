package softeng.spreadsheet;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/** Dependency-free test suite. Run as a normal Java class in IntelliJ. */
public final class SpreadsheetTest {
    private static int checks = 0;

    public static void main(String[] args) throws Exception {
        check("A1".equals(CellCoordinate.parse("a1").address()), "lowercase coordinate");
        check("AA10".equals(new CellCoordinate(27, 10).address()), "multiletter coordinate");
        check("ZZ42".equals(CellCoordinate.parse("ZZ42").address()), "ZZ coordinate");
        boolean rejected = false;
        try { CellCoordinate.parse("A0"); } catch (IllegalArgumentException ok) { rejected = true; }
        check(rejected, "invalid row rejected");

        Spreadsheet s = new Spreadsheet();
        check(s.getCellContent("B9").isEmpty(), "unset cell empty");
        s.setCellContent("A1", "=C1+C2");
        s.setCellContent("B1", "4");
        s.setCellContent("C1", "1");
        s.setCellContent("C2", "2");
        s.setCellContent("B3", "TOTAL");
        s.setCellContent("C3", "=A1+B1");
        check("FORMULA".equals(s.getCellContentType("A1")), "formula type");
        check("NUMBER".equals(s.getCellContentType("B1")), "number type");
        check("TEXT".equals(s.getCellContentType("B3")), "text type");
        check(s.nonEmptyCellCount() == 6, "cell count");

        Path p = Files.createTempFile("spreadsheet-roundtrip-", ".s2v");
        try {
            SpreadsheetIO.save(s, p);
            String expected = "=C1+C2;4;1\n;;2\n;TOTAL;=A1+B1\n";
            check(Files.readString(p, StandardCharsets.UTF_8).replace("\r\n", "\n").equals(expected),
                    "S2V example exactly matches assignment");
            Spreadsheet copy = SpreadsheetIO.load(p);
            check(copy.nonEmptyCellCount() == 6, "loaded cell count");
            check("=C1+C2".equals(copy.getCellContent("A1")), "formula remains CONTENT not VALUE");
            check("TOTAL".equals(copy.getCellContent("B3")), "loaded text");
            check(copy.getCellContent("A2").isEmpty(), "empty cell preserved");
        } finally { Files.deleteIfExists(p); }

        s.setCellContent("A1", "=SUMA(B1;C1)");
        p = Files.createTempFile("spreadsheet-formula-", ".s2v");
        try {
            SpreadsheetIO.save(s, p);
            check(Files.readString(p).startsWith("=SUMA(B1,C1)"), "S2V formula separators saved as commas");
            Spreadsheet copy = SpreadsheetIO.load(p);
            check("=SUMA(B1;C1)".equals(copy.getCellContent("A1")), "formula separators restored");
        } finally { Files.deleteIfExists(p); }
        s.setCellContent("B3", "");
        check(s.getCellContentType("B3").equals("EMPTY"), "clearing a cell");
        check(s.nonEmptyCellCount() == 5, "cleared cell removed");
        s.setCellContent("AA10", "001");
        check("001".equals(s.getCellContent("AA10")), "preserve numeric spelling");

        check("A1".equals(CellCoordinate.parse(" A1 ").address()), "coordinate trimming");
        check("AB3".equals(new CellCoordinate(28, 3).address()), "base-26 column conversion");
        check("1.20".equals(CellContentFactory.fromRaw("1.20").raw()), "original numeric spelling preserved");
        check("TEXT".equals(CellContentFactory.fromRaw("house").kind()), "plain text type");
        check("FORMULA".equals(CellContentFactory.fromRaw("=A2+B2").kind()), "formula stored as content");
        Path more = Files.createTempFile("spreadsheet-extra-", ".s2v");
        try {
            Spreadsheet specials = new Spreadsheet();
            specials.setCellContent("C3", "Bonjour");
            specials.setCellContent("AA5", "=SUMA(A1;B1)");
            SpreadsheetIO.save(specials, more);
            Spreadsheet imported = SpreadsheetIO.load(more);
            check("Bonjour".equals(imported.getCellContent("C3")), "sparse coordinates survive round trip");
            check("=SUMA(A1;B1)".equals(imported.getCellContent("AA5")), "formula separators survive sparse round trip");
            check(imported.nonEmptyCellCount() == 2, "sparse cell count");
            boolean rejectedSeparator = false;
            specials.setCellContent("A1", "a;b");
            try { SpreadsheetIO.save(specials, more); } catch (IOException ok) { rejectedSeparator = true; }
            check(rejectedSeparator, "unsupported semicolon rejected rather than silently corrupted");
            specials.setCellContent("A1", "line1\nline2");
            boolean rejectedLineBreak = false;
            try { SpreadsheetIO.save(specials, more); } catch (IOException ok) { rejectedLineBreak = true; }
            check(rejectedLineBreak, "unsupported line break rejected");
        } finally { Files.deleteIfExists(more); }

        System.out.println("ALL " + checks + " CHECKS PASSED.");
    }
    private static void check(boolean condition, String name) {
        checks++;
        if (!condition) throw new AssertionError("Check failed: " + name);
    }
}
