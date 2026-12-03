package ua.restaurant.validation;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import ua.restaurant.model.RestaurantOrder;
import ua.restaurant.model.RestaurantTable;
import ua.restaurant.model.TableZone;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

class ValidationTest {
    private static Validator validator;
    private static jakarta.validation.ValidatorFactory factory;

    @BeforeAll
    static void setUp() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void tearDown() { factory.close(); }

    @Test
    void tableNumberMustBePositive() {
        assertFalse(validator.validate(new RestaurantTable(0, 4, TableZone.VIP)).isEmpty());
    }

    @Test
    void tableCapacityMustNotExceedLimit() {
        assertFalse(validator.validate(new RestaurantTable(1, 21, TableZone.VIP)).isEmpty());
    }

    @Test
    void tableZoneMustNotBeNull() {
        assertFalse(validator.validate(new RestaurantTable(1, 4, null)).isEmpty());
    }

    @Test
    void orderIdMustMatchPattern() {
        assertFalse(validator.validate(new RestaurantOrder("bad!", LocalDate.now(), 100, 0)).isEmpty());
    }

    @Test
    void discountMustNotExceedTotalAmount() {
        RestaurantOrder order = new RestaurantOrder(
                "ORD-200", LocalDate.now(), 100, 150);
        assertTrue(validator.validate(order).stream()
                .anyMatch(v -> v.getMessage().contains("Знижка не може перевищувати")));
    }
}
