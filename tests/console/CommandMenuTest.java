package console;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CommandMenuTest {

    private ByteArrayOutputStream output;
    private CommandMenu menu;

    @BeforeEach
    void setUp() {
        output = new ByteArrayOutputStream();
        menu = new CommandMenu(
                new PrintStream(output, true, StandardCharsets.UTF_8)
        );
    }

    @Test
    void selectedChoiceExecutesOnlyItsRegisteredCommand() {
        List<String> executed = new ArrayList<>();

        menu.register(1, "First", () -> executed.add("first"));
        menu.register(2, "Second", () -> executed.add("second"));

        assertTrue(menu.execute(2));
        assertEquals(List.of("second"), executed);
    }

    @Test
    void unknownChoiceDoesNotExecuteAnyCommand() {
        List<String> executed = new ArrayList<>();
        menu.register(1, "First", () -> executed.add("first"));

        assertFalse(menu.execute(99));
        assertTrue(executed.isEmpty());
    }

    @Test
    void optionsArePrintedInRegistrationOrder() {
        menu.register(2, "Second", () -> {});
        menu.register(1, "First", () -> {});

        menu.printOptions();

        assertEquals(
                "2. Second" + System.lineSeparator()
                        + "1. First" + System.lineSeparator(),
                output.toString(StandardCharsets.UTF_8)
        );
    }

    @Test
    void duplicateChoiceIsRejectedWithoutReplacingOriginalCommand() {
        List<String> executed = new ArrayList<>();
        menu.register(1, "Original", () -> executed.add("original"));

        assertThrows(
                IllegalArgumentException.class,
                () -> menu.register(
                        1, "Replacement", () -> executed.add("replacement")
                )
        );

        menu.execute(1);
        assertEquals(List.of("original"), executed);
    }

    @Test
    void commandFailureReachesTheCaller() {
        IllegalStateException failure =
                new IllegalStateException("Command failed.");

        menu.register(1, "Failing action", () -> {
            throw failure;
        });

        IllegalStateException actual = assertThrows(
                IllegalStateException.class,
                () -> menu.execute(1)
        );

        assertSame(failure, actual);
    }
}