package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import static org.junit.Assert.*;

public class ReflectionUtils_getMethod_20_SBDTest {

    // Base class with a private method (2 args)
    static class BaseClass {
        @SuppressWarnings("unused")
        private void targetMethod(Object a, Object b) { /* no‑op */ }
    }

    // Subclass overrides with a protected method (2 args)
    static class SubClass extends BaseClass {
        @SuppressWarnings("unused")
        protected void targetMethod(Object a, Object b) { /* no‑op */ }
    }

    // Most specific subclass defines a public method (2 args)
    static class SubSubClass extends SubClass {
        @SuppressWarnings("unused")
        public void targetMethod(String a, String b) { /* no‑op */ }
    }

    @Test
    public void testGetMethod() {
        // Arrange
        SubSubClass instance = new SubSubClass();

        // Act – first lookup
        Method firstLookup = ReflectionUtils.getMethod(instance, "targetMethod", 2);

        // Assert – correct method selected according to priority rules
        assertNotNull("Method should not be null", firstLookup);
        assertEquals("Method should be declared in the most specific class",
                SubSubClass.class, firstLookup.getDeclaringClass());
        assertTrue("Method should be public",
                Modifier.isPublic(firstLookup.getModifiers()));

        // The method should be accessible; invoke it to verify
        try {
            firstLookup.invoke(instance, "arg1", "arg2");
        } catch (Exception e) {
            fail("Selected method should be invocable without IllegalAccessException: " + e);
        }

        // Act – second lookup (should hit the cache)
        Method secondLookup = ReflectionUtils.getMethod(instance, "targetMethod", 2);
        assertSame("Subsequent lookup should return the cached Method instance", firstLookup, secondLookup);

        // Negative test – method not present should throw IllegalArgumentException
        try {
            ReflectionUtils.getMethod(instance, "nonExistentMethod", 1);
            fail("Expected IllegalArgumentException for missing method");
        } catch (IllegalArgumentException expected) {
            // expected path
        }
    }
}
