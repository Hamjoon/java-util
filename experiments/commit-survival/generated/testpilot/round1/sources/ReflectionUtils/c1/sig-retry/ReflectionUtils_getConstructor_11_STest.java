package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Constructor;

import static org.junit.Assert.*;

public class ReflectionUtils_getConstructor_11_STest {

    @Test
    public void testGetConstructor() {
        // Sample class with a variety of constructors (public, protected, private)
        class Sample {
            public Sample() {}
            private Sample(String s) {}
            protected Sample(String s, int i) {}
        }

        // 1. Retrieve the public no‑arg constructor
        Constructor<?> noArgCtor = ReflectionUtils.getConstructor(Sample.class);
        assertNotNull("Public no‑arg constructor should be found", noArgCtor);
        assertEquals("No‑arg constructor should have zero parameters",
                0, noArgCtor.getParameterTypes().length);

        // 2. Retrieve the protected constructor with (String, int) parameters
        Constructor<?> twoArgCtor = ReflectionUtils.getConstructor(Sample.class, String.class, int.class);
        assertNotNull("Protected (String, int) constructor should be found", twoArgCtor);
        assertArrayEquals("Parameter types should match (String, int)",
                new Class[]{String.class, int.class},
                twoArgCtor.getParameterTypes());

        // 3. Retrieve the private constructor with a single String parameter
        Constructor<?> oneArgCtor = ReflectionUtils.getConstructor(Sample.class, String.class);
        assertNotNull("Private (String) constructor should be found", oneArgCtor);
        assertEquals("Parameter type should be String",
                String.class,
                oneArgCtor.getParameterTypes()[0]);

        // 4. Attempt to retrieve a non‑existent constructor (e.g., double)
        // ReflectionUtils throws IllegalArgumentException when the constructor does not exist,
        // so we assert that the exception is thrown instead of expecting a null return.
        assertThrows("Constructor with (double) does not exist and should throw IllegalArgumentException",
                IllegalArgumentException.class,
                () -> ReflectionUtils.getConstructor(Sample.class, double.class));
    }
}
