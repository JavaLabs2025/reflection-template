package org.example.classes;

import org.example.generator.Generatable;


public class Person {
    private final String name;
    private final int birthDaysSince1900;   // количество дней с 1900 года

    @Generatable(validator = PersonValidator.class)
    public Person(String name, int birthDaysSince1900) {
        this.name = name;
        this.birthDaysSince1900 = birthDaysSince1900;
    }

    public String getName() { return name; }
    public int getBirthDaysSince1900() { return birthDaysSince1900; }
}
