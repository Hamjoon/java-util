package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;
import static org.junit.Assert.*;

public class ReflectionUtils_getConstructor_11_STest {

    // Sample class with different visibility constructors
    static class Sample {
        private String value;

        // private constructor
        private Sample(String value) {
            this.value = value;
        }

        // public no‑arg constructor
        public Sample() {
            this.value = "default";
        }

        String getValue() {
            return value;
        }
    }

    @Test
    public void testGetConstructor() throws Exception {
        // 1️⃣ Retrieve the private constructor that takes a String
        Constructor<?> privateCtor = ReflectionUtils.getConstructor(Sample.class, new Class[]{String.class});
        assertNotNull("Constructor should not be null for existing signature", privateCtor);
        assertTrue("Constructor should be the private one", Modifier.isPrivate(privateCtor.getModifiers()));
        assertEquals("Parameter type should be String", String.class, privateCtor.getParameterTypes()[0]);

        // Verify we can instantiate the class via the obtained constructor
        privateCtor.setAccessible(true); // ensure we can invoke it in the test
        Object instance = privateCtor.newInstance("hello");
        assertTrue("Instance should be of type Sample", instance instanceof Sample);
        assertEquals("hello", ((Sample) instance).getValue());

        // 2️⃣ Retrieve the public no‑arg constructor
        Constructor<?> publicCtor = ReflectionUtils.getConstructor(Sample.class, new Class[]{});
        assertNotNull("Public no‑arg constructor should be found", publicCtor);
        assertTrue("Constructor should be public", Modifier.isPublic(publicCtor.getModifiers()));
        assertEquals(0, publicCtor.getParameterTypes().length);

        // Verify instantiation via the public constructor
        Object defaultInstance = publicCtor.newInstance();
        assertTrue("Instance should be of type Sample", defaultInstance instanceof Sample);
        assertEquals("default", ((Sample) defaultInstance).getValue());

        // 3️⃣ Request a non‑existent constructor signature – should throw IllegalArgumentException
        try {
            ReflectionUtils.getConstructor(Sample.class, new Class[]{int.class});
            fail("Expected IllegalArgumentException for non‑existent constructor");
        } catch (IllegalArgumentException expected) {
            // Expected exception – test passes
        }
    }
}
