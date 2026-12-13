package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

public class ReflectionUtils_getMethod_19_SDUTest {

    // -------------------------------------------------------------------------
    // Helper classes with overloaded methods to exercise the selection logic
    // -------------------------------------------------------------------------
    static class Base {
        // package‑private (default) visibility
        void foo(String a, int b) { }
    }

    static class Derived extends Base {
        // protected visibility – higher than package‑private
        protected void foo(int a, int b) { }

        // private visibility – lower than protected
        private void foo(String a, String b) { }

        // public visibility – highest, should be selected
        public void foo(String a, int b) { }
    }

    @Test
    public void testGetMethod() {
        // -------------------------------------------------------------
        // 1. Verify that the most accessible method with the given name
        //    and argument count is returned.
        // -------------------------------------------------------------
        Derived instance = new Derived();

        Method m = ReflectionUtils.getMethod(instance, "foo", 2);
        assertNotNull("Method should be found", m);

        // The public overload should be selected – we only care about the
        // signature part, not the fully‑qualified declaring class.
        String signature = m.toString();
        assertTrue("Expected public void foo(String,int) but got: " + signature,
                signature.contains("public void foo(String,int)"));

        // The method must be accessible even though it may have been non‑public
        assertTrue("Method should be accessible", m.isAccessible());

        // -------------------------------------------------------------
        // 2. Verify that a method with a different argument count is NOT
        //    returned and that an IllegalArgumentException is thrown.
        // -------------------------------------------------------------
        try {
            ReflectionUtils.getMethod(instance, "foo", 1);
            fail("Expected IllegalArgumentException for argCount=1");
        } catch (IllegalArgumentException e) {
            // expected – message should contain the method name
            assertTrue(e.getMessage().contains("foo"));
        }

        // -------------------------------------------------------------
        // 3. Verify that a null instance causes IllegalArgumentException.
        // -------------------------------------------------------------
        try {
            ReflectionUtils.getMethod(null, "foo", 2);
            fail("Expected IllegalArgumentException for null instance");
        } catch (IllegalArgumentException e) {
            // expected
        }

        // -------------------------------------------------------------
        // 4. Verify that a null method name causes IllegalArgumentException.
        // -------------------------------------------------------------
        try {
            ReflectionUtils.getMethod(instance, null, 2);
            fail("Expected IllegalArgumentException for null method name");
        } catch (IllegalArgumentException e) {
            // expected
        }
    }
}
