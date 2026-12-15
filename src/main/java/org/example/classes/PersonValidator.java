package org.example.classes;

import org.example.generator.Validator;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class PersonValidator implements Validator {

    /** Количество дней с 1900-01-01 до 1910-01-01. */
    private static final long DAYS_1910 = ChronoUnit.DAYS.between(
            LocalDate.of(1900, 1, 1),
            LocalDate.of(1910, 1, 1));

    @Override
    public boolean isValid(Object obj) {
        if (!(obj instanceof Person p)) return false;
        return p.getBirthDaysSince1900() > DAYS_1910;
    }
}
