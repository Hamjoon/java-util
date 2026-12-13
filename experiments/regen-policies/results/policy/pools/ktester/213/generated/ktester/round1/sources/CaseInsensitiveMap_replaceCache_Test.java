package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import com.cedarsoftware.util.CaseInsensitiveMap.CaseInsensitiveString;
import com.cedarsoftware.util.LRUCache;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class CaseInsensitiveMap_replaceCache_Test {

    /**
     * Default cache used by the library – restored after each test.
     */
    private static final LRUCache<String, CaseInsensitiveString> DEFAULT_CACHE = new LRUCache<>(5000, LRUCache.StrategyType.THREADED);

    /**
     * Simple holder for capacity‑scenario parameters used by the
     * {@link #testReplaceCacheWithVariousCapacities(CacheCapacityScenario)} test.
     */
    static class CacheCapacityScenario {

        final int capacity;

        final LRUCache.StrategyType strategy;

        CacheCapacityScenario(int capacity, LRUCache.StrategyType strategy) {
            this.capacity = capacity;
            this.strategy = strategy;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Ensure a clean state before each test.
        CaseInsensitiveMap.replaceCache(DEFAULT_CACHE);
        CaseInsensitiveMap.setMaxCacheLengthString(100);
        // Restore the library's original cache before each test.
        CaseInsensitiveMap.replaceCache(DEFAULT_CACHE);
        CaseInsensitiveMap.setMaxCacheLengthString(100);
    }

    @AfterEach
    void teardownAfterEach() {
        // Restore the original cache so other tests are not affected.
        CaseInsensitiveMap.replaceCache(DEFAULT_CACHE);
        CaseInsensitiveMap.setMaxCacheLengthString(100);
        // Ensure the global static field is back to its default value after each test.
        CaseInsensitiveMap.replaceCache(DEFAULT_CACHE);
        CaseInsensitiveMap.setMaxCacheLengthString(100);
    }

    private static Stream<CacheCapacityScenario> capacityScenarios() {
        return Stream.of(new CacheCapacityScenario(2, LRUCache.StrategyType.THREADED), new CacheCapacityScenario(10, LRUCache.StrategyType.THREADED), new CacheCapacityScenario(7, LRUCache.StrategyType.LOCKING));
    }

    @Test
    void testReplaceCacheUpdatesCacheBehaviour() {
        // -----------------------------------------------------------------
        // GIVEN – a small, deterministic LRUCache (capacity = 2) and the
        //         library cache is replaced with it.
        // -----------------------------------------------------------------
        LRUCache<String, CaseInsensitiveString> customCache = new LRUCache<>(2, LRUCache.StrategyType.LOCKING);
        CaseInsensitiveMap.replaceCache(customCache);
        // -----------------------------------------------------------------
        // WHEN – we request the same string twice.
        // -----------------------------------------------------------------
        CaseInsensitiveString first = CaseInsensitiveString.of("alpha");
        CaseInsensitiveString second = CaseInsensitiveString.of("alpha");
        // -----------------------------------------------------------------
        // THEN – both references should be the *same* instance because the
        //        custom cache stores the value.
        // -----------------------------------------------------------------
        assertSame(first, second, "The second call should return the cached instance");
        // -----------------------------------------------------------------
        // WHEN – we add two more distinct strings, exceeding the cache capacity.
        // -----------------------------------------------------------------
        CaseInsensitiveString beta = CaseInsensitiveString.of("beta");
        CaseInsensitiveString gamma = CaseInsensitiveString.of("gamma");
        // The custom cache should now contain exactly two entries (capacity = 2).
        assertEquals(2, customCache.size(), "Custom cache size must reflect its capacity after three distinct puts");
        // -----------------------------------------------------------------
        // THEN – the least‑recently‑used entry ("alpha") should have been evicted.
        // -----------------------------------------------------------------
        CaseInsensitiveString alphaAgain = CaseInsensitiveString.of("alpha");
        assertNotSame(first, alphaAgain, "After eviction the cache should create a new instance for \"alpha\"");
        // Verify that the new instance is now cached (subsequent call returns same).
        CaseInsensitiveString alphaThird = CaseInsensitiveString.of("alpha");
        assertSame(alphaAgain, alphaThird, "The newly created instance should now be cached");
    }

    @Test
    void testReplaceCacheAcceptsNullCacheThrowsNPE() {
        // The method does not perform a null‑check; passing null should result
        // in a NullPointerException when the static field is accessed later.
        assertThrows(NullPointerException.class, () -> CaseInsensitiveMap.replaceCache(null));
    }

    /**
     * Retrieves the current value of the private static field {@code COMMON_STRINGS}.
     */
    @SuppressWarnings("unchecked")
    private static Map<String, CaseInsensitiveMap.CaseInsensitiveString> getCommonStringsViaReflection() throws ReflectiveOperationException {
        Field field = CaseInsensitiveMap.CaseInsensitiveString.class.getDeclaredField("COMMON_STRINGS");
        field.setAccessible(true);
        return (Map<String, CaseInsensitiveMap.CaseInsensitiveString>) field.get(null);
    }

    @Test
    @DisplayName("replaceCache updates the static COMMON_STRINGS reference")
    void testReplaceCacheReferenceViaReflection() throws Exception {
        LRUCache<String, CaseInsensitiveMap.CaseInsensitiveString> customCache = new LRUCache<>(2, LRUCache.StrategyType.THREADED);
        // Act
        CaseInsensitiveMap.replaceCache(customCache);
        // Verify via reflection that the static field now points to the custom instance.
        Map<String, CaseInsensitiveMap.CaseInsensitiveString> fieldValue = getCommonStringsViaReflection();
        assertSame(customCache, fieldValue, "COMMON_STRINGS should reference the cache supplied to replaceCache");
    }

    @Test
    @DisplayName("replaceCache(null) leads to NPE on subsequent use of CaseInsensitiveString.of")
    void testReplaceCacheNullLeadsToNPEOnOf() {
        // Act – replace with null (no immediate exception)
        CaseInsensitiveMap.replaceCache(null);
        // The next call to of(...) should hit a NullPointerException because the cache is null.
        assertThrows(NullPointerException.class, () -> CaseInsensitiveMap.CaseInsensitiveString.of("sample"), "Calling of() after setting COMMON_STRINGS to null must throw NPE");
    }

    @Test
    @DisplayName("Replacing with a fresh cache creates a new instance for a pre‑populated string")
    void testReplaceCacheCreatesNewInstanceForPrepopulatedString() throws Exception {
        // Capture the instance that lives in the default cache for the value "true".
        CaseInsensitiveMap.CaseInsensitiveString originalTrue = CaseInsensitiveMap.CaseInsensitiveString.of("true");
        // Replace the cache with a new empty one.
        LRUCache<String, CaseInsensitiveMap.CaseInsensitiveString> freshCache = new LRUCache<>(10, LRUCache.StrategyType.THREADED);
        CaseInsensitiveMap.replaceCache(freshCache);
        // Request the same string again – it must be a *different* instance because the new cache is empty.
        CaseInsensitiveMap.CaseInsensitiveString newTrue = CaseInsensitiveMap.CaseInsensitiveString.of("true");
        assertNotSame(originalTrue, newTrue, "After replacing the cache, 'true' should be created anew and not be the original cached instance");
        // Subsequent calls should now be cached in the fresh cache.
        CaseInsensitiveMap.CaseInsensitiveString againTrue = CaseInsensitiveMap.CaseInsensitiveString.of("true");
        assertSame(newTrue, againTrue, "The newly created instance should now be cached in the fresh cache");
    }

    @Test
    @DisplayName("replaceCache respects the capacity of the supplied LRUCache")
    void testReplaceCacheRespectsProvidedCapacity() {
        LRUCache<String, CaseInsensitiveMap.CaseInsensitiveString> capacityCache = new LRUCache<>(5, LRUCache.StrategyType.THREADED);
        CaseInsensitiveMap.replaceCache(capacityCache);
        assertEquals(5, capacityCache.getCapacity(), "The cache stored in COMMON_STRINGS must report the capacity it was constructed with");
    }

    @Test
    @DisplayName("Providing a valid non‑null LRUCache does not throw")
    void testReplaceCacheWithValidCacheDoesNotThrow() {
        assertDoesNotThrow(() -> {
            LRUCache<String, CaseInsensitiveMap.CaseInsensitiveString> cache = new LRUCache<>(3, LRUCache.StrategyType.THREADED);
            CaseInsensitiveMap.replaceCache(cache);
        }, "Replacing the cache with a properly constructed LRUCache should not throw any exception");
    }

    @Test
    @DisplayName("replaceCache with the current COMMON_STRINGS instance is a no‑op")
    void testReplaceCacheWithCurrentInstanceNoOp() throws Exception {
        Map<String, CaseInsensitiveMap.CaseInsensitiveString> current = getCommonStringsViaReflection();
        // Act – replace with the same instance.
        assertDoesNotThrow(() -> CaseInsensitiveMap.replaceCache((LRUCache) current));
        // Verify the reference is unchanged.
        Map<String, CaseInsensitiveMap.CaseInsensitiveString> after = getCommonStringsViaReflection();
        assertSame(current, after, "COMMON_STRINGS should remain the same instance after a no‑op replacement");
    }

    @Test
    @DisplayName("Custom LRUCache that throws from getCapacity propagates the exception on of()")
    void testReplaceCacheWithFaultyCachePropagatesException() {
        // Create an anonymous subclass that throws from getCapacity().
        LRUCache<String, CaseInsensitiveMap.CaseInsensitiveString> faultyCache = new LRUCache<>(1, LRUCache.StrategyType.THREADED) {

            @Override
            public int getCapacity() {
                throw new RuntimeException("Capacity check failed");
            }
        };
        // Replace the cache with the faulty one.
        CaseInsensitiveMap.replaceCache(faultyCache);
        // The call to of() triggers a capacity check inside the implementation.
        RuntimeException ex = assertThrows(RuntimeException.class, () -> CaseInsensitiveMap.CaseInsensitiveString.of("any"), "Calling of() after installing a cache whose getCapacity() throws must propagate the exception");
        assertEquals("Capacity check failed", ex.getMessage(), "Exception message should match the one thrown by the custom cache");
    }

    @ParameterizedTest(name = "replaceCache with capacity {0}")
    @MethodSource("capacityScenarios")
    void testReplaceCacheWithVariousCapacities(CacheCapacityScenario scenario) {
        LRUCache<String, CaseInsensitiveMap.CaseInsensitiveString> cache = new LRUCache<>(scenario.capacity, scenario.strategy);
        CaseInsensitiveMap.replaceCache(cache);
        assertEquals(scenario.capacity, cache.getCapacity(), "Cache should retain the capacity it was created with");
    }
}
