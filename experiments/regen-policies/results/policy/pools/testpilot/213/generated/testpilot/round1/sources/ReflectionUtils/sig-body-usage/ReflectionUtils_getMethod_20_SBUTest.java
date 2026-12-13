package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

public class ReflectionUtils_getMethod_20_SBUTest {

    // Simple class hierarchy to exercise method lookup, overloads and visibility
    static class Base {
        private void secret() {}
        public void baseMethod() {}
    }

    static class Derived extends Base {
        public void foo(int i) {}
        public void foo(String s) {}
        private void hidden() {}
    }

    @Test
    public void testGetMethod() {
        Derived d = new Derived();

        // 1. Retrieve a public method with a single int parameter
        Method mInt = ReflectionUtils.getMethod(d, "foo", 1);
        assertNotNull("Method foo(int) should be found", mInt);
        assertEquals("Method name should be foo", "foo", mInt.getName());
        assertEquals("Parameter count should be 1", 1, mInt.getParameterCount());
        assertEquals("Parameter type should be int", int.class, mInt.getParameterTypes()[0]);

        // 2. Verify caching – the same Method instance should be returned on a second lookup
        Method mIntAgain = ReflectionUtils.getMethod(d, "foo", 1);
        assertSame("Method instances should be cached and identical", mInt, mIntAgain);

        // 3. Retrieve a private method with zero parameters
        Method hidden = ReflectionUtils.getMethod(d, "hidden", 0);
        assertNotNull("Private method hidden() should be found", hidden);
        assertTrue("Method hidden() should be private",
                Modifier.isPrivate(hidden.getModifiers()));

        // 4. Attempt to retrieve a non‑existent method – expect IllegalArgumentException
        try {
            ReflectionUtils.getMethod(d, "nonexistent", 0);
            fail("Expected IllegalArgumentException for missing method");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(),
                    Matchers.containsString("Method 'nonexistent' with 0 parameters not found"));
        }

        // 5. Negative argument count – expect IllegalArgumentException
        try {
            ReflectionUtils.getMethod(d, "foo", -1);
            fail("Expected IllegalArgumentException for negative argCount");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(),
                    Matchers.containsString("Argument count cannot be negative"));
        }

        // 6. Null instance – expect a NullPointerException (or any RuntimeException from Convention)
        try {
            ReflectionUtils.getMethod(null, "foo", 1);
            fail("Expected exception for null instance");
        } catch (RuntimeException e) {
            // The exact exception type depends on Convention.throwIfNull implementation;
            // we only assert that an exception is thrown.
            assertNotNull(e);
        }

        // 7. Null method name – also expect a RuntimeException
        try {
            ReflectionUtils.getMethod(d, null, 1);
            fail("Expected exception for null method name");
        } catch (RuntimeException e) {
            assertNotNull(e);
        }
    }
}
