package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

/**
 * Tests for {@link ReflectionUtils#getNonOverloadedMethod(Class, String)}.
 */
public class ReflectionUtils_getNonOverloadedMethod_12_STest {

    // A simple class that defines exactly one method named "unique".
    static class SingleMethod {
        public void unique() { /* no‑op */ }
    }

    // A class that defines two overloads of the same name "overloaded".
    static class Overloaded {
        public void overloaded() { /* no‑op */ }
        public void overloaded(String s) { /* no‑op */ }
    }

    @Test
    public void testGetNonOverloadedMethod() {
        // ---- happy path: a single, non‑overloaded method ----
        Method m = ReflectionUtils.getNonOverloadedMethod(SingleMethod.class, "unique");
        assertNotNull("Method should be found", m);
        assertEquals("Method name must match", "unique", m.getName());
        assertEquals("Method should have no parameters", 0, m.getParameterCount());

        // ---- error path: overloaded method name should cause an exception ----
        try {
            ReflectionUtils.getNonOverloadedMethod(Overloaded.class, "overloaded");
            fail("Expected IllegalArgumentException for overloaded method name");
        } catch (IllegalArgumentException expected) {
            // Verify that the exception message mentions the method name (optional but helpful)
            assertTrue("Exception message should contain the method name",
                    expected.getMessage().contains("overloaded"));
        }
    }
}
