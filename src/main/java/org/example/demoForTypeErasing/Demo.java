package org.example.demoForTypeErasing;

import java.lang.reflect.Field;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.lang.reflect.WildcardType;

public class Demo {
    public static void main(String[] args) throws Exception {
        for (Field f : Holder.class.getDeclaredFields()) {
            System.out.println("=== field: " + f.getName() + " ===");
            System.out.println("  getType()        = " + f.getType());          // всегда List.class
            Type gt = f.getGenericType();
            System.out.println("  getGenericType() = " + gt + "  (" + gt.getClass().getSimpleName() + ")");
            if (gt instanceof ParameterizedType pt) {
                Type[] argsT = pt.getActualTypeArguments();
                for (int i = 0; i < argsT.length; i++) {
                    Type a = argsT[i];
                    System.out.println("    arg[" + i + "] = " + a + "  (" + a.getClass().getSimpleName() + ")");
                    if (a instanceof WildcardType wt) {
                        System.out.println("      upperBounds = " + java.util.Arrays.toString(wt.getUpperBounds()));
                        System.out.println("      lowerBounds = " + java.util.Arrays.toString(wt.getLowerBounds()));
                    }
                }
            }
        }
    }
}