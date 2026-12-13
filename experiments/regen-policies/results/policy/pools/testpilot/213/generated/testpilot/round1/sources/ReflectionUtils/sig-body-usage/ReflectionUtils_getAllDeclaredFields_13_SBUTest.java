package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.List;
import java.util.function.Predicate;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ReflectionUtils_getAllDeclaredFields_13_SBUTest {

    // Simple inheritance hierarchy for testing
    static class Base {
        private int baseField;
        protected static String staticBase = "base";
        public double publicBase;
    }

    static class Derived extends Base {
        private long derivedField;
        static int staticDerived = 42;
        public boolean publicDerived;
    }

    @Test
    public void testGetAllDeclaredFields() {
        // Predicate that filters out static fields
        Predicate<Field> nonStatic = f -> !java.lang.reflect.Modifier.isStatic(f.getModifiers());

        // 1. Verify that inherited, non‑static fields are returned
        List<Field> fields = ReflectionUtils.getAllDeclaredFields(Derived.class, nonStatic);
        assertNotNull("Result list must not be null", fields);
        // collect field names for easier assertions
        List<String> names = fields.stream().map(Field::getName).toList();

        // Expected non‑static fields from Base and Derived
        assertThat(names, containsInAnyOrder(
                "baseField",      // from Base
                "publicBase",     // from Base
                "derivedField",   // from Derived
                "publicDerived"   // from Derived
        ));

        // Ensure static fields are NOT present
        assertFalse("Static field 'staticBase' should be filtered out", names.contains("staticBase"));
        assertFalse("Static field 'staticDerived' should be filtered out", names.contains("staticDerived"));

        // 2. Verify the returned list is unmodifiable
        try {
            fields.add(null);
            fail("Expected UnsupportedOperationException when modifying the returned list");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }

        // 3. Verify null class argument results in an exception
        try {
            ReflectionUtils.getAllDeclaredFields(null, nonStatic);
            fail("Expected an exception when class argument is null");
        } catch (RuntimeException e) {
            // Convention.throwIfNull typically throws IllegalArgumentException or NullPointerException;
            // any RuntimeException is acceptable for this test.
        }

        // 4. Verify null predicate argument results in an exception
        try {
            ReflectionUtils.getAllDeclaredFields(Derived.class, null);
            fail("Expected an exception when predicate argument is null");
        } catch (RuntimeException e) {
            // Expected
        }
    }
}
