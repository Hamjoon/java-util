package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

public class ReflectionUtils_getNonOverloadedMethod_22_SBUTest {

    // -----------------------------------------------------------------
    // Helper classes used for the test scenarios
    // -----------------------------------------------------------------
    public static class UniqueMethodClass {
        public void uniqueMethod() { /* no‑op */ }
    }

    public static class OverloadedMethodClass {
        public void overloaded() { /* no‑op */ }
        public void overloaded(String s) { /* no‑op */ }
    }

    public static class NoMethodClass {
        // deliberately empty
    }

    @Test
    public void testGetNonOverloadedMethod() {
        // 1. Successful retrieval of a unique, public method
        Method m = ReflectionUtils.getNonOverloadedMethod(UniqueMethodClass.class, "uniqueMethod");
        assertNotNull("Method should not be null", m);
        assertEquals("Method name should match", "uniqueMethod", m.getName());
        assertEquals("Declaring class should be UniqueMethodClass", UniqueMethodClass.class, m.getDeclaringClass());

        // 2. Overloaded method – expect IllegalArgumentException about ambiguity
        try {
            ReflectionUtils.getNonOverloadedMethod(OverloadedMethodClass.class, "overloaded");
            fail("Expected IllegalArgumentException for overloaded method");
        } catch (IllegalArgumentException e) {
            assertTrue("Exception message should mention overloaded methods",
                    e.getMessage().contains("overloaded methods"));
        }

        // 3. Method not present – expect IllegalArgumentException about not found
        try {
            ReflectionUtils.getNonOverloadedMethod(NoMethodClass.class, "missingMethod");
            fail("Expected IllegalArgumentException for missing method");
        } catch (IllegalArgumentException e) {
            assertTrue("Exception message should mention method is not found",
                    e.getMessage().contains("is not found"));
        }

        // 4. Null class argument – expect IllegalArgumentException about null class
        try {
            ReflectionUtils.getNonOverloadedMethod(null, "anyMethod");
            fail("Expected IllegalArgumentException for null class");
        } catch (IllegalArgumentException e) {
            assertTrue("Exception message should mention null class",
                    e.getMessage().contains("null class"));
        }

        // 5. Blank method name – expect IllegalArgumentException about blank name
        try {
            ReflectionUtils.getNonOverloadedMethod(UniqueMethodClass.class, "   ");
            fail("Expected IllegalArgumentException for blank method name");
        } catch (IllegalArgumentException e) {
            assertTrue("Exception message should mention null or blank method name",
                    e.getMessage().contains("null or blank method name"));
        }
    }
}
