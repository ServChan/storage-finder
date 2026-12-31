package org.lts.storagefinder;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StorageSnapshotFailureTest {
    @TempDir Path temp;

    @Test
    void snapshotFailureDoesNotReplacePrimaryOrLeavePartialFile() throws IOException {
        Path source = Files.writeString(temp.resolve("index.json"), "primary");
        Path backup = Files.createDirectory(temp.resolve("index.json.bak"));
        Files.writeString(backup.resolve("keep"), "existing");
        assertThrows(IOException.class, () -> IndexSnapshot.copy(source, backup));
        assertEquals("primary", Files.readString(source));
        assertEquals("existing", Files.readString(backup.resolve("keep")));
        try (var files = Files.list(temp)) {
            assertTrue(files.noneMatch(path -> path.getFileName().toString().endsWith(".tmp")));
        }
    }

    @Test
    void updatesBackupWithoutChangingPrimary() throws IOException {
        Path source = Files.writeString(temp.resolve("index.json"), "primary");
        Path backup = Files.writeString(temp.resolve("index.json.bak"), "old");
        IndexSnapshot.copy(source, backup);
        assertEquals("primary", Files.readString(source));
        assertEquals("primary", Files.readString(backup));
    }
}
