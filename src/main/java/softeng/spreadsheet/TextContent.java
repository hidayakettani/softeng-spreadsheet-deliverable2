package softeng.spreadsheet;

import java.util.Objects;

public final class TextContent implements CellContent {
    private final String text;

    public TextContent(String text) {
        this.text = Objects.requireNonNull(text);
    }

    @Override public String raw() { return text; }
    @Override public String kind() { return "TEXT"; }
}
