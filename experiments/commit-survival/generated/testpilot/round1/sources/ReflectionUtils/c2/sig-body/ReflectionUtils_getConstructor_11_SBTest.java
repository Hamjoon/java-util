package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Constructor;

public class ReflectionUtils_getConstructor_11_SBTest {

    // Simple class with several constructors for testing
    private static class TestClass {
        public TestClass() {}
        public TestClass(String s) {}
        public TestClass(int i, String s) {}
    }

    @Test
    public void testGetConstructor() {
        // 1. Retrieve a constructor that exists and compare it with the direct reflection result
        Constructor<?> direct = null;
        Constructor<?> viaUtils = null;
        try {
            direct = TestClass.class.getConstructor(String.class);
            viaUtils = ReflectionUtils.getConstructor(TestClass.class, String.class);
        } catch (Exception e) {
            fail("Unexpected exception while obtaining constructor: " + e);
        }
        assertNotNull("Direct constructor should not be null", direct);
        assertNotNull("ReflectionUtils constructor should not be null", viaUtils);
        assertEquals("Returned constructor should match the one from Class#getConstructor", direct, viaUtils);

        // 2. Verify caching – a second call should return the same Constructor instance (reference equality)
        Constructor<?> secondCall = ReflectionUtils.getConstructor(TestClass.class, String.class);
        assertSame("Subsequent call should return the cached Constructor instance", viaUtils, secondCall);

        // 3. Verify that a constructor with multiple parameters works correctly
        Constructor<?> multiParam = ReflectionUtils.getConstructor(TestClass.class, int.class, String.class);
        try {
            Constructor<?> expectedMulti = TestClass.class.getConstructor(int.class, String.class);
            assertEquals("Multi‑parameter constructor should be retrieved correctly", expectedMulti, multiParam);
        } catch (NoSuchMethodException e) {
            fail("Expected multi‑parameter constructor not found via reflection: " + e);
        }

        // 4. Verify that requesting a non‑existent constructor throws IllegalArgumentException
        try {
            ReflectionUtils.getConstructor(TestClass.class, Double.class);
            fail("Expected IllegalArgumentException for non‑existent constructor");
        } catch (IllegalArgumentException expected) {
            // expected path – optionally verify the cause
            assertTrue("Cause should be NoSuchMethodException",
                    expected.getCause() instanceof NoSuchMethodException);
        }
    }
}
