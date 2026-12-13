package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public class ReflectionUtils_getAllDeclaredFields_13_SBTest {

    // Superclass with a mix of field modifiers
    static class SuperClass {
        public int superPublic;
        private String superPrivate;
        protected double superProtected;
        static long superStatic;
    }

    // Subclass that adds its own fields
    static class SubClass extends SuperClass {
        public boolean subPublic;
        private char subPrivate;
        static final int subStaticFinal = 42;
    }

    @Test
    public void testGetAllDeclaredFields() {
        // 1️⃣ Retrieve **all** declared fields (including static) from SubClass and its super‑class
        List<Field> allFields = ReflectionUtils.getAllDeclaredFields(SubClass.class, f -> true);
        Set<String> expectedAllNames = new HashSet<>(Arrays.asList(
                "subPublic", "subPrivate", "subStaticFinal",
                "superPublic", "superPrivate", "superProtected", "superStatic"));
        assertEquals("Should contain every declared field from the hierarchy", expectedAllNames.size(), allFields.size());
        Set<String> actualAllNames = allFields.stream()
                .map(Field::getName)
                .collect(Collectors.toSet());
        assertEquals(expectedAllNames, actualAllNames);

        // 2️⃣ Retrieve only **non‑static** fields using a predicate
        Predicate<Field> nonStatic = f -> !Modifier.isStatic(f.getModifiers());
        List<Field> nonStaticFields = ReflectionUtils.getAllDeclaredFields(SubClass.class, nonStatic);
        Set<String> expectedNonStaticNames = new HashSet<>(Arrays.asList(
                "subPublic", "subPrivate",
                "superPublic", "superPrivate", "superProtected"));
        assertEquals("Should contain only non‑static fields", expectedNonStaticNames.size(), nonStaticFields.size());
        Set<String> actualNonStaticNames = nonStaticFields.stream()
                .map(Field::getName)
                .collect(Collectors.toSet());
        assertEquals(expectedNonStaticNames, actualNonStaticNames);

        // 3️⃣ Verify the returned list is **unmodifiable**
        try {
            allFields.add(null);
            fail("Expected UnsupportedOperationException when modifying the returned list");
        } catch (UnsupportedOperationException ignored) {
            // expected
        }

        // 4️⃣ Verify that null arguments are rejected (the exact exception type depends on the internal Convention class)
        try {
            ReflectionUtils.getAllDeclaredFields(null, f -> true);
            fail("Expected an exception for null class argument");
        } catch (Exception ignored) {
            // expected (NullPointerException or IllegalArgumentException)
        }

        try {
            ReflectionUtils.getAllDeclaredFields(SubClass.class, null);
            fail("Expected an exception for null predicate argument");
        } catch (Exception ignored) {
            // expected (NullPointerException or IllegalArgumentException)
        }
    }
}
