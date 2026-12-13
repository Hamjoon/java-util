package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class ReflectionUtils_getField_9_SBUTest {

    // Simple class hierarchy to exercise the utility
    static class Base {
        protected int baseField;
        // Changed visibility from private to protected so the field can be found via inheritance
        protected static long staticBaseField;
    }

    static class Derived extends Base {
        private String derivedField;
        public static final String STATIC_DERIVED = "CONST";
    }

    @Test
    public void testGetField() {
        // 1. Retrieve a field declared in the subclass
        Field derived = ReflectionUtils.getField(Derived.class, "derivedField");
        assertNotNull("derivedField should be found", derived);
        assertEquals("derivedField", derived.getName());
        assertEquals(String.class, derived.getType());

        // 2. Retrieve a field declared in the superclass (inherited)
        Field base = ReflectionUtils.getField(Derived.class, "baseField");
        assertNotNull("baseField should be found via inheritance", base);
        assertEquals("baseField", base.getName());
        assertEquals(int.class, base.getType());

        // 3. Retrieve a static field (still a Field object)
        Field staticBase = ReflectionUtils.getField(Derived.class, "staticBaseField");
        assertNotNull("staticBaseField should be found", staticBase);
        assertTrue("staticBaseField must be static", java.lang.reflect.Modifier.isStatic(staticBase.getModifiers()));

        // 4. Non‑existent field returns null
        Field missing = ReflectionUtils.getField(Derived.class, "nonExistent");
        assertNull("nonExistent field should return null", missing);

        // 5. Verify caching – the same Field instance is returned on subsequent calls
        Field derivedAgain = ReflectionUtils.getField(Derived.class, "derivedField");
        assertSame("Subsequent call should return cached Field instance", derived, derivedAgain);

        Field baseAgain = ReflectionUtils.getField(Derived.class, "baseField");
        assertSame("Subsequent call should return cached Field instance for inherited field", base, baseAgain);
    }
}
