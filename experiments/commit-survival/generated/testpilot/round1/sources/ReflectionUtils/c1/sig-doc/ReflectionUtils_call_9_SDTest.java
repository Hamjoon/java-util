package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ReflectionUtils_call_9_SDTest {

    /** Simple bean used for reflective calls */
    private static class TestBean {
        private int counter = 0;

        public String concat(String a, String b) {
            return a + b;
        }

        public int add(int x, int y) {
            return x + y;
        }

        public String echo(String s) {
            return s == null ? "null" : s;
        }

        public void increment() {
            counter++;
        }

        public int getCounter() {
            return counter;
        }
    }

    @Test
    public void testCall() {
        TestBean bean = new TestBean();

        // 1. Call a method with two String arguments and verify the result.
        Object result1 = ReflectionUtils.call(bean, "concat", new Object[]{"Hello ", "World"});
        assertEquals("Hello World", result1);

        // 2. Call the same method again (same name & arg count) to ensure the internal cache does not break the call.
        Object result1Cached = ReflectionUtils.call(bean, "concat", new Object[]{"Foo", "Bar"});
        assertEquals("FooBar", result1Cached);

        // 3. Call a method with primitive int arguments (auto‑unboxing should work).
        Object result2 = ReflectionUtils.call(bean, "add", new Object[]{5, 7});
        assertEquals(12, result2);

        // 4. Call a method with a null argument – the method should receive null and behave accordingly.
        Object result3 = ReflectionUtils.call(bean, "echo", new Object[]{null});
        assertEquals("null", result3);

        // 5. Call a void method and verify its side‑effect.
        assertEquals(0, bean.getCounter());
        ReflectionUtils.call(bean, "increment", new Object[]{});
        assertEquals(1, bean.getCounter());

        // 6. Verify that calling a method with no arguments works (increment again).
        ReflectionUtils.call(bean, "increment", new Object[]{});
        assertThat(bean.getCounter(), is(2));
    }
}
