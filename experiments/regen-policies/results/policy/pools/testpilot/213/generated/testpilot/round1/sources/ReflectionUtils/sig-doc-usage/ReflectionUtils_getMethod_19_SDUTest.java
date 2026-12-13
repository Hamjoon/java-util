package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import static org.junit.Assert.*;

public class ReflectionUtils_getMethod_19_SDUTest {

    // Simple class hierarchy for testing
    static class SuperClass {
        private void privateMethod() {}
        protected void protectedMethod(String s) {}
        public void publicMethod(int i) {}
    }

    static class SubClass extends SuperClass {
        public void overloadedMethod() {}
        public void overloadedMethod(String s) {}
    }

    @Test
    public void testGetMethod() {
        // ----- successful look‑ups -----
        // private method (no args)
        Method mPrivate = ReflectionUtils.getMethod(SuperClass.class, "privateMethod");
        assertNotNull("privateMethod should be found", mPrivate);
        assertEquals("privateMethod", mPrivate.getName());
        assertTrue("privateMethod should be made accessible", mPrivate.isAccessible());

        // protected method with a single String argument
        Method mProtected = ReflectionUtils.getMethod(SuperClass.class, "protectedMethod", String.class);
        assertNotNull("protectedMethod should be found", mProtected);
        assertEquals("protectedMethod", mProtected.getName());
        assertArrayEquals(new Class<?>[]{String.class}, mProtected.getParameterTypes());
        assertTrue(mProtected.isAccessible());

        // public method with a single int argument
        Method mPublic = ReflectionUtils.getMethod(SuperClass.class, "publicMethod", int.class);
        assertNotNull("publicMethod should be found", mPublic);
        assertEquals("publicMethod", mPublic.getName());
        assertArrayEquals(new Class<?>[]{int.class}, mPublic.getParameterTypes());
        assertTrue(mPublic.isAccessible());

        // inherited protected method (looked up from SubClass)
        Method mInherited = ReflectionUtils.getMethod(SubClass.class, "protectedMethod", String.class);
        assertNotNull("Inherited protectedMethod should be found", mInherited);
        assertEquals(SuperClass.class, mInherited.getDeclaringClass());

        // overloaded method – no‑arg version
        Method mOverloadNoArg = ReflectionUtils.getMethod(SubClass.class, "overloadedMethod");
        assertNotNull("overloadedMethod() should be found", mOverloadNoArg);
        assertEquals("overloadedMethod", mOverloadNoArg.getName());
        assertEquals(0, mOverloadNoArg.getParameterCount());

        // overloaded method – String argument version
        Method mOverloadString = ReflectionUtils.getMethod(SubClass.class, "overloadedMethod", String.class);
        assertNotNull("overloadedMethod(String) should be found", mOverloadString);
        assertEquals("overloadedMethod", mOverloadString.getName());
        assertArrayEquals(new Class<?>[]{String.class}, mOverloadString.getParameterTypes());

        // ----- miss‑cases -----
        // non‑existent method returns null
        Method mMissing = ReflectionUtils.getMethod(SubClass.class, "doesNotExist");
        assertNull("Non‑existent method should return null", mMissing);

        // null class argument → IllegalArgumentException
        try {
            ReflectionUtils.getMethod(null, "anyMethod");
            fail("Expected IllegalArgumentException for null class");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        // null method name → IllegalArgumentException
        try {
            ReflectionUtils.getMethod(SuperClass.class, null);
            fail("Expected IllegalArgumentException for null method name");
        } catch (IllegalArgumentException expected) {
            // expected
        }
    }
}
