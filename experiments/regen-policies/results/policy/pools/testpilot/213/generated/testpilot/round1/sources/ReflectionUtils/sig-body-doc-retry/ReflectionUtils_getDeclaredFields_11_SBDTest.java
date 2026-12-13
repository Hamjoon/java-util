package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.List;
import java.util.function.Predicate;

/**
 * Tests for {@link ReflectionUtils#getDeclaredFields(Class, java.util.function.Predicate)}.
 */
public class ReflectionUtils_getDeclaredFields_11_SBDTest {

    // Sample class with a mix of fields to exercise filtering, accessibility and caching.
    private static class Sample {
        public int pub;                 // non‑static, public
        private String priv;            // non‑static, private
        public static int staticPub;    // static, should be filtered out
        protected double prot;          // non‑static, protected
    }

    @Test
    public void testGetDeclaredFields() {
        // Predicate that excludes static fields.
        Predicate<Field> nonStatic = f -> !Modifier.isStatic(f.getModifiers());

        // First call – should compute and cache the result.
        List<Field> first = ReflectionUtils.getDeclaredFields(Sample.class, nonStatic);
        // Second call – should retrieve the same cached list instance.
        List<Field> second = ReflectionUtils.getDeclaredFields(Sample.class, nonStatic);

        // ---- Basic size / content checks ----
        assertEquals("Only non‑static fields should be returned", 3, first.size());

        // Verify that the expected field names are present.
        assertTrue(first.stream().anyMatch(f -> f.getName().equals("pub")));
        assertTrue(first.stream().anyMatch(f -> f.getName().equals("priv")));
        assertTrue(first.stream().anyMatch(f -> f.getName().equals("prot")));

        // ---- Accessibility check ----
        // All returned fields should have been made accessible by ReflectionUtils.
        for (Field f : first) {
            assertTrue("Field " + f.getName() + " should be accessible", f.isAccessible());
        }

        // ---- Unmodifiable list check ----
        try {
            first.add(first.get(0));
            fail("Returned list should be unmodifiable");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // ---- Caching check ----
        assertSame("Subsequent calls with same class and filter must return cached list",
                first, second);

        // ---- Null argument checks ----
        try {
            ReflectionUtils.getDeclaredFields(null, nonStatic);
            fail("Expected IllegalArgumentException for null class");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        try {
            // Cast null to Predicate<Field> to disambiguate the overloaded method.
            ReflectionUtils.getDeclaredFields(Sample.class, (Predicate<Field>) null);
            fail("Expected IllegalArgumentException for null predicate");
        } catch (IllegalArgumentException expected) {
            // expected
        }
    }
}
