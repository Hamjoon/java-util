package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ReflectionUtils_getField_9_SDTest {

    // Simple class hierarchy for testing
    static class Base {
        private String baseField = "base";
        static int staticField = 42;
    }

    static class Sub extends Base {
        protected int subField;
    }

    @Test
    public void testGetField() throws Exception {
        // 1. Retrieve a private field declared in a superclass – should be found,
        //    non‑static, and made accessible.
        Field baseField = ReflectionUtils.getField(Sub.class, "baseField");
        assertNotNull("Field 'baseField' should be found", baseField);
        assertEquals("baseField", baseField.getName());
        assertEquals(Base.class, baseField.getDeclaringClass());
        // ReflectionUtils is expected to call setAccessible(true)
        assertTrue("Field should be accessible", baseField.isAccessible());

        // 2. Attempt to retrieve a static field – should be ignored and return null.
        Field staticFld = ReflectionUtils.getField(Sub.class, "staticField");
        assertNull("Static fields must be ignored", staticFld);

        // 3. Attempt to retrieve a non‑existent field – should return null.
        Field missing = ReflectionUtils.getField(Sub.class, "doesNotExist");
        assertNull("Non‑existent field should return null", missing);

        // 4. Verify that illegal arguments throw IllegalArgumentException.
        try {
            ReflectionUtils.getField(null, "any");
            fail("Expected IllegalArgumentException for null class");
        } catch (IllegalArgumentException ignored) {
        }

        try {
            ReflectionUtils.getField(Sub.class, null);
            fail("Expected IllegalArgumentException for null field name");
        } catch (IllegalArgumentException ignored) {
        }
    }
}
