package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;

public class ReflectionUtils_getNonOverloadedMethod_23_SBDTest {

    // Simple class with a single, non‑overloaded no‑arg method
    public static class Simple {
        public void foo() { }
    }

    // Class that overloads the method name "foo"
    public static class Overloaded {
        public void foo() { }
        public void foo(String s) { }
    }

    // Class that does not contain the requested method
    public static class NoMethod {
        public void somethingElse() { }
    }

    @Test
    public void testGetNonOverloadedMethod() {
        // ----- happy path: method exists and is not overloaded -----
        Method m = ReflectionUtils.getNonOverloadedMethod(Simple.class, "foo");
        assertNotNull("Method should be found", m);
        assertEquals("Method name should be 'foo'", "foo", m.getName());
        assertEquals("Declaring class should be Simple", Simple.class, m.getDeclaringClass());

        // ----- error path: overloaded method name -----
        try {
            ReflectionUtils.getNonOverloadedMethod(Overloaded.class, "foo");
            fail("Expected IllegalArgumentException for overloaded method");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("overloaded"));
        }

        // ----- error path: method does not exist -----
        try {
            ReflectionUtils.getNonOverloadedMethod(NoMethod.class, "bar");
            fail("Expected IllegalArgumentException for missing method");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("not found"));
        }
    }
}
