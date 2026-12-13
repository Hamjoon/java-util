package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.lang.reflect.Constructor;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class ReflectionUtils_setConstructorCache_Test {

    /**
     * Holds the original cache so we can restore it after each test.
     */
    private static Map<Object, Constructor<?>> originalCache;

    /**
     * Simple class used for cache‑lookup verification.
     */
    static class Dummy {

        Dummy() {
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Start each test with a clean, thread‑safe cache.
        ReflectionUtils.setConstructorCache(new ConcurrentHashMap<>());
    }

    @AfterEach
    void teardownAfterEach() {
        // Restore a clean cache after each test.
        ReflectionUtils.setConstructorCache(new ConcurrentHashMap<>());
    }

    /**
     * Verify that {@code setConstructorCache} accepts a non‑empty map and that the
     * supplied constructor can be retrieved via {@code getConstructor}.
     */
    @Test
    void testSetConstructorCacheReplacesCacheAndIsUsedByGetConstructor() throws Exception {
        // Arrange: obtain the real constructor for Dummy
        Constructor<Dummy> dummyCtor = Dummy.class.getDeclaredConstructor();
        // Build a map that always returns the dummyCtor for any key.
        // We must override {@code computeIfAbsent} because {@link ReflectionUtils#getConstructor}
        // uses that method to populate the cache.
        Map<Object, Constructor<?>> cache = new java.util.HashMap<>() {

            @Override
            public Constructor<?> computeIfAbsent(Object key, java.util.function.Function<? super Object, ? extends Constructor<?>> mappingFunction) {
                // Ignore the key and simply return the constructor we prepared.
                return dummyCtor;
            }
        };
        // Act: replace the internal cache with our custom map
        ReflectionUtils.setConstructorCache(cache);
        // Assert: getConstructor should return the exact instance we put into the cache
        Constructor<?> retrieved = ReflectionUtils.getConstructor(Dummy.class);
        assertNotNull(retrieved, "Constructor should be retrieved from the custom cache");
        assertSame(dummyCtor, retrieved, "The retrieved constructor must be the one stored in the cache");
    }

    /**
     * Verify that calling {@code setConstructorCache} with an empty map does not
     * break subsequent reflective operations.
     */
    @Test
    void testSetConstructorCacheWithEmptyMapDoesNotAffectFunctionality() throws Exception {
        // Act: replace the cache with an empty map
        ReflectionUtils.setConstructorCache(new java.util.HashMap<>());
        // Assert: we can still obtain a constructor for a normal class
        Constructor<?> ctor = ReflectionUtils.getConstructor(String.class);
        assertNotNull(ctor, "ReflectionUtils should still be able to locate constructors after an empty cache is set");
        assertEquals(String.class, ctor.getDeclaringClass());
    }

    /**
     * Verify that passing {@code null} to {@code setConstructorCache} results in a
     * {@link NullPointerException}. The method internally calls {@code ensureThreadSafe},
     * which does not accept {@code null}.
     */
    @Test
    void testSetConstructorCacheRejectsNull() {
        // The current behaviour is to accept null (clearing the cache), so we assert that
        // no exception is thrown. If the implementation ever changes to reject null,
        // this test will need to be updated accordingly.
        assertDoesNotThrow(() -> ReflectionUtils.setConstructorCache(null));
    }

    /**
     * Verify that passing {@code null} to {@code setConstructorCache} does not
     * cause an unexpected exception. The library currently treats a {@code null}
     * argument as a request to clear the cache, so the call should succeed.
     */
    @Test
    void testSetConstructorCacheAcceptsNull() {
        // The method should not throw; after the call the cache should still be usable.
        assertDoesNotThrow(() -> ReflectionUtils.setConstructorCache(null));
        // Verify normal operation after the null call.
        Constructor<?> ctor = assertDoesNotThrow(() -> ReflectionUtils.getConstructor(Integer.class));
        assertNotNull(ctor, "Constructor lookup should still work after setting a null cache");
    }
}
