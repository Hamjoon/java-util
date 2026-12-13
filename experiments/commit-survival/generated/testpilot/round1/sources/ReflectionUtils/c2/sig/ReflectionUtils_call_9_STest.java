package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReflectionUtils_call_9_STest {

    // Simple bean used for reflection calls
    public static class SampleBean {
        public String noArg() {
            return "noArg";
        }

        public String greet(String name) {
            return "Hello " + name;
        }

        public int add(int a, int b) {
            return a + b;
        }

        // Overloaded methods – we will invoke the one that matches the argument type
        public String overloaded(String s) {
            return "String:" + s;
        }

        public String overloaded(Integer i) {
            return "Int:" + i;
        }

        private String privateMethod() {
            return "private";
        }
    }

    @Test
    public void testCall() throws Exception {
        SampleBean bean = new SampleBean();

        // 1. No‑argument method
        Object noArgResult = ReflectionUtils.call(bean, "noArg");
        assertEquals("noArg", noArgResult);

        // 2. Method with a single String argument
        Object greetResult = ReflectionUtils.call(bean, "greet", "World");
        assertEquals("Hello World", greetResult);

        // 3. Method with primitive int arguments (passed as Integer wrappers)
        Object addResult = ReflectionUtils.call(bean, "add", 3, 4);
        assertEquals(7, ((Number) addResult).intValue());

        // 4. Overloaded method – ensure the Integer version is chosen when an Integer is supplied
        Object overloadedIntResult = ReflectionUtils.call(bean, "overloaded", Integer.valueOf(10));
        assertEquals("Int:10", overloadedIntResult);

        // 5. Overloaded method – ensure the String version is chosen when a String is supplied
        Object overloadedStrResult = ReflectionUtils.call(bean, "overloaded", "test");
        assertEquals("String:test", overloadedStrResult);

        // 6. Private method – ReflectionUtils should be able to access it
        Object privateResult = ReflectionUtils.call(bean, "privateMethod");
        assertEquals("private", privateResult);
    }
}
