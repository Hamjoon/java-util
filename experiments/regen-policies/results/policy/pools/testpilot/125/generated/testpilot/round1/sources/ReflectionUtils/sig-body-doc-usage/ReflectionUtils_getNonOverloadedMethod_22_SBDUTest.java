package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class ReflectionUtils_getNonOverloadedMethod_22_SBDUTest {

    // Helper classes for the test scenarios
    public static class Unique {
        public void unique() { /* no‑op */ }
    }

    public static class Overloaded {
        public void dup() { /* no‑op */ }
        public void dup(int i) { /* no‑op */ }
    }

    public static class NoMethod {
        // intentionally empty
    }

    @Test
    public void testGetNonOverloadedMethod() {
        // ----- happy path: unique, no‑arg method -----
        Method uniqueMethod = ReflectionUtils.getNonOverloadedMethod(Unique.class, "unique");
        assertNotNull("Method should not be null", uniqueMethod);
        assertEquals("Method name should match", "unique", uniqueMethod.getName());
        assertEquals("Declaring class should be Unique", Unique.class, uniqueMethod.getDeclaringClass());

        // ----- overloaded method should throw IllegalArgumentException -----
        try {
            ReflectionUtils.getNonOverloadedMethod(Overloaded.class, "dup");
            fail("Expected IllegalArgumentException for overloaded method name 'dup'");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("overloaded"));
        }

        // ----- method not present should throw IllegalArgumentException -----
        try {
            ReflectionUtils.getNonOverloadedMethod(NoMethod.class, "missing");
            fail("Expected IllegalArgumentException for missing method name 'missing'");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("not found"));
        }

        // ----- null class argument should throw IllegalArgumentException -----
        try {
            ReflectionUtils.getNonOverloadedMethod(null, "any");
            fail("Expected IllegalArgumentException for null class argument");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("null class"));
        }

        // ----- blank method name should throw IllegalArgumentException -----
        try {
            ReflectionUtils.getNonOverloadedMethod(Unique.class, "   ");
            fail("Expected IllegalArgumentException for blank method name");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("null or blank"));
        }
    }
}
