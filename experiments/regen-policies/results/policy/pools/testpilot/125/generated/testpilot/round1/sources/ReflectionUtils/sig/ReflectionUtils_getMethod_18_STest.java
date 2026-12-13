package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ReflectionUtils_getMethod_18_STest {

    // Simple hierarchy to exercise inheritance and overload resolution
    static class Base {
        protected String foo(String s) { return "base:" + s; }
    }

    static class Derived extends Base {
        public Integer foo(Integer i) { return i * 2; }
        private void bar() { /* no‑op */ }
    }

    @Test
    public void testGetMethod() throws Exception {
        // 1. Retrieve inherited protected method (Base.foo(String))
        Method m1 = ReflectionUtils.getMethod(Derived.class, "foo", new Class[]{String.class});
        assertNotNull("Method foo(String) should be found on Derived (inherited)", m1);
        assertEquals("Method name should be foo", "foo", m1.getName());
        assertEquals("Declaring class should be Base", Base.class, m1.getDeclaringClass());
        assertEquals("Parameter type should be String", String.class, m1.getParameterTypes()[0]);

        // 2. Retrieve overloaded method defined in Derived (Derived.foo(Integer))
        Method m2 = ReflectionUtils.getMethod(Derived.class, "foo", new Class[]{Integer.class});
        assertNotNull("Method foo(Integer) should be found on Derived", m2);
        assertEquals("Declaring class should be Derived", Derived.class, m2.getDeclaringClass());
        assertEquals("Parameter type should be Integer", Integer.class, m2.getParameterTypes()[0]);

        // 3. Retrieve a private method (Derived.bar()) – ReflectionUtils is expected to make it accessible
        Method m3 = ReflectionUtils.getMethod(Derived.class, "bar", new Class[]{});
        assertNotNull("Private method bar() should be found on Derived", m3);
        assertEquals("Method name should be bar", "bar", m3.getName());
        assertEquals("Declaring class should be Derived", Derived.class, m3.getDeclaringClass());
        assertTrue("Method should be accessible after lookup", m3.isAccessible());

        // 4. Request a non‑existent signature – should return null (or throw, depending on implementation)
        Method m4 = ReflectionUtils.getMethod(Derived.class, "foo", new Class[]{Double.class});
        assertThat("Non‑existent overload should yield null", m4, nullValue());
    }
}
