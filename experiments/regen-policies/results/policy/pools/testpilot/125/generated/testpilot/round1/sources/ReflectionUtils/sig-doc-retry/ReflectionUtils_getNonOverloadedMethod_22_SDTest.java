package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class ReflectionUtils_getNonOverloadedMethod_22_SDTest {

    // Class with a single, non‑overloaded no‑arg method
    static class SingleMethod {
        public void foo() {}
    }

    // Class with an overloaded method name
    static class OverloadedMethod {
        public void bar() {}
        public void bar(int x) {}
    }

    // Class with no methods of the requested name
    static class NoMethod {}

    @Test
    public void testGetNonOverloadedMethod() throws Exception {
        // ---- Successful lookup -------------------------------------------------
        Method method = ReflectionUtils.getNonOverloadedMethod(SingleMethod.class, "foo");
        assertNotNull("Method should be found", method);
        assertEquals("Method name should match", "foo", method.getName());
        assertEquals("Declaring class should be SingleMethod", SingleMethod.class, method.getDeclaringClass());

        // ---- Missing method should raise IllegalArgumentException ----------------
        try {
            ReflectionUtils.getNonOverloadedMethod(NoMethod.class, "missing");
            fail("Expected IllegalArgumentException for a missing method");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("not found"));
        }

        // ---- Overloaded method should raise IllegalArgumentException -------------
        try {
            ReflectionUtils.getNonOverloadedMethod(OverloadedMethod.class, "bar");
            fail("Expected IllegalArgumentException for an overloaded method");
        } catch (IllegalArgumentException e) {
            // The actual message mentions that the method is overloaded/ambiguous.
            // Adjust the assertion to match the real message.
            assertThat(e.getMessage(), Matchers.containsString("overloaded"));
        }
    }
}
