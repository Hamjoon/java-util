package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

public class ReflectionUtils_call_8_STest {

    @Test
    public void testCall() throws Exception {
        // ----- instance method -----
        TestTarget target = new TestTarget();
        Method concatMethod = TestTarget.class.getMethod("concat", String.class, String.class);
        Object concatResult = ReflectionUtils.call(target, concatMethod, "Hello", "World");
        assertEquals("HelloWorld", concatResult);

        // ----- static method -----
        Method staticAddMethod = TestTarget.class.getMethod("staticAdd", int.class, int.class);
        // For static methods ReflectionUtils expects a non‑null target; passing the Class object works.
        Object staticResult = ReflectionUtils.call(TestTarget.class, staticAddMethod, 3, 4);
        assertEquals(7, ((Integer) staticResult).intValue());

        // ----- void method with side‑effect -----
        Method setFlagMethod = TestTarget.class.getMethod("setFlag");
        ReflectionUtils.call(target, setFlagMethod);
        assertTrue("Flag should be set by setFlag()", target.isFlagSet());
    }

    // Simple helper class used for reflection calls
    public static class TestTarget {
        private boolean flag = false;

        public String concat(String a, String b) {
            return a + b;
        }

        public static int staticAdd(int x, int y) {
            return x + y;
        }

        public void setFlag() {
            this.flag = true;
        }

        public boolean isFlagSet() {
            return flag;
        }
    }
}
