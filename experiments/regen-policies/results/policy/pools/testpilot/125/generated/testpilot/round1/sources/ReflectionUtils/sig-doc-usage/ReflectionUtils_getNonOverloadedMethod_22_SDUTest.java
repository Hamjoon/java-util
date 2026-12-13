package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

public class ReflectionUtils_getNonOverloadedMethod_22_SDUTest {

    // Helper classes for testing
    static class Unique {
        public void uniqueMethod() {}
    }

    static class Overloaded {
        public void overloadedMethod() {}
        public void overloadedMethod(int x) {}
    }

    static class NoMethod {
        public void someOtherMethod() {}
    }

    @Test
    public void testGetNonOverloadedMethod() {
        // ---- happy path: unique, no‑arg method ----
        Method unique = ReflectionUtils.getNonOverloadedMethod(Unique.class, "uniqueMethod");
        assertNotNull("Method should not be null", unique);
        assertEquals("Method name should match", "uniqueMethod", unique.getName());
        assertEquals("Method should have no parameters", 0, unique.getParameterCount());

        // ---- overloaded method should cause IllegalArgumentException ----
        try {
            ReflectionUtils.getNonOverloadedMethod(Overloaded.class, "overloadedMethod");
            fail("Expected IllegalArgumentException for overloaded method");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }

        // ---- missing method should also cause IllegalArgumentException ----
        try {
            ReflectionUtils.getNonOverloadedMethod(NoMethod.class, "missingMethod");
            fail("Expected IllegalArgumentException for missing method");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
