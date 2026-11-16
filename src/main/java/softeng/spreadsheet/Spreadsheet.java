package softeng.spreadsheet;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Domain model: a sparse spreadsheet of cells addressed as A1, B2, AA10, etc. */
public final class Spreadsheet {
    private final Map<CellCoordinate, Cell> cells = new HashMap<>();

    public void setCellContent(String address, String rawContent) {
        setCellContent(CellCoordinate.parse(address), rawContent);
    }

    public void setCellContent(CellCoordinate coordinate, String rawContent) {
        CellContent content = CellContentFactory.fromRaw(rawContent);
        // Empty input means an empty cell; empty cells are not stored in the sparse map.
        if (rawContent.isEmpty()) {
            cells.remove(coordinate);
        } else {
            Cell oldCell = cells.get(coordinate);
            if (oldCell == null) cells.put(coordinate, new Cell(coordinate, content));
            else oldCell.setContent(content);
        }
    }

    /** Returns the content as originally entered, never an evaluated formula result. */
    public String getCellContent(String address) {
        return getCellContent(CellCoordinate.parse(address));
    }

    public String getCellContent(CellCoordinate coordinate) {
        Cell cell = cells.get(coordinate);
        return cell == null ? "" : cell.content().raw();
    }

    public String getCellContentType(String address) {
        Cell cell = cells.get(CellCoordinate.parse(address));
        return cell == null ? "EMPTY" : cell.content().kind();
    }

    public List<Cell> nonEmptyCells() {
        List<Cell> result = new ArrayList<>(cells.values());
        result.sort((a, b) -> a.coordinate().compareTo(b.coordinate()));
        return Collections.unmodifiableList(result);
    }

    public int nonEmptyCellCount() { return cells.size(); }
}
