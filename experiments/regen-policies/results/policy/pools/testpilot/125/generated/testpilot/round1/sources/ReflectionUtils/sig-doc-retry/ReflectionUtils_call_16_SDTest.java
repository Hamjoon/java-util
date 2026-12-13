package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Method;

public class ReflectionUtils_call_16_SDTest {

    // Simple class used for reflective calls
    static class Sample {
        public int sum(int a, int b) {
            return a + b;
        }

        public void doNothing() {
            // intentionally empty
        }

        public void throwChecked() throws Exception {
            throw new Exception("checked");
        }
    }

    @Test
    public void testCall() throws Exception {
        Sample sample = new Sample();

        // ----- Successful invocation returning a value -----
        Method sumMethod = Sample.class.getMethod("sum", int.class, int.class);
        Object sumResult = ReflectionUtils.call(sample, sumMethod, 1, 2);
        assertEquals("sum method should return 3", 3, sumResult);

        // ----- Successful invocation of a void method (should return null) -----
        Method voidMethod = Sample.class.getMethod("doNothing");
        Object voidResult = ReflectionUtils.call(sample, voidMethod);
        assertNull("void method should return null", voidResult);

        // ----- Invocation that throws a checked exception (should be wrapped in RuntimeException) -----
        Method throwsMethod = Sample.class.getMethod("throwChecked");
        try {
            ReflectionUtils.call(sample, throwsMethod);
            fail("Expected RuntimeException wrapping the checked exception");
        } catch (RuntimeException e) {
            assertThat("Cause should be the original Exception",
                    e.getCause(), Matchers.instanceOf(Exception.class));
            assertEquals("checked", e.getCause().getMessage());
        }

        // ----- Null method argument should cause IllegalArgumentException -----
        try {
            // Cast null to Method to disambiguate the overloaded call() methods
            ReflectionUtils.call(sample, (Method) null);
            fail("Expected IllegalArgumentException for null method");
        } catch (IllegalArgumentException e) {
            // expected
        }

        // ----- Null instance argument should cause IllegalArgumentException -----
        try {
            ReflectionUtils.call(null, sumMethod, 1, 2);
            fail("Expected IllegalArgumentException for null instance");
        } catch (IllegalArgumentException e) {
            // expected
        }
    }
}
