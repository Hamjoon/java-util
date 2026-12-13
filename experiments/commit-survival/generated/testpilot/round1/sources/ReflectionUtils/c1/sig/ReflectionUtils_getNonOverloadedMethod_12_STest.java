package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

/**
 * Tests for {@link ReflectionUtils#getNonOverloadedMethod(Class, String)}.
 */
public class ReflectionUtils_getNonOverloadedMethod_12_STest {

    // -------------------------------------------------------------------------
    // Test fixtures
    // -------------------------------------------------------------------------

    /** A class that defines a single, non‑overloaded method named "action". */
    public static class SingleMethod {
        public void action() { /* no‑op */ }
    }

    /** A class that defines two overloaded methods named "action". */
    public static class Overloaded {
        public void action() { /* no‑op */ }
        public void action(String s) { /* no‑op */ }
    }

    // -------------------------------------------------------------------------
    // Tests
    // -------------------------------------------------------------------------

    @Test
    public void testGetNonOverloadedMethod() {
        // 1️⃣  Positive case – exactly one method with the given name.
        Method m = ReflectionUtils.getNonOverloadedMethod(SingleMethod.class, "action");
        assertNotNull("Method should be found for a non‑overloaded name", m);
        assertEquals("Returned method should be the one defined in SingleMethod",
                     "action", m.getName());
        assertEquals("Declaring class should be SingleMethod",
                     SingleMethod.class, m.getDeclaringClass());

        // 2️⃣  Negative case – more than one method with the same name (overloaded).
        try {
            ReflectionUtils.getNonOverloadedMethod(Overloaded.class, "action");
            fail("Expected IllegalArgumentException because 'action' is overloaded");
        } catch (IllegalArgumentException expected) {
            // Verify that the exception message mentions the method name (optional but helpful)
            assertTrue("Exception message should contain the overloaded method name",
                       expected.getMessage().contains("action"));
        }
    }
}
