package softeng.spreadsheet;

import java.util.Objects;

/** Formulas are stored as text for Deliverable 2; they are NOT evaluated. */
public final class FormulaContent implements CellContent {
    private final String formula;

    public FormulaContent(String formula) {
        this.formula = Objects.requireNonNull(formula);
        if (!formula.startsWith("=")) {
            throw new IllegalArgumentException("A formula must begin with '='.");
        }
    }

    @Override public String raw() { return formula; }
    @Override public String kind() { return "FORMULA"; }
}
