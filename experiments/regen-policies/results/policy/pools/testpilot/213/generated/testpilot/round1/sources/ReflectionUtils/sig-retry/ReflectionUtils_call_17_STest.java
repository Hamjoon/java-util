package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

public class ReflectionUtils_call_17_STest {

    // Simple target class with various methods to be invoked via ReflectionUtils.call
    static class Target {
        private int add(int a, int b) {
            return a + b;
        }

        public static String staticConcat(String a, String b) {
            return a + b;
        }

        protected String greet(String name) {
            return "Hello, " + name;
        }
    }

    @Test
    public void testCall() throws Exception {
        // ----- Test invoking a private instance method -----
        Target instance = new Target();
        Method privateAdd = Target.class.getDeclaredMethod("add", int.class, int.class);
        // Ensure the private method is accessible before invoking via ReflectionUtils
        privateAdd.setAccessible(true);
        Object privateResult = ReflectionUtils.call(instance, privateAdd, new Object[]{3, 7});
        assertEquals("Private add method should return the sum of its arguments", 10, privateResult);

        // ----- Test invoking a protected instance method -----
        Method protectedGreet = Target.class.getDeclaredMethod("greet", String.class);
        // Ensure the protected method is accessible before invoking via ReflectionUtils
        protectedGreet.setAccessible(true);
        Object greetResult = ReflectionUtils.call(instance, protectedGreet, new Object[]{"World"});
        assertEquals("Protected greet method should return a greeting", "Hello, World", greetResult);

        // ----- Test invoking a public static method -----
        Method staticConcat = Target.class.getDeclaredMethod("staticConcat", String.class, String.class);
        // For static methods the instance argument is ignored; we can pass null
        Object staticResult = ReflectionUtils.call(null, staticConcat, new Object[]{"foo", "bar"});
        assertEquals("Static concat method should concatenate its arguments", "foobar", staticResult);
    }
}
