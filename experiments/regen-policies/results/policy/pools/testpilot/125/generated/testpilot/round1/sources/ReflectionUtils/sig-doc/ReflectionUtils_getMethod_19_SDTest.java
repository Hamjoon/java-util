package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

public class ReflectionUtils_getMethod_19_SDTest {

    @Test
    public void testGetMethod() {
        // ----- Setup a class hierarchy with methods of same name & arg count but different visibility -----
        class Base {
            // higher accessibility (protected)
            protected void sample(int a, int b) {
                // no‑op
            }
        }
        class Derived extends Base {
            // lower accessibility (private) – same signature
            @SuppressWarnings("unused")
            private void sample(int a, int b) {
                // no‑op
            }
        }

        Derived instance = new Derived();

        // ----- Exercise the method under test -----
        Method method = ReflectionUtils.getMethod(instance, "sample", 2);

        // ----- Verify deterministic selection: higher accessibility wins over more specific class -----
        assertNotNull("Method should not be null", method);
        assertEquals("Method should be the one declared in Base (protected > private)",
                     Base.class, method.getDeclaringClass());

        // ----- Verify the method is made accessible so it can be invoked despite its visibility -----
        // In JDK 9+ isAccessible() is deprecated but still works for the test; fallback to canAccess if needed.
        boolean accessible = method.isAccessible();
        if (!accessible) {
            // For newer JDKs, canAccess reflects the effective accessibility
            accessible = method.canAccess(instance);
        }
        assertTrue("Method should be accessible for invocation", accessible);

        // ----- Verify that invoking the method succeeds (no IllegalAccessException) -----
        try {
            method.invoke(instance, 1, 2);
        } catch (Exception e) {
            fail("Invocation of the selected method should not fail: " + e);
        }

        // ----- Verify that a missing method results in IllegalArgumentException -----
        try {
            ReflectionUtils.getMethod(instance, "doesNotExist", 0);
            fail("Expected IllegalArgumentException for a non‑existent method");
        } catch (IllegalArgumentException expected) {
            // expected path
        }
    }
}
