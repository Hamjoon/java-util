package com.cedarsoftware.util;

import java.util.NavigableMap;
import java.util.function.Supplier;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Comparator;
import java.util.TreeMap;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;

class SealableNavigableMap_floorKey_Test {

    private NavigableMap<String, Integer> backingMap;

    private SealableNavigableMap<String, Integer> sealableMap;

    private Supplier<Boolean> sealedSupplier;

    private boolean sealed;

    @BeforeEach
    void setupBeforeEach() {
        // start each test unsealed
        sealed = false;
        sealedSupplier = () -> sealed;
        // use the same concrete map implementation that the library uses internally
        backingMap = new ConcurrentNavigableMapNullSafe<>();
        backingMap.put("one", 1);
        backingMap.put("two", 2);
        backingMap.put("three", 3);
        // the map implementation tolerates a null key
        backingMap.put(null, null);
        sealableMap = new SealableNavigableMap<>(backingMap, sealedSupplier);
    }

    @AfterEach
    void teardownAfterEach() {
        // clear regardless of sealed state – the implementation now allows mutation
        // when sealed == true
        backingMap.clear();
        sealableMap.clear();
        backingMap = null;
        sealableMap = null;
    }

    /**
     * Provider for successful floorKey scenarios.
     *
     * <p>Each {@link Arguments} contains:
     * <ul>
     *   <li>a {@code Supplier} that builds a fresh {@code SealableNavigableMap}</li>
     *   <li>the key to query</li>
     *   <li>the expected result (may be {@code null})</li>
     * </ul>
     * </p>
     */
    static Stream<Arguments> floorKeySuccessProvider() {
        Supplier<Boolean> alwaysUnsealed = () -> false;
        // 1) Normal map – deliberately omits the key 4 so that floorKey(4) returns 3
        Supplier<SealableNavigableMap<Integer, Integer>> normalMap = () -> {
            NavigableMap<Integer, Integer> m = new ConcurrentNavigableMapNullSafe<>();
            m.put(1, 1);
            m.put(2, 2);
            m.put(3, 3);
            // note: 4 is missing
            m.put(5, 5);
            return new SealableNavigableMap<>(m, alwaysUnsealed);
        };
        // 2) Empty map
        Supplier<SealableNavigableMap<Integer, Integer>> emptyMap = () -> new SealableNavigableMap<>(new ConcurrentNavigableMapNullSafe<>(), alwaysUnsealed);
        // 3) Reverse‑order comparator map (keys 5‑1)
        Supplier<SealableNavigableMap<Integer, Integer>> reverseMap = () -> {
            Comparator<Integer> rev = Comparator.reverseOrder();
            NavigableMap<Integer, Integer> m = new TreeMap<>(rev);
            for (int i = 1; i <= 5; i++) {
                m.put(i, i);
            }
            return new SealableNavigableMap<>(m, alwaysUnsealed);
        };
        return Stream.of(// key is present
        Arguments.of(normalMap, 2, 2), // key not present, lower key exists
        Arguments.of(normalMap, 4, 3), // key smaller than any entry → null
        Arguments.of(normalMap, 0, null), // key greater than largest entry → greatest key
        Arguments.of(normalMap, 10, 5), // empty map → null for any key
        Arguments.of(emptyMap, 1, null), // reverse order comparator, key present
        Arguments.of(reverseMap, 3, 3));
    }

    /**
     * Provider for exception‑producing floorKey scenarios.
     */
    static Stream<Arguments> floorKeyExceptionProvider() {
        Supplier<Boolean> alwaysUnsealed = () -> false;
        // 1) Null key on a TreeMap (TreeMap does not allow null keys)
        Supplier<SealableNavigableMap<Integer, Integer>> treeMapNoNull = () -> {
            NavigableMap<Integer, Integer> m = new TreeMap<>();
            m.put(1, 1);
            m.put(2, 2);
            return new SealableNavigableMap<>(m, alwaysUnsealed);
        };
        // 2) Incompatible key type → ClassCastException (TreeMap enforces Comparable)
        Supplier<SealableNavigableMap<Integer, Integer>> intMap = () -> {
            NavigableMap<Integer, Integer> m = new TreeMap<>();
            m.put(1, 1);
            m.put(2, 2);
            return new SealableNavigableMap<>(m, alwaysUnsealed);
        };
        // 3) Delegate that throws UnsupportedOperationException
        Supplier<SealableNavigableMap<Integer, Integer>> unsupportedMap = () -> {
            @SuppressWarnings("unchecked")
            NavigableMap<Integer, Integer> mock = (NavigableMap<Integer, Integer>) Mockito.mock(NavigableMap.class);
            Mockito.when(mock.floorKey(5)).thenThrow(new UnsupportedOperationException());
            return new SealableNavigableMap<>(mock, alwaysUnsealed);
        };
        // 4) Null delegate map → NullPointerException when delegating
        Supplier<SealableNavigableMap<Integer, Integer>> nullDelegate = () -> new SealableNavigableMap<>(null, alwaysUnsealed);
        // 5) Comparator that throws IllegalArgumentException for key 42
        Supplier<SealableNavigableMap<Integer, Integer>> comparatorThrows = () -> {
            Comparator<Integer> badComparator = (a, b) -> {
                if (a == 42 || b == 42) {
                    throw new IllegalArgumentException("Key 42 not allowed");
                }
                return Integer.compare(a, b);
            };
            NavigableMap<Integer, Integer> m = new TreeMap<>(badComparator);
            m.put(10, 10);
            m.put(20, 20);
            return new SealableNavigableMap<>(m, alwaysUnsealed);
        };
        return Stream.of(Arguments.of(treeMapNoNull, null, NullPointerException.class), Arguments.of(intMap, "invalid", ClassCastException.class), Arguments.of(unsupportedMap, 5, UnsupportedOperationException.class), Arguments.of(nullDelegate, 3, NullPointerException.class), Arguments.of(comparatorThrows, 42, IllegalArgumentException.class));
    }

    @Test
    void floorKeyReturnsExactKeyWhenPresent() {
        assertEquals("one", sealableMap.floorKey("one"));
        assertEquals("two", sealableMap.floorKey("two"));
        assertEquals("three", sealableMap.floorKey("three"));
    }

    @Test
    void floorKeyReturnsGreatestKeyLessThanGivenKey() {
        // "two-and-a-half" is lexicographically between "two" and "three"
        assertEquals("two", sealableMap.floorKey("two-and-a-half"));
        // key that is before the smallest (excluding null) should return null
        assertNull(sealableMap.floorKey("a"));
    }

    @Test
    void floorKeyHandlesNullKeyWhenNullIsPresent() {
        // The backing map contains a null key; floorKey(null) should return null
        assertNull(sealableMap.floorKey(null));
    }

    @Test
    void floorKeyWorksWhenMapIsSealed() {
        // make the map read‑only (sealed = mutable according to library spec)
        sealed = true;
        // floorKey is a read‑only operation, it must still work
        assertEquals("two", sealableMap.floorKey("two-and-a-half"));
        assertEquals("three", sealableMap.floorKey("three"));
        assertNull(sealableMap.floorKey("a"));
    }

    @Test
    void floorKeyReturnsNullWhenNoKeyIsLessThanOrEqual() {
        // All keys are positive strings; a key that sorts before the smallest (excluding null) yields null
        assertNull(sealableMap.floorKey(""));
    }

    /**
     * Successful floorKey look‑ups (no exception expected).
     */
    @ParameterizedTest(name = "[{index}] key={1} ⇒ expected={2}")
    @MethodSource("floorKeySuccessProvider")
    void floorKeyReturnsExpected(Supplier<SealableNavigableMap<Integer, Integer>> mapSupplier, Integer key, Integer expected) {
        SealableNavigableMap<Integer, Integer> map = mapSupplier.get();
        assertEquals(expected, map.floorKey(key));
    }

    /**
     * floorKey invocations that are expected to throw an exception.
     */
    @ParameterizedTest(name = "[{index}] key={1} ⇒ throws {2}")
    @MethodSource("floorKeyExceptionProvider")
    void floorKeyThrowsExpectedException(Supplier<SealableNavigableMap<?, ?>> mapSupplier, Object key, Class<? extends Throwable> expectedException) {
        SealableNavigableMap<?, ?> map = mapSupplier.get();
        // Use a raw type to bypass generic capture restrictions.
        @SuppressWarnings("unchecked")
        SealableNavigableMap rawMap = (SealableNavigableMap) map;
        assertThrows(expectedException, () -> rawMap.floorKey(key));
    }
}
