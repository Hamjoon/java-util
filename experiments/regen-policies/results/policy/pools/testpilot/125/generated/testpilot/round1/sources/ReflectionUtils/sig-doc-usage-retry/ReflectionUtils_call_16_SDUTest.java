package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.lang.reflect.Method;

public class ReflectionUtils_call_16_SDUTest {

    /** Simple class used for reflective calls */
    static class Sample {
        public int sum(int a, int b) { return a + b; }
        public void doNothing() {}
        public void throwsChecked() throws Exception { throw new Exception("checked"); }
    }

    @Test
    public void testCall() throws Exception {
        Sample sample = new Sample();

        // 1️⃣ Successful invocation returning a value
        Method sumMethod = ReflectionUtils.getMethod(Sample.class, "sum", int.class, int.class);
        Object sumResult = ReflectionUtils.call(sample, sumMethod, 3, 4);
        assertEquals("sum(3,4) should be 7", Integer.valueOf(7), sumResult);

        // 2️⃣ Void method should return null
        Method voidMethod = ReflectionUtils.getMethod(Sample.class, "doNothing");
        Object voidResult = ReflectionUtils.call(sample, voidMethod);
        assertNull("void method should return null", voidResult);

        // 3️⃣ Checked exception should be wrapped in RuntimeException with original cause
        Method throwsMethod = ReflectionUtils.getMethod(Sample.class, "throwsChecked");
        try {
            ReflectionUtils.call(sample, throwsMethod);
            fail("Expected RuntimeException wrapping the checked exception");
        } catch (RuntimeException e) {
            assertThat("Cause should be the original Exception",
                       e.getCause(), Matchers.instanceOf(Exception.class));
            assertEquals("checked", e.getCause().getMessage());
        }

        // 4️⃣ Null Method argument → IllegalArgumentException
        try {
            ReflectionUtils.call(sample, (Method) null);
            fail("Expected IllegalArgumentException for null method");
        } catch (IllegalArgumentException ignored) {
            // expected
        }

        // 5️⃣ Null instance argument → IllegalArgumentException
        try {
            ReflectionUtils.call(null, sumMethod, 1, 2);
            fail("Expected IllegalArgumentException for null instance");
        } catch (IllegalArgumentException ignored) {
            // expected
        }
    }
}
