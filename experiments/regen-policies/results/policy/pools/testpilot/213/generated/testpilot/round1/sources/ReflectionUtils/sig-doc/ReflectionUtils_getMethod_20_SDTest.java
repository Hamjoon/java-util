package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

public class ReflectionUtils_getMethod_20_SDTest {

    // Helper classes for testing
    static class Base {
        // protected method with one argument
        protected void bar(int x) { /* no‑op */ }
    }

    static class Sub extends Base {
        // public override – more accessible and more specific
        @Override
        public void bar(int x) { /* no‑op */ }
    }

    static class TestClass {
        // private zero‑arg method
        private void foo() { /* no‑op */ }

        // two overloads with same name and arg count (2)
        private void baz(int a, int b) { /* no‑op */ }

        public void baz(String s, int i) { /* no‑op */ }
    }

    @Test
    public void testGetMethod() {
        // Instance that contains all the methods we will query
        Sub instance = new Sub();

        // -----------------------------------------------------------------
        // 1. Verify that the most accessible, most specific method is chosen
        //    for name "bar" with a single argument.
        // -----------------------------------------------------------------
        Method barMethod = ReflectionUtils.getMethod(instance, "bar", 1);
        assertNotNull("Method 'bar' should be found", barMethod);
        // The method should be the one declared in Sub (most specific)
        assertEquals("Method should be declared in Sub", Sub.class, barMethod.getDeclaringClass());
        // And it should be public (higher accessibility)
        assertTrue("Method should be public", Modifier.isPublic(barMethod.getModifiers()));

        // -----------------------------------------------------------------
        // 2. Verify that a private zero‑arg method is returned and made accessible
        // -----------------------------------------------------------------
        // Use a TestClass instance for this part
        TestClass tc = new TestClass();
        Method fooMethod = ReflectionUtils.getMethod(tc, "foo", 0);
        assertNotNull("Method 'foo' should be found", fooMethod);
        assertEquals("Method should be declared in TestClass", TestClass.class, fooMethod.getDeclaringClass());
        assertTrue("Method should be private", Modifier.isPrivate(fooMethod.getModifiers()));
        // The utility should have made it accessible
        assertTrue("Method should be accessible", fooMethod.isAccessible() || fooMethod.canAccess(tc));
        // Invoke it to ensure no IllegalAccessException
        try {
            fooMethod.invoke(tc);
        } catch (Exception e) {
            fail("Invocation of private method 'foo' failed: " + e);
        }

        // -----------------------------------------------------------------
        // 3. Verify deterministic selection when multiple methods have the same
        //    name and argument count but different visibility.
        // -----------------------------------------------------------------
        Method bazMethod = ReflectionUtils.getMethod(tc, "baz", 2);
        assertNotNull("Method 'baz' should be found", bazMethod);
        assertEquals("Method should be declared in TestClass", TestClass.class, bazMethod.getDeclaringClass());
        // The public overload should win over the private one
        assertTrue("Method should be public", Modifier.isPublic(bazMethod.getModifiers()));

        // -----------------------------------------------------------------
        // 4. Verify that a missing method results in IllegalArgumentException
        // -----------------------------------------------------------------
        try {
            ReflectionUtils.getMethod(tc, "nonExistentMethod", 1);
            fail("Expected IllegalArgumentException for missing method");
        } catch (IllegalArgumentException expected) {
            // Expected path – test passes
        }
    }
}
