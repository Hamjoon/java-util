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

/**
 * Test for {@link ReflectionUtils#getDeclaredFields(Class, Collection)}.
 */
public class ReflectionUtils_getDeclaredFields_6_SBDTest {

    // Dummy MetaClass to emulate Groovy's MetaClass type
    // (the real Groovy class is not on the classpath during the test)
    // The fully‑qualified name must be groovy.lang.MetaClass.
    // Placing it in its own package satisfies the type check in the utility method.
    // No other behaviour is required.
    // -------------------------------------------------
    // File: src/test/java/groovy/lang/MetaClass.java
    // -------------------------------------------------
    // package groovy.lang;
    // public class MetaClass {}
    // -------------------------------------------------
    // The above class is compiled together with this test suite.

    // Test class containing a variety of fields to exercise the filter logic.
    static class TestClass {
        public int publicField;
        protected String protectedField;
        private double privateField;
        static long staticField;
        transient boolean transientField;
        Object this$inner; // synthetic field for inner class reference
        groovy.lang.MetaClass metaClass; // should be ignored by the utility
    }

    @Test
    public void testGetDeclaredFields() {
        Collection<Field> fields = new ArrayList<>();
        ReflectionUtils.getDeclaredFields(TestClass.class, fields);

        // Expected field names that should be present
        List<String> expectedNames = List.of("publicField", "protectedField", "privateField");

        // Verify the collection size matches the expected number of fields
        assertEquals("Unexpected number of fields returned", expectedNames.size(), fields.size());

        // Extract the field names from the result for easier assertion
        List<String> actualNames = new ArrayList<>();
        for (Field f : fields) {
            actualNames.add(f.getName());
        }

        // Assert that the returned field names match the expected set, order independent
        assertThat(actualNames, Matchers.containsInAnyOrder(expectedNames.toArray()));

        // Additional sanity checks:
        // - Ensure none of the returned fields are static or transient
        for (Field f : fields) {
            int mods = f.getModifiers();
            assertFalse("Static field should not be returned: " + f.getName(), java.lang.reflect.Modifier.isStatic(mods));
            assertFalse("Transient field should not be returned: " + f.getName(), java.lang.reflect.Modifier.isTransient(mods));
        }

        // - Ensure the special fields are not present
        assertFalse("Field named this$inner should be filtered out", actualNames.contains("this$inner"));
        assertFalse("Groovy metaClass field should be filtered out", actualNames.contains("metaClass"));
    }
}
