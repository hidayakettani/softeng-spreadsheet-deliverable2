package softeng.spreadsheet;

import java.util.Objects;

public final class Cell {
    private final CellCoordinate coordinate;
    private CellContent content;

    public Cell(CellCoordinate coordinate, CellContent content) {
        this.coordinate = Objects.requireNonNull(coordinate);
        this.content = Objects.requireNonNull(content);
    }

    public CellCoordinate coordinate() { return coordinate; }
    public CellContent content() { return content; }
    public void setContent(CellContent content) { this.content = Objects.requireNonNull(content); }
}
