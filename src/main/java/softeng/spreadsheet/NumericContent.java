package softeng.spreadsheet;

import java.util.Objects;

/** Preserves original spelling (e.g. 001 or 1.20); no evaluation is performed. */
public final class NumericContent implements CellContent {
    private final String numberText;

    public NumericContent(String numberText) {
        this.numberText = Objects.requireNonNull(numberText);
        if (!numberText.matches("[+-]?(?:\\d+(?:\\.\\d*)?|\\.\\d+)(?:[eE][+-]?\\d+)?")) {
            throw new IllegalArgumentException("Not a numeric literal: " + numberText);
        }
    }

    @Override public String raw() { return numberText; }
    @Override public String kind() { return "NUMBER"; }
}
