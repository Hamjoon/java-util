package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Collection;
import java.util.Set;
import java.util.HashSet;
import java.util.Arrays;
import java.util.stream.Collectors;

/**
 * Tests for {@link ReflectionUtils#getDeepDeclaredFields(Class)}.
 */
public class ReflectionUtils_getDeepDeclaredFields_5_SDTest {

    // ----- Test hierarchy ----------------------------------------------------
    static class Base {
        public int basePublic;
        private String basePrivate;
        static int baseStatic;
        transient long baseTransient;
    }

    static class Derived extends Base {
        protected double derivedProtected;
        private boolean derivedPrivate;
        static final String DERIVED_STATIC = "x";
        transient int derivedTransient;
    }

    // ----- Non‑static inner class to verify synthetic field exclusion ----------
    class Outer {
        class Inner {
            int innerField;
        }
    }

    @Test
    public void testGetDeepDeclaredFields() {
        // 1. Verify fields from a class hierarchy (static / transient excluded)
        Collection<Field> derivedFields = ReflectionUtils.getDeepDeclaredFields(Derived.class);
        Set<String> derivedNames = derivedFields.stream()
                                                .map(Field::getName)
                                                .collect(Collectors.toSet());

        // Expected non‑static, non‑transient fields from Base and Derived
        Set<String> expected = new HashSet<>(Arrays.asList(
                "basePublic",
                "basePrivate",
                "derivedProtected",
                "derivedPrivate"
        ));

        assertEquals("Unexpected number of fields returned for Derived", expected.size(), derivedNames.size());
        assertTrue("Missing expected fields", derivedNames.containsAll(expected));

        // Ensure static / transient fields are not present
        assertFalse("Static field should be excluded", derivedNames.contains("baseStatic"));
        assertFalse("Transient field should be excluded", derivedNames.contains("baseTransient"));
        assertFalse("Static field should be excluded", derivedNames.contains("DERIVED_STATIC"));
        assertFalse("Transient field should be excluded", derivedNames.contains("derivedTransient"));

        // 2. Verify caching – the same collection instance should be returned on subsequent calls
        Collection<Field> derivedFieldsAgain = ReflectionUtils.getDeepDeclaredFields(Derived.class);
        assertSame("Result should be cached and identical on subsequent calls", derivedFields, derivedFieldsAgain);

        // 3. Verify that synthetic fields (e.g., this$0) are not returned for a non‑static inner class
        Collection<Field> innerFields = ReflectionUtils.getDeepDeclaredFields(Outer.Inner.class);
        Set<String> innerNames = innerFields.stream()
                                            .map(Field::getName)
                                            .collect(Collectors.toSet());

        assertEquals("Inner class should expose exactly one declared field", 1, innerNames.size());
        assertTrue("Declared field of Inner class missing", innerNames.contains("innerField"));
        // Synthetic fields start with "this$" – ensure none are present
        assertTrue("Synthetic fields should be excluded",
                innerNames.stream().noneMatch(name -> name.startsWith("this$")));
    }
}
