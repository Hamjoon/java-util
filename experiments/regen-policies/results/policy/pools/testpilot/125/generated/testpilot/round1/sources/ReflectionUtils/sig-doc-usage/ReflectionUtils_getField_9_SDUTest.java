package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

import static org.junit.Assert.*;

public class ReflectionUtils_getField_9_SDUTest {

    // Superclass with a private instance field and a static field
    static class Super {
        private int superField = 42;
        static String staticField = "STATIC";
    }

    // Subclass that inherits from Super and adds its own protected field
    static class Sub extends Super {
        protected String subField = "sub";
    }

    @Test
    public void testGetField() {
        // ----- Normal instance field from superclass -----
        Field f1 = ReflectionUtils.getField(Sub.class, "superField");
        assertNotNull("Field should be found in superclass", f1);
        assertEquals("superField", f1.getName());
        assertEquals(Super.class, f1.getDeclaringClass());
        // ReflectionUtils should have made the field accessible
        assertTrue("Field should be accessible", f1.isAccessible());

        // ----- Caching: second lookup returns the same Field instance -----
        Field f2 = ReflectionUtils.getField(Sub.class, "superField");
        assertSame("Cached field instance should be returned", f1, f2);

        // ----- Static fields must be ignored -----
        Field staticF = ReflectionUtils.getField(Sub.class, "staticField");
        assertNull("Static fields are excluded from the search", staticF);

        // ----- Non‑existent field returns null -----
        Field missing = ReflectionUtils.getField(Sub.class, "doesNotExist");
        assertNull("Missing field should return null", missing);

        // ----- IllegalArgumentException for null arguments -----
        try {
            ReflectionUtils.getField(null, "any");
            fail("Expected IllegalArgumentException when class argument is null");
        } catch (IllegalArgumentException ignored) {
        }

        try {
            ReflectionUtils.getField(Sub.class, null);
            fail("Expected IllegalArgumentException when fieldName argument is null");
        } catch (IllegalArgumentException ignored) {
        }
    }
}
