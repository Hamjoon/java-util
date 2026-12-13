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

    // Test class containing a variety of fields to exercise the filter logic.
    static class TestClass {
        public int publicField;
        protected String protectedField;
        private double privateField;
        static long staticField;
        transient boolean transientField;
        Object this$inner; // synthetic field for inner class reference
        Object metaClass; // should be ignored by the utility (type does not matter)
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
            assertFalse("Static field should not be returned: " + f.getName(),
                    java.lang.reflect.Modifier.isStatic(mods));
            assertFalse("Transient field should not be returned: " + f.getName(),
                    java.lang.reflect.Modifier.isTransient(mods));
        }

        // - Ensure the special fields are not present
        assertFalse("Field named this$inner should be filtered out", actualNames.contains("this$inner"));
        assertFalse("Groovy metaClass field should be filtered out", actualNames.contains("metaClass"));
    }
}
