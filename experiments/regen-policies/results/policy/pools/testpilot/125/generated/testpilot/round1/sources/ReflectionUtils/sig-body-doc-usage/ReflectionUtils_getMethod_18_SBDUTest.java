package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

public class ReflectionUtils_getMethod_18_SBDUTest {

    // Simple hierarchy to test various visibility and inheritance scenarios
    static class BaseClass {
        protected String baseMethod(int x) {
            return "base" + x;
        }
    }

    static class SubClass extends BaseClass {
        public void foo() { }
        public void foo(String s) { }
        private int secret(int y) {
            return y * 2;
        }
    }

    @Test
    public void testGetMethod() throws Exception {
        // 1. Retrieve a public no‑arg method
        Method m1 = ReflectionUtils.getMethod(SubClass.class, "foo");
        assertNotNull("public no‑arg method should be found", m1);
        assertEquals("foo", m1.getName());
        assertEquals(0, m1.getParameterCount());

        // 2. Retrieve an overloaded public method with a String parameter
        Method m2 = ReflectionUtils.getMethod(SubClass.class, "foo", String.class);
        assertNotNull("overloaded method with String param should be found", m2);
        assertEquals(1, m2.getParameterCount());

        // 3. Retrieve a private method and invoke it
        Method m3 = ReflectionUtils.getMethod(SubClass.class, "secret", int.class);
        assertNotNull("private method should be found", m3);
        assertTrue("method should be private", Modifier.isPrivate(m3.getModifiers()));
        // The method should have been made accessible by ReflectionUtils
        assertTrue("method should be accessible", m3.isAccessible());
        int secretResult = (int) m3.invoke(new SubClass(), 5);
        assertEquals("private method should return double the argument", 10, secretResult);

        // 4. Retrieve an inherited protected method
        Method m4 = ReflectionUtils.getMethod(SubClass.class, "baseMethod", int.class);
        assertNotNull("inherited protected method should be found", m4);
        assertEquals("declaring class should be BaseClass", BaseClass.class, m4.getDeclaringClass());

        // 5. Verify caching – the same Method instance is returned on a second lookup
        Method m1Again = ReflectionUtils.getMethod(SubClass.class, "foo");
        assertSame("cached method instance should be returned", m1, m1Again);

        // 6. IllegalArgumentException for null class argument
        try {
            ReflectionUtils.getMethod(null, "foo");
            fail("Expected IllegalArgumentException for null class");
        } catch (IllegalArgumentException ignored) { }

        // 7. IllegalArgumentException for null method name
        try {
            ReflectionUtils.getMethod(SubClass.class, null);
            fail("Expected IllegalArgumentException for null method name");
        } catch (IllegalArgumentException ignored) { }
    }
}
