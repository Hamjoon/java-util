package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Constructor;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.junit.Assert.*;

public class ReflectionUtils_getAllConstructors_22_SBTest {

    // Sample class with a variety of constructors
    public static class Sample {
        public Sample() { }
        private Sample(int i) { }
        protected Sample(String s, int i) { }
        Sample(double d) { } // package‑private
    }

    @Test
    public void testGetAllConstructors() {
        // Act: obtain constructors via the utility method
        Constructor<?>[] actual = ReflectionUtils.getAllConstructors(Sample.class);
        assertNotNull("Result should never be null", actual);

        // Expected constructors are the declared ones on Sample
        Constructor<?>[] expected = Sample.class.getDeclaredConstructors();

        // Convert both arrays to a list of readable signatures for comparison
        List<String> actualSignatures = Arrays.stream(actual)
                .map(ReflectionUtils_getAllConstructors_22_SBTest::signature)
                .collect(Collectors.toList());

        List<String> expectedSignatures = Arrays.stream(expected)
                .map(ReflectionUtils_getAllConstructors_22_SBTest::signature)
                .collect(Collectors.toList());

        // Verify that the utility returns exactly the same constructors (order is not guaranteed)
        assertThat("All constructors should be returned",
                actualSignatures,
                containsInAnyOrder(expectedSignatures.toArray()));
    }

    // Helper to create a simple, deterministic signature string for a constructor
    private static String signature(Constructor<?> c) {
        String params = Arrays.stream(c.getParameterTypes())
                .map(Class::getName)
                .collect(Collectors.joining(","));
        return c.getDeclaringClass().getName() + "(" + params + ")";
    }
}
