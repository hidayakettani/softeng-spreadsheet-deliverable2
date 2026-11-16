package softeng.spreadsheet;

import java.util.Objects;

/** Determines a content type based on its textual representation. */
public final class CellContentFactory {
    private CellContentFactory() {}

    public static CellContent fromRaw(String raw) {
        Objects.requireNonNull(raw, "Cell content must not be null");
        if (raw.startsWith("=")) return new FormulaContent(raw);
        if (raw.matches("[+-]?(?:\\d+(?:\\.\\d*)?|\\.\\d+)(?:[eE][+-]?\\d+)?")) {
            return new NumericContent(raw);
        }
        return new TextContent(raw);
    }
}
