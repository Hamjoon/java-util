package com.cedarsoftware.util;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LRUCache_containsValue_Test {

    /**
     * -----------------------------------------------------------------------
     *  Helper class used in one of the test cases
     *  --------------------------------------------------------------------- **
     */
    static class CustomAlwaysEquals {

        private final String id;

        CustomAlwaysEquals(String id) {
            this.id = id;
        }

        @Override
        public boolean equals(Object o) {
            // deliberately return true for any non‑null argument
            return o != null;
        }

        @Override
        public int hashCode() {
            return Objects.hashCode(id);
        }

        @Override
        public String toString() {
            return "CustomAlwaysEquals{" + id + '}';
        }
    }

    @AfterAll
    static void teardownAfterAll() {
        // Ensure the thread pool used by the threaded strategy is terminated.
        ThreadedLRUCacheStrategy.shutdown();
    }

    /**
     * -----------------------------------------------------------------------
     *  Parameter source – the two supported strategies
     *  --------------------------------------------------------------------- **
     */
    static Collection<LRUCache.StrategyType> strategies() {
        return Arrays.asList(LRUCache.StrategyType.LOCKING, LRUCache.StrategyType.THREADED);
    }

    /**
     * -----------------------------------------------------------------------
     *  Helper – inject a mock strategy map into an LRUCache instance
     *  --------------------------------------------------------------------- **
     */
    private static <K, V> void injectStrategy(LRUCache<K, V> cache, Map<K, V> mockStrategy) {
        try {
            Field f = LRUCache.class.getDeclaredField("strategy");
            f.setAccessible(true);
            f.set(cache, mockStrategy);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException("Failed to inject mock strategy", e);
        }
    }

    /**
     * -----------------------------------------------------------------------
     *  Boolean‑returning test cases (group: LRUCache.containsValue & additional)
     *  --------------------------------------------------------------------- **
     */
    static Stream<org.junit.jupiter.params.provider.Arguments> booleanCases() {
        return Stream.of(// basic true/false
        org.junit.jupiter.params.provider.Arguments.of("apple", true, "The underlying strategy map contains the value \"apple\"; containsValue should return true."), org.junit.jupiter.params.provider.Arguments.of("banana", false, "The underlying strategy map does not contain the value \"banana\"; containsValue should return false."), // null handling – present
        org.junit.jupiter.params.provider.Arguments.of(null, true, "The underlying strategy map contains a null entry; containsValue(null) should return true."), // null handling – absent
        org.junit.jupiter.params.provider.Arguments.of(null, false, "The strategy map has no null values; containsValue(null) should return false."), // different String instance with same content
        org.junit.jupiter.params.provider.Arguments.of(new String("apple"), true, "The underlying strategy map contains the String \"apple\" as a value. Passing a different String instance with the same content should still return true because containsValue relies on equals()."), // type mismatch
        org.junit.jupiter.params.provider.Arguments.of(42, false, "The strategy map holds only String values. Supplying an Integer (42) should result in false because no value equals the supplied Integer."), // duplicate values
        org.junit.jupiter.params.provider.Arguments.of("duplicate", true, "The strategy map contains the value \"duplicate\" under multiple keys. containsValue should still return true (first match is sufficient)."), // empty map
        org.junit.jupiter.params.provider.Arguments.of("any", false, "The strategy map is empty. Any containsValue call must return false regardless of the argument."), // custom object with always‑true equals
        org.junit.jupiter.params.provider.Arguments.of(new CustomAlwaysEquals("x"), true, "A custom object whose equals() method returns true for any instance is stored as a value in the map. containsValue should return true even though the exact instance differs."));
    }

    /**
     * -----------------------------------------------------------------------
     *  Exception‑propagation test cases (group: exceptional)
     *  --------------------------------------------------------------------- **
     */
    static Stream<org.junit.jupiter.params.provider.Arguments> exceptionCases() {
        return Stream.of(org.junit.jupiter.params.provider.Arguments.of("triggerException", UnsupportedOperationException.class, "The strategy map throws UnsupportedOperationException when containsValue is called; the exception must propagate from LRUCache.containsValue."), org.junit.jupiter.params.provider.Arguments.of("triggerIllegalState", IllegalStateException.class, "The underlying strategy map is configured to throw IllegalStateException when containsValue is invoked. The exception must propagate unchanged from LRUCache.containsValue."), org.junit.jupiter.params.provider.Arguments.of(null, NullPointerException.class, "The underlying strategy is a ConcurrentHashMap (or any map that disallows null values). Calling containsValue(null) should throw NullPointerException, which must propagate from LRUCache.containsValue."), org.junit.jupiter.params.provider.Arguments.of("stringValue", ClassCastException.class, "The underlying strategy map is a type‑restricted map that only accepts Integer values (e.g., a custom Map implementation). Supplying a String causes the strategy to throw ClassCastException, which must be propagated unchanged."), org.junit.jupiter.params.provider.Arguments.of("triggerRuntime", RuntimeException.class, "The strategy map is a mock that throws a generic RuntimeException when containsValue is invoked. The exception should bubble up through LRUCache.containsValue without being wrapped."), org.junit.jupiter.params.provider.Arguments.of("triggerError", AssertionError.class, "The strategy map throws an Error (AssertionError) during containsValue. Errors are not meant to be caught; LRUCache.containsValue must let the Error propagate."), org.junit.jupiter.params.provider.Arguments.of("any", NullPointerException.class, "The LRUCache instance was constructed with a null strategy (simulated via reflection or a test subclass). Any call to containsValue should result in NullPointerException because the delegate map reference is null."));
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void testContainsValueWhenPresent(LRUCache.StrategyType strategy) {
        LRUCache<Integer, String> cache = new LRUCache<>(5, strategy);
        cache.put(1, "one");
        cache.put(2, "two");
        cache.put(3, "three");
        assertTrue(cache.containsValue("two"), "Cache should report that it contains the value \"two\"");
        assertTrue(cache.containsValue("three"), "Cache should report that it contains the value \"three\"");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void testContainsValueWhenAbsent(LRUCache.StrategyType strategy) {
        LRUCache<Integer, String> cache = new LRUCache<>(5, strategy);
        cache.put(1, "alpha");
        cache.put(2, "beta");
        assertFalse(cache.containsValue("gamma"), "Cache should report that it does NOT contain the value \"gamma\"");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void testContainsValueNullValue(LRUCache.StrategyType strategy) {
        LRUCache<Integer, String> cache = new LRUCache<>(5, strategy);
        // explicit null value
        cache.put(10, null);
        cache.put(20, "not null");
        assertTrue(cache.containsValue(null), "Cache must recognise a stored null value");
        assertFalse(cache.containsValue("null"), "String \"null\" is different from a real null value");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void testContainsValueWithNullKeyAndNullValue(LRUCache.StrategyType strategy) {
        LRUCache<Integer, String> cache = new LRUCache<>(5, strategy);
        // both key and value are null
        cache.put(null, null);
        assertTrue(cache.containsKey(null), "Cache should contain the null key");
        assertTrue(cache.containsValue(null), "Cache should contain the null value associated with the null key");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void testContainsValueAfterEviction(LRUCache.StrategyType strategy) {
        // Capacity 3 – insert 4 items, causing eviction of the least‑recently‑used entry.
        LRUCache<Integer, String> cache = new LRUCache<>(3, strategy);
        cache.put(1, "A");
        cache.put(2, "B");
        cache.put(3, "C");
        // Access key 1 to make it recently used
        cache.get(1);
        // Insert fourth entry – should evict key 2
        cache.put(4, "D");
        // Allow threaded strategy time to perform cleanup (if applicable)
        long deadline = System.currentTimeMillis() + 2000;
        while (System.currentTimeMillis() < deadline && cache.containsKey(2)) {
            try {
                Thread.sleep(50);
            } catch (InterruptedException ignored) {
            }
        }
        assertFalse(cache.containsValue("B"), "Evicted value \"B\" should no longer be reported by containsValue");
        assertTrue(cache.containsValue("A"), "Non‑evicted value \"A\" should still be reported");
        assertTrue(cache.containsValue("D"), "Recently added value \"D\" should be reported");
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("booleanCases")
    void testContainsValueBooleanScenarios(Object queryValue, boolean expectedResult, String description) {
        // Create a mock Map that mimics the behaviour required for each case.
        @SuppressWarnings("unchecked")
        Map<Object, Object> mockMap = mock(Map.class);
        // For the "empty map" case we want a generic stub that always returns false.
        // For all other cases we stub the exact argument to return the expected result.
        if ("The strategy map is empty. Any containsValue call must return false regardless of the argument.".equals(description)) {
            when(mockMap.containsValue(any())).thenReturn(false);
        } else {
            when(mockMap.containsValue(queryValue)).thenReturn(expectedResult);
        }
        LRUCache<Object, Object> cache = new LRUCache<>(5, LRUCache.StrategyType.LOCKING);
        injectStrategy(cache, mockMap);
        assertEquals(expectedResult, cache.containsValue(queryValue), description);
        // Verify that the mock was indeed consulted.
        verify(mockMap, times(1)).containsValue(queryValue);
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("exceptionCases")
    void testContainsValueExceptionPropagation(Object queryValue, Class<? extends Throwable> expectedException, String description) {
        LRUCache<Object, Object> cache = new LRUCache<>(5, LRUCache.StrategyType.LOCKING);
        // Special handling for the "null strategy" case – we set the internal map to null.
        if ("The LRUCache instance was constructed with a null strategy (simulated via reflection or a test subclass). Any call to containsValue should result in NullPointerException because the delegate map reference is null.".equals(description)) {
            injectStrategy(cache, null);
            assertThrows(expectedException, () -> cache.containsValue(queryValue), description);
            return;
        }
        // Use a lenient mock so that duplicate stubbings (generic + specific) do not trigger
        // UnnecessaryStubbingException.
        @SuppressWarnings("unchecked")
        Map<Object, Object> mockMap = mock(Map.class, withSettings().lenient());
        // Configure the mock to throw the required exception when containsValue is invoked.
        when(mockMap.containsValue(queryValue)).thenThrow(expectedException);
        // For the "null value not allowed" case we simulate a ConcurrentHashMap that throws NPE on null.
        if (queryValue == null && expectedException == NullPointerException.class) {
            when(mockMap.containsValue(null)).thenThrow(NullPointerException.class);
        }
        // For the "type‑restricted map" case we also force a ClassCastException.
        if (expectedException == ClassCastException.class) {
            when(mockMap.containsValue(queryValue)).thenThrow(ClassCastException.class);
        }
        injectStrategy(cache, mockMap);
        assertThrows(expectedException, () -> cache.containsValue(queryValue), description);
        verify(mockMap, times(1)).containsValue(queryValue);
    }
}
