package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class ReflectionUtils_getField_9_SUTest {

    // Simple class hierarchy to exercise field lookup
    static class SuperClass {
        private String superField;
    }

    static class SubClass extends SuperClass {
        private int subField;
    }

    @Test
    public void testGetField() {
        // --- direct field declared in the class itself ---
        Field sub = ReflectionUtils.getField(SubClass.class, "subField");
        assertNotNull("Field 'subField' should be found on SubClass", sub);
        assertEquals("subField", sub.getName());
        // verify the field belongs to SubClass
        assertEquals(SubClass.class, sub.getDeclaringClass());

        // --- inherited private field from a superclass ---
        Field sup = ReflectionUtils.getField(SubClass.class, "superField");
        assertNotNull("Inherited field 'superField' should be found on SubClass", sup);
        assertEquals("superField", sup.getName());
        // verify the field belongs to SuperClass
        assertEquals(SuperClass.class, sup.getDeclaringClass());

        // --- non‑existent field should result in null (per ReflectionUtils contract) ---
        Field missing = ReflectionUtils.getField(SubClass.class, "doesNotExist");
        assertNull("Requesting a non‑existent field should return null", missing);
    }
}
