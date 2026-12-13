package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class ReflectionUtils_getNonOverloadedMethod_12_SBDTest {

    // Simple class used for reflection tests
    static class Sample {
        public void foo() {}
        public void bar(int x) {}
        // Overloaded methods – should trigger an error when looked up by name only
        public void over() {}
        public void over(String s) {}
    }

    @Test
    public void testGetNonOverloadedMethod() {
        // ----- Normal (non‑overloaded) lookup -----
        Method fooMethod = ReflectionUtils.getNonOverloadedMethod(Sample.class, "foo");
        assertNotNull("Method should be found", fooMethod);
        assertEquals("Method name should match", "foo", fooMethod.getName());
        assertEquals("Parameter count should be zero", 0, fooMethod.getParameterCount());

        // ----- Cache verification (same Method instance returned) -----
        Method fooMethodAgain = ReflectionUtils.getNonOverloadedMethod(Sample.class, "foo");
        assertSame("Method should be cached and identical on subsequent calls", fooMethod, fooMethodAgain);

        // ----- Overloaded method name should cause IllegalArgumentException -----
        try {
            ReflectionUtils.getNonOverloadedMethod(Sample.class, "over");
            fail("Expected IllegalArgumentException for overloaded method name");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("Method"));
        }

        // ----- Null class argument -----
        try {
            ReflectionUtils.getNonOverloadedMethod(null, "foo");
            fail("Expected IllegalArgumentException for null class");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("null class"));
        }

        // ----- Null method name argument -----
        try {
            ReflectionUtils.getNonOverloadedMethod(Sample.class, null);
            fail("Expected IllegalArgumentException for null method name");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("null method name"));
        }
    }
}
