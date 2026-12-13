package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

public class ReflectionUtils_getDeclaredFields_6_SBTest {

    // -------------------------------------------------------------------------
    // Test fixtures
    // -------------------------------------------------------------------------

    public static class OuterClass {
        public String publicField;
        private int privateField;
        public static long staticField;
        public transient double transientField;

        public OuterClass() {
            this.publicField = "pub";
            this.privateField = 42;
        }

        public class InnerClass {
            public boolean innerPublic;
            private char innerPrivate;

            public InnerClass() {
                this.innerPublic = true;
                this.innerPrivate = 'x';
            }
        }
    }

    // -------------------------------------------------------------------------
    // Tests
    // -------------------------------------------------------------------------

    @Test
    public void testGetDeclaredFields() {
        // ----- Test with the outer class -----
        Collection<Field> outerFields = new ArrayList<>();
        ReflectionUtils.getDeclaredFields(OuterClass.class, outerFields);

        // Expect only the non‑static, non‑transient fields (public and private)
        assertEquals("Outer class should expose exactly 2 fields", 2, outerFields.size());

        List<String> outerNames = outerFields.stream()
                .map(Field::getName)
                .collect(Collectors.toList());

        assertThat("Outer class field names", outerNames,
                Matchers.containsInAnyOrder("publicField", "privateField"));

        // All collected fields must be made accessible (use canAccess for Java 9+ compatibility)
        for (Field f : outerFields) {
            assertTrue("Field '" + f.getName() + "' should be accessible", f.canAccess(null));
        }

        // ----- Test with the inner class (synthetic this$ field must be ignored) -----
        Collection<Field> innerFields = new ArrayList<>();
        ReflectionUtils.getDeclaredFields(OuterClass.InnerClass.class, innerFields);

        // Expect only the two declared fields of the inner class
        assertEquals("Inner class should expose exactly 2 fields", 2, innerFields.size());

        List<String> innerNames = innerFields.stream()
                .map(Field::getName)
                .collect(Collectors.toList());

        assertThat("Inner class field names", innerNames,
                Matchers.containsInAnyOrder("innerPublic", "innerPrivate"));

        // Verify accessibility of inner class fields as well
        for (Field f : innerFields) {
            assertTrue("Inner field '" + f.getName() + "' should be accessible", f.canAccess(null));
        }
    }
}
