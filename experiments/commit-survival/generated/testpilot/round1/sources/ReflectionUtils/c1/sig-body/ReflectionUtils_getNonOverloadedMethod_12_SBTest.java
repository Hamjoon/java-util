package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ReflectionUtils_getNonOverloadedMethod_12_SBTest {

    // Simple class with a single, non‑overloaded public method.
    static class Sample {
        public void greet() { /* no‑op */ }
    }

    @Test
    public void testGetNonOverloadedMethod() {
        // 1. Normal lookup – method should be found and cached.
        Method firstCall = ReflectionUtils.getNonOverloadedMethod(Sample.class, "greet");
        assertNotNull("Method should not be null", firstCall);
        assertEquals("Method name must match", "greet", firstCall.getName());

        Method secondCall = ReflectionUtils.getNonOverloadedMethod(Sample.class, "greet");
        // The cached Method instance should be the same object.
        assertSame("Subsequent call should return the cached Method instance", firstCall, secondCall);

        // 2. Null class argument – expect IllegalArgumentException with appropriate message.
        try {
            ReflectionUtils.getNonOverloadedMethod(null, "greet");
            fail("Expected IllegalArgumentException for null class");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("null class"));
        }

        // 3. Null method name – expect IllegalArgumentException with appropriate message.
        try {
            ReflectionUtils.getNonOverloadedMethod(Sample.class, null);
            fail("Expected IllegalArgumentException for null method name");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("null method name"));
        }

        // 4. Method not present – expect IllegalArgumentException indicating not found.
        try {
            ReflectionUtils.getNonOverloadedMethod(Sample.class, "doesNotExist");
            fail("Expected IllegalArgumentException for missing method");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), allOf(
                    containsString("doesNotExist"),
                    containsString("not found"),
                    containsString(Sample.class.getName())
            ));
        }
    }
}
