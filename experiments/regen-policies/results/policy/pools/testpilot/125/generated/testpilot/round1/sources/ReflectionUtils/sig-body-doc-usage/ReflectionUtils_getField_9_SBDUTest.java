package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import static org.junit.Assert.*;

public class ReflectionUtils_getField_9_SBDUTest {

    // Superclass with various field modifiers
    static class SuperClass {
        private String privateSuper = "super";
        public int publicSuper;
        static int staticSuper = 42;
    }

    // Subclass that inherits from SuperClass and adds its own fields
    static class SubClass extends SuperClass {
        private int privateSub = 7;
        static String staticSub = "static";
    }

    @Test
    public void testGetField() {
        // 1. Retrieve a private field declared in a superclass – should be found,
        //    made accessible, and cached.
        Field f1 = ReflectionUtils.getField(SubClass.class, "privateSuper");
        assertNotNull("privateSuper field should be found", f1);
        assertEquals("privateSuper", f1.getName());
        assertTrue("privateSuper field should be accessible", f1.isAccessible());

        // Call again to verify caching (same instance should be returned)
        Field f1Cached = ReflectionUtils.getField(SubClass.class, "privateSuper");
        assertSame("Field should be cached and identical on second lookup", f1, f1Cached);

        // 2. Retrieve a private field declared directly in the subclass.
        Field f2 = ReflectionUtils.getField(SubClass.class, "privateSub");
        assertNotNull("privateSub field should be found", f2);
        assertEquals("privateSub", f2.getName());
        assertTrue("privateSub field should be accessible", f2.isAccessible());

        // 3. Static fields must be ignored – method should return null.
        assertNull("staticSuper (static) field must be ignored",
                ReflectionUtils.getField(SubClass.class, "staticSuper"));
        assertNull("staticSub (static) field must be ignored",
                ReflectionUtils.getField(SubClass.class, "staticSub"));

        // 4. Non‑existent field name should yield null.
        assertNull("Non‑existent field should return null",
                ReflectionUtils.getField(SubClass.class, "doesNotExist"));

        // 5. Verify that illegal arguments throw IllegalArgumentException.
        try {
            ReflectionUtils.getField(null, "any");
            fail("Expected IllegalArgumentException for null class");
        } catch (IllegalArgumentException ignored) {
        }

        try {
            ReflectionUtils.getField(SubClass.class, null);
            fail("Expected IllegalArgumentException for null field name");
        } catch (IllegalArgumentException ignored) {
        }
    }
}
