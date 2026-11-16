package softeng.spreadsheet;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Scanner;

/** Text-only interface; business logic remains in Spreadsheet and SpreadsheetIO. */
public final class ConsoleApp {
    private Spreadsheet spreadsheet = new Spreadsheet();
    private final Scanner input;

    public ConsoleApp(Scanner input) { this.input = input; }

    public static void main(String[] args) {
        new ConsoleApp(new Scanner(System.in)).run();
    }

    public void run() {
        while (true) {
            System.out.println("\n--- Spreadsheet ---");
            System.out.println("1. New spreadsheet");
            System.out.println("2. Set cell content");
            System.out.println("3. View cell content");
            System.out.println("4. Load S2V file");
            System.out.println("5. Save S2V file");
            System.out.println("6. List non-empty cells");
            System.out.println("0. Exit");
            System.out.print("Choose option: ");
            if (!input.hasNextLine()) return;
            String option = input.nextLine().trim();
            try {
                switch (option) {
                    case "1" -> { spreadsheet = new Spreadsheet(); System.out.println("New spreadsheet created."); }
                    case "2" -> {
                        System.out.print("Cell (e.g. A1): ");
                        String address = input.nextLine();
                        System.out.print("Content (e.g. 5, Hello, =A1+B1): ");
                        String raw = input.nextLine();
                        spreadsheet.setCellContent(address, raw);
                        System.out.println("Saved in memory. No formula evaluation performed.");
                    }
                    case "3" -> {
                        System.out.print("Cell: ");
                        String address = input.nextLine();
                        System.out.println("Content: " + spreadsheet.getCellContent(address));
                        System.out.println("Type: " + spreadsheet.getCellContentType(address));
                    }
                    case "4" -> {
                        System.out.print("File path to load: ");
                        spreadsheet = SpreadsheetIO.load(Path.of(input.nextLine().trim()));
                        System.out.println("Spreadsheet loaded. Non-empty cells: " + spreadsheet.nonEmptyCellCount());
                    }
                    case "5" -> {
                        System.out.print("File path to save: ");
                        SpreadsheetIO.save(spreadsheet, Path.of(input.nextLine().trim()));
                        System.out.println("Spreadsheet saved.");
                    }
                    case "6" -> {
                        if (spreadsheet.nonEmptyCellCount() == 0) System.out.println("Spreadsheet is empty.");
                        for (Cell cell : spreadsheet.nonEmptyCells()) {
                            System.out.println(cell.coordinate() + " = " + cell.content().raw()
                                    + " [" + cell.content().kind() + "]");
                        }
                    }
                    case "0" -> { System.out.println("Goodbye!"); return; }
                    default -> System.out.println("Invalid option.");
                }
            } catch (IllegalArgumentException | IOException ex) {
                System.out.println("Error: " + ex.getMessage());
            }
        }
    }
}
