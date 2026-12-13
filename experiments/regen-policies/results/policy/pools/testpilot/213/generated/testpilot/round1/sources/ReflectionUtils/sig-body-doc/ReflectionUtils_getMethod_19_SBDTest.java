package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.lang.reflect.Method;

public class ReflectionUtils_getMethod_19_SBDTest {

    // -------------------------------------------------------------------------
    // Helper classes with methods of various visibility and inheritance
    // -------------------------------------------------------------------------
    static class SuperClass {
        private void privateSuper() {}
    }

    static class SubClass extends SuperClass {
        protected String protectedMethod(String s) { return s; }
        public int publicMethod(int a, int b) { return a + b; }
    }

    static class NoMethodClass {}

    @Test
    public void testGetMethod() {
        // 1. Retrieve a private method defined in a superclass
        Method mPrivate = ReflectionUtils.getMethod(SubClass.class, "privateSuper", new Class<?>[0]);
        assertNotNull("privateSuper should be found via inheritance", mPrivate);
        assertEquals("privateSuper", mPrivate.getName());
        assertTrue("privateSuper should be made accessible", mPrivate.isAccessible());

        // 2. Retrieve a protected method defined in the class itself
        Method mProtected = ReflectionUtils.getMethod(SubClass.class, "protectedMethod", new Class<?>[]{String.class});
        assertNotNull("protectedMethod should be found", mProtected);
        assertEquals("protectedMethod", mProtected.getName());
        assertTrue("protectedMethod should be made accessible", mProtected.isAccessible());

        // 3. Retrieve a public method with parameters
        Method mPublic = ReflectionUtils.getMethod(SubClass.class, "publicMethod", new Class<?>[]{int.class, int.class});
        assertNotNull("publicMethod should be found", mPublic);
        assertEquals("publicMethod", mPublic.getName());
        assertTrue("publicMethod should be made accessible", mPublic.isAccessible());

        // 4. Non‑existent method returns null
        Method mMissing = ReflectionUtils.getMethod(SubClass.class, "doesNotExist", new Class<?>[0]);
        assertNull("Non‑existent method should return null", mMissing);

        // 5. Caching: subsequent calls return the *same* Method instance
        Method mPublicAgain = ReflectionUtils.getMethod(SubClass.class, "publicMethod", new Class<?>[]{int.class, int.class});
        assertSame("Method should be cached and identical on second lookup", mPublic, mPublicAgain);

        // 6. IllegalArgumentException when class argument is null
        try {
            ReflectionUtils.getMethod(null, "anyMethod", new Class<?>[0]);
            fail("Expected IllegalArgumentException for null class");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("class cannot be null"));
        }

        // 7. IllegalArgumentException when methodName argument is null
        try {
            ReflectionUtils.getMethod(SubClass.class, null, new Class<?>[0]);
            fail("Expected IllegalArgumentException for null methodName");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("methodName cannot be null"));
        }

        // 8. Verify that a completely unrelated class also returns null for unknown method
        Method mNone = ReflectionUtils.getMethod(NoMethodClass.class, "nothing", new Class<?>[0]);
        assertNull("NoMethodClass has no methods named 'nothing'", mNone);
    }
}
