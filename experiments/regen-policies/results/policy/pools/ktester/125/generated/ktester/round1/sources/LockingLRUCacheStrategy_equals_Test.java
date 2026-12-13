package com.cedarsoftware.util.cache;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

class LockingLRUCacheStrategy_equals_Test {

    private static final int CAPACITY = 10;

    private LockingLRUCacheStrategy<String, Integer> cache;

    /**
     * A subclass that deliberately returns {@code null} from {@code entrySet()}.
     * This allows us to verify that {@code equals(Object)} throws a
     * {@link NullPointerException} when the internal entry set is {@code null}.
     */
    private static class NullEntrySetCache<K, V> extends LockingLRUCacheStrategy<K, V> {

        NullEntrySetCache(int capacity) {
            super(capacity);
        }

        @Override
        public Set<Map.Entry<K, V>> entrySet() {
            // force the pathological condition
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh cache for each test to avoid cross‑test interference.
        cache = new LockingLRUCacheStrategy<>(CAPACITY);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the cache to release any internal references.
        cache.clear();
    }

    /**
     * Supplies a stream of arguments for the {@code equals_variousMaps} test.
     *
     * Each argument consists of:
     *   - a {@code Map<String,Integer>} to compare with {@code cache}
     *   - the expected boolean result
     *   - a short description used in the assertion message
     */
    private static Stream<Arguments> mapEqualityProvider() {
        // Prepare a cache with two entries that will be reused for many cases.
        LockingLRUCacheStrategy<String, Integer> baseCache = new LockingLRUCacheStrategy<>(CAPACITY);
        baseCache.put("a", 1);
        baseCache.put("b", 2);
        // 1. Same entries, different implementation (HashMap) – should be true
        Map<String, Integer> sameHashMap = new HashMap<>();
        sameHashMap.put("a", 1);
        sameHashMap.put("b", 2);
        // 2. Same entries, same implementation – should be true
        LockingLRUCacheStrategy<String, Integer> sameStrategy = new LockingLRUCacheStrategy<>(CAPACITY);
        sameStrategy.put("a", 1);
        sameStrategy.put("b", 2);
        // 3. Same keys, different values – should be false
        Map<String, Integer> diffValues = new HashMap<>();
        diffValues.put("a", 1);
        diffValues.put("b", 99);
        // 4. Extra entry in other map – should be false
        Map<String, Integer> extraEntry = new HashMap<>();
        extraEntry.putAll(sameHashMap);
        extraEntry.put("c", 3);
        // 5. Missing entry in other map – should be false
        Map<String, Integer> missingEntry = new HashMap<>();
        // "b" is missing
        missingEntry.put("a", 1);
        // 6. Empty cache vs non‑empty map – should be false
        Map<String, Integer> nonEmpty = new HashMap<>();
        nonEmpty.put("only", 42);
        return Stream.of(Arguments.of(sameHashMap, true, "Identical entries, different Map implementation"), Arguments.of(sameStrategy, true, "Identical entries, same LockingLRUCacheStrategy implementation"), Arguments.of(diffValues, false, "Same keys but at least one differing value"), Arguments.of(extraEntry, false, "Other map contains an additional entry"), Arguments.of(missingEntry, false, "Other map is missing an entry present in the cache"), Arguments.of(nonEmpty, false, "Empty cache compared with a non‑empty map"));
    }

    @Test
    void equals_isReflexive() {
        assertTrue(cache.equals(cache), "An object must be equal to itself");
    }

    @Test
    void equals_nullComparison_returnsFalse() {
        assertFalse(cache.equals(null), "Comparing with null should return false");
    }

    @Test
    void equals_nonMapObject_returnsFalse() {
        Object notAMap = "I am not a map";
        assertFalse(cache.equals(notAMap), "Equals should return false when compared with a non‑Map object");
    }

    @Test
    void equals_differentEntries_returnsFalse() {
        cache.put("one", 1);
        cache.put("two", 2);
        Map<String, Integer> other = new HashMap<>();
        other.put("one", 1);
        // different value
        other.put("two", 22);
        assertFalse(cache.equals(other), "Caches with different entry sets must not be equal");
    }

    @Test
    void equals_sameEntriesDifferentMapImplementation_returnsTrue() {
        cache.put("alpha", 100);
        cache.put("beta", 200);
        // Use a plain HashMap as the comparator.
        Map<String, Integer> other = new HashMap<>();
        other.put("alpha", 100);
        other.put("beta", 200);
        assertTrue(cache.equals(other), "Caches with identical entry sets should be equal regardless of implementation");
    }

    @Test
    void equals_sameEntriesSameImplementation_returnsTrue() {
        cache.put("x", 9);
        cache.put("y", 8);
        // Create another LockingLRUCacheStrategy with the same entries.
        LockingLRUCacheStrategy<String, Integer> otherCache = new LockingLRUCacheStrategy<>(CAPACITY);
        otherCache.put("x", 9);
        otherCache.put("y", 8);
        assertTrue(cache.equals(otherCache), "Two LockingLRUCacheStrategy instances with identical entries must be equal");
    }

    @Test
    void equals_emptyCaches_areEqual() {
        LockingLRUCacheStrategy<String, Integer> otherCache = new LockingLRUCacheStrategy<>(CAPACITY);
        assertTrue(cache.equals(otherCache), "Two empty caches should be equal");
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("mapEqualityProvider")
    void equals_variousMaps(Map<String, Integer> other, boolean expected, String description) {
        // The cache is pre‑populated with the same entries as the first two arguments above.
        cache.put("a", 1);
        cache.put("b", 2);
        assertEquals(expected, cache.equals(other), description);
    }

    @Test
    void equals_entrySet_null_this_throwsNPE() {
        NullEntrySetCache<String, Integer> brokenCache = new NullEntrySetCache<>(CAPACITY);
        Map<String, Integer> other = new HashMap<>();
        other.put("x", 1);
        // The contract of equals() dereferences entrySet() before checking the argument,
        // so a NullPointerException is expected.
        assertThrows(NullPointerException.class, () -> brokenCache.equals(other), "When entrySet() returns null, equals should throw NullPointerException");
    }
}