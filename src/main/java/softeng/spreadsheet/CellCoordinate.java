package softeng.spreadsheet;

import java.util.Locale;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** A1-like position, with column A=1 and row numbering starting at 1. */
public final class CellCoordinate implements Comparable<CellCoordinate> {
    private static final Pattern ADDRESS = Pattern.compile("([A-Za-z]+)([1-9][0-9]*)");
    private final int column;
    private final int row;

    public CellCoordinate(int column, int row) {
        if (column < 1 || row < 1) throw new IllegalArgumentException("Row and column must be >= 1");
        this.column = column;
        this.row = row;
    }

    public static CellCoordinate parse(String text) {
        Objects.requireNonNull(text);
        Matcher match = ADDRESS.matcher(text.trim());
        if (!match.matches()) throw new IllegalArgumentException("Invalid cell address: " + text);
        String letters = match.group(1).toUpperCase(Locale.ROOT);
        long column = 0;
        for (char ch : letters.toCharArray()) {
            column = column * 26 + (ch - 'A' + 1);
            if (column > Integer.MAX_VALUE) throw new IllegalArgumentException("Column is too large");
        }
        try {
            return new CellCoordinate((int)column, Integer.parseInt(match.group(2)));
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Row is too large", ex);
        }
    }

    public int column() { return column; }
    public int row() { return row; }

    public String address() {
        int value = column;
        StringBuilder col = new StringBuilder();
        while (value > 0) {
            int rem = (value - 1) % 26;
            col.append((char)('A' + rem));
            value = (value - 1) / 26;
        }
        return col.reverse().toString() + row;
    }

    @Override public String toString() { return address(); }
    @Override public int compareTo(CellCoordinate other) {
        int byRow = Integer.compare(row, other.row);
        return byRow != 0 ? byRow : Integer.compare(column, other.column);
    }
    @Override public boolean equals(Object object) {
        if (!(object instanceof CellCoordinate other)) return false;
        return column == other.column && row == other.row;
    }
    @Override public int hashCode() { return Objects.hash(column, row); }
}
