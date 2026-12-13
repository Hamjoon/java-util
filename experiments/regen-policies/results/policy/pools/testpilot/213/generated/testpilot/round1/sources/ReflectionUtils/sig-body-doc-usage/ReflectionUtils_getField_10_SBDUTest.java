package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

import static org.junit.Assert.*;

public class ReflectionUtils_getField_10_SBDUTest {

    // Superclass with a non‑static private field
    public static class SuperClass {
        private int superField;
    }

    // Subclass with a protected non‑static field and a private static field
    public static class SubClass extends SuperClass {
        protected String subField;
        private static long staticField;
    }

    @Test
    public void testGetField() {
        // ----- normal (inherited) field -----
        Field superFld = ReflectionUtils.getField(SubClass.class, "superField");
        assertNotNull("Inherited field should be found", superFld);
        assertEquals("superField", superFld.getName());
        assertEquals(SuperClass.class, superFld.getDeclaringClass());
        assertTrue("Non‑public field must be made accessible", superFld.isAccessible());

        // ----- declared (non‑static) field -----
        Field subFld = ReflectionUtils.getField(SubClass.class, "subField");
        assertNotNull("Declared field should be found", subFld);
        assertEquals("subField", subFld.getName());
        assertEquals(SubClass.class, subFld.getDeclaringClass());
        assertTrue("Non‑public field must be made accessible", subFld.isAccessible());

        // ----- static field must be ignored -----
        Field staticFld = ReflectionUtils.getField(SubClass.class, "staticField");
        assertNull("Static fields are excluded", staticFld);

        // ----- caching: subsequent call returns the same Field instance -----
        Field superFldAgain = ReflectionUtils.getField(SubClass.class, "superField");
        assertSame("Cached field instance should be returned", superFld, superFldAgain);

        // ----- null class argument -----
        try {
            ReflectionUtils.getField(null, "any");
            fail("Expected IllegalArgumentException for null class");
        } catch (IllegalArgumentException ignored) {
        }

        // ----- null field name argument -----
        try {
            ReflectionUtils.getField(SubClass.class, null);
            fail("Expected IllegalArgumentException for null field name");
        } catch (IllegalArgumentException ignored) {
        }
    }
}
