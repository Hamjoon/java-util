package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

/**
 * Tests for {@link ReflectionUtils#call(Object, Method, Object[])}.
 */
public class ReflectionUtils_call_17_SDTest {

    /** Simple class used for reflective calls. */
    private static class Sample {
        public String greet(String name) {
            return "Hello " + name;
        }

        public void doNothing() {
            // intentionally empty
        }

        public void explode() throws Exception {
            throw new Exception("boom");
        }
    }

    @Test
    public void testCall() throws Exception {
        Sample sample = new Sample();

        // 1. Normal method returning a value
        Method greetMethod = Sample.class.getMethod("greet", String.class);
        Object greetResult = ReflectionUtils.call(sample, greetMethod, new Object[]{"World"});
        assertEquals("Hello World", greetResult);

        // 2. Void method should return null
        Method voidMethod = Sample.class.getMethod("doNothing");
        Object voidResult = ReflectionUtils.call(sample, voidMethod, new Object[]{});
        assertNull(voidResult);

        // 3. Method that throws a checked exception – should be wrapped in RuntimeException
        Method explodeMethod = Sample.class.getMethod("explode");
        try {
            ReflectionUtils.call(sample, explodeMethod, new Object[]{});
            fail("Expected RuntimeException wrapping the original exception");
        } catch (RuntimeException e) {
            assertNotNull(e.getCause());
            assertEquals("boom", e.getCause().getMessage());
        }

        // 4. Null method argument – should throw IllegalArgumentException
        try {
            ReflectionUtils.call(sample, (Method) null, new Object[]{});
            fail("Expected IllegalArgumentException for null method");
        } catch (IllegalArgumentException e) {
            // expected
        }

        // 5. Null instance argument – should throw IllegalArgumentException
        try {
            ReflectionUtils.call(null, greetMethod, new Object[]{"test"});
            fail("Expected IllegalArgumentException for null instance");
        } catch (IllegalArgumentException e) {
            // expected
        }
    }
}
