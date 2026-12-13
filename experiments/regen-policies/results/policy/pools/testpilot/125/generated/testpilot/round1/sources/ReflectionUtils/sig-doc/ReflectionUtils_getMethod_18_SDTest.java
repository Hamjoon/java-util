package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

public class ReflectionUtils_getMethod_18_SDTest {

    // Simple hierarchy with methods of different visibility levels
    static class Base {
        private String privateString(String s) { return s; }
    }

    static class Derived extends Base {
        protected int protectedInt(int i) { return i; }
    }

    static class Derived2 extends Derived {
        public void publicNoArgs() {}
    }

    @Test
    public void testGetMethod() throws Exception {
        // 1. Retrieve a private method declared in a superclass
        Method m1 = ReflectionUtils.getMethod(Derived.class, "privateString", new Class[]{String.class});
        assertNotNull("privateString method should be found", m1);
        assertEquals("Declaring class should be Base", Base.class, m1.getDeclaringClass());
        assertTrue("Method should be made accessible", m1.isAccessible());

        // 2. Retrieve a protected method declared in the same class
        Method m2 = ReflectionUtils.getMethod(Derived.class, "protectedInt", new Class[]{int.class});
        assertNotNull("protectedInt method should be found", m2);
        assertEquals("Declaring class should be Derived", Derived.class, m2.getDeclaringClass());
        assertTrue("Method should be made accessible", m2.isAccessible());

        // 3. Retrieve a public no‑arg method declared in a subclass
        Method m3 = ReflectionUtils.getMethod(Derived2.class, "publicNoArgs", new Class[0]);
        assertNotNull("publicNoArgs method should be found", m3);
        assertEquals("Declaring class should be Derived2", Derived2.class, m3.getDeclaringClass());
        assertTrue("Method should be made accessible", m3.isAccessible());

        // 4. Request a non‑existent method – should return null
        Method missing = ReflectionUtils.getMethod(Derived2.class, "doesNotExist", new Class[0]);
        assertNull("Non‑existent method should return null", missing);

        // 5. Null class argument – expect IllegalArgumentException
        try {
            ReflectionUtils.getMethod(null, "any", new Class[0]);
            fail("Expected IllegalArgumentException for null class");
        } catch (IllegalArgumentException ignored) {
        }

        // 6. Null method name – expect IllegalArgumentException
        try {
            ReflectionUtils.getMethod(Derived.class, null, new Class[0]);
            fail("Expected IllegalArgumentException for null method name");
        } catch (IllegalArgumentException ignored) {
        }

        // 7. Verify caching – second lookup returns the same Method instance
        Method m1Again = ReflectionUtils.getMethod(Derived.class, "privateString", new Class[]{String.class});
        assertSame("Method instances should be cached and identical", m1, m1Again);
    }
}
