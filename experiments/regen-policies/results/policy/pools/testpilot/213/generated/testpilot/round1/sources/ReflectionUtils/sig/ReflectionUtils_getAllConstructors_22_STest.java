package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Constructor;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ReflectionUtils_getAllConstructors_22_STest {

    // A sample class with constructors of every visibility level.
    private static class Sample {
        public Sample() {}
        private Sample(int i) {}
        protected Sample(String s) {}
        Sample(double d) {} // package‑private
    }

    @Test
    public void testGetAllConstructors() {
        // Act: obtain constructors via the utility method.
        Constructor<?>[] utilsConstructors = ReflectionUtils.getAllConstructors(Sample.class);

        // Expected: all declared constructors (constructors are never inherited).
        Constructor<?>[] declaredConstructors = Sample.class.getDeclaredConstructors();

        // Verify the same number of constructors is returned.
        assertEquals("Number of constructors should match declared constructors",
                     declaredConstructors.length, utilsConstructors.length);

        // Build a set of readable signatures for easy comparison.
        Set<String> utilsSignatures = new HashSet<>();
        for (Constructor<?> c : utilsConstructors) {
            utilsSignatures.add(signature(c));
        }

        Set<String> declaredSignatures = new HashSet<>();
        for (Constructor<?> c : declaredConstructors) {
            declaredSignatures.add(signature(c));
        }

        // The two sets should be identical.
        assertThat("Utility method must return exactly the declared constructors",
                   utilsSignatures, is(equalTo(declaredSignatures)));
    }

    // Helper to create a simple signature string: "ClassName(paramType1,paramType2,...)"
    private static String signature(Constructor<?> c) {
        String params = Arrays.stream(c.getParameterTypes())
                              .map(Class::getSimpleName)
                              .reduce((a, b) -> a + "," + b)
                              .orElse("");
        return c.getDeclaringClass().getSimpleName() + "(" + params + ")";
    }
}
