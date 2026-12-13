package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

/**
 * Tests for {@link ReflectionUtils#getNonOverloadedMethod(Class, String)}.
 */
public class ReflectionUtils_getNonOverloadedMethod_23_SBUTest {

    // -------------------------------------------------------------------------
    // Helper classes used by the test
    // -------------------------------------------------------------------------

    /** Class that contains a single, uniquely‑named method. */
    public static class Unique {
        public void uniqueMethod() { }
    }

    /** Class that contains two overloads of the same method name. */
    public static class Overloaded {
        public void dup() { }
        public void dup(int i) { }
    }

    /** Class that does not contain the requested method. */
    public static class NoSuchMethod {
        public void somethingElse() { }
    }

    // -------------------------------------------------------------------------
    // The single test method required by the task
    // -------------------------------------------------------------------------

    @Test
    public void testGetNonOverloadedMethod() {
        // 1. Successful lookup of a unique method
        Method m = ReflectionUtils.getNonOverloadedMethod(Unique.class, "uniqueMethod");
        assertNotNull("Method should be found", m);
        assertEquals("Method name must match", "uniqueMethod", m.getName());
        assertEquals("Declaring class must match", Unique.class, m.getDeclaringClass());

        // 2. Overloaded method – expect IllegalArgumentException about ambiguity
        try {
            ReflectionUtils.getNonOverloadedMethod(Overloaded.class, "dup");
            fail("Expected IllegalArgumentException for overloaded method");
        } catch (IllegalArgumentException e) {
            assertTrue("Exception message should mention overloaded",
                    e.getMessage().contains("overloaded"));
        }

        // 3. Method not present – expect IllegalArgumentException about not found
        try {
            ReflectionUtils.getNonOverloadedMethod(NoSuchMethod.class, "missing");
            fail("Expected IllegalArgumentException for missing method");
        } catch (IllegalArgumentException e) {
            assertTrue("Exception message should mention not found",
                    e.getMessage().contains("not found"));
        }

        // 4. Null class argument – expect IllegalArgumentException about null class
        try {
            ReflectionUtils.getNonOverloadedMethod(null, "any");
            fail("Expected IllegalArgumentException for null class");
        } catch (IllegalArgumentException e) {
            assertTrue("Exception message should mention null class",
                    e.getMessage().contains("null class"));
        }

        // 5. Blank method name – expect IllegalArgumentException about blank name
        try {
            ReflectionUtils.getNonOverloadedMethod(Unique.class, "   ");
            fail("Expected IllegalArgumentException for blank method name");
        } catch (IllegalArgumentException e) {
            assertTrue("Exception message should mention null or blank method name",
                    e.getMessage().contains("null or blank"));
        }
    }
}
