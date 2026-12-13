package com.cedarsoftware.util.cache;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;
import java.util.function.Supplier;
import java.util.function.Consumer;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class LockingLRUCacheStrategy_equals_Test {

    /**
     * Cache instance used in most tests.
     */
    private LockingLRUCacheStrategy<Integer, String> cache;

    /**
     * Capacity used for the cache – any positive number works.
     */
    private static final int CAPACITY = 5;

    @BeforeEach
    void setupBeforeEach() {
        cache = new LockingLRUCacheStrategy<>(CAPACITY);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the cache is cleared between tests so that state does not leak.
        cache.clear();
    }

    /**
     * Supplies arguments for {@link #equalsParameterized}.
     *
     * Each argument consists of:
     * <ul>
     *   <li>a description (used as the test name),</li>
     *   <li>a {@code Runnable} that prepares the {@code cache} state,</li>
     *   <li>a {@code Supplier<Map<?,?>>} that creates the comparison map,</li>
     *   <li>the expected boolean result.</li>
     * </ul>
     */
    private static Stream<Arguments> equalsTestProvider() {
        return Stream.of(// Equality with another Map having identical entries
        Arguments.of("Equality with HashMap having identical entries", (Consumer<LockingLRUCacheStrategy<Integer, String>>) c -> {
            c.put(1, "1");
            c.put(2, "2");
        }, (Supplier<Map<?, ?>>) () -> {
            Map<Integer, String> m = new HashMap<>();
            m.put(1, "1");
            m.put(2, "2");
            return m;
        }, true), // Inequality with different values
        Arguments.of("Inequality with different value for key '2'", (Consumer<LockingLRUCacheStrategy<Integer, String>>) c -> {
            c.put(1, "1");
            c.put(2, "2");
        }, (Supplier<Map<?, ?>>) () -> {
            Map<Integer, String> m = new HashMap<>();
            m.put(1, "1");
            m.put(2, "99");
            return m;
        }, false), // Inequality with extra key in other map
        Arguments.of("Inequality with extra key in other map", (Consumer<LockingLRUCacheStrategy<Integer, String>>) c -> {
            c.put(1, "1");
            c.put(2, "2");
        }, (Supplier<Map<?, ?>>) () -> {
            Map<Integer, String> m = new HashMap<>();
            m.put(3, "3");
            return m;
        }, false), // Inequality when other is null
        Arguments.of("Inequality when other is null", (Consumer<LockingLRUCacheStrategy<Integer, String>>) c -> {
        }, // leave cache empty
        (Supplier<Map<?, ?>>) () -> null, false), // Inequality when other is a String
        Arguments.of("Inequality when other is a String", (Consumer<LockingLRUCacheStrategy<Integer, String>>) c -> {
        }, // leave cache empty
        (Supplier<Map<?, ?>>) () -> (Map<?, ?>) (Object) "some string", false), // Equality when both maps empty
        Arguments.of("Equality when both maps are empty", (Consumer<LockingLRUCacheStrategy<Integer, String>>) c -> {
        }, // leave cache empty
        (Supplier<Map<?, ?>>) HashMap::new, true), // Inequality when cache non‑empty but other empty
        Arguments.of("Inequality when cache non‑empty but other empty", (Consumer<LockingLRUCacheStrategy<Integer, String>>) c -> c.put(10, "y"), (Supplier<Map<?, ?>>) HashMap::new, false), // Equality with null key/value entries
        Arguments.of("Equality with null key/value entries", (Consumer<LockingLRUCacheStrategy<Integer, String>>) c -> {
            c.put(null, null);
            c.put(5, "5");
        }, (Supplier<Map<?, ?>>) () -> {
            Map<Integer, String> m = new HashMap<>();
            m.put(null, null);
            m.put(5, "5");
            return m;
        }, true), // Inequality when only cache contains a null key
        Arguments.of("Inequality when only cache contains a null key", (Consumer<LockingLRUCacheStrategy<Integer, String>>) c -> {
            c.put(null, null);
            c.put(5, "5");
        }, (Supplier<Map<?, ?>>) () -> {
            Map<Integer, String> m = new HashMap<>();
            m.put(5, "5");
            return m;
        }, false), // Equality with LinkedHashMap having same entries
        Arguments.of("Equality with LinkedHashMap having same entries", (Consumer<LockingLRUCacheStrategy<Integer, String>>) c -> {
            c.put(1, "1");
            c.put(2, "2");
        }, (Supplier<Map<?, ?>>) () -> {
            Map<Integer, String> m = new LinkedHashMap<>();
            m.put(1, "1");
            m.put(2, "2");
            return m;
        }, true), // Equality with ConcurrentHashMap having same entries
        Arguments.of("Equality with ConcurrentHashMap having same entries", (Consumer<LockingLRUCacheStrategy<Integer, String>>) c -> {
            c.put(1, "1");
            c.put(2, "2");
        }, (Supplier<Map<?, ?>>) () -> {
            Map<Integer, String> m = new ConcurrentHashMap<>();
            m.put(1, "1");
            m.put(2, "2");
            return m;
        }, true), // Equality with same entries but reversed insertion order (LinkedHashMap)
        Arguments.of("Equality with same entries but reversed insertion order", (Consumer<LockingLRUCacheStrategy<Integer, String>>) c -> {
            c.put(1, "1");
            c.put(2, "2");
        }, (Supplier<Map<?, ?>>) () -> {
            Map<Integer, String> m = new LinkedHashMap<>();
            m.put(2, "2");
            m.put(1, "1");
            return m;
        }, true), // Inequality when values differ (null vs non‑null)
        Arguments.of("Inequality when values differ (null vs non‑null)", (Consumer<LockingLRUCacheStrategy<Integer, String>>) c -> {
            c.put(1, "1");
            c.put(2, "2");
        }, (Supplier<Map<?, ?>>) () -> {
            Map<Integer, String> m = new HashMap<>();
            m.put(1, null);
            m.put(2, "2");
            return m;
        }, false), // Equality with TreeMap having same entries
        Arguments.of("Equality with TreeMap having same entries", (Consumer<LockingLRUCacheStrategy<Integer, String>>) c -> {
            c.put(1, "1");
            c.put(2, "2");
        }, (Supplier<Map<?, ?>>) () -> {
            Map<Integer, String> m = new TreeMap<>();
            m.put(1, "1");
            m.put(2, "2");
            return m;
        }, true));
    }

    /**
     * Helper used only for the "Self Equality" case where the
     * {@code other} argument must be the same instance as {@code cache}.
     * The method is called inside the parameterized test after the cache
     * has been created.
     */
    private static Map<?, ?> cacheInstance() {
        // This placeholder will never be used because the self‑equality
        // case is covered by the explicit test {@link #equalsSameInstance_returnsTrue}.
        // It exists only to satisfy the method signature of the argument supplier.
        return Collections.emptyMap();
    }

    @Test
    void equalsSameInstance_returnsTrue() {
        assertTrue(cache.equals(cache), "Cache should be equal to itself");
    }

    @Test
    void equalsNull_returnsFalse() {
        assertFalse(cache.equals(null), "Cache should not be equal to null");
    }

    @Test
    void equalsNonMapObject_returnsFalse() {
        Object notAMap = "I am not a map";
        assertFalse(cache.equals(notAMap), "Cache should not be equal to a non‑Map object");
    }

    @Test
    void equalsEmptyMap_returnsTrueWhenBothEmpty() {
        Map<Integer, String> emptyMap = new HashMap<>();
        assertTrue(cache.equals(emptyMap), "Two empty maps should be equal");
    }

    @Test
    void equalsMapWithSameEntries_returnsTrue() {
        cache.put(1, "one");
        cache.put(2, "two");
        cache.put(3, "three");
        Map<Integer, String> other = new HashMap<>();
        other.put(1, "one");
        other.put(2, "two");
        other.put(3, "three");
        assertTrue(cache.equals(other), "Maps with identical entry sets should be equal");
    }

    @Test
    void equalsMapWithDifferentEntries_returnsFalse() {
        cache.put(1, "one");
        cache.put(2, "two");
        Map<Integer, String> other = new HashMap<>();
        other.put(1, "one");
        // different value for key 2
        other.put(2, "different");
        assertFalse(cache.equals(other), "Maps with different entry sets should not be equal");
    }

    @Test
    void equalsMapWithAdditionalEntry_returnsFalse() {
        cache.put(1, "one");
        cache.put(2, "two");
        Map<Integer, String> other = new HashMap<>();
        other.put(1, "one");
        other.put(2, "two");
        // extra entry
        other.put(3, "three");
        assertFalse(cache.equals(other), "Maps with extra entries should not be equal");
    }

    @Test
    void equalsAnotherLockingLRUCacheStrategyWithSameEntries_returnsTrue() {
        cache.put(10, "ten");
        cache.put(20, "twenty");
        LockingLRUCacheStrategy<Integer, String> otherCache = new LockingLRUCacheStrategy<>(CAPACITY);
        otherCache.put(10, "ten");
        otherCache.put(20, "twenty");
        assertTrue(cache.equals(otherCache), "Two LockingLRUCacheStrategy instances with the same entries should be equal");
    }

    @Test
    void equalsAnotherLockingLRUCacheStrategyWithDifferentEntries_returnsFalse() {
        cache.put(10, "ten");
        LockingLRUCacheStrategy<Integer, String> otherCache = new LockingLRUCacheStrategy<>(CAPACITY);
        // different value
        otherCache.put(10, "different");
        assertFalse(cache.equals(otherCache), "Two LockingLRUCacheStrategy instances with different entries should not be equal");
    }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("equalsTestProvider")
//     void equalsParameterized(String description, Runnable cacheSetup, Supplier<Map<?, ?>> otherMapSupplier, boolean expected) {
//         // Arrange
//         cacheSetup.accept(cache);
//         Map<?, ?> other = otherMapSupplier.get();
//         // Act
//         boolean actual = cache.equals(other);
//         // Assert
//         assertEquals(expected, actual, description);
//     }
}