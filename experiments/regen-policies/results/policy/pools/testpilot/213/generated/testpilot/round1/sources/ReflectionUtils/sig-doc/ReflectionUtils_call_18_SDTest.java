package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ReflectionUtils#call(Object, String, Object...)}.
 */
public class ReflectionUtils_call_18_SDTest {

    /** Simple class with various methods to be invoked via reflection. */
    public static class Sample {
        public boolean flag = false;

        public String greet(String name) {
            return "Hello " + name;
        }

        public void setFlag(boolean flag) {
            this.flag = flag;
        }

        public int add(int a, int b) {
            return a + b;
        }

        public void throwChecked() throws Exception {
            throw new Exception("boom");
        }
    }

    @Test
    public void testCall() {
        Sample s = new Sample();

        // 1. Invoke a method that returns a value.
        Object greetResult = ReflectionUtils.call(s, "greet", "World");
        assertEquals("Hello World", greetResult);

        // 2. Invoke a void method – should return null and change state.
        Object voidResult = ReflectionUtils.call(s, "setFlag", true);
        assertNull(voidResult);
        assertTrue("Flag should be set to true", s.flag);

        // 3. Invoke a method with primitive arguments (auto‑boxing works).
        Object sumResult = ReflectionUtils.call(s, "add", 3, 4);
        assertEquals(7, sumResult);

        // 4. Attempt to call a non‑existent method – expect IllegalArgumentException.
        try {
            ReflectionUtils.call(s, "nonexistentMethod");
            fail("Expected IllegalArgumentException for missing method");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        // 5. Pass a null instance – expect IllegalArgumentException.
        try {
            ReflectionUtils.call(null, "greet", "test");
            fail("Expected IllegalArgumentException for null instance");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        // 6. Invoke a method that throws a checked exception – should be wrapped in RuntimeException.
        try {
            ReflectionUtils.call(s, "throwChecked");
            fail("Expected RuntimeException wrapping the checked exception");
        } catch (RuntimeException e) {
            assertThat(e.getCause(), Matchers.instanceOf(Exception.class));
            assertEquals("boom", e.getCause().getMessage());
        }
    }
}
