package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Constructor;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Tests for {@link ReflectionUtils#setSortedConstructorsCache(Map)}.
 */
public class ReflectionUtils_setSortedConstructorsCache_7_SBTest {

    // Simple class used only for obtaining a Constructor instance.
    private static class Dummy {
        public Dummy() {}
    }

    @Test
    public void testSetSortedConstructorsCache() throws Exception {
        // --------------------------------------------------------------------
        // 1. Build a map that will be supplied to the method under test.
        // --------------------------------------------------------------------
        Constructor<?> dummyCtor = Dummy.class.getDeclaredConstructor();
        Map<Object, Constructor<?>[]> suppliedMap = new HashMap<>();
        suppliedMap.put(Dummy.class, new Constructor<?>[]{ dummyCtor });

        // --------------------------------------------------------------------
        // 2. Invoke the static method.
        // --------------------------------------------------------------------
        ReflectionUtils.setSortedConstructorsCache(suppliedMap);

        // --------------------------------------------------------------------
        // 3. Retrieve the private static field that holds the cache.
        // --------------------------------------------------------------------
        java.lang.reflect.Field cacheField = ReflectionUtils.class
                .getDeclaredField("SORTED_CONSTRUCTORS_CACHE");
        cacheField.setAccessible(true);
        @SuppressWarnings("unchecked")
        AtomicReference<Map<Object, Constructor<?>[]>> cacheRef =
                (AtomicReference<Map<Object, Constructor<?>[]>>) cacheField.get(null);
        Map<Object, Constructor<?>[]> internalCache = cacheRef.get();

        // --------------------------------------------------------------------
        // 4. Verify that the internal cache is a thread‑safe wrapper.
        // --------------------------------------------------------------------
        // The implementation uses ensureThreadSafe which returns a
        // Collections.synchronizedMap – its concrete class name contains
        // "SynchronizedMap".
        assertNotNull("Internal cache should not be null", internalCache);
        assertTrue("Internal cache should be a synchronized map",
                internalCache.getClass().getName().contains("SynchronizedMap")
                || internalCache.getClass() == Collections.synchronizedMap(new HashMap<>()).getClass());

        // --------------------------------------------------------------------
        // 5. Verify that the supplied entry is present and unchanged.
        // --------------------------------------------------------------------
        assertTrue("Cache should contain the Dummy class key", internalCache.containsKey(Dummy.class));
        Constructor<?>[] cachedCtors = internalCache.get(Dummy.class);
        assertNotNull("Constructor array for Dummy should be not null", cachedCtors);
        assertEquals("Constructor array length should be 1", 1, cachedCtors.length);
        assertSame("Stored constructor should be the same as supplied", dummyCtor, cachedCtors[0]);

        // --------------------------------------------------------------------
        // 6. Verify that the map stored is not the same instance we passed
        //    (ensureThreadSafe creates a new wrapper).
        // --------------------------------------------------------------------
        assertNotSame("Internal cache should not be the same instance as the supplied map",
                suppliedMap, internalCache);
    }
}
