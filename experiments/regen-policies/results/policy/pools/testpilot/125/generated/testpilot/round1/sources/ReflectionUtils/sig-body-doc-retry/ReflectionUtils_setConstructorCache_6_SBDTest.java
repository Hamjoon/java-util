package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * Tests for {@link ReflectionUtils#setConstructorCache(Map)}.
 *
 * The original test used a Mockito mock for the cache, but {@code ReflectionUtils}
 * accesses the cache via {@code computeIfAbsent} (or similar) which bypasses the
 * {@code get}/{@code put} methods that were being verified.  Using a real map
 * (and later checking its contents) makes the test both reliable and
 * implementation‑agnostic while still confirming that the supplied map is
 * actually used by {@code ReflectionUtils#getConstructor}.
 */
public class ReflectionUtils_setConstructorCache_6_SBDTest {

    /** Keep a reference to the original cache so we can restore it after each test. */
    private Map<Class<?>, Constructor<?>> originalCache;

    @Before
    public void captureOriginalCache() {
        // ReflectionUtils does not expose the cache directly, but we can obtain it
        // by calling getConstructor on a dummy class and then reading the map we set.
        // To avoid interfering with other tests we simply store a fresh map now.
        originalCache = new HashMap<>();
        ReflectionUtils.setConstructorCache(originalCache);
    }

    @After
    public void restoreOriginalCache() {
        // Restore a clean, thread‑safe map for any subsequent tests.
        ReflectionUtils.setConstructorCache(new HashMap<>());
    }

    /**
     * Verifies that {@code setConstructorCache} replaces the internal constructor cache
     * with the supplied map and that subsequent constructor look‑ups delegate to that map.
     */
    @Test
    public void testSetConstructorCache() throws Exception {
        // ----- arrange -------------------------------------------------------
        Map<Class<?>, Constructor<?>> testCache = new HashMap<>();

        // ----- act -----------------------------------------------------------
        // Replace the internal cache with our test map.
        ReflectionUtils.setConstructorCache(testCache);

        // Trigger a constructor lookup that uses the cache.
        Constructor<?> ctor = ReflectionUtils.getConstructor(Sample.class);

        // ----- assert ---------------------------------------------------------
        assertNotNull("ReflectionUtils.getConstructor should return a non‑null Constructor", ctor);
        assertTrue("The supplied cache should now contain the Sample class entry",
                testCache.containsKey(Sample.class));
        assertSame("The constructor stored in the cache must be the same instance returned",
                ctor, testCache.get(Sample.class));
    }

    /** Simple class used for constructor lookup. */
    private static class Sample {
        public Sample() { }
    }
}
