package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link ReflectionUtils#getField(Class, String)}.
 */
public class ReflectionUtils_getField_10_SUTest {

    // Simple inheritance hierarchy used for the tests
    static class SuperClass {
        private int superField = 42;
    }

    static class SubClass extends SuperClass {
        public String subField = "hello";
    }

    @Test
    public void testGetField() throws Exception {
        // ----- 1. Retrieve a field declared directly in the class -----
        Field subField = ReflectionUtils.getField(SubClass.class, "subField");
        assertNotNull("Field 'subField' should be found on SubClass", subField);
        assertEquals("subField", subField.getName());
        assertEquals(String.class, subField.getType());

        // Verify we can read/write the field via reflection
        SubClass instance = new SubClass();
        subField.setAccessible(true);
        assertEquals("hello", subField.get(instance));
        subField.set(instance, "world");
        assertEquals("world", subField.get(instance));

        // ----- 2. Retrieve an inherited (private) field from a superclass -----
        Field superField = ReflectionUtils.getField(SubClass.class, "superField");
        assertNotNull("Inherited field 'superField' should be found on SubClass", superField);
        assertEquals("superField", superField.getName());
        assertEquals(int.class, superField.getType());

        // Verify we can read/write the private superclass field via reflection
        superField.setAccessible(true);
        assertEquals(42, superField.getInt(instance));
        superField.setInt(instance, 99);
        assertEquals(99, superField.getInt(instance));

        // ----- 3. Request a non‑existent field -----
        Field missing = ReflectionUtils.getField(SubClass.class, "doesNotExist");
        assertNull("Requesting a non‑existent field should return null", missing);
    }
}
