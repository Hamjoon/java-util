package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

public class ReflectionUtils_getMethod_20_SBTest {

    // Simple class hierarchy to exercise the selector logic
    static class Base {
        private void foo() { }
        protected void bar(int a, String b) { }
        public void baz(Object o) { }
    }

    static class Derived extends Base {
        // overload, not an override of Base.foo()
        public void foo(String s) { }
        // override Base.bar(...)
        @Override
        protected void bar(int a, String b) { }
    }

    @Test
    public void testGetMethod() throws Exception {
        Derived instance = new Derived();

        // 1. Zero‑arg method defined only in Base (private)
        Method mFooBase = ReflectionUtils.getMethod(instance, "foo", 0);
        assertNotNull("Method foo() should be found", mFooBase);
        assertEquals("Declaring class should be Base", Base.class, mFooBase.getDeclaringClass());
        assertTrue("Method should be accessible after ReflectionUtils processing", mFooBase.isAccessible());

        // 2. One‑arg overload defined in Derived – should be found for argCount 1
        Method mFooDerived = ReflectionUtils.getMethod(instance, "foo", 1);
        assertNotNull("Method foo(String) should be found", mFooDerived);
        assertEquals("Declaring class should be Derived", Derived.class, mFooDerived.getDeclaringClass());
        assertTrue("Method should be accessible after ReflectionUtils processing", mFooDerived.isAccessible());

        // 2b. Non‑existent overload with argCount 2 should throw IllegalArgumentException
        try {
            ReflectionUtils.getMethod(instance, "foo", 2);
            fail("Expected IllegalArgumentException for non‑existent foo with 2 args");
        } catch (IllegalArgumentException e) {
            // expected
        }

        // 3. Two‑arg method overridden in Derived
        Method mBar = ReflectionUtils.getMethod(instance, "bar", 2);
        assertNotNull("Method bar(int,String) should be found", mBar);
        assertEquals("Declaring class should be Derived (override)", Derived.class, mBar.getDeclaringClass());

        // 4. One‑arg method inherited from Base
        Method mBaz = ReflectionUtils.getMethod(instance, "baz", 1);
        assertNotNull("Method baz(Object) should be found", mBaz);
        assertEquals("Declaring class should be Base", Base.class, mBaz.getDeclaringClass());

        // 5. Verify caching – second call returns the same Method instance
        Method mBarAgain = ReflectionUtils.getMethod(instance, "bar", 2);
        assertSame("Cached method should be returned on second lookup", mBar, mBarAgain);

        // 6. Negative argument count should throw IllegalArgumentException
        try {
            ReflectionUtils.getMethod(instance, "baz", -1);
            fail("Expected IllegalArgumentException for negative argCount");
        } catch (IllegalArgumentException e) {
            // expected
        }

        // 7. Non‑existent method name should throw IllegalArgumentException
        try {
            ReflectionUtils.getMethod(instance, "nonExistent", 0);
            fail("Expected IllegalArgumentException for unknown method name");
        } catch (IllegalArgumentException e) {
            // expected
        }
    }
}
