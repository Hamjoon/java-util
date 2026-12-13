package com.cedarsoftware.util.cache;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.ConcurrentMap;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class ThreadedLRUCacheStrategy_containsValue_Test {

    /**
     * Cache instance used in each test.
     */
    private ThreadedLRUCacheStrategy<String, Integer> cache;

    /**
     * Simple POJO with custom equality based on an {@code id} field.
     */
    private static final class Foo {

        private final int id;

        Foo(int id) {
            this.id = id;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof Foo))
                return false;
            Foo foo = (Foo) o;
            return id == foo.id;
        }

        @Override
        public int hashCode() {
            return Objects.hash(id);
        }
    }

    /**
     * A value object whose {@code equals} always throws a {@link RuntimeException}.
     */
    private static final class FaultyEquals {

        @Override
        public boolean equals(Object o) {
            throw new RuntimeException("Intentional failure in equals");
        }

        @Override
        public int hashCode() {
            return 0;
        }
    }

    /**
     * A value object whose {@code equals} casts the argument to {@code StrictEquals}
     * and therefore throws {@link ClassCastException} for any other type.
     */
    private static final class StrictEquals {

        @Override
        public boolean equals(Object o) {
            // Force a cast that will fail for non‑StrictEquals arguments
            StrictEquals other = (StrictEquals) o;
            return this == other;
        }

        @Override
        public int hashCode() {
            return 1;
        }
    }

    /**
     * Creates a fresh cache before each test.  The capacity is deliberately
     * small and the cleanup delay is set to a relatively large value so that
     * the background purge task does not interfere with the deterministic
     * assertions in this test class.
     */
    @BeforeEach
    void setupBeforeEach() {
        // Small capacity; cleanup delay is large enough to avoid background interference.
        cache = new ThreadedLRUCacheStrategy<>(5, 1000);
    }

    /**
     * Clears the cache after each test to avoid side‑effects between tests.
     */
    @AfterEach
    void teardownAfterEach() {
        if (cache != null) {
            cache.clear();
        }
    }

    static Stream<Arguments> valuePresentProvider() {
        return Stream.of(Arguments.of("apple", true), Arguments.of(null, true));
    }

    static Stream<Arguments> valueAbsentProvider() {
        return Stream.of(Arguments.of("banana", false), Arguments.of(null, false));
    }

    static Stream<Arguments> emptyCacheProvider() {
        return Stream.of(Arguments.of("any", false), Arguments.of(null, false));
    }

    @Test
    void containsValue_returnsTrueWhenValueIsPresent() {
        cache.put("one", 1);
        cache.put("two", 2);
        cache.put("three", 3);
        assertTrue(cache.containsValue(2), "containsValue should return true for an existing value");
    }

    @Test
    void containsValue_returnsFalseWhenValueIsAbsent() {
        cache.put("alpha", 10);
        cache.put("beta", 20);
        assertFalse(cache.containsValue(30), "containsValue should return false when the value is not cached");
    }

    @Test
    void containsValue_handlesNullValueCorrectly_whenNullIsStored() {
        cache.put("nullKey", null);
        assertTrue(cache.containsValue(null), "containsValue should return true when a null value is stored");
    }

    @Test
    void containsValue_handlesNullValueCorrectly_whenNullIsNotStored() {
        cache.put("x", 100);
        cache.put("y", 200);
        assertFalse(cache.containsValue(null), "containsValue should return false when no null value is present");
    }

    @Test
    void containsValue_isConsistentAfterMultiplePutsAndRemoves() {
        cache.put("a", 1);
        cache.put("b", 2);
        cache.put("c", 3);
        cache.remove("b");
        assertTrue(cache.containsValue(1), "Value 1 should still be present");
        assertFalse(cache.containsValue(2), "Value 2 was removed and should not be present");
        assertTrue(cache.containsValue(3), "Value 3 should still be present");
    }

    /**
     * Group: Empty cache
     * <p>
     * Two cases: any non‑null query and a {@code null} query.
     */
    @ParameterizedTest(name = "{index}: containsValue({0}) on empty cache → {1}")
    @MethodSource("emptyCacheProvider")
    void containsValue_emptyCache(Object queryValue, boolean expected) {
        assertEquals(expected, cache.containsValue(queryValue));
    }

    /**
     * Group: Different type, equal numeric value but not equal objects
     */
    @Test
    void containsValue_differentNumericType() {
        cache.put("intKey", Integer.valueOf(5));
        Long query = Long.valueOf(5L);
        assertFalse(cache.containsValue(query), "Integer.equals(Long) is false, even if numeric values match");
    }

    /**
     * Group: Large cache, value near end
     */
    @Test
    void containsValue_largeCacheValueAtEnd() {
        for (int i = 0; i < 1000; i++) {
            cache.put("k" + i, i);
        }
        assertTrue(cache.containsValue(999), "containsValue must iterate through the whole map and still find the last entry");
    }

    /**
     * Group: Multiple null values
     */
    @Test
    void containsValue_multipleNullValues() {
        cache.put("n1", null);
        cache.put("n2", null);
        cache.put("n3", null);
        assertTrue(cache.containsValue(null), "At least one null entry should make containsValue return true");
    }

    /**
     * Group: Null node in cache
     * <p>
     * Directly inject a {@code null} node into the internal map to provoke a
     * {@link NullPointerException} when {@code containsValue} dereferences it.
     */
    @Test
    void containsValue_nullNodeInCache_throwsNPE() throws Exception {
        // Inject a null node into the internal map via reflection.
        Field cacheField = ThreadedLRUCacheStrategy.class.getDeclaredField("cache");
        cacheField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ConcurrentMap<String, ?> internalMap = (ConcurrentMap<String, ?>) cacheField.get(cache);
        // Corrupt entry – a null node.
        internalMap.put("badKey", null);
        // The method should now throw NPE when iterating.
        assertThrows(NullPointerException.class, () -> cache.containsValue("any"), "A null node in the internal map should cause NPE");
    }
}
