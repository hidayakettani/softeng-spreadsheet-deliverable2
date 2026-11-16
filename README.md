# SOFTENG Deliverable 2 — Spreadsheet (Java)

Java domain model of a spreadsheet, with a text console for setting and viewing raw cell content and reading/writing S2V (semicolon-separated values) files.

## Run

Open this Maven project in IntelliJ IDEA and run `softeng.spreadsheet.ConsoleApp` from `src/main/java`. To run the dependency-free checks, launch `softeng.spreadsheet.SpreadsheetTest` from `src/test/java`.

## Deliverable 2 scope

- Model spreadsheet, cells, coordinates, and numerical/text/formula cell content.
- Set and view **content**, not computed values.
- Save and load S2V files, preserving empty cells.
- Do not evaluate formulas (out of scope at this stage).

**Note:** This implementation was prepared against the Deliverable 2 instructions shown in Atenea and the supplied older project description. It must still be checked against the team's eventual Deliverable 1 domain diagram. The lecturer's expression-parser component is intentionally not included.
