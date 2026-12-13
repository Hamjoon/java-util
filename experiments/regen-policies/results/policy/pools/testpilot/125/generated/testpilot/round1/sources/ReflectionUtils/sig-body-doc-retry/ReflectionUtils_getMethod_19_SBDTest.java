package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class ReflectionUtils_getMethod_19_SBDTest {

    // ----- Test fixture classes ------------------------------------------------
    static class SuperClass {
        public void target(Object a, Object b) {}
    }

    static class SubClass extends SuperClass {
        // Different signature (3 parameters) to avoid overriding the public method
        protected void target(Object a, Object b, Object c) {}
    }

    static class SubSubClass extends SubClass {
        // Different signature (3 parameters) to avoid overriding the protected method
        private void target(Object a, Object b, Object c) {}
    }
    // -------------------------------------------------------------------------

    @Test
    public void testGetMethod() {
        SubSubClass instance = new SubSubClass();

        // 1️⃣  First lookup – should select the most accessible method (public in SuperClass)
        Method first = ReflectionUtils.getMethod(instance, "target", 2);
        assertNotNull("Method should not be null", first);
        assertEquals("Selected method should be declared in SuperClass",
                SuperClass.class, first.getDeclaringClass());

        // 2️⃣  Second lookup – should hit the cache and return the identical Method object
        Method second = ReflectionUtils.getMethod(instance, "target", 2);
        assertSame("Cached method instance should be returned", first, second);

        // 3️⃣  Missing method – should throw IllegalArgumentException
        try {
            ReflectionUtils.getMethod(instance, "doesNotExist", 1);
            fail("Expected IllegalArgumentException for a non‑existent method");
        } catch (IllegalArgumentException expected) {
            // expected path
        }

        // 4️⃣  Negative argument count – should throw IllegalArgumentException
        try {
            ReflectionUtils.getMethod(instance, "target", -1);
            fail("Expected IllegalArgumentException for negative argument count");
        } catch (IllegalArgumentException expected) {
            // expected path
        }
    }
}
