package softeng.spreadsheet;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/** Load/save semicolon-separated values (S2V) as defined by the project PDF. */
public final class SpreadsheetIO {
    private SpreadsheetIO() {}

    public static Spreadsheet load(Path file) throws IOException {
        Spreadsheet spreadsheet = new Spreadsheet();
        try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String line;
            int row = 0;
            while ((line = reader.readLine()) != null) {
                row++;
                // Ignore an optional UTF-8 BOM at the beginning of the file.
                if (row == 1 && line.startsWith("\uFEFF")) line = line.substring(1);
                String[] values = line.split(";", -1);
                for (int c = 0; c < values.length; c++) {
                    String raw = values[c];
                    if (!raw.isEmpty()) {
                        // In S2V, formula argument separators are written as commas.
                        // Convert them back into the internal semicolon representation.
                        if (raw.startsWith("=")) raw = raw.replace(',', ';');
                        spreadsheet.setCellContent(new CellCoordinate(c + 1, row), raw);
                    }
                }
            }
        }
        return spreadsheet;
    }

    public static void save(Spreadsheet spreadsheet, Path file) throws IOException {
        Map<Integer, Map<Integer, String>> rows = new HashMap<>();
        int maxRow = 0;
        for (Cell cell : spreadsheet.nonEmptyCells()) {
            int row = cell.coordinate().row();
            int column = cell.coordinate().column();
            String raw = cell.content().raw();
            if (raw.indexOf('\n') >= 0 || raw.indexOf('\r') >= 0) {
                throw new IOException("S2V cannot store line breaks in cell " + cell.coordinate().address());
            }
            if (cell.content() instanceof FormulaContent) {
                raw = raw.replace(';', ',');
            } else if (raw.contains(";")) {
                // The supplied S2V specification has no escaping for semicolons in text.
                throw new IOException("S2V cannot store a semicolon in text cell "
                        + cell.coordinate().address() + " without losing data");
            }
            rows.computeIfAbsent(row, r -> new HashMap<>()).put(column, raw);
            maxRow = Math.max(maxRow, row);
        }
        Path parent = file.toAbsolutePath().getParent();
        if (parent != null) Files.createDirectories(parent);
        try (BufferedWriter writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            for (int row = 1; row <= maxRow; row++) {
                Map<Integer, String> columns = rows.get(row);
                int maxCol = columns == null ? 0 : columns.keySet().stream().mapToInt(Integer::intValue).max().orElse(0);
                for (int column = 1; column <= maxCol; column++) {
                    if (column > 1) writer.write(';');
                    writer.write(columns.getOrDefault(column, ""));
                }
                writer.newLine();
            }
        }
    }
}
