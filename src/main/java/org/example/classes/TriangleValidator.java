package org.example.classes;

import org.example.generator.Validator;

public class TriangleValidator implements Validator {
    @Override
    public boolean isValid(Object obj) {
        if (!(obj instanceof Triangle t)) return false;
        double a = t.getSideA(), b = t.getSideB(), c = t.getSideC();
        return a > 0 && b > 0 && c > 0
                && a + b > c && a + c > b && b + c > a;
    }
}
