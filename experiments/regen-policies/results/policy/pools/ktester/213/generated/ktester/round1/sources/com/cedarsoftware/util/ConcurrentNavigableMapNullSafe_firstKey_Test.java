package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableMapNullSafe_firstKey_Test {

    private ConcurrentNavigableMapNullSafe<String, Integer> map;

    @BeforeEach
    void setupBeforeEach() {
        // Fresh map for each test case
        map = new ConcurrentNavigableMapNullSafe<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse
        map = null;
    }

    private static Stream<Arguments> stringKeyProvider() {
        return Stream.of(Arguments.of("Single non‑null key \"apple\"", Collections.singletonList("apple"), "apple"), Arguments.of("Multiple keys (banana, apple, cherry) – natural order", Arrays.asList("banana", "apple", "cherry"), "apple"), Arguments.of("Null key with another key \"beta\" – null is last", Arrays.asList(null, "beta"), "beta"));
    }

    private static Stream<Arguments> integerKeyProvider() {
        return Stream.of(Arguments.of("Integer keys: MIN_VALUE, -10, 0, 5", Arrays.asList(Integer.MIN_VALUE, -10, 0, 5), Integer.MIN_VALUE));
    }

    @Test
    void firstKeyReturnsLowestNonNullKey() {
        // given
        map.put("c", 3);
        map.put("a", 1);
        map.put("b", 2);
        // when
        String first = map.firstKey();
        // then
        assertEquals("a", first, "firstKey should return the smallest key according to natural ordering");
    }

    @Test
    void firstKeyReturnsNullWhenOnlyNullKeyPresent() {
        // given
        map.put(null, 100);
        // when
        String first = map.firstKey();
        // then
        assertNull(first, "firstKey should return null when the map contains only a null key");
    }

    @Test
    void firstKeyIgnoresNullKeyWhenOtherKeysExist() {
        // given
        map.put(null, 100);
        map.put("b", 2);
        map.put("a", 1);
        // when
        String first = map.firstKey();
        // then
        assertEquals("a", first, "null key is considered last, so firstKey should return the smallest non‑null key");
    }

    @Test
    void firstKeyThrowsWhenMapIsEmpty() {
        // given – an empty map
        // when / then
        assertThrows(NoSuchElementException.class, () -> map.firstKey(), "firstKey should throw NoSuchElementException on an empty map");
    }

    @Test
    void firstKeyRespectsCustomComparator() {
        // given a comparator that reverses natural order
        Comparator<String> reverse = (o1, o2) -> o2.compareTo(o1);
        map = new ConcurrentNavigableMapNullSafe<>(reverse);
        map.put("a", 1);
        map.put("b", 2);
        // null is still considered last
        map.put(null, 100);
        // when
        String first = map.firstKey();
        // then
        assertEquals("b", first, "With a reverse comparator the highest natural key becomes the first key, null remains last");
    }

    @Test
    void firstKeyRespectsCustomComparator_ReversedOrder() {
        // given a comparator that reverses natural order
        Comparator<String> reverse = Comparator.reverseOrder();
        map = new ConcurrentNavigableMapNullSafe<>(reverse);
        map.put("a", 1);
        map.put("b", 2);
        // null is still considered last
        map.put(null, 100);
        // when
        String first = map.firstKey();
        // then
        assertEquals("b", first, "With a reverse comparator the highest natural key becomes the first key, null remains last");
    }

    @Test
    void firstKeyRespectsCustomComparator_NullIsLargest() {
        // Comparator that explicitly treats null as greater than any non‑null value
        Comparator<String> nullLargest = (o1, o2) -> {
            if (o1 == null)
                return 1;
            if (o2 == null)
                return -1;
            return o1.compareTo(o2);
        };
        map = new ConcurrentNavigableMapNullSafe<>(nullLargest);
        map.put(null, 1);
        map.put("alpha", 2);
        map.put("beta", 3);
        // when
        String first = map.firstKey();
        // then
        assertEquals("alpha", first, "When null is ranked as the largest, firstKey should return the smallest non‑null key");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("stringKeyProvider")
    void firstKeyStringScenarios(String description, List<String> keys, String expected) {
        // given
        keys.forEach(k -> map.put(k, k == null ? 0 : k.length()));
        // when / then
        if (expected == null) {
            assertNull(map.firstKey(), description);
        } else {
            assertEquals(expected, map.firstKey(), description);
        }
    }

    @Test
    void firstKeyPropagatesNoSuchElementExceptionFromUnderlyingMap() {
        // The underlying ConcurrentSkipListMap throws NoSuchElementException when empty.
        // We simply verify that the same exception reaches the caller.
        assertThrows(NoSuchElementException.class, () -> map.firstKey(), "firstKey should propagate NoSuchElementException from the underlying map");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("integerKeyProvider")
    void firstKeyIntegerKeys(String description, List<Integer> keys, Integer expected) {
        // given a map with Integer keys
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        keys.forEach(k -> intMap.put(k, String.valueOf(k)));
        // when / then
        if (expected == null) {
            assertNull(intMap.firstKey(), description);
        } else {
            assertEquals(expected, intMap.firstKey(), description);
        }
    }

    @Test
    void firstKeyOnlyNullKey_IntegerKeyMap() {
        // Verify that a map with only a null key returns null, even when the key type is Integer.
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(null, "nullValue");
        assertNull(intMap.firstKey(), "When the map contains only a null key, firstKey should return null");
    }
}