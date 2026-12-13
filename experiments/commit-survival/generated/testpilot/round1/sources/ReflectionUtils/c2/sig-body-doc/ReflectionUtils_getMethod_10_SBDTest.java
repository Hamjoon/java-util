package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class ReflectionUtils_getMethod_10_SBDTest {

    @Test
    public void testGetMethod() {
        // Arrange – a simple bean with two overloads
        TestBean bean = new TestBean();

        // Act – retrieve the zero‑argument method
        Method zeroMethod = ReflectionUtils.getMethod(bean, "zero", 0);
        // Assert – correct method is returned
        assertNotNull(zeroMethod);
        assertEquals("zero", zeroMethod.getName());
        assertEquals(0, zeroMethod.getParameterCount());

        // Act – retrieve the two‑argument method
        Method twoMethod = ReflectionUtils.getMethod(bean, "two", 2);
        // Assert – correct method is returned
        assertNotNull(twoMethod);
        assertEquals("two", twoMethod.getName());
        assertEquals(2, twoMethod.getParameterCount());

        // Act – call again to verify caching (same Method instance)
        Method zeroMethodAgain = ReflectionUtils.getMethod(bean, "zero", 0);
        // Assert – cached instance is returned
        assertSame(zeroMethod, zeroMethodAgain);

        // ---- Exception cases ----

        // Null bean
        try {
            ReflectionUtils.getMethod(null, "zero", 0);
            fail("Expected IllegalArgumentException for null bean");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("null instance"));
        }

        // Null method name
        try {
            ReflectionUtils.getMethod(bean, null, 0);
            fail("Expected IllegalArgumentException for null method name");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("null method name"));
        }

        // Method not found
        try {
            ReflectionUtils.getMethod(bean, "nonexistent", 0);
            fail("Expected IllegalArgumentException for missing method");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("not found"));
        }
    }

    // Simple test bean with overloaded methods
    public static class TestBean {
        public void zero() { }
        public void two(String s, int i) { }
    }
}
