package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;
import java.util.Collections;
import java.util.concurrent.ConcurrentHashMap;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ReflectionUtils_setFieldCache_Test {

    /**
     * Holds the original cache so we can restore it after each test.
     */
    private static Map<Object, Field> originalCache;

    /**
     * Simple class used only for reflective field look‑ups in the tests.
     */
    private static class SampleClass {

        private int value;
    }

    @BeforeAll
    static void setupBeforeAll() {
        // Capture the current cache (it is a public static method that we can
        // use to obtain a reference without touching private fields).
        // The only way to obtain a reference is to call setFieldCache with a
        // temporary map and then restore it later.  To keep things simple we
        // just remember that the cache exists; the actual content is not needed.
        originalCache = new HashMap<>();
        ReflectionUtils.setFieldCache(originalCache);
    }

    @BeforeEach
    void setupBeforeEach() {
        // Ensure each test starts with a clean, non‑null cache.
        ReflectionUtils.setFieldCache(new HashMap<>());
    }

    @AfterEach
    void teardownAfterEach() {
        // Restore the cache to a known good state so that other test classes
        // are not affected by the manipulation performed here.
        ReflectionUtils.setFieldCache(new HashMap<>());
    }

    @AfterAll
    static void teardownAfterAll() {
        // Reinstate the cache that was present before the test suite ran.
        ReflectionUtils.setFieldCache(originalCache);
    }

    @Test
    void setFieldCacheAcceptsCustomMap() throws NoSuchFieldException {
        // Arrange – create a map that contains a legitimate Field instance.
        Map<Object, Field> customCache = new HashMap<>();
        Field sampleField = SampleClass.class.getDeclaredField("value");
        customCache.put("sampleKey", sampleField);
        // Act – replace the internal cache with the custom one.
        ReflectionUtils.setFieldCache(customCache);
        // Assert – calling a method that internally looks up a field should succeed.
        // The exact method that uses the cache is not part of the public API,
        // but we can verify that the cache replacement did not break other
        // utilities (e.g., getField works as expected).
        Field retrieved = ReflectionUtils.getField(SampleClass.class, "value");
        assertNotNull(retrieved, "Field should be found after cache replacement");
        assertEquals(sampleField, retrieved, "Retrieved field must be the same instance stored in the custom cache");
    }

    @Test
    void setFieldCacheWithNullCausesSubsequentLookupFailure() {
        // Act – set the cache to null.
        ReflectionUtils.setFieldCache(null);
        // Assert – any operation that depends on the cache should now throw NPE.
        // getField is a public method that eventually touches the cache.
        Assertions.assertThrows(NullPointerException.class, () -> {
            ReflectionUtils.getField(SampleClass.class, "value");
        });
    }

    /**
     * Helper that returns the current value of the private static
     * {@code FIELD_NAME_CACHE} field via reflection.
     */
    @SuppressWarnings("unchecked")
    private static Map<Object, Field> getInternalCache() throws Exception {
        Field cacheField = ReflectionUtils.class.getDeclaredField("FIELD_NAME_CACHE");
        cacheField.setAccessible(true);
        return (Map<Object, Field>) cacheField.get(null);
    }

    @Test
    void nullCacheIsAcceptedWithoutException() throws Exception {
        // The method should accept null and not throw.
        assertDoesNotThrow(() -> ReflectionUtils.setFieldCache(null));
        // Verify that the internal cache reference is indeed null.
        assertNull(getInternalCache(), "FIELD_NAME_CACHE should be null after setting null");
    }

    @Test
    void emptyCacheReplacementKeepsExactInstance() throws Exception {
        Map<Object, Field> empty = Collections.emptyMap();
        ReflectionUtils.setFieldCache(empty);
        // The internal reference must be the same (==) as the supplied map.
        assertSame(empty, getInternalCache(), "FIELD_NAME_CACHE should refer to the exact empty map instance supplied");
    }

    @Test
    void cacheWithMultipleEntriesIsStoredExactly() throws Exception {
        Field field = SampleClass.class.getDeclaredField("value");
        Map<Object, Field> mapWithEntries = new HashMap<>();
        mapWithEntries.put("key1", field);
        mapWithEntries.put(42, field);
        ReflectionUtils.setFieldCache(mapWithEntries);
        Map<Object, Field> internal = getInternalCache();
        assertSame(mapWithEntries, internal, "Internal cache reference must be the same as the provided map");
        assertEquals(2, internal.size(), "Cache should contain exactly two entries");
        assertSame(field, internal.get("key1"));
        assertSame(field, internal.get(42));
    }

    @Test
    void cacheReplacementAfterPreviousSetChangesReference() throws Exception {
        Field field = SampleClass.class.getDeclaredField("value");
        // First map
        Map<Object, Field> firstMap = new HashMap<>();
        firstMap.put("first", field);
        ReflectionUtils.setFieldCache(firstMap);
        assertSame(firstMap, getInternalCache(), "After first set, internal cache should be the first map instance");
        // Second map
        Map<Object, Field> secondMap = new HashMap<>();
        secondMap.put("second", field);
        ReflectionUtils.setFieldCache(secondMap);
        assertSame(secondMap, getInternalCache(), "After second set, internal cache should be the second map instance");
        assertNotSame(firstMap, getInternalCache(), "The first map should no longer be referenced by FIELD_NAME_CACHE");
    }

    @Test
    void concurrentMapIsAcceptedWithoutError() throws Exception {
        Map<Object, Field> concurrentMap = new ConcurrentHashMap<>();
        // The method should accept any Map implementation, including thread‑safe ones.
        assertDoesNotThrow(() -> ReflectionUtils.setFieldCache(concurrentMap));
        // Verify the exact instance is stored.
        assertSame(concurrentMap, getInternalCache(), "FIELD_NAME_CACHE should reference the provided ConcurrentHashMap instance");
    }
}
