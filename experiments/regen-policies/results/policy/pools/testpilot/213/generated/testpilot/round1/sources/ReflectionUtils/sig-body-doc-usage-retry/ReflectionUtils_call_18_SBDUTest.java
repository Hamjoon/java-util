package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ReflectionUtils#call(Object, String, Object[])}.
 */
public class ReflectionUtils_call_18_SBDUTest {

    /** Simple class used for reflection calls. */
    private static class TestClass {
        int value;

        public String greet(String name) {
            return "Hello " + name;
        }

        public void setValue(int v) {
            this.value = v;
        }

        public void explode() throws Exception {
            throw new Exception("boom");
        }

        // Overloaded method – same name, same parameter count (1) but different type.
        // This helps verify the “first matching method” rule.
        public String greet(Integer number) {
            return "Number " + number;
        }
    }

    @Test
    public void testCall() {
        TestClass obj = new TestClass();

        // ----- Successful invocation (non‑void) -----
        Object greetResult = ReflectionUtils.call(obj, "greet", "World");
        assertEquals("Hello World", greetResult);

        // ----- Successful invocation (void) -----
        ReflectionUtils.call(obj, "setValue", 42);
        assertEquals(42, obj.value);

        // ----- Method not found → IllegalArgumentException -----
        try {
            ReflectionUtils.call(obj, "nonExistentMethod");
            fail("Expected IllegalArgumentException for missing method");
        } catch (IllegalArgumentException e) {
            // expected
        }

        // ----- Null instance → IllegalArgumentException -----
        try {
            ReflectionUtils.call(null, "greet", "test");
            fail("Expected IllegalArgumentException for null instance");
        } catch (IllegalArgumentException e) {
            // expected
        }

        // ----- Null method name → IllegalArgumentException -----
        try {
            ReflectionUtils.call(obj, (String) null);
            fail("Expected IllegalArgumentException for null method name");
        } catch (IllegalArgumentException e) {
            // expected
        }

        // ----- Method that throws a checked exception → RuntimeException wrapping the cause -----
        try {
            ReflectionUtils.call(obj, "explode");
            fail("Expected RuntimeException wrapping the target exception");
        } catch (RuntimeException e) {
            assertThat(e.getCause(), Matchers.instanceOf(Exception.class));
            assertEquals("boom", e.getCause().getMessage());
        }

        // ----- Overloaded method selection (first match) -----
        // Both greet(String) and greet(Integer) have the same name and one parameter.
        // The implementation selects the first matching method it finds.
        // We verify that calling with an Integer argument invokes the Integer version.
        Object greetNumber = ReflectionUtils.call(obj, "greet", Integer.valueOf(7));
        assertEquals("Number 7", greetNumber);
    }
}
