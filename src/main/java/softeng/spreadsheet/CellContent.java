package softeng.spreadsheet;

/** The content stored by a cell, not its evaluated value. */
public interface CellContent {
    String raw();
    String kind();
}
