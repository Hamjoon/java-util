package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class ReflectionUtils_getMethod_19_SBTest {

    // Simple class hierarchy to exercise method lookup, inheritance and visibility
    static class Base {
        private void bar() { /* no‑op */ }

        protected void foo(String s) { /* no‑op */ }
    }

    static class Derived extends Base {
        public void baz() { /* no‑op */ }

        // overload of foo with a *different* number of parameters – should not be selected
        // when argCount = 1 and name = "foo"
        public void foo(int i, int j) { /* no‑op */ }
    }

    @Test
    public void testGetMethod() {
        Derived instance = new Derived();

        // 1. Public method declared in the concrete class
        Method bazMethod = ReflectionUtils.getMethod(instance, "baz", 0);
        assertNotNull(bazMethod);
        assertEquals("baz", bazMethod.getName());
        assertEquals(Derived.class, bazMethod.getDeclaringClass());

        // 2. Protected method inherited from superclass
        Method fooMethod = ReflectionUtils.getMethod(instance, "foo", 1);
        assertNotNull(fooMethod);
        assertEquals("foo", fooMethod.getName());
        assertEquals(Base.class, fooMethod.getDeclaringClass());

        // 3. Private method inherited from superclass – should be made accessible
        Method barMethod = ReflectionUtils.getMethod(instance, "bar", 0);
        assertNotNull(barMethod);
        assertEquals("bar", barMethod.getName());
        assertEquals(Base.class, barMethod.getDeclaringClass());
        assertTrue("Method should be accessible after ReflectionUtils processing", barMethod.isAccessible());

        // 4. Caching – subsequent call returns the exact same Method instance
        Method bazMethodAgain = ReflectionUtils.getMethod(instance, "baz", 0);
        assertSame("Method should be cached and identical on second lookup", bazMethod, bazMethodAgain);

        // 5. IllegalArgumentException for non‑existent method
        try {
            ReflectionUtils.getMethod(instance, "doesNotExist", 0);
            fail("Expected IllegalArgumentException for missing method");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        // 6. IllegalArgumentException for negative argument count
        try {
            ReflectionUtils.getMethod(instance, "baz", -1);
            fail("Expected IllegalArgumentException for negative argCount");
        } catch (IllegalArgumentException expected) {
            // expected
        }
    }
}
