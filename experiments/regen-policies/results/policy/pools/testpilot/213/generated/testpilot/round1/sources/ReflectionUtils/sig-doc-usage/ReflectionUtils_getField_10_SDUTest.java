package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ReflectionUtils_getField_10_SDUTest {

    // Superclass with various fields
    public static class SuperClass {
        private int superPrivate;
        protected String superProtected;
        public static long staticSuper;
    }

    // Subclass that inherits from SuperClass and adds its own fields
    public static class SubClass extends SuperClass {
        private double subPrivate;
        public static int staticSub;
    }

    @Test
    public void testGetField() {
        // ----- Normal (non‑static) fields -----
        // Field declared directly in SubClass
        Field subPrivate = ReflectionUtils.getField(SubClass.class, "subPrivate");
        assertNotNull("subPrivate field should be found", subPrivate);
        assertEquals("subPrivate", subPrivate.getName());
        assertEquals(double.class, subPrivate.getType());

        // Inherited protected field from SuperClass
        Field superProtected = ReflectionUtils.getField(SubClass.class, "superProtected");
        assertNotNull("superProtected field should be found via inheritance", superProtected);
        assertEquals("superProtected", superProtected.getName());
        assertEquals(String.class, superProtected.getType());

        // ----- Static fields should be ignored -----
        Field staticSub = ReflectionUtils.getField(SubClass.class, "staticSub");
        assertNull("Static fields must be ignored", staticSub);

        Field staticSuper = ReflectionUtils.getField(SubClass.class, "staticSuper");
        assertNull("Static fields from superclasses must be ignored", staticSuper);

        // ----- Null argument handling -----
        try {
            ReflectionUtils.getField(null, "any");
            fail("Expected IllegalArgumentException for null class argument");
        } catch (IllegalArgumentException ignored) {
        }

        try {
            ReflectionUtils.getField(SubClass.class, null);
            fail("Expected IllegalArgumentException for null fieldName argument");
        } catch (IllegalArgumentException ignored) {
        }

        // ----- Accessibility check -----
        // The utility should make non‑public fields accessible
        assertTrue("subPrivate should be accessible after retrieval",
                subPrivate.canAccess(new SubClass()) || subPrivate.isAccessible());
        assertTrue("superProtected should be accessible after retrieval",
                superProtected.canAccess(new SubClass()) || superProtected.isAccessible());
    }
}
