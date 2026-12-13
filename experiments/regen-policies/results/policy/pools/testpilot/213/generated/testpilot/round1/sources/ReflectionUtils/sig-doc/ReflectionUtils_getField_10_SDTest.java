package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ReflectionUtils_getField_10_SDTest {

    // Superclass with various kinds of fields
    static class SuperClass {
        private String privateField = "super";
        protected int protectedField = 42;
        public static String staticField = "STATIC";
    }

    // Subclass that inherits from SuperClass and adds its own field
    static class SubClass extends SuperClass {
        private double subPrivate = 3.14;
    }

    @Test
    public void testGetField() {
        // 1. Retrieve a private field declared in a superclass
        Field f1 = ReflectionUtils.getField(SubClass.class, "privateField");
        assertNotNull("privateField should be found", f1);
        assertEquals("privateField", f1.getName());
        assertTrue("privateField should be made accessible", f1.isAccessible());

        // 2. Retrieve a protected field declared in a superclass
        Field f2 = ReflectionUtils.getField(SubClass.class, "protectedField");
        assertNotNull("protectedField should be found", f2);
        assertEquals("protectedField", f2.getName());
        assertTrue("protectedField should be made accessible", f2.isAccessible());

        // 3. Retrieve a private field declared in the subclass itself
        Field f3 = ReflectionUtils.getField(SubClass.class, "subPrivate");
        assertNotNull("subPrivate should be found", f3);
        assertEquals("subPrivate", f3.getName());
        assertTrue("subPrivate should be made accessible", f3.isAccessible());

        // 4. Static fields must be ignored
        Field fStatic = ReflectionUtils.getField(SubClass.class, "staticField");
        assertNull("staticField must be ignored (null expected)", fStatic);

        // 5. Non‑existent field must return null
        Field fMissing = ReflectionUtils.getField(SubClass.class, "doesNotExist");
        assertNull("Missing field should return null", fMissing);

        // 6. IllegalArgumentException for null class argument
        try {
            ReflectionUtils.getField(null, "any");
            fail("Expected IllegalArgumentException for null class");
        } catch (IllegalArgumentException ignored) {
        }

        // 7. IllegalArgumentException for null field name argument
        try {
            ReflectionUtils.getField(SubClass.class, null);
            fail("Expected IllegalArgumentException for null field name");
        } catch (IllegalArgumentException ignored) {
        }

        // 8. Verify caching – the same Field instance is returned on subsequent calls
        Field f1Again = ReflectionUtils.getField(SubClass.class, "privateField");
        assertSame("Cached Field instance should be returned", f1, f1Again);

        // 9. Verify caching of a miss – subsequent miss returns null again (no exception)
        Field fMissingAgain = ReflectionUtils.getField(SubClass.class, "doesNotExist");
        assertNull("Cached miss should still be null", fMissingAgain);
    }
}
