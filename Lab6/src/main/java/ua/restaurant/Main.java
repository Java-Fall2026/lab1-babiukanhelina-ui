package ua.restaurant;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.restaurant.io.AppProperties;
import ua.restaurant.io.DataLoader;
import ua.restaurant.io.FileStorage;
import ua.restaurant.io.LoadResult;
import ua.restaurant.model.RestaurantOrder;
import ua.restaurant.model.RestaurantTable;
import ua.restaurant.repository.EntityRepository;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.util.List;
import java.util.Properties;

public final class Main {
    private static final Logger LOGGER = LoggerFactory.getLogger(Main.class);
    private Main() { }
    public static void main(String[] args) throws IOException {
        Properties properties = new Properties();
        try (InputStream input = Main.class.getResourceAsStream("/app.properties")) {
            if (input == null) throw new IOException("Missing resource: app.properties");
            properties.load(input);
        }
        Path tablesPath = configuredPath(properties, "tables.path");
        Path ordersPath = configuredPath(properties, "orders.path");
        Path brokenPath = configuredPath(properties, "broken.path");
        Path savedPath = configuredPath(properties, "saved.path");
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            Validator validator = factory.getValidator();
            EntityRepository<RestaurantTable> tables = new EntityRepository<>(RestaurantTable::identity);
            EntityRepository<RestaurantOrder> orders = new EntityRepository<>(RestaurantOrder::identity);
            LoadResult tableResult = new DataLoader<>(RestaurantTable.class, validator, tables,
                    RestaurantTable::identity).load(tablesPath);
            LoadResult orderResult = new DataLoader<>(RestaurantOrder.class, validator, orders,
                    RestaurantOrder::identity).load(ordersPath);
            printSummary("Столики", tableResult);
            printSummary("Замовлення", orderResult);
            new DataLoader<>(RestaurantTable.class, validator, tables,
                    RestaurantTable::identity).load(brokenPath);
            orders.add(new RestaurantOrder("ORD-DEMO", java.time.LocalDate.now(), 450.00, 25.00));
            System.out.println("До репозиторію додано демонстраційне замовлення ORD-DEMO.");
            FileStorage<RestaurantOrder> storage = new FileStorage<>(RestaurantOrder.class);
            storage.save(savedPath, orders.findAll());
            List<RestaurantOrder> restored = storage.load(savedPath);
            System.out.println("Порівняння після збереження та повторного завантаження: "
                    + orders.findAll().equals(restored));
        }
    }
    private static Path configuredPath(Properties properties, String key) {
        return new AppProperties(properties).path(key);
    }
    private static void printSummary(String label, LoadResult result) {
        System.out.printf("%s: прочитано %d, додано %d, відхилено %d%n",
                label, result.readCount(), result.addedCount(), result.rejected().size());
        result.rejected().forEach(item -> System.out.printf("Запис %d, поле %s: %s%n",
                item.recordNumber(), item.field(), item.message()));
    }
}
