package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

import static org.junit.Assert.*;

public class ReflectionUtils_getField_9_SBDTest {

    // Superclass with a private field
    static class SuperClass {
        private String superField;
    }

    // Subclass with a protected field and a static field
    static class SubClass extends SuperClass {
        protected int subField;
        static double staticField;
    }

    @Test
    public void testGetField() {
        // ----- Normal field lookup (including inheritance) -----
        Field superField = ReflectionUtils.getField(SubClass.class, "superField");
        assertNotNull("Field from superclass should be found", superField);
        assertEquals("superField", superField.getName());
        // The utility should make the field accessible
        assertTrue("Field should be made accessible", superField.isAccessible());
        // It must not be static
        assertFalse("Field must not be static", Modifier.isStatic(superField.getModifiers()));

        // ----- Static field must be ignored -----
        Field staticFld = ReflectionUtils.getField(SubClass.class, "staticField");
        assertNull("Static fields are excluded from the search", staticFld);

        // ----- Caching behavior: subsequent call returns same Field instance -----
        Field superFieldAgain = ReflectionUtils.getField(SubClass.class, "superField");
        assertSame("Cached field instance should be returned on second call", superField, superFieldAgain);

        // ----- IllegalArgumentException for null class -----
        try {
            ReflectionUtils.getField(null, "any");
            fail("Expected IllegalArgumentException when class argument is null");
        } catch (IllegalArgumentException ignored) {
            // expected
        }

        // ----- IllegalArgumentException for null field name -----
        try {
            ReflectionUtils.getField(SubClass.class, null);
            fail("Expected IllegalArgumentException when fieldName argument is null");
        } catch (IllegalArgumentException ignored) {
            // expected
        }
    }
}
