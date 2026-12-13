package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ReflectionUtils#getConstructor(Class, Class[])}.
 */
public class ReflectionUtils_getConstructor_21_SBTest {

    /** Simple class with a few constructors used for the tests. */
    private static class Sample {
        public Sample() { }
        public Sample(String s, int i) { }
        private Sample(double d) { }
    }

    @Test
    public void testGetConstructor() {
        // 1. Retrieve an existing public constructor and verify its signature.
        Constructor<?> ctor = ReflectionUtils.getConstructor(
                Sample.class,
                new Class<?>[]{String.class, int.class});
        assertNotNull("Constructor should be found", ctor);
        assertArrayEquals("Parameter types must match",
                new Class<?>[]{String.class, int.class},
                ctor.getParameterTypes());

        // 2. Verify that the same Constructor instance is returned on a second call (caching).
        Constructor<?> ctorAgain = ReflectionUtils.getConstructor(
                Sample.class,
                new Class<?>[]{String.class, int.class});
        assertSame("Constructor should be cached and identical on subsequent calls", ctor, ctorAgain);

        // 3. Request a constructor that exists but is private – should be returned (not null) and be private.
        Constructor<?> privateCtor = ReflectionUtils.getConstructor(
                Sample.class,
                new Class<?>[]{double.class});
        assertNotNull("Private constructor should be returned", privateCtor);
        assertTrue("Returned constructor must be private",
                Modifier.isPrivate(privateCtor.getModifiers()));
        assertArrayEquals("Parameter types of private constructor must match",
                new Class<?>[]{double.class},
                privateCtor.getParameterTypes());

        // 4. Request a constructor that truly does not exist – should return null.
        Constructor<?> missing = ReflectionUtils.getConstructor(
                Sample.class,
                new Class<?>[]{float.class});
        assertNull("Non‑existent constructor should yield null", missing);

        // 5. Passing a null class argument must result in an exception with the expected message.
        try {
            ReflectionUtils.getConstructor(null, new Class<?>[0]);
            fail("Expected an exception when clazz is null");
        } catch (RuntimeException e) {
            // The exact exception type depends on Convention.throwIfNull implementation.
            assertThat("Exception message should mention null class",
                    e.getMessage(), Matchers.containsString("class cannot be null"));
        }
    }
}
