package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

public class ReflectionUtils_call_16_STest {

    // Simple helper class with instance and static methods to be invoked via ReflectionUtils.call
    private static class Sample {
        public String greet(String name) {
            return "Hello " + name;
        }

        public static int add(int a, int b) {
            return a + b;
        }
    }

    @Test
    public void testCall() throws Exception {
        // ----- Test instance method invocation -----
        Method greetMethod = Sample.class.getDeclaredMethod("greet", String.class);
        Sample sampleInstance = new Sample();
        Object greetResult = ReflectionUtils.call(sampleInstance, greetMethod, new Object[]{"World"});
        assertEquals("Hello World", greetResult);

        // ----- Test static method invocation (null instance) -----
        Method addMethod = Sample.class.getDeclaredMethod("add", int.class, int.class);
        Object addResult = ReflectionUtils.call(null, addMethod, new Object[]{3, 4});
        assertEquals(7, addResult);
    }
}
