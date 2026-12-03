package ua.restaurant.io;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import ua.restaurant.model.RestaurantOrder;
import ua.restaurant.model.RestaurantTable;
import ua.restaurant.model.TableZone;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class FileStorageTest {
    @TempDir Path tempDir;

    @Test
    void jsonRoundTripPreservesTables() throws Exception {
        FileStorage<RestaurantTable> storage = new FileStorage<>(RestaurantTable.class);
        List<RestaurantTable> input = List.of(
                new RestaurantTable(1, 4, TableZone.VIP),
                new RestaurantTable(2, 6, TableZone.TERRACE));
        Path file = tempDir.resolve("tables.json");
        storage.save(file, input);
        assertEquals(input, storage.load(file));
    }

    @Test
    void yamlRoundTripPreservesOrders() throws Exception {
        FileStorage<RestaurantOrder> storage = new FileStorage<>(RestaurantOrder.class);
        List<RestaurantOrder> input = List.of(
                new RestaurantOrder("ORD-101", LocalDate.of(2026, 11, 20), 500, 50));
        Path file = tempDir.resolve("orders.yaml");
        storage.save(file, input);
        assertEquals(input, storage.load(file));
    }

    @Test
    void datesUseIsoFormat() throws Exception {
        FileStorage<RestaurantOrder> storage = new FileStorage<>(RestaurantOrder.class);
        Path file = tempDir.resolve("date.json");
        storage.save(file, List.of(new RestaurantOrder(
                "ORD-102", LocalDate.of(2026, 11, 21), 100, 0)));
        assertTrue(java.nio.file.Files.readString(file).contains("2026-11-21"));
    }

    @Test
    void unknownExtensionIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> DataFormat.fromPath(Path.of("data.csv")));
    }

    @Test
    void ymlExtensionIsSupported() {
        assertEquals(DataFormat.YAML, DataFormat.fromPath(Path.of("records.yml")));
    }
}
