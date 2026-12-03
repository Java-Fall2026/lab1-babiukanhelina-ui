package ua.restaurant.model;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record RestaurantTable(
        @Min(value = 1, message = "Номер столика має бути не меншим за 1")
        @Max(value = 200, message = "Номер столика не може перевищувати 200")
        int tableNumber,
        @Positive(message = "Місткість має бути додатною")
        @Max(value = 20, message = "Місткість не може перевищувати 20")
        int capacity,
        @NotNull(message = "Необхідно вказати зону ресторану")
        TableZone zone) {
    public String identity() {
        return Integer.toString(tableNumber);
    }
}
