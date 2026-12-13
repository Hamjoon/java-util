package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

public class ReflectionUtils_getMethod_3_SBTest {

    // Simple class used for reflection tests
    public static class Sample {
        public void foo(String s, int i) { /* no‑op */ }
        public int bar() { return 42; }
    }

    @Test
    public void testGetMethod() {
        // 1️⃣ Retrieve an existing public method with exact parameter types
        Method m1 = ReflectionUtils.getMethod(
                Sample.class,
                "foo",
                new Class<?>[]{String.class, int.class});

        assertNotNull("Method should be found", m1);
        assertEquals("Method name must match", "foo", m1.getName());
        assertArrayEquals("Parameter types must match",
                new Class<?>[]{String.class, int.class},
                m1.getParameterTypes());

        // 2️⃣ Call the same getMethod again – it should return the *same* Method instance
        Method m2 = ReflectionUtils.getMethod(
                Sample.class,
                "foo",
                new Class<?>[]{String.class, int.class});

        assertSame("Subsequent call should return cached Method instance", m1, m2);

        // 3️⃣ Retrieve a method with no parameters
        Method m3 = ReflectionUtils.getMethod(
                Sample.class,
                "bar",
                new Class<?>[0]);

        assertNotNull("Method without parameters should be found", m3);
        assertEquals("Method name must match", "bar", m3.getName());
        assertEquals("Return type must be int", int.class, m3.getReturnType());

        // 4️⃣ Attempt to retrieve a non‑existent method – should return null
        Method missing = ReflectionUtils.getMethod(
                Sample.class,
                "nonExistent",
                new Class<?>[]{});

        assertNull("Non‑existent method should yield null", missing);
    }
}
