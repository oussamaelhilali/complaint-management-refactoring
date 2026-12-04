package repository;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import exception.StorageException;

class FileManagerTest {

    @TempDir
    Path directory;

    @Test
    void initializationCreatesFilesAndPreservesExistingContent()
            throws Exception {

        Path data = directory.resolve("data");
        FileManager manager = new FileManager(data);

        manager.initStorage();

        for (String filename : List.of(
                "users.dat",
                "complaints.dat",
                "status_history.dat",
                "feedback.dat"
        )) {
            assertTrue(Files.isRegularFile(data.resolve(filename)));
        }

        Files.writeString(data.resolve("users.dat"), "existing content");

        manager.initStorage();

        assertEquals(
                "existing content",
                Files.readString(data.resolve("users.dat"))
        );
    }

    @Test
    void initializationReportsBlockedDataDirectory() throws Exception {
        Path blocked = directory.resolve("data");
        Files.writeString(blocked, "This is a file, not a directory.");

        assertThrows(
                StorageException.class,
                () -> new FileManager(blocked).initStorage()
        );
    }

    @Test
    void initializationRejectsDirectoryInPlaceOfDataFile()
            throws Exception {

        Files.createDirectory(directory.resolve("users.dat"));

        assertThrows(
                StorageException.class,
                () -> new FileManager(directory).initStorage()
        );
    }
}