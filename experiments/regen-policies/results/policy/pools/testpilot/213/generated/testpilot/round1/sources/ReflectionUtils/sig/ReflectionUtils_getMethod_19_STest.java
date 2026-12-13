package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class ReflectionUtils_getMethod_19_STest {

    // Simple class with overloaded methods to exercise the utility
    private static class Sample {
        public void overloaded() { }
        public void overloaded(String s) { }
        public void overloaded(int i) { }
        private void hidden() { }
    }

    @Test
    public void testGetMethod() {
        // 1. Retrieve the no‑arg overload
        Method noArg = ReflectionUtils.getMethod(Sample.class, "overloaded", new Class<?>[0]);
        assertNotNull("Method with no parameters should be found", noArg);
        assertEquals("overloaded", noArg.getName());
        assertArrayEquals(new Class<?>[0], noArg.getParameterTypes());

        // 2. Retrieve the String overload
        Method stringArg = ReflectionUtils.getMethod(Sample.class, "overloaded", new Class<?>[]{String.class});
        assertNotNull("Method with a single String parameter should be found", stringArg);
        assertEquals("overloaded", stringArg.getName());
        assertArrayEquals(new Class<?>[]{String.class}, stringArg.getParameterTypes());

        // 3. Retrieve the int overload
        Method intArg = ReflectionUtils.getMethod(Sample.class, "overloaded", new Class<?>[]{int.class});
        assertNotNull("Method with a single int parameter should be found", intArg);
        assertEquals("overloaded", intArg.getName());
        assertArrayEquals(new Class<?>[]{int.class}, intArg.getParameterTypes());

        // 4. Attempt to retrieve a non‑existent method – should return null
        Method missing = ReflectionUtils.getMethod(Sample.class, "doesNotExist", new Class<?>[0]);
        assertNull("Non‑existent method should result in null", missing);
    }
}
