package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class ReflectionUtils_getNonOverloadedMethod_22_STest {

    // Class with a single, non‑overloaded method
    static class SingleMethod {
        public void uniqueMethod() {}
    }

    // Class with two overloads of the same name
    static class Overloaded {
        public void dupMethod() {}
        public void dupMethod(String s) {}
    }

    // Superclass defining a method that is not overloaded in the subclass
    static class SuperClass {
        public void inheritedMethod() {}
    }

    static class SubClass extends SuperClass {
        // No method named inheritedMethod – should be inherited unchanged
    }

    @Test
    public void testGetNonOverloadedMethod() {
        // 1. Positive case – exactly one method with the given name
        Method m1 = ReflectionUtils.getNonOverloadedMethod(SingleMethod.class, "uniqueMethod");
        assertNotNull("Method should be found for a unique method name", m1);
        assertEquals("uniqueMethod", m1.getName());

        // 2. Negative case – overloaded method name should throw IllegalArgumentException
        try {
            ReflectionUtils.getNonOverloadedMethod(Overloaded.class, "dupMethod");
            fail("Expected IllegalArgumentException for overloaded method name");
        } catch (IllegalArgumentException expected) {
            // expected behaviour
        }

        // 3. Inherited method – still non‑overloaded, should be found on the superclass
        Method m3 = ReflectionUtils.getNonOverloadedMethod(SubClass.class, "inheritedMethod");
        assertNotNull("Inherited non‑overloaded method should be found", m3);
        assertEquals("inheritedMethod", m3.getName());
        assertEquals(SuperClass.class, m3.getDeclaringClass());
    }
}
