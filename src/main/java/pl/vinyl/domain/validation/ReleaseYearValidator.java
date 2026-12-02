package pl.vinyl.domain.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.time.LocalDate;
import java.time.Year;

public class ReleaseYearValidator implements ConstraintValidator<ValidReleaseYear, LocalDate> {

    private int minYear;

    @Override
    public void initialize(ValidReleaseYear constraintAnnotation) {
        this.minYear = constraintAnnotation.min();
    }

    @Override
    public boolean isValid(LocalDate value, ConstraintValidatorContext context) {
        if (value == null) {
            return true;
        }
        int year = value.getYear();
        int currentYear = Year.now().getValue();
        return year >= minYear && year <= currentYear;
    }
}