package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ReflectionUtils#call(Object, String, Object...)}.
 */
public class ReflectionUtils_call_9_SBTest {

    /** Simple bean used for reflective calls. */
    public static class TestBean {
        public int add(int a, int b) {
            return a + b;
        }

        public String concat(String a, String b) {
            return a + b;
        }

        public void explode() {
            throw new IllegalArgumentException("boom");
        }
    }

    @Test
    public void testCall() {
        TestBean bean = new TestBean();

        // ----- successful invocation with primitive return -----
        Object sum = ReflectionUtils.call(bean, "add", 2, 3);
        assertEquals("add(2,3) should return 5", 5, sum);

        // ----- successful invocation with object return -----
        Object cat = ReflectionUtils.call(bean, "concat", "cat", "nap");
        assertEquals("concat should join strings", "catnap", cat);

        // ----- invocation of method that throws an exception -----
        try {
            ReflectionUtils.call(bean, "explode");
            fail("Expected RuntimeException wrapping IllegalArgumentException");
        } catch (RuntimeException e) {
            // The cause should be the original IllegalArgumentException
            assertThat(e.getCause(), Matchers.instanceOf(IllegalArgumentException.class));
            assertEquals("boom", e.getCause().getMessage());
        }
    }
}
