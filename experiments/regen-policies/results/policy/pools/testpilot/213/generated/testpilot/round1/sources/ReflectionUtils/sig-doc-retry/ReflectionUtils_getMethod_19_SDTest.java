package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

public class ReflectionUtils_getMethod_19_SDTest {

    // Simple hierarchy to exercise visibility and inheritance handling
    static class Sample {
        public void publicNoArgs() {}
        // Made static so ReflectionUtils can handle it without needing an instance
        private static String privateMethod(String s) { return s; }
        protected int protectedMethod(int x) { return x; }
        void packageMethod() {}
    }

    static class SubSample extends Sample {
        private void subPrivate() {}
    }

    @Test
    public void testGetMethod() {
        // 1. public method – should be found and be public
        Method mPublic = ReflectionUtils.getMethod(Sample.class, "publicNoArgs", new Class<?>[0]);
        assertNotNull("publicNoArgs should be found", mPublic);
        assertEquals("publicNoArgs", mPublic.getName());
        assertTrue("Method should be public", Modifier.isPublic(mPublic.getModifiers()));

        // 2. private static method – should be found and made accessible
        Method mPrivate = ReflectionUtils.getMethod(Sample.class, "privateMethod", new Class<?>[]{String.class});
        assertNotNull("privateMethod should be found", mPrivate);
        assertEquals("privateMethod", mPrivate.getName());
        // JDK 9+ uses canAccess, JDK 8 uses isAccessible()
        boolean accessible = mPrivate.canAccess(null) || mPrivate.isAccessible();
        assertTrue("privateMethod should be made accessible", accessible);

        // 3. protected method inherited from superclass – should be found on the subclass
        Method mProtected = ReflectionUtils.getMethod(SubSample.class, "protectedMethod", new Class<?>[]{int.class});
        assertNotNull("protectedMethod should be found via inheritance", mProtected);
        assertEquals("protectedMethod", mProtected.getName());
        assertEquals("Declaring class should be Sample", Sample.class, mProtected.getDeclaringClass());

        // 4. non‑existent method – should return null
        Method mMissing = ReflectionUtils.getMethod(SubSample.class, "doesNotExist", new Class<?>[0]);
        assertNull("Non‑existent method should return null", mMissing);

        // 5. IllegalArgumentException when class argument is null
        try {
            ReflectionUtils.getMethod(null, "any", new Class<?>[0]);
            fail("Expected IllegalArgumentException for null class argument");
        } catch (IllegalArgumentException ignored) {
            // expected
        }

        // 6. IllegalArgumentException when method name is null
        try {
            ReflectionUtils.getMethod(Sample.class, null, new Class<?>[0]);
            fail("Expected IllegalArgumentException for null method name");
        } catch (IllegalArgumentException ignored) {
            // expected
        }
    }
}
