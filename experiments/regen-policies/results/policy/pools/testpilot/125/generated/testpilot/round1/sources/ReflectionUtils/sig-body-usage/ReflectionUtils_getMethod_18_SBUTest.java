package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

/**
 * Tests for {@link ReflectionUtils#getMethod(Class, String, Class[])}.
 */
public class ReflectionUtils_getMethod_18_SBUTest {

    // Simple inheritance hierarchy used for the tests
    static class Base {
        // private method to ensure ReflectionUtils walks the superclass chain
        private String secret(String input) {
            return "base:" + input;
        }

        // public method with different signature to ensure overload handling
        public String secret(Integer i) {
            return "int:" + i;
        }
    }

    static class Derived extends Base {
        // no overriding of secret(String)
    }

    @Test
    public void testGetMethod() throws Exception {
        // 1️⃣ Retrieve a private method declared in a superclass.
        Method m1 = ReflectionUtils.getMethod(Derived.class, "secret", String.class);
        assertNotNull("Method should be found in superclass", m1);
        assertEquals("Method name must match", "secret", m1.getName());
        assertEquals("Declaring class must be Base", Base.class, m1.getDeclaringClass());
        // The method should be accessible even though it is private.
        assertTrue("Method should be accessible after lookup", m1.isAccessible());

        // 2️⃣ Verify that the same Method instance is returned on a second lookup (cache test).
        Method m2 = ReflectionUtils.getMethod(Derived.class, "secret", String.class);
        assertSame("Subsequent lookup should return cached Method instance", m1, m2);

        // 3️⃣ Ensure that an overload with a different parameter type is NOT returned.
        Method overload = ReflectionUtils.getMethod(Derived.class, "secret", Integer.class);
        assertNotNull("Overloaded method should be found", overload);
        assertEquals("Overloaded method must have Integer parameter", Integer.class,
                overload.getParameterTypes()[0]);

        // 4️⃣ Verify that a non‑existent method returns null.
        Method missing = ReflectionUtils.getMethod(Derived.class, "nonExistent", String.class);
        assertNull("Lookup of a non‑existent method should return null", missing);
    }
}
