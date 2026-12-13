package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class ReflectionUtils_getNonOverloadedMethod_23_SUTest {

    // Simple class with a unique method name
    public static class UniqueMethodClass {
        public String uniqueMethod() { return "unique"; }
    }

    // Class that overloads a method name
    public static class OverloadedMethodClass {
        public void overloaded() {}
        public void overloaded(int i) {}
    }

    @Test
    public void testGetNonOverloadedMethod() {
        // ----- unique method case -----
        Method unique = ReflectionUtils.getNonOverloadedMethod(UniqueMethodClass.class, "uniqueMethod");
        assertNotNull("Method should be found for a unique name", unique);
        assertEquals("Returned method should belong to UniqueMethodClass",
                UniqueMethodClass.class, unique.getDeclaringClass());
        assertEquals("Method name should match", "uniqueMethod", unique.getName());
        assertEquals("Method should have no parameters", 0, unique.getParameterCount());

        // ----- overloaded method case -----
        Method overloaded = null;
        try {
            overloaded = ReflectionUtils.getNonOverloadedMethod(OverloadedMethodClass.class, "overloaded");
            fail("Expected IllegalArgumentException for overloaded method name");
        } catch (IllegalArgumentException expected) {
            // Expected exception – the method name is ambiguous.
        }
        // The variable remains null because the call threw an exception.
        assertNull("Method should be null when the name is overloaded", overloaded);
    }
}
