package ua.restaurant.io;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import ua.restaurant.model.RestaurantTable;
import ua.restaurant.model.TableZone;
import ua.restaurant.repository.EntityRepository;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import static org.junit.jupiter.api.Assertions.*;

class DataLoaderTest {
    @TempDir Path tempDir;
    private static jakarta.validation.ValidatorFactory factory;
    private static Validator validator;

    @BeforeAll
    static void setUp() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }
    @AfterAll
    static void tearDown() { factory.close(); }

    @Test
    void invalidRecordsAreRejectedAndValidRecordsAdded() throws Exception {
        Path file = tempDir.resolve("invalid.json");
        Files.writeString(file, """
                [
                  {"tableNumber":1,"capacity":4,"zone":"VIP"},
                  {"tableNumber":0,"capacity":4,"zone":"VIP"}
                ]
                """);
        EntityRepository<RestaurantTable> repository =
                new EntityRepository<>(RestaurantTable::identity);
        LoadResult result = new DataLoader<>(RestaurantTable.class, validator,
                repository, RestaurantTable::identity).load(file);
        assertEquals(2, result.readCount());
        assertEquals(1, result.addedCount());
        assertFalse(result.rejected().isEmpty());
    }

    @Test
    void duplicateIdentitiesAreRejected() throws Exception {
        Path file = tempDir.resolve("duplicates.json");
        Files.writeString(file, """
                [
                  {"tableNumber":1,"capacity":4,"zone":"VIP"},
                  {"tableNumber":1,"capacity":6,"zone":"BAR"}
                ]
                """);
        EntityRepository<RestaurantTable> repository =
                new EntityRepository<>(RestaurantTable::identity);
        LoadResult result = new DataLoader<>(RestaurantTable.class, validator,
                repository, RestaurantTable::identity).load(file);
        assertEquals(1, result.addedCount());
        assertTrue(result.rejected().stream().anyMatch(r -> r.field().equals("identity")));
    }

    @Test
    void brokenAndMissingFilesDoNotCrashLoader() throws Exception {
        Path broken = tempDir.resolve("broken.json");
        Files.writeString(broken, "[{ broken");
        EntityRepository<RestaurantTable> repository =
                new EntityRepository<>(RestaurantTable::identity);
        DataLoader<RestaurantTable> loader = new DataLoader<>(
                RestaurantTable.class, validator, repository, RestaurantTable::identity);
        assertEquals(1, loader.load(broken).rejected().size());
        assertEquals(1, loader.load(tempDir.resolve("missing.json")).rejected().size());
    }

    @Test
    void missingPropertyErrorContainsKeyName() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> new AppProperties(new Properties()).path("tables.path"));
        assertTrue(exception.getMessage().contains("tables.path"));
    }
}
