package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.List;
import java.util.function.Predicate;

/**
 * Tests for {@link ReflectionUtils#getDeclaredFields(Class, java.util.function.Predicate)}.
 */
public class ReflectionUtils_getDeclaredFields_10_SBDTest {

    // Sample class with a variety of fields
    private static class Sample {
        public int publicField;
        private String privateField;
        protected boolean protectedField;
        static double staticField;
    }

    @Test
    public void testGetDeclaredFields() {
        // ------------------------------------------------------------
        // 1. Basic filtering – exclude static fields
        // ------------------------------------------------------------
        Predicate<Field> nonStatic = f -> !Modifier.isStatic(f.getModifiers());

        List<Field> fields = ReflectionUtils.getDeclaredFields(Sample.class, nonStatic);
        // Expect three non‑static fields
        assertEquals("Should return exactly three fields", 3, fields.size());

        // Verify that the expected field names are present (order is not guaranteed)
        assertThat(fields, Matchers.containsInAnyOrder(
                Matchers.hasProperty("name", Matchers.is("publicField")),
                Matchers.hasProperty("name", Matchers.is("privateField")),
                Matchers.hasProperty("name", Matchers.is("protectedField"))
        ));

        // ------------------------------------------------------------
        // 2. Non‑public fields should be made accessible
        // ------------------------------------------------------------
        Field privateField = fields.stream()
                .filter(f -> f.getName().equals("privateField"))
                .findFirst()
                .orElseThrow(() -> new AssertionError("privateField not found"));
        // In JDK 9+ isAccessible() is deprecated but still works for this test
        assertTrue("privateField should be accessible", privateField.isAccessible());

        // ------------------------------------------------------------
        // 3. Returned list must be unmodifiable
        // ------------------------------------------------------------
        try {
            fields.add(null);
            fail("Expected UnsupportedOperationException when modifying the returned list");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // ------------------------------------------------------------
        // 4. Caching – same predicate instance should yield the same list object
        // ------------------------------------------------------------
        List<Field> fieldsAgain = ReflectionUtils.getDeclaredFields(Sample.class, nonStatic);
        assertSame("Cached result should be the same instance", fields, fieldsAgain);

        // ------------------------------------------------------------
        // 5. Illegal arguments – null class or null predicate
        // ------------------------------------------------------------
        try {
            ReflectionUtils.getDeclaredFields(null, nonStatic);
            fail("Expected IllegalArgumentException for null class");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        try {
            // Cast null to Predicate<Field> to disambiguate the overloaded method
            ReflectionUtils.getDeclaredFields(Sample.class, (Predicate<Field>) null);
            fail("Expected IllegalArgumentException for null predicate");
        } catch (IllegalArgumentException expected) {
            // expected
        }
    }
}
