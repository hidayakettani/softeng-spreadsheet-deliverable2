# SOFTENG Deliverable 2 — Spreadsheet (Java)

Java domain model of a spreadsheet, with a text console for setting and viewing raw cell content and reading/writing S2V (semicolon-separated values) files.

## Run

**Requirements:** JDK 17 (the Java version targeted by `pom.xml`); IntelliJ IDEA with Maven project support is optional if using the terminal commands below.

Open this Maven project in IntelliJ IDEA and run `softeng.spreadsheet.ConsoleApp` from `src/main/java`. To run the dependency-free checks, launch `softeng.spreadsheet.SpreadsheetTest` from `src/test/java`.

### Checks

`SpreadsheetTest` is a standalone Java class, not a JUnit suite. It contains 29 checks for cell coordinates, content types, S2V persistence, and invalid input handling. If all checks pass, the expected final line is:

```text
ALL 29 CHECKS PASSED.
```

### Run from a terminal (no IntelliJ required)

With a full JDK 17 installed, open a terminal in the repository root (the folder containing `pom.xml`) and run:

```sh
javac --release 17 -encoding UTF-8 -d target/smoke-check -sourcepath src/main/java src/main/java/softeng/spreadsheet/ConsoleApp.java src/test/java/softeng/spreadsheet/SpreadsheetTest.java
java -cp target/smoke-check softeng.spreadsheet.SpreadsheetTest
java -cp target/smoke-check softeng.spreadsheet.ConsoleApp
```

The first command compiles the console and standalone checks, including the domain classes referenced by them. The second runs the checks; the third starts the interactive console. No Maven dependencies are needed for this path.

**Smoke test (2027-01-01):** compiled the current public Java sources with the OpenJDK 21 compiler module using `-source 17 -target 17` (Java 17 class-file target), then ran them on OpenJDK 21: `ALL 29 CHECKS PASSED.` Also ran the console S2V round trip below, confirming the saved row and restored formula, number and empty cell. The compiler-only environment did not include the Java 17 API signature archive, so this is not a full JDK 17 or `--release 17` verification.

## Try an S2V round trip

Start the console application with an empty spreadsheet. Use option **2** (Set cell content) three times:

| Cell | Content |
|---|---|
| A1 | `=SUMA(B1;C1)` |
| B1 | `001` |
| D1 | `Hello` |

Leave C1 empty. Use option **5** (Save S2V file) with a new scratch filename, such as `demo.s2v`. The expected file contains one row:

```text
=SUMA(B1,C1);001;;Hello
```

The two adjacent semicolons preserve the empty C1 cell, and `001` preserves its original spelling. Formula argument separators become commas in the file so they are not confused with cell delimiters.

Use option **4** to load the same file, then option **3** to view A1. The expected output is:

```text
Content: =SUMA(B1;C1)
Type: FORMULA
```

The original formula is restored without evaluation. S2V export rejects line breaks in cells and literal semicolons in text cells to avoid ambiguous data.

The example and check count were verified against [the persistence code](src/main/java/softeng/spreadsheet/SpreadsheetIO.java), [console code](src/main/java/softeng/spreadsheet/ConsoleApp.java), and [standalone test source](src/test/java/softeng/spreadsheet/SpreadsheetTest.java). The displayed S2V row and restored A1 content/type were also confirmed in the 2027-01-01 console smoke test described above.

## Deliverable 2 scope

- Model spreadsheet, cells, coordinates, and numerical/text/formula cell content.
- Set and view **content**, not computed values.
- Save and load S2V files, preserving empty cells.
- Do not evaluate formulas (out of scope at this stage).

**Note:** This implementation was prepared against the Deliverable 2 instructions shown in Atenea and the supplied older project description. It must still be checked against the team's eventual Deliverable 1 domain diagram. The lecturer's expression-parser component is intentionally not included.
