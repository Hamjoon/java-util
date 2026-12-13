package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ReflectionUtils#getMethod(Object, String, int)}.
 */
public class ReflectionUtils_getMethod_19_SBUTest {

    // -------------------------------------------------------------------------
    // Test fixtures
    // -------------------------------------------------------------------------

    /** Base class with a private and a protected method. */
    static class Base {
        private void privateBaseMethod() { /* no‑op */ }

        protected void protectedMethod(String s, int i) { /* no‑op */ }
    }

    /** Subclass that overloads {@code protectedMethod} with a different signature. */
    static class SubClass extends Base {
        public void protectedMethod(String s) { /* no‑op */ }

        public void publicMethod() { /* no‑op */ }
    }

    // -------------------------------------------------------------------------
    // Tests
    // -------------------------------------------------------------------------

    @Test
    public void testGetMethod() {
        SubClass instance = new SubClass();

        // 1️⃣ Retrieve a protected method defined in the superclass (2 parameters).
        Method mProtected = ReflectionUtils.getMethod(instance, "protectedMethod", 2);
        assertNotNull("Method should be found", mProtected);
        assertEquals("protectedMethod", mProtected.getName());
        assertEquals(2, mProtected.getParameterCount());
        // The method should be made accessible by ReflectionUtils.
        assertTrue("Method should be accessible", mProtected.isAccessible());

        // 2️⃣ Verify caching – a second lookup returns the same Method instance.
        Method mProtectedAgain = ReflectionUtils.getMethod(instance, "protectedMethod", 2);
        assertSame("Cached method should be returned", mProtected, mProtectedAgain);

        // 3️⃣ Retrieve a private method from the superclass (0 parameters).
        Method mPrivate = ReflectionUtils.getMethod(instance, "privateBaseMethod", 0);
        assertNotNull("Private method should be found", mPrivate);
        assertEquals("privateBaseMethod", mPrivate.getName());
        assertEquals(0, mPrivate.getParameterCount());
        assertTrue("Private method should be made accessible", mPrivate.isAccessible());

        // 4️⃣ Negative argument count must throw IllegalArgumentException.
        try {
            ReflectionUtils.getMethod(instance, "anyMethod", -1);
            fail("Expected IllegalArgumentException for negative argCount");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("cannot be negative"));
        }

        // 5️⃣ Requesting a non‑existent method must throw IllegalArgumentException.
        try {
            ReflectionUtils.getMethod(instance, "nonExistentMethod", 1);
            fail("Expected IllegalArgumentException for missing method");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(),
                    Matchers.allOf(
                            Matchers.containsString("Method 'nonExistentMethod'"),
                            Matchers.containsString("not found")));
        }
    }
}
