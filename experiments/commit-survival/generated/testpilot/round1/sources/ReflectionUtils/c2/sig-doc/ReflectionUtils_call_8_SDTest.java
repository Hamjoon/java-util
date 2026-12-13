package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.lang.reflect.Method;

public class ReflectionUtils_call_8_SDTest {

    @Test
    public void testCall() throws Exception {
        // Simple target class with methods to invoke reflectively
        class Target {
            public String concat(String a, String b) {
                return a + b;
            }

            public void throwException() {
                throw new IllegalStateException("boom");
            }
        }

        Target target = new Target();

        // ---- Successful reflective call ----
        Method concatMethod = Target.class.getMethod("concat", String.class, String.class);
        Object result = ReflectionUtils.call(target, concatMethod, "hello", "world");
        assertEquals("helloworld", result);

        // ---- Exception handling (InvocationTargetException wrapped) ----
        Method exceptionMethod = Target.class.getMethod("throwException");
        try {
            ReflectionUtils.call(target, exceptionMethod);
            fail("Expected RuntimeException to be thrown");
        } catch (RuntimeException e) {
            // The original IllegalStateException should be the cause
            assertThat(e.getCause(), Matchers.instanceOf(IllegalStateException.class));
            assertEquals("boom", e.getCause().getMessage());
        }
    }
}
