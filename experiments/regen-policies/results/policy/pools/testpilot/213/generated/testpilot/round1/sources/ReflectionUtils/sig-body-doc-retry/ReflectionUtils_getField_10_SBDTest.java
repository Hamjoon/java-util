package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class ReflectionUtils_getField_10_SBDTest {

    // Simple hierarchy to exercise the getField logic
    static class SuperClass {
        private int superField;
        public static String staticSuperField;
    }

    static class SubClass extends SuperClass {
        protected String subField;
    }

    @Test
    public void testGetField() {
        // Create an instance to use for accessibility checks on non‑static fields
        SubClass instance = new SubClass();

        // 1. Retrieve a non‑static field declared in the subclass
        Field subField = ReflectionUtils.getField(SubClass.class, "subField");
        assertNotNull("subField should be found", subField);
        assertEquals("subField", subField.getName());
        // the field should be made accessible by ReflectionUtils
        assertTrue("subField should be accessible", subField.canAccess(instance));

        // 2. Retrieve a non‑static field declared in the superclass
        Field superField = ReflectionUtils.getField(SubClass.class, "superField");
        assertNotNull("superField should be found via hierarchy", superField);
        assertEquals("superField", superField.getName());
        assertTrue("superField should be accessible", superField.canAccess(instance));

        // 3. Static fields must be ignored
        Field staticField = ReflectionUtils.getField(SubClass.class, "staticSuperField");
        assertNull("static fields must not be returned", staticField);

        // 4. Verify caching – the same Field instance is returned on a second call
        Field subFieldAgain = ReflectionUtils.getField(SubClass.class, "subField");
        assertSame("cached field instance should be returned", subField, subFieldAgain);

        // 5. IllegalArgumentException for null class argument
        try {
            ReflectionUtils.getField(null, "any");
            fail("Expected IllegalArgumentException for null class");
        } catch (IllegalArgumentException e) {
            // expected
        }

        // 6. IllegalArgumentException for null field name argument
        try {
            ReflectionUtils.getField(SubClass.class, null);
            fail("Expected IllegalArgumentException for null field name");
        } catch (IllegalArgumentException e) {
            // expected
        }
    }
}
