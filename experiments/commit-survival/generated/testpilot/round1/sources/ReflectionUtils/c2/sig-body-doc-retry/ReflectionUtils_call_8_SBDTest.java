package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class ReflectionUtils_call_8_SBDTest {

    // Simple bean used for all reflective calls
    public static class TestBean {
        public String greet(String name) {
            return "Hello " + name;
        }

        private int secret() {
            return 42;
        }

        public void explode() throws Exception {
            throw new Exception("boom");
        }
    }

    @Test
    public void testCall() throws Exception {
        TestBean bean = new TestBean();

        // 1. Successful call
        Method greetMethod = TestBean.class.getMethod("greet", String.class);
        Object greetResult = ReflectionUtils.call(bean, greetMethod, "World");
        assertEquals("Hello World", greetResult);

        // 2. Null Method argument -> IllegalArgumentException
        try {
            // Cast null to Method to disambiguate the overloaded call() methods
            ReflectionUtils.call(bean, (Method) null);
            fail("Expected IllegalArgumentException for null Method");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("null Method passed"));
        }

        // 3. Null bean argument -> IllegalArgumentException
        try {
            ReflectionUtils.call(null, greetMethod);
            fail("Expected IllegalArgumentException for null bean");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Cannot call"));
        }

        // 4. IllegalAccessException (private method without setAccessible)
        Method secretMethod = TestBean.class.getDeclaredMethod("secret"); // private
        try {
            ReflectionUtils.call(bean, secretMethod);
            fail("Expected RuntimeException wrapping IllegalAccessException");
        } catch (RuntimeException e) {
            assertTrue(e.getCause() instanceof IllegalAccessException);
        }

        // 5. InvocationTargetException (method throws checked exception)
        Method explodeMethod = TestBean.class.getMethod("explode");
        try {
            ReflectionUtils.call(bean, explodeMethod);
            fail("Expected RuntimeException wrapping the target exception");
        } catch (RuntimeException e) {
            Throwable cause = e.getCause();
            assertNotNull("Cause should not be null", cause);
            assertEquals("boom", cause.getMessage());
        }
    }
}
