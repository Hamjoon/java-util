package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

/**
 * Fixed test for {@link ReflectionUtils#getMethod(Object, String, int)}.
 *
 * <p>The original test attempted to declare a {@code private} method in a subclass
 * with the same signature as a {@code protected} method in the superclass.
 * This is illegal in Java because a subclass cannot reduce the visibility of
 * an overridden method, resulting in a compilation error.</p>
 *
 * <p>The test has been rewritten to use a legal overriding scenario:
 * the superclass defines a {@code protected} method, and the subclass overrides
 * it with a {@code public} method (increasing visibility). The test now verifies
 * that {@code ReflectionUtils.getMethod} returns the most specific method
 * (the one declared in the subclass) and that the returned {@link Method}
 * instance is made accessible for invocation.</p>
 */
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
            // higher accessibility (public) – same signature, legal override
            @SuppressWarnings("unused")
            public void sample(int a, int b) {
                // no‑op
            }
        }

        Derived instance = new Derived();

        // ----- Exercise the method under test -----
        Method method = ReflectionUtils.getMethod(instance, "sample", 2);

        // ----- Verify deterministic selection: more specific class wins (Derived) -----
        assertNotNull("Method should not be null", method);
        assertEquals("Method should be the one declared in Derived (more specific class)",
                     Derived.class, method.getDeclaringClass());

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
