package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

public class ReflectionUtils_getMethod_20_SBDUTest {

    // Superclass with a protected method
    static class SuperClass {
        protected String testMethod(String s, int i) {
            return "super:" + s + ":" + i;
        }
    }

    // Subclass that declares a *different* private method (different signature, so no override)
    static class SubClass extends SuperClass {
        @SuppressWarnings("unused")
        private String testMethod(String s) {
            return "sub:" + s;
        }
    }

    @Test
    public void testGetMethod() throws Exception {
        // Instance to search on
        SubClass instance = new SubClass();

        // 1. Retrieve the method – should pick the protected method from SuperClass
        Method m = ReflectionUtils.getMethod(instance, "testMethod", 2);
        assertNotNull("Method should not be null", m);
        assertEquals("Method should be declared in SuperClass (higher accessibility wins)",
                SuperClass.class, m.getDeclaringClass());

        // 2. Verify the method is accessible and can be invoked
        assertTrue("Method should be accessible after lookup", m.canAccess(instance));
        String result = (String) m.invoke(instance, "hello", 42);
        assertThat(result, is("super:hello:42"));

        // 3. Verify caching – second lookup returns the same Method instance
        Method m2 = ReflectionUtils.getMethod(instance, "testMethod", 2);
        assertSame("Method instances should be cached and identical", m, m2);

        // 4. Verify that a missing method results in IllegalArgumentException
        try {
            ReflectionUtils.getMethod(instance, "nonExistentMethod", 1);
            fail("Expected IllegalArgumentException for missing method");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("nonExistentMethod"));
        }
    }
}
