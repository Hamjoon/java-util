package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class ReflectionUtils_getNonOverloadedMethod_12_SDTest {

    @Test
    public void testGetNonOverloadedMethod() {
        // ----- happy path: method exists and is not overloaded -----
        Method m = ReflectionUtils.getNonOverloadedMethod(SingleMethod.class, "foo");
        assertNotNull("Method should be found", m);
        assertEquals("Method name should be 'foo'", "foo", m.getName());
        assertEquals("Declaring class should be SingleMethod", SingleMethod.class, m.getDeclaringClass());

        // ----- error path: method is overloaded -----
        try {
            ReflectionUtils.getNonOverloadedMethod(Overloaded.class, "foo");
            fail("Expected IllegalArgumentException for overloaded method");
        } catch (IllegalArgumentException e) {
            // The exact message is not part of the contract, but it should indicate a problem
            assertThat(e.getMessage(), Matchers.containsString("overloaded"));
        }

        // ----- error path: method does not exist -----
        try {
            ReflectionUtils.getNonOverloadedMethod(NoMethod.class, "bar");
            fail("Expected IllegalArgumentException for missing method");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("not found"));
        }
    }

    // -----------------------------------------------------------------
    // Helper classes used for the test scenarios
    // -----------------------------------------------------------------
    static class SingleMethod {
        public void foo() { }
    }

    static class Overloaded {
        public void foo() { }
        public void foo(int x) { }
    }

    static class NoMethod {
        public void somethingElse() { }
    }
}
