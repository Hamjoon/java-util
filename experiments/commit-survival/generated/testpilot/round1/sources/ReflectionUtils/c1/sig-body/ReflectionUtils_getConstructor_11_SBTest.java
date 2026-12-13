package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Constructor;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ReflectionUtils_getConstructor_11_SBTest {

    // Simple class with multiple public constructors for testing
    public static class Sample {
        public Sample() {}
        public Sample(String s, int i) {}
    }

    @Test
    public void testGetConstructor() {
        // 1. Retrieve the (String, int) constructor and verify its signature
        Constructor<?> ctor1 = ReflectionUtils.getConstructor(Sample.class, new Class<?>[]{String.class, int.class});
        assertNotNull("Constructor should not be null", ctor1);
        assertThat(ctor1.getParameterTypes(), arrayContaining(String.class, int.class));

        // 2. Retrieve the same constructor again and verify that the cached instance is returned
        Constructor<?> ctor2 = ReflectionUtils.getConstructor(Sample.class, new Class<?>[]{String.class, int.class});
        assertSame("Cached constructor instance should be returned on subsequent calls", ctor1, ctor2);

        // 3. Verify that requesting a non‑existent constructor results in IllegalArgumentException
        try {
            ReflectionUtils.getConstructor(Sample.class, new Class<?>[]{double.class});
            fail("Expected IllegalArgumentException for a constructor that does not exist");
        } catch (IllegalArgumentException e) {
            // Expected path – ensure the cause is NoSuchMethodException
            assertThat(e.getCause(), instanceOf(NoSuchMethodException.class));
            assertThat(e.getMessage(), containsString("Attempted to get Constructor that did not exist"));
        }
    }
}
