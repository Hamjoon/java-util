package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.List;
import java.util.function.Predicate;

/**
 * Tests for {@link ReflectionUtils#getAllDeclaredFields(Class, Predicate)}.
 */
public class ReflectionUtils_getAllDeclaredFields_12_SDUTest {

    // ----- Test hierarchy ----------------------------------------------------
    static class Base {
        public int basePublic;
        private String basePrivate;
        static long baseStatic;
        transient double baseTransient;
    }

    static class Derived extends Base {
        public long derivedPublic;
        protected boolean derivedProtected;
        private char derivedPrivate;
        static final String derivedStaticFinal = "CONST";
    }

    @Test
    public void testGetAllDeclaredFields() {
        // 1. Verify normal operation with a non‑static filter
        Predicate<Field> nonStatic = f -> !Modifier.isStatic(f.getModifiers());
        List<Field> fields = ReflectionUtils.getAllDeclaredFields(Derived.class, nonStatic);

        // Expected fields (non‑static) in order: subclass fields first, then superclass fields
        String[] expectedNames = {
                "derivedPublic",
                "derivedProtected",
                "derivedPrivate",
                "basePublic",
                "basePrivate",
                "baseTransient"
        };
        assertThat("Number of fields returned", fields, hasSize(expectedNames.length));

        for (int i = 0; i < expectedNames.length; i++) {
            assertEquals("Field order mismatch at index " + i,
                    expectedNames[i],
                    fields.get(i).getName());
        }

        // 2. Verify that the returned list is unmodifiable
        try {
            fields.add(null);
            fail("Returned list should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {
        }

        // 3. Verify that static fields are correctly filtered out
        for (Field f : fields) {
            assertFalse("Static field should have been filtered out: " + f.getName(),
                    Modifier.isStatic(f.getModifiers()));
        }

        // 4. Verify IllegalArgumentException for null class argument
        try {
            ReflectionUtils.getAllDeclaredFields(null, nonStatic);
            fail("Expected IllegalArgumentException for null class");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        // 5. Verify IllegalArgumentException for null predicate argument
        try {
            ReflectionUtils.getAllDeclaredFields(Derived.class, null);
            fail("Expected IllegalArgumentException for null predicate");
        } catch (IllegalArgumentException expected) {
            // expected
        }
    }
}
