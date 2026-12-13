package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import static org.junit.Assert.*;

public class ReflectionUtils_getDeclaredFields_4_SDTest {

    // Superclass with fields that should NOT be returned for the subclass
    static class SuperClass {
        protected int superField;
        private static String staticSuperField;
    }

    // Subclass that declares its own fields
    static class SubClass extends SuperClass {
        private int subField;
        public String publicField;
        static final double staticField = 3.14;
    }

    @Test
    public void testGetDeclaredFields() {
        // Exercise the method under test
        List<Field> fields = ReflectionUtils.getDeclaredFields(SubClass.class);

        // Verify the result is not null and contains exactly the non‑static fields declared in SubClass
        assertNotNull("Returned field list should not be null", fields);
        assertEquals("SubClass should have exactly 2 declared non‑static fields", 2, fields.size());

        // Collect the field names for easier assertions
        Set<String> fieldNames = fields.stream()
                                       .map(Field::getName)
                                       .collect(Collectors.toSet());

        // Expected field names declared directly in SubClass (non‑static only)
        assertTrue("Should contain 'subField'", fieldNames.contains("subField"));
        assertTrue("Should contain 'publicField'", fieldNames.contains("publicField"));

        // Ensure inherited fields are NOT present
        assertFalse("Should NOT contain inherited 'superField'", fieldNames.contains("superField"));
        assertFalse("Should NOT contain inherited 'staticSuperField'", fieldNames.contains("staticSuperField"));

        // static fields are intentionally omitted by ReflectionUtils.getDeclaredFields
        assertFalse("Should NOT contain static field 'staticField'", fieldNames.contains("staticField"));
    }
}
