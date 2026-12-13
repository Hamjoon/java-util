package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class ReflectionUtils_getField_10_STest {

    // Simple hierarchy to exercise field lookup across super‑classes and visibility levels
    static class SuperClass {
        private int superField = 42;
    }

    static class SubClass extends SuperClass {
        protected String subField = "hello";
    }

    @Test
    public void testGetField() {
        // 1. Retrieve a private field declared in a super‑class
        Field superFld = ReflectionUtils.getField(SubClass.class, "superField");
        assertNotNull("Field 'superField' should be found in the hierarchy", superFld);
        assertEquals("superField", superFld.getName());
        // The utility is expected to make the field accessible; verify that we can read its value
        SubClass instance = new SubClass();
        try {
            Object value = superFld.get(instance);
            assertEquals("Value of 'superField' should be 42", 42, value);
        } catch (IllegalAccessException e) {
            fail("Field should be accessible after ReflectionUtils#getField: " + e);
        }

        // 2. Retrieve a protected field declared directly in the class
        Field subFld = ReflectionUtils.getField(SubClass.class, "subField");
        assertNotNull("Field 'subField' should be found directly on SubClass", subFld);
        assertEquals("subField", subFld.getName());
        try {
            Object value = subFld.get(instance);
            assertEquals("Value of 'subField' should be 'hello'", "hello", value);
        } catch (IllegalAccessException e) {
            fail("Field should be accessible after ReflectionUtils#getField: " + e);
        }

        // 3. Attempt to retrieve a non‑existent field – the contract is to return null
        Field missing = ReflectionUtils.getField(SubClass.class, "doesNotExist");
        assertNull("Non‑existent field should result in null", missing);
    }
}
