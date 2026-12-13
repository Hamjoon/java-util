package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

public class ReflectionUtils_getMethod_18_SBDTest {

    // Superclass with various visibility methods and a method with parameters
    static class SuperClass {
        private void privateSuper() {}
        protected void protectedSuper() {}
        public void publicSuper() {}

        public void methodWithArgs(String s, int i) {}
    }

    // Subclass that inherits from SuperClass and adds its own methods
    static class SubClass extends SuperClass {
        private void privateSub() {}
        void packagePrivateSub() {}
    }

    @Test
    public void testGetMethod() {
        // 1. Retrieve a private method declared in the subclass
        Method privateSub = ReflectionUtils.getMethod(SubClass.class, "privateSub", new Class<?>[0]);
        assertNotNull("privateSub should be found", privateSub);
        assertEquals("privateSub", privateSub.getName());
        // The method should be made accessible by ReflectionUtils
        assertTrue("privateSub should be accessible", privateSub.isAccessible());

        // 2. Retrieve a protected method declared in the superclass (inherited)
        Method protectedSuper = ReflectionUtils.getMethod(SubClass.class, "protectedSuper", new Class<?>[0]);
        assertNotNull("protectedSuper should be found via inheritance", protectedSuper);
        assertEquals(SuperClass.class, protectedSuper.getDeclaringClass());
        assertTrue("protectedSuper should be accessible", protectedSuper.isAccessible());

        // 3. Retrieve a method with parameters
        Method withArgs = ReflectionUtils.getMethod(SubClass.class,
                "methodWithArgs",
                new Class<?>[]{String.class, int.class});
        assertNotNull("methodWithArgs should be found", withArgs);
        assertEquals("methodWithArgs", withArgs.getName());
        assertEquals(2, withArgs.getParameterCount());

        // 4. Attempt to retrieve a non‑existent method
        Method missing = ReflectionUtils.getMethod(SubClass.class, "doesNotExist", new Class<?>[0]);
        assertNull("Non‑existent method should return null", missing);

        // 5. Verify caching – the same Method instance should be returned on a second lookup
        Method privateSubAgain = ReflectionUtils.getMethod(SubClass.class, "privateSub", new Class<?>[0]);
        assertSame("Method instances should be cached and identical", privateSub, privateSubAgain);

        // 6. Verify IllegalArgumentException for null class argument
        try {
            ReflectionUtils.getMethod(null, "anyMethod", new Class<?>[0]);
            fail("Expected IllegalArgumentException when class is null");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        // 7. Verify IllegalArgumentException for null method name
        try {
            ReflectionUtils.getMethod(SubClass.class, null, new Class<?>[0]);
            fail("Expected IllegalArgumentException when methodName is null");
        } catch (IllegalArgumentException expected) {
            // expected
        }
    }
}
