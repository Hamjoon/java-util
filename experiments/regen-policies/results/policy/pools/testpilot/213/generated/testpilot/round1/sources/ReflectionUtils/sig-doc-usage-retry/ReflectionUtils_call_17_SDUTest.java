package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.lang.reflect.Method;

/**
 * Tests for {@link ReflectionUtils#call(Object, Method, Object...)}.
 */
public class ReflectionUtils_call_17_SDUTest {

    // Simple class used for reflection calls
    public static class Sample {
        public String greet(String name) {
            return "Hello " + name;
        }

        public void doNothing() {
            // intentionally empty
        }

        public void throwChecked() throws Exception {
            throw new Exception("boom");
        }
    }

    @Test
    public void testCall() throws Exception {
        Sample sample = new Sample();

        // 1. Successful call returning a value
        Method greetMethod = ReflectionUtils.getMethod(Sample.class, "greet", String.class);
        Object greetResult = ReflectionUtils.call(sample, greetMethod, "World");
        assertEquals("Hello World", greetResult);

        // 2. Successful call to a void method (should return null)
        Method voidMethod = ReflectionUtils.getMethod(Sample.class, "doNothing");
        Object voidResult = ReflectionUtils.call(sample, voidMethod);
        assertNull(voidResult);

        // 3. Method that throws a checked exception – should be wrapped in RuntimeException
        Method throwsMethod = ReflectionUtils.getMethod(Sample.class, "throwChecked");
        try {
            ReflectionUtils.call(sample, throwsMethod);
            fail("Expected RuntimeException to be thrown");
        } catch (RuntimeException e) {
            assertThat(e.getCause(), Matchers.instanceOf(Exception.class));
            assertEquals("boom", e.getCause().getMessage());
        }

        // 4. Null method argument – should throw IllegalArgumentException
        try {
            // Cast null to Method to disambiguate the overloaded call() methods
            ReflectionUtils.call(sample, (Method) null);
            fail("Expected IllegalArgumentException for null method");
        } catch (IllegalArgumentException e) {
            // expected
        }

        // 5. Null instance argument – should throw IllegalArgumentException
        try {
            ReflectionUtils.call(null, greetMethod, "test");
            fail("Expected IllegalArgumentException for null instance");
        } catch (IllegalArgumentException e) {
            // expected
        }
    }
}
