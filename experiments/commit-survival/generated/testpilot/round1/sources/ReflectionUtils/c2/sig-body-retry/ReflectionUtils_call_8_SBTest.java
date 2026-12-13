package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class ReflectionUtils_call_8_SBTest {

    // Simple bean used for all test scenarios
    public static class TestBean {
        public String greet(String name) {
            return "Hello " + name;
        }

        private String secret() {
            return "secret";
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
        Object greetResult = ReflectionUtils.call(bean, greetMethod, "World");
        assertEquals("Hello World", greetResult);

        // -----------------------------------------------------------------
        // 2. Null Method argument
        // -----------------------------------------------------------------
        try {
            // Cast null to Method to disambiguate the overloaded call() methods
            ReflectionUtils.call(bean, (Method) null);
            fail("Expected IllegalArgumentException for null Method");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(),
                    Matchers.containsString("null Method passed to ReflectionUtils.call()"));
            assertThat(e.getMessage(), Matchers.containsString(bean.getClass().getName()));
        }

        // -----------------------------------------------------------------
        // 3. Null bean argument
        // -----------------------------------------------------------------
        try {
            ReflectionUtils.call(null, greetMethod);
            fail("Expected IllegalArgumentException for null bean");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(),
                    Matchers.containsString("Cannot call [greet()] on a null object."));
        }

        // -----------------------------------------------------------------
        // 4. IllegalAccessException handling (private method, not made accessible)
        // -----------------------------------------------------------------
        Method secretMethod = TestBean.class.getDeclaredMethod("secret"); // private
        try {
            ReflectionUtils.call(bean, secretMethod);
            fail("Expected RuntimeException wrapping IllegalAccessException");
        } catch (RuntimeException e) {
            assertThat(e.getMessage(),
                    Matchers.containsString("IllegalAccessException occurred attempting to reflectively call method"));
            assertTrue(e.getCause() instanceof IllegalAccessException);
        }

        // -----------------------------------------------------------------
        // 5. InvocationTargetException handling (method throws an exception)
        // -----------------------------------------------------------------
        Method explodeMethod = TestBean.class.getMethod("explode");
        try {
            ReflectionUtils.call(bean, explodeMethod);
            fail("Expected RuntimeException wrapping target exception");
        } catch (RuntimeException e) {
            assertThat(e.getMessage(),
                    Matchers.containsString("Exception thrown inside reflectively called method"));
            assertTrue(e.getCause() instanceof IllegalStateException);
            assertEquals("boom", e.getCause().getMessage());
        }
    }
}
