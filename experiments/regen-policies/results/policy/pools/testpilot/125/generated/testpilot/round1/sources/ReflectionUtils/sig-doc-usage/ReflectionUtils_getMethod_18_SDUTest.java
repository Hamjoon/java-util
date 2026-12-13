package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class ReflectionUtils_getMethod_18_SDUTest {

    // -----------------------------------------------------------------
    // Helper classes used for the test
    // -----------------------------------------------------------------
    static class Base {
        @SuppressWarnings("unused")
        private String privateMethod(String s) {
            return "base:" + s;
        }
    }

    static class Derived extends Base {
        @SuppressWarnings("unused")
        protected int protectedMethod(int i) {
            return i * 2;
        }

        @SuppressWarnings("unused")
        public String overloadedMethod(String s) {
            return "one:" + s;
        }

        @SuppressWarnings("unused")
        public String overloadedMethod(String s, int i) {
            return "two:" + s + i;
        }
    }

    @Test
    public void testGetMethod() {
        // 1. Retrieve a private method declared in a superclass
        Method privateM = ReflectionUtils.getMethod(Derived.class, "privateMethod", String.class);
        assertNotNull("privateMethod should be found", privateM);
        assertEquals("privateMethod", privateM.getName());
        assertEquals(Base.class, privateM.getDeclaringClass());
        // The method should be made accessible
        assertTrue("privateMethod should be accessible", privateM.isAccessible());

        // 2. Retrieve a protected method declared in the class itself
        Method protectedM = ReflectionUtils.getMethod(Derived.class, "protectedMethod", int.class);
        assertNotNull("protectedMethod should be found", protectedM);
        assertEquals("protectedMethod", protectedM.getName());
        assertEquals(Derived.class, protectedM.getDeclaringClass());
        assertTrue("protectedMethod should be accessible", protectedM.isAccessible());

        // 3. Retrieve an overloaded method – the one‑argument version
        Method overloadOne = ReflectionUtils.getMethod(Derived.class, "overloadedMethod", String.class);
        assertNotNull("overloadedMethod(String) should be found", overloadOne);
        assertEquals("overloadedMethod", overloadOne.getName());
        assertEquals(Derived.class, overloadOne.getDeclaringClass());
        assertEquals(1, overloadOne.getParameterCount());
        assertEquals(String.class, overloadOne.getParameterTypes()[0]);

        // 4. Verify that a non‑existent method returns null
        Method missing = ReflectionUtils.getMethod(Derived.class, "nonExistent", int.class);
        assertNull("nonExistent method should return null", missing);

        // 5. Verify IllegalArgumentException for null class or method name
        try {
            ReflectionUtils.getMethod(null, "anyMethod");
            fail("Expected IllegalArgumentException for null class");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        try {
            ReflectionUtils.getMethod(Derived.class, null);
            fail("Expected IllegalArgumentException for null method name");
        } catch (IllegalArgumentException expected) {
            // expected
        }
    }
}
