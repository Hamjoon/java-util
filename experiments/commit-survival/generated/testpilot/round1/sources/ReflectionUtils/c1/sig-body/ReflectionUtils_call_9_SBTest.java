package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class ReflectionUtils_call_9_SBTest {

    // Simple bean used for reflection calls
    public static class SampleBean {
        public int add(int a, int b) {
            return a + b;
        }

        public void explode() {
            throw new IllegalStateException("boom");
        }
    }

    @Test
    public void testCall() {
        SampleBean bean = new SampleBean();

        // Successful invocation returning a value
        Object sum = ReflectionUtils.call(bean, "add", new Object[]{5, 7});
        assertEquals("The add method should return the sum of its arguments", 12, sum);

        // Invocation of a method that throws an exception – should be wrapped in RuntimeException
        try {
            ReflectionUtils.call(bean, "explode", new Object[]{});
            fail("Expected a RuntimeException to be thrown because the target method throws an exception");
        } catch (RuntimeException e) {
            // The cause should be the original IllegalStateException
            assertThat(e.getCause(), Matchers.instanceOf(IllegalStateException.class));
            assertEquals("boom", e.getCause().getMessage());
        }
    }
}
