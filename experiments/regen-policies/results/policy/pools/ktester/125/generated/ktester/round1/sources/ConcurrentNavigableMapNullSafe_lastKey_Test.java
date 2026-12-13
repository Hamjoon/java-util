package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Comparator;
import java.util.NoSuchElementException;
import static org.junit.jupiter.api.Assertions.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.ParameterizedTest;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableMapNullSafe_lastKey_Test {

    private ConcurrentNavigableMapNullSafe<String, Integer> map;

    /**
     * Helper class used to pass the map instance from the {@link #lastKeyScenarioProvider()}
     * lambda to the parameterised test method. This avoids having to use reflection or
     * a mutable field inside the stream.
     */
    static class TestHelper {

        private static ConcurrentNavigableMapNullSafe<?, ?> mapInstance;

        static void setMap(ConcurrentNavigableMapNullSafe<?, ?> m) {
            mapInstance = m;
        }

        static ConcurrentNavigableMapNullSafe<?, ?> getMap() {
            return mapInstance;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        map = new ConcurrentNavigableMapNullSafe<>();
        // If a parameterised scenario has set a custom map, replace the default 'map' field.
        if (TestHelper.getMap() != null) {
            // Unsafe cast is acceptable in test code because we control the types.
            //noinspection unchecked
            map = (ConcurrentNavigableMapNullSafe<String, Integer>) TestHelper.getMap();
            // reset for next test
            TestHelper.setMap(null);
        }
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the map to avoid side‑effects between tests.
        map.clear();
    }

    /**
     * Supplies the three scenarios described in the JSON test definition:
     * <ol>
     *   <li>Multiple non‑null keys – expect highest natural order key ("c").</li>
     *   <li>Only a null key – expect {@code null} after unmasking.</li>
     *   <li>Empty map – expect {@link NoSuchElementException}.</li>
     * </ol>
     */
    static Stream<Arguments> lastKeyScenarioProvider() {
        return Stream.of(
                // 1. Multiple non‑null keys
                Arguments.of("Map contains multiple non‑null keys (\"a\", \"b\", \"c\"). Expect \"c\".", (Runnable) () -> {
                    ConcurrentNavigableMapNullSafe<String, Integer> m = new ConcurrentNavigableMapNullSafe<>();
                    m.put("a", 1);
                    m.put("b", 2);
                    m.put("c", 3);
                    // expose to the test method via a static field (or use a wrapper)
                    TestHelper.setMap(m);
                }, "c"),
                // 2. Only null key
                Arguments.of("Map contains only a null key. Expect null.", (Runnable) () -> {
                    ConcurrentNavigableMapNullSafe<String, Integer> m = new ConcurrentNavigableMapNullSafe<>();
                    m.put(null, 0);
                    TestHelper.setMap(m);
                }, null),
                // 3. Empty map
                Arguments.of("Map is empty. Expect NoSuchElementException.", (Runnable) () -> {
                    ConcurrentNavigableMapNullSafe<String, Integer> m = new ConcurrentNavigableMapNullSafe<>();
                    TestHelper.setMap(m);
                }, NoSuchElementException.class)
        );
    }

    @Test
    void lastKey_withoutNull_returnsHighestKey() {
        // given
        map.put("alpha", 1);
        map.put("beta", 2);
        map.put("gamma", 3);
        // when
        String result = map.lastKey();
        // then
        assertEquals("gamma", result, "lastKey should return the greatest key according to natural ordering");
    }

    @Test
    void lastKey_withNullKey_returnsNull() {
        // given
        map.put("alpha", 1);
        map.put(null, 99);
        map.put("beta", 2);
        // when
        String result = map.lastKey();
        // then
        assertNull(result, "When a null key is present, lastKey must return null (null is considered last)");
    }

    @Test
    void lastKey_onEmptyMap_throwsNoSuchElementException() {
        // given: an empty map (setupBeforeEach already creates an empty map)
        // when / then
        assertThrows(NoSuchElementException.class, () -> map.lastKey(),
                "Calling lastKey on an empty ConcurrentNavigableMapNullSafe should throw NoSuchElementException");
    }

    @Test
    void lastKey_withCustomComparator_nullAbsent_returnsComparatorHighest() {
        // given a reverse order comparator (so "a" > "b" > "c" in natural order)
        Comparator<String> reverse = Comparator.reverseOrder();
        map = new ConcurrentNavigableMapNullSafe<>(reverse);
        map.put("c", 3);
        map.put("b", 2);
        // according to reverse comparator, "a" is the highest
        map.put("a", 1);
        // when
        String result = map.lastKey();
        // then
        assertEquals("a", result,
                "With a reverse comparator and no null key, lastKey should return the key that is highest according to the comparator");
    }

    @Test
    void lastKey_withCustomComparator_andNullKey_returnsNull() {
        // given a reverse order comparator and a null key
        Comparator<String> reverse = Comparator.reverseOrder();
        map = new ConcurrentNavigableMapNullSafe<>(reverse);
        map.put("c", 3);
        map.put(null, 0);
        map.put("a", 1);
        // when
        String result = map.lastKey();
        // then
        assertNull(result,
                "Even with a custom comparator, null keys are always considered last, so lastKey must return null");
    }

    @Test
    void lastKey_singleNonNullKey_returnsThatKey() {
        // given a map that contains exactly one non‑null key
        map.put("z", 42);
        // when
        String result = map.lastKey();
        // then
        assertEquals("z", result, "When the map holds a single non‑null key, lastKey should return that key");
    }

    @Test
    void lastKey_onlyNullKey_returnsNull() {
        // given a map that contains only a null key (no other entries)
        map.put(null, 123);
        // when
        String result = map.lastKey();
        // then
        assertNull(result, "If the only key in the map is null, lastKey must return null after unmasking");
    }

    @Test
    void lastKey_incomparableKeys_throwsClassCastException() {
        // The generic type of the map is Object to allow mixing of key types.
        ConcurrentNavigableMapNullSafe<Object, Integer> mixedMap = new ConcurrentNavigableMapNullSafe<>();
        // Insert a String key and an Integer key – these are not mutually comparable.
        mixedMap.put("a", 1);
        mixedMap.put(1, 2);
        // The underlying ConcurrentSkipListMap will attempt to compare the keys when
        // evaluating lastKey() and should therefore throw ClassCastException.
        assertThrows(ClassCastException.class, mixedMap::lastKey,
                "When keys are of incomparable types, lastKey should propagate ClassCastException");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("lastKeyScenarioProvider")
    void lastKey_parameterisedScenarios(String description, Runnable setup, Object expected) {
        // Arrange
        setup.run();
        // Act & Assert
        if (expected instanceof Class) {
            // Expected an exception type
            Class<? extends Throwable> exClass = (Class<? extends Throwable>) expected;
            assertThrows(exClass, () -> map.lastKey(), "Scenario: " + description);
        } else {
            // Expected a concrete key (may be null)
            Object result = map.lastKey();
            assertEquals(expected, result, "Scenario: " + description);
        }
    }
}