package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ReflectionUtils_call_17_SBDTest {

    // Simple class used for reflection calls
    public static class TestClass {
        private String value;

        public int add(int a, int b) {
            return a + b;
        }

        public void setValue(String v) {
            this.value = v;
        }

        public String getValue() {
            return value;
        }
    }

    @Test
    public void testCall() {
        TestClass obj = new TestClass();

        // ---- Successful invocation with return value ----
        Object sum = ReflectionUtils.call(obj, "add", 2, 3);
        assertThat("Result of add(2,3) should be 5", sum, Matchers.equalTo(5));

        // ---- Successful invocation of void method (should return null) ----
        Object voidResult = ReflectionUtils.call(obj, "setValue", "hello");
        assertNull("Void method should return null", voidResult);
        assertThat("Value should be set by setValue()", obj.getValue(), Matchers.equalTo("hello"));

        // ---- Method not found -> IllegalArgumentException ----
        try {
            ReflectionUtils.call(obj, "nonExistentMethod");
            fail("Expected IllegalArgumentException for missing method");
        } catch (IllegalArgumentException e) {
            // expected
        }

        // ---- Null instance -> IllegalArgumentException ----
        try {
            ReflectionUtils.call(null, "add", 1, 2);
            fail("Expected IllegalArgumentException for null instance");
        } catch (IllegalArgumentException e) {
            // expected
        }

        // ---- Null method name -> IllegalArgumentException ----
        try {
            // Cast null to String to disambiguate the overloaded call method
            ReflectionUtils.call(obj, (String) null, 1, 2);
            fail("Expected IllegalArgumentException for null method name");
        } catch (IllegalArgumentException e) {
            // expected
        }
    }
}
