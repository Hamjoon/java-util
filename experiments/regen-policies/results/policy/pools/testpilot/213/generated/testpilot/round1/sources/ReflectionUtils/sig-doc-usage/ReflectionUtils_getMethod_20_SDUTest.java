package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import static org.junit.Assert.*;

public class ReflectionUtils_getMethod_20_SDUTest {

    // -----------------------------------------------------------------
    // Test fixtures – a small inheritance hierarchy with overloaded &
    // differently‑visible methods.
    // -----------------------------------------------------------------
    static class Base {
        // protected – two parameters
        protected String process(int a, int b) {
            return "Base:" + a + "," + b;
        }

        // private – one parameter (different name to avoid overload confusion)
        private String hidden(String s) {
            return "BaseHidden:" + s;
        }
    }

    static class Sub extends Base {
        // public – overrides Base.process, same signature, higher visibility
        @Override
        public String process(int a, int b) {
            return "Sub:" + a + "," + b;
        }

        // private – same name as Base.process but different arity
        private String process(int a) {
            return "SubSingle:" + a;
        }

        // package‑private – same name, same arity as Base.process, lower visibility
        String process(int a, int b, int c) {
            return "SubTriple:" + a + "," + b + "," + c;
        }
    }

    @Test
    public void testGetMethod() {
        Sub instance = new Sub();

        // -------------------------------------------------------------
        // 1. Arg count 2 – there are two matching methods (Base.protect,
        //    Sub.public). The most accessible (public) declared in Sub
        //    should be returned.
        // -------------------------------------------------------------
        Method mTwo = ReflectionUtils.getMethod(instance, "process", 2);
        assertNotNull("Method with 2 args should be found", mTwo);
        assertEquals("Declaring class should be Sub", Sub.class, mTwo.getDeclaringClass());
        assertTrue("Method should be public", Modifier.isPublic(mTwo.getModifiers()));
        // Verify that the method can be invoked via ReflectionUtils.call
        Object resultTwo = ReflectionUtils.call(instance, mTwo, 5, 7);
        assertEquals("Sub:5,7", resultTwo);

        // -------------------------------------------------------------
        // 2. Arg count 1 – only Sub.process(int) matches. It is private,
        //    but ReflectionUtils should make it accessible.
        // -------------------------------------------------------------
        Method mOne = ReflectionUtils.getMethod(instance, "process", 1);
        assertNotNull("Method with 1 arg should be found", mOne);
        assertEquals("Declaring class should be Sub", Sub.class, mOne.getDeclaringClass());
        assertTrue("Method should be private", Modifier.isPrivate(mOne.getModifiers()));
        // The method must be accessible for invocation
        assertTrue("Method should be made accessible", mOne.isAccessible());
        Object resultOne = ReflectionUtils.call(instance, mOne, 42);
        assertEquals("SubSingle:42", resultOne);

        // -------------------------------------------------------------
        // 3. Arg count 3 – only the package‑private triple‑arg method exists.
        // -------------------------------------------------------------
        Method mThree = ReflectionUtils.getMethod(instance, "process", 3);
        assertNotNull("Method with 3 args should be found", mThree);
        assertEquals("Declaring class should be Sub", Sub.class, mThree.getDeclaringClass());
        assertFalse("Method should not be public", Modifier.isPublic(mThree.getModifiers()));
        // Ensure it is accessible after lookup
        assertTrue("Method should be made accessible", mThree.isAccessible());
        Object resultThree = ReflectionUtils.call(instance, mThree, 1, 2, 3);
        assertEquals("SubTriple:1,2,3", resultThree);

        // -------------------------------------------------------------
        // 4. Non‑existent method – should throw IllegalArgumentException.
        // -------------------------------------------------------------
        try {
            ReflectionUtils.getMethod(instance, "nonExistent", 0);
            fail("Expected IllegalArgumentException for missing method");
        } catch (IllegalArgumentException expected) {
            // expected path
        }
    }
}
