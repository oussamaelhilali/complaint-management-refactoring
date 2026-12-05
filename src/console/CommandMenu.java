package console;

import java.io.PrintStream;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Displays registered actions and invokes their commands.
 */
public class CommandMenu {

    private final Map<Integer, MenuEntry> entries = new LinkedHashMap<>();
    private final PrintStream output;

    public CommandMenu(PrintStream output) {
        this.output = Objects.requireNonNull(output);
    }

    public void register(int choice, String label, MenuCommand command) {
        if (choice < 1 || entries.containsKey(choice)) {
            throw new IllegalArgumentException(
                    "Menu choices must be positive and unique."
            );
        }

        entries.put(choice, new MenuEntry(
                Objects.requireNonNull(label),
                Objects.requireNonNull(command)
        ));
    }

    public void printOptions() {
        entries.forEach((choice, entry) ->
                output.println(choice + ". " + entry.label())
        );
    }

    public boolean execute(int choice) {
        MenuEntry entry = entries.get(choice);
        if (entry == null) {
            return false;
        }

        entry.command().execute();
        return true;
    }

    private record MenuEntry(String label, MenuCommand command) {
    }
}