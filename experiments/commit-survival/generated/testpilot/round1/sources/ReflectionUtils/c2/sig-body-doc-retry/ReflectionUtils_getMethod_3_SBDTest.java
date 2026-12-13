package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

public class ReflectionUtils_getMethod_3_SBDTest {

    // Simple class hierarchy to exercise public method lookup and inheritance
    public static class Sample {
        public void foo() {}
        public String bar(int x, String y) { return ""; }
        private void hidden() {}
    }

    public static class SubSample extends Sample { }

    @Test
    public void testGetMethod() {
        // 1. Lookup a no‑arg public method declared directly on the class
        Method fooMethodFirst = ReflectionUtils.getMethod(Sample.class, "foo", null);
        assertNotNull("Method foo should be found", fooMethodFirst);
        assertEquals("foo", fooMethodFirst.getName());

        // 2. Verify caching – the same Method instance should be returned on a second call
        Method fooMethodSecond = ReflectionUtils.getMethod(Sample.class, "foo", null);
        assertSame("Cached Method instance should be returned", fooMethodFirst, fooMethodSecond);

        // 3. Lookup a public method with parameters
        Method barMethod = ReflectionUtils.getMethod(Sample.class, "bar",
                new Class<?>[]{int.class, String.class});
        assertNotNull("Method bar(int, String) should be found", barMethod);
        assertEquals("bar", barMethod.getName());

        // 4. Lookup a method that does not exist – should return null
        Method missing = ReflectionUtils.getMethod(Sample.class, "doesNotExist", null);
        assertNull("Non‑existent method should return null", missing);

        // 5. Lookup an inherited public method via a subclass – should succeed
        Method inheritedFoo = ReflectionUtils.getMethod(SubSample.class, "foo", null);
        assertNotNull("Inherited method foo should be found on SubSample", inheritedFoo);
        assertEquals("foo", inheritedFoo.getName());

        // 6. Ensure the inherited method is equivalent to the one from the superclass.
        // ReflectionUtils may return a distinct Method object for the subclass, so we compare
        // using Method#equals (which checks declaring class, name and parameter types) rather
        // than object identity.
        assertEquals("Inherited method should be equivalent to the superclass method",
                fooMethodFirst, inheritedFoo);
    }
}
