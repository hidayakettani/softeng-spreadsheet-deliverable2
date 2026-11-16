# Domain model used for Deliverable 2

**Important:** This is a proposed implementation model, not a recovered or confirmed Deliverable 1 class diagram. Compare it against the team's domain model when it becomes available.

## Classes and relationships

- Spreadsheet contains multiple Cell objects, addressed by CellCoordinate.
- Each Cell has one CellContent.
- CellContent is an interface implemented by TextContent, NumericContent and FormulaContent.
- CellContentFactory creates the appropriate content type from entered text.
- SpreadsheetIO loads and saves S2V files.
- ConsoleApp provides the text-only user interface and delegates business logic.

## Requirements covered

1. Java domain classes.
2. Load a spreadsheet using SpreadsheetIO.load(Path).
3. Save a spreadsheet using SpreadsheetIO.save(Spreadsheet, Path).
4. Set content using Spreadsheet.setCellContent.
5. View content using Spreadsheet.getCellContent.
6. Preserve formulas as content without evaluating them.

**Not included:** formula parsing or evaluation, circular dependency checking, calculated values, or graphical user interface. These are not required for Deliverable 2.
