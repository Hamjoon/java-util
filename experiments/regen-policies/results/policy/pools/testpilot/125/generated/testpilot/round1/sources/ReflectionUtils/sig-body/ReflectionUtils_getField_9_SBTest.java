package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class ReflectionUtils_getField_9_SBTest {

    // Simple class hierarchy for testing
    static class SuperClass {
        private int superField;
    }

    static class SubClass extends SuperClass {
        public String subField;
    }

    @Test
    public void testGetField() {
        // 1. Retrieve a field declared in the subclass
        Field subField = ReflectionUtils.getField(SubClass.class, "subField");
        assertNotNull("subField should be found", subField);
        assertEquals("subField", subField.getName());
        assertEquals(SubClass.class, subField.getDeclaringClass());

        // 2. Retrieve a field declared in the superclass (inherited via hierarchy)
        Field superField = ReflectionUtils.getField(SubClass.class, "superField");
        assertNotNull("superField should be found via hierarchy", superField);
        assertEquals("superField", superField.getName());
        assertEquals(SuperClass.class, superField.getDeclaringClass());

        // 3. Verify caching – the same Field instance should be returned on a second call
        Field cachedSuperField = ReflectionUtils.getField(SubClass.class, "superField");
        assertSame("Field instance should be cached and identical", superField, cachedSuperField);

        // 4. Non‑existent field should return null
        Field missing = ReflectionUtils.getField(SubClass.class, "doesNotExist");
        assertNull("Non‑existent field should return null", missing);
    }
}
