package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class ReflectionUtils_getField_9_STest {

    // Simple hierarchy to exercise inherited and private fields
    static class Base {
        private String baseField = "base";
    }

    static class Derived extends Base {
        protected int derivedField = 42;
    }

    @Test
    public void testGetField() {
        // 1. Retrieve a private field declared in a superclass
        Field baseField = ReflectionUtils.getField(Derived.class, "baseField");
        assertNotNull("Field 'baseField' should be found in superclass", baseField);
        assertEquals("baseField", baseField.getName());
        assertEquals(Base.class, baseField.getDeclaringClass());

        // 2. Retrieve a protected field declared in the class itself
        Field derivedField = ReflectionUtils.getField(Derived.class, "derivedField");
        assertNotNull("Field 'derivedField' should be found in the class", derivedField);
        assertEquals("derivedField", derivedField.getName());
        assertEquals(Derived.class, derivedField.getDeclaringClass());

        // 3. Attempt to retrieve a non‑existent field – should return null
        Field missing = ReflectionUtils.getField(Derived.class, "nonExistent");
        assertNull("Non‑existent field should result in null", missing);
    }
}
