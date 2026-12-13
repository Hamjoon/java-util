package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.Assert.*;

public class ReflectionUtils_getAllConstructors_21_SDTest {

    // Sample class with a variety of constructors
    static class Sample {
        public Sample() { }
        private Sample(int i) { }
        protected Sample(String s, int i) { }
        Sample(double d) { } // package‑private
    }

    @Test
    public void testGetAllConstructors() {
        // First retrieval
        Constructor<?>[] first = ReflectionUtils.getAllConstructors(Sample.class);
        assertNotNull("Constructor array should not be null", first);
        assertEquals("Sample should have exactly 4 declared constructors", 4, first.length);

        // Verify that each declared constructor is present
        Set<String> signatures = Arrays.stream(first)
                .map(c -> {
                    String params = Arrays.stream(c.getParameterTypes())
                            .map(Class::getSimpleName)
                            .reduce((a, b) -> a + "," + b)
                            .orElse("");
                    return c.getName() + "(" + params + ")";
                })
                .collect(Collectors.toSet());

        assertTrue("Public no‑arg constructor missing",
                signatures.contains(Sample.class.getName() + "()"));
        assertTrue("Private int constructor missing",
                signatures.contains(Sample.class.getName() + "(int)"));
        assertTrue("Protected String,int constructor missing",
                signatures.contains(Sample.class.getName() + "(String,int)"));
        assertTrue("Package‑private double constructor missing",
                signatures.contains(Sample.class.getName() + "(double)"));

        // Verify that each constructor has been made accessible
        for (Constructor<?> ctor : first) {
            assertTrue("Constructor should be accessible: " + ctor, ctor.isAccessible());
        }

        // Second retrieval – should return the same Constructor objects (cached)
        Constructor<?>[] second = ReflectionUtils.getAllConstructors(Sample.class);
        assertNotNull(second);
        assertEquals(first.length, second.length);
        for (int i = 0; i < first.length; i++) {
            assertSame("Constructor instances should be cached and identical",
                    first[i], second[i]);
        }
    }
}
