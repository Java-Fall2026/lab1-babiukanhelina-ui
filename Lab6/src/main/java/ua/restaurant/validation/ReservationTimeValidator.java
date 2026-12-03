package ua.restaurant.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import ua.restaurant.model.Reservation;

public class ReservationTimeValidator
        implements ConstraintValidator<ValidReservationTime, Reservation> {

    @Override
    public boolean isValid(Reservation value, ConstraintValidatorContext context) {
        if (value == null || value.getStartTime() == null || value.getEndTime() == null) {
            return true;
        }
        return value.getEndTime().isAfter(value.getStartTime());
    }
}
