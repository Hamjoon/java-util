package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

public class ReflectionUtils_getMethod_3_SBTest {

    // Simple class with a couple of public methods to exercise ReflectionUtils#getMethod
    private static class Sample {
        public void foo(String s, int i) { /* no‑op */ }
        public void foo(int i) { /* no‑op */ }
        private void hidden() { /* no‑op */ }
    }

    @Test
    public void testGetMethod() {
        // 1. Retrieve a public method with exact signature
        Method m1 = ReflectionUtils.getMethod(Sample.class, "foo", new Class[]{String.class, int.class});
        assertNotNull("Method foo(String,int) should be found", m1);
        assertEquals("Method name should be foo", "foo", m1.getName());
        assertArrayEquals("Parameter types should match", new Class[]{String.class, int.class}, m1.getParameterTypes());

        // 2. Retrieve the same method again – should be the cached instance (==)
        Method m1Again = ReflectionUtils.getMethod(Sample.class, "foo", new Class[]{String.class, int.class});
        assertSame("Subsequent call should return the same Method instance (cached)", m1, m1Again);

        // 3. Retrieve an overloaded method with a different signature
        Method m2 = ReflectionUtils.getMethod(Sample.class, "foo", new Class[]{int.class});
        assertNotNull("Overloaded method foo(int) should be found", m2);
        assertEquals("Method name should be foo", "foo", m2.getName());
        assertArrayEquals("Parameter types should match", new Class[]{int.class}, m2.getParameterTypes());

        // 4. Attempt to retrieve a non‑public method – should return null
        Method hidden = ReflectionUtils.getMethod(Sample.class, "hidden", new Class[]{});
        assertNull("Non‑public method should not be accessible via getMethod", hidden);

        // 5. Attempt to retrieve a method that does not exist – should return null
        Method missing = ReflectionUtils.getMethod(Sample.class, "doesNotExist", new Class[]{});
        assertNull("Non‑existent method should return null", missing);
    }
}
