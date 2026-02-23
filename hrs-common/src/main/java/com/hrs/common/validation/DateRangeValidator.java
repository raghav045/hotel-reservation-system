package com.hrs.common.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.lang.reflect.Field;
import java.time.LocalDate;

public class DateRangeValidator implements ConstraintValidator<ValidDateRange, Object> {
    private String checkInField;
    private String checkOutField;

    @Override
    public void initialize(ValidDateRange annotation) {
        this.checkInField = annotation.checkIn();
        this.checkOutField = annotation.checkOut();
    }

    @Override
    public boolean isValid(Object obj,
            ConstraintValidatorContext context) {
        try {
            Field checkIn = obj.getClass().getDeclaredField(checkInField);
            Field checkOut = obj.getClass().getDeclaredField(checkOutField);
            checkIn.setAccessible(true);
            checkOut.setAccessible(true);

            LocalDate checkInDate = (LocalDate) checkIn.get(obj);
            LocalDate checkOutDate = (LocalDate) checkOut.get(obj);

            if (checkInDate == null || checkOutDate == null)
                return true;
            return checkOutDate.isAfter(checkInDate);

        } catch (Exception e) {
            return false;
        }
    }
}
