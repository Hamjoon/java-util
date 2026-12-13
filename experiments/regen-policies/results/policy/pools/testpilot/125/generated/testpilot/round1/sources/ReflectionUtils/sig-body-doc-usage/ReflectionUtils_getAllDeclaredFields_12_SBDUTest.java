package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import static org.junit.Assert.*;

public class ReflectionUtils_getAllDeclaredFields_12_SBDUTest {

    // ----- test hierarchy -------------------------------------------------
    static class Base {
        public int a;                     // non‑static
        private static String b;         // static – should be filtered out
        protected double c;              // non‑static
    }

    static class Sub extends Base {
        public long d;                    // non‑static
        private char e;                  // non‑static
    }

    @Test
    public void testGetAllDeclaredFields() {
        // Predicate that excludes static fields
        Predicate<Field> nonStatic = f -> !Modifier.isStatic(f.getModifiers());

        // Retrieve fields from Sub (including inherited) respecting the predicate
        List<Field> fields = ReflectionUtils.getAllDeclaredFields(Sub.class, nonStatic);

        // Extract field names to verify order and content
        List<String> fieldNames = fields.stream()
                                        .map(Field::getName)
                                        .collect(Collectors.toList());

        // Expected order: subclass fields first, then superclass fields,
        // with static field 'b' omitted.
        List<String> expected = Arrays.asList("d", "e", "a", "c");
        assertEquals("Field list does not match expected order or content", expected, fieldNames);

        // ---- verify IllegalArgumentException for null arguments ----
        try {
            ReflectionUtils.getAllDeclaredFields(null, nonStatic);
            fail("Expected IllegalArgumentException when class argument is null");
        } catch (IllegalArgumentException ignored) {
        }

        try {
            ReflectionUtils.getAllDeclaredFields(Sub.class, null);
            fail("Expected IllegalArgumentException when predicate argument is null");
        } catch (IllegalArgumentException ignored) {
        }
    }
}
