package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class ReflectionUtils_call_17_SUTest {

    // Simple class used for reflection calls
    private static class TestClass {
        private boolean flag = false;

        public String greet(String name) {
            return "Hello " + name;
        }

        public static int add(int a, int b) {
            return a + b;
        }

        public void setFlag() {
            this.flag = true;
        }

        public boolean isFlagSet() {
            return flag;
        }
    }

    @Test
    public void testCall() throws Exception {
        // ----- Instance method test -----
        TestClass instance = new TestClass();
        Method greetMethod = ReflectionUtils.getMethod(TestClass.class, "greet", String.class);
        Object greetResult = ReflectionUtils.call(instance, greetMethod, "World");
        assertEquals("Hello World", greetResult);

        // ----- Static method test (use the class as the target) -----
        Method addMethod = ReflectionUtils.getMethod(TestClass.class, "add", int.class, int.class);
        // For static methods ReflectionUtils.call expects a non‑null target; passing the Class object works.
        Object addResult = ReflectionUtils.call(TestClass.class, addMethod, 3, 4);
        assertEquals(7, ((Integer) addResult).intValue());

        // ----- Void method test (ensure it runs without error) -----
        Method setFlagMethod = ReflectionUtils.getMethod(TestClass.class, "setFlag");
        ReflectionUtils.call(instance, setFlagMethod);
        assertTrue("Flag should be set after invoking setFlag()", instance.isFlagSet());
    }
}
