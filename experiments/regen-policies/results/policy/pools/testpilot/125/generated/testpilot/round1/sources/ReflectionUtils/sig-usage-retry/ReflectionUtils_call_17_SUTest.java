package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import static org.junit.Assert.*;

public class ReflectionUtils_call_17_SUTest {

    /** Simple class used for reflection calls */
    public static class Sample {
        public String concat(String a, String b) {
            return a + b;
        }

        public int add(int x, int y) {
            return x + y;
        }

        public String noArgs() {
            return "ok";
        }

        public String overloaded(Object o) {
            return "obj";
        }

        public String overloaded(String s) {
            return "str";
        }
    }

    @Test
    public void testCall() {
        Sample sample = new Sample();

        // 1. invoke a method with two String arguments
        Object concatResult = ReflectionUtils.call(sample, "concat", new Class[]{String.class, String.class},
                                                   "Hello, ", "World!");
        assertEquals("Hello, World!", concatResult);

        // 2. invoke a method with primitive int arguments (auto‑boxing works)
        Object addResult = ReflectionUtils.call(sample, "add", new Class[]{int.class, int.class},
                                                3, 7);
        assertEquals(10, ((Number) addResult).intValue());

        // 3. invoke a no‑arg method
        Object noArgsResult = ReflectionUtils.call(sample, "noArgs");
        assertEquals("ok", noArgsResult);

        // 4. invoke overloaded method – String argument should pick the String overload
        Object overloadedStr = ReflectionUtils.call(sample, "overloaded", new Class[]{String.class},
                                                    "test");
        assertEquals("str", overloadedStr);

        // 5. invoke overloaded method – Integer argument should pick the Object overload
        Object overloadedObj = ReflectionUtils.call(sample, "overloaded", new Class[]{Object.class},
                                                    Integer.valueOf(42));
        assertEquals("obj", overloadedObj);
    }
}
