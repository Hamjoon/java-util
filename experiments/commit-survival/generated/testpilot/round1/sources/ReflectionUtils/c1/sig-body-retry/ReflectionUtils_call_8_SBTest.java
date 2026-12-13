package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class ReflectionUtils_call_8_SBTest {

    // Simple bean used for testing various reflection scenarios
    static class TestBean {
        public String greet(String name) {
            return "Hello " + name;
        }

        public void explode() {
            throw new IllegalStateException("boom");
        }
    }

    @Test
    public void testCall() throws Exception {
        TestBean bean = new TestBean();

        // -----------------------------------------------------------------
        // 1. Successful invocation
        // -----------------------------------------------------------------
        Method greetMethod = TestBean.class.getMethod("greet", String.class);
        Object result = ReflectionUtils.call(bean, greetMethod, "World");
        assertEquals("Hello World", result);

        // -----------------------------------------------------------------
        // 2. Null Method argument → IllegalArgumentException
        // -----------------------------------------------------------------
        try {
            // Cast null to Method to disambiguate the overloaded call() method
            ReflectionUtils.call(bean, (Method) null, "arg");
            fail("Expected IllegalArgumentException for null Method");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(),
                    Matchers.containsString("null Method passed to ReflectionUtils.call()"));
            assertThat(e.getMessage(),
                    Matchers.containsString(bean.getClass().getName()));
        }

        // -----------------------------------------------------------------
        // 3. Null bean argument → IllegalArgumentException
        // -----------------------------------------------------------------
        try {
            ReflectionUtils.call(null, greetMethod, "arg");
            fail("Expected IllegalArgumentException for null bean");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(),
                    Matchers.containsString("Cannot call [greet()] on a null object."));
        }

        // -----------------------------------------------------------------
        // 4. Target method throws an exception → RuntimeException wrapper
        // -----------------------------------------------------------------
        Method explodeMethod = TestBean.class.getMethod("explode");
        try {
            ReflectionUtils.call(bean, explodeMethod);
            fail("Expected RuntimeException wrapping the target exception");
        } catch (RuntimeException e) {
            assertThat(e.getMessage(),
                    Matchers.containsString("Exception thrown inside reflectively called method: explode()"));
            assertTrue(e.getCause() instanceof IllegalStateException);
            assertEquals("boom", e.getCause().getMessage());
        }
    }
}
