package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

public class ReflectionUtils_getMethod_19_SBTest {

    // Simple hierarchy to exercise the search‑up‑the‑superclass logic
    static class SuperClass {
        // private method to ensure setAccessible is exercised
        private void hiddenMethod(String arg) { /* no‑op */ }
    }

    static class SubClass extends SuperClass {
        // no method named hiddenMethod here – it must be found in SuperClass
    }

    @Test
    public void testGetMethod() throws Exception {
        // --------------------------------------------------------------------
        // 1. Successful lookup of a private method declared in a superclass.
        // --------------------------------------------------------------------
        Method m = ReflectionUtils.getMethod(SubClass.class,
                                             "hiddenMethod",
                                             new Class<?>[]{String.class});

        assertNotNull("Method should be found in the superclass hierarchy", m);
        assertEquals("Method name must match", "hiddenMethod", m.getName());
        assertEquals("Declaring class must be SuperClass", SuperClass.class, m.getDeclaringClass());

        // The utility should have made the method accessible.
        assertTrue("Method should be accessible after ReflectionUtils processing", m.isAccessible());

        // --------------------------------------------------------------------
        // 2. Lookup of a non‑existent method should return null.
        // --------------------------------------------------------------------
        Method notFound = ReflectionUtils.getMethod(SubClass.class,
                                                    "doesNotExist",
                                                    new Class<?>[]{});
        assertNull("Non‑existent method lookup must return null", notFound);
    }
}
