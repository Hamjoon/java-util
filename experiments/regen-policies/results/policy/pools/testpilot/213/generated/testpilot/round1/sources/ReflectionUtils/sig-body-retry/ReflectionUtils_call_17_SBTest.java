package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Method;

public class ReflectionUtils_call_17_SBTest {

    // Simple class used for reflection calls
    public static class Sample {
        private final String prefix;

        public Sample(String prefix) {
            this.prefix = prefix;
        }

        public String concat(String suffix) {
            return prefix + suffix;
        }
    }

    @Test
    public void testCall() throws Exception {
        // ----- Successful invocation -----
        Sample sample = new Sample("hello");
        Method concatMethod = Sample.class.getMethod("concat", String.class);
        Object result = ReflectionUtils.call(sample, concatMethod, "World");
        assertEquals("helloWorld", result);

        // ----- Null Method argument -----
        try {
            // Cast null to Method to avoid ambiguity with the overload that takes a String method name
            ReflectionUtils.call(sample, (Method) null, "ignored");
            fail("Expected IllegalArgumentException for null Method");
        } catch (IllegalArgumentException e) {
            // Message should contain the class name of the instance
            assertThat(e.getMessage(), Matchers.containsString(sample.getClass().getName()));
        }

        // ----- Null instance argument -----
        try {
            ReflectionUtils.call(null, concatMethod, "ignored");
            fail("Expected IllegalArgumentException for null instance");
        } catch (IllegalArgumentException e) {
            // Message should contain the method name
            assertThat(e.getMessage(), Matchers.containsString(concatMethod.getName()));
        }
    }
}
