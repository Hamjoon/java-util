package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;
import static org.junit.Assert.*;

public class ReflectionUtils_getConstructor_20_SBTest {

    // Simple class with a private constructor to exercise the reflection logic
    private static class PrivateCtor {
        private final String text;
        private final int number;

        private PrivateCtor(String text, int number) {
            this.text = text;
            this.number = number;
        }
    }

    @Test
    public void testGetConstructor() throws Exception {
        // First retrieval – should locate the private constructor and make it accessible
        Constructor<?> ctor1 = ReflectionUtils.getConstructor(
                PrivateCtor.class,
                new Class<?>[]{String.class, int.class});

        assertNotNull("Constructor should not be null", ctor1);
        // The constructor is originally private, after ReflectionUtils processing it should be accessible
        assertTrue("Constructor should be accessible after getConstructor",
                ctor1.isAccessible() || Modifier.isPublic(ctor1.getModifiers()));

        // Verify that we can actually instantiate the class via the retrieved constructor
        Object instance = ctor1.newInstance("hello", 42);
        assertTrue("Instance should be of type PrivateCtor", instance instanceof PrivateCtor);

        // Second retrieval – should return the same cached Constructor instance
        Constructor<?> ctor2 = ReflectionUtils.getConstructor(
                PrivateCtor.class,
                new Class<?>[]{String.class, int.class});

        assertSame("Subsequent calls should return the cached Constructor instance", ctor1, ctor2);
    }
}
