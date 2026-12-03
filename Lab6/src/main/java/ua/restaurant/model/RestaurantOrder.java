package ua.restaurant.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import ua.restaurant.validation.ValidDiscount;
import java.time.LocalDate;

@ValidDiscount
public record RestaurantOrder(
        @NotBlank(message = "Номер замовлення не може бути порожнім")
        @Size(min = 4, max = 20, message = "Номер замовлення має містити від 4 до 20 символів")
        @Pattern(regexp = "[A-Z0-9-]+", message = "Номер замовлення може містити лише великі латинські літери, цифри та дефіс")
        String orderId,
        @NotNull(message = "Необхідно вказати дату замовлення")
        @PastOrPresent(message = "Дата замовлення не може бути в майбутньому")
        LocalDate reservationDate,
        @DecimalMin(value = "0.01", message = "Сума замовлення має бути більшою за нуль")
        double totalAmount,
        @DecimalMin(value = "0.0", message = "Знижка не може бути від’ємною")
        double discountAmount) {
    @JsonCreator
    public RestaurantOrder(@JsonProperty("orderId") String orderId,
                           @JsonProperty("reservationDate") LocalDate reservationDate,
                           @JsonProperty("totalAmount") double totalAmount,
                           @JsonProperty("discountAmount") double discountAmount) {
        this.orderId = orderId;
        this.reservationDate = reservationDate;
        this.totalAmount = totalAmount;
        this.discountAmount = discountAmount;
    }
    public String identity() { return orderId == null ? "" : orderId; }
}
