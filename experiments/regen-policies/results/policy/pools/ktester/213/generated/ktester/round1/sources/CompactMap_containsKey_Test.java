package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class CompactMap_containsKey_Test {

    private static Stream<Arguments> unsortedArrayProvider() {
        return Stream.of(// key exists
        Arguments.of("alpha", true), // key does not exist
        Arguments.of("missing", false));
    }

    private static Stream<Arguments> sortedArrayProvider() {
        return Stream.of(// present
        Arguments.of("beta", true), // absent
        Arguments.of("delta", false));
    }

    private static Stream<Arguments> reverseArrayProvider() {
        return Stream.of(Arguments.of("gamma", true), Arguments.of("epsilon", true), Arguments.of("zeta", false));
    }

    private static Stream<Arguments> caseInsensitiveArrayProvider() {
        return Stream.of(// different case, should match
        Arguments.of("ALPHA", true), // not present
        Arguments.of("Missing", false));
    }

    private static Stream<Arguments> backingMapProvider() {
        return Stream.of(Arguments.of("key1", true), Arguments.of("absent", false));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void containsKey_EmptyMap_ReturnsFalse() {
        CompactMap<String, Integer> map = new CompactMap<>();
        assertFalse(map.containsKey("any"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void containsKey_SingleEntry_ReturnsTrueForExistingKeyAndFalseOtherwise() {
        CompactMap<String, Double> map = new CompactMap<>() {

            // Force a small compact size so we stay in the single‑entry state.
            @Override
            protected int compactSize() {
                return 3;
            }

            // Define the logical “single value” key used by the implementation.
            @Override
            protected String getSingleValueKey() {
                return "id";
            }

            @Override
            protected Map<String, Double> getNewMap() {
                return new LinkedHashMap<>();
            }
        };
        // Insert the single entry.
        assertNull(map.put("id", 10.0));
        assertTrue(map.containsKey("id"));
        assertFalse(map.containsKey("other"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void containsKey_CompactArray_ReturnsCorrectResult() {
        CompactMap<String, Integer> map = new CompactMap<>() {

            @Override
            protected int compactSize() {
                return 5;
            }

            @Override
            protected Map<String, Integer> getNewMap() {
                return new LinkedHashMap<>();
            }

            @Override
            protected String getSingleValueKey() {
                return "unused";
            }
        };
        // Fill the map with two entries – still within the compact array range.
        map.put("alpha", 1);
        map.put("beta", 2);
        assertTrue(map.containsKey("alpha"));
        assertTrue(map.containsKey("beta"));
        assertFalse(map.containsKey("gamma"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void containsKey_BackingMap_ReturnsCorrectResult() {
        CompactMap<String, String> map = new CompactMap<>() {

            @Override
            protected // trigger map transition after 3 entries
            int // trigger map transition after 3 entries
            compactSize() {
                return 2;
            }

            @Override
            protected Map<String, String> getNewMap() {
                return new LinkedHashMap<>();
            }

            @Override
            protected String getSingleValueKey() {
                return "unused";
            }
        };
        map.put("one", "1");
        map.put("two", "2");
        // now > compactSize → internal Map
        map.put("three", "3");
        assertTrue(map.containsKey("one"));
        assertTrue(map.containsKey("two"));
        assertTrue(map.containsKey("three"));
        assertFalse(map.containsKey("four"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void containsKey_SortedCaseInsensitive_ReturnsTrueRegardlessOfCase() {
        // Builder creates a dynamically generated subclass with the requested options.
        CompactMap<String, Integer> map = CompactMap.<String, Integer>builder().caseSensitive(// case‑insensitive
        false).// sorted ordering (triggers binary search path)
        sortedOrder().compactSize(// keep the map in compact array for this test
        10).build();
        map.put("Apple", 1);
        map.put("Banana", 2);
        // Different capitalisation should still be found.
        assertTrue(map.containsKey("apple"));
        assertTrue(map.containsKey("BANANA"));
        assertFalse(map.containsKey("Cherry"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void containsKey_ReverseOrder_BinarySearchWorks() {
        CompactMap<String, Integer> map = CompactMap.<String, Integer>builder().caseSensitive(// case‑sensitive
        true).// reverse ordering – also uses binary search
        reverseOrder().compactSize(10).build();
        map.put("a", 1);
        map.put("c", 3);
        // insertion order does not matter for containsKey
        map.put("b", 2);
        assertTrue(map.containsKey("a"));
        assertTrue(map.containsKey("b"));
        assertTrue(map.containsKey("c"));
        assertFalse(map.containsKey("d"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void containsKey_CompactArray_Unordered_ReturnsCorrectResult() {
        CompactMap<String, Integer> map = new CompactMap<>() {

            @Override
            protected int compactSize() {
                return 5;
            }

            @Override
            protected Map<String, Integer> getNewMap() {
                return new LinkedHashMap<>();
            }

            @Override
            protected String getSingleValueKey() {
                return "unused";
            }
        };
        // Fill the map with two entries – still within the compact‑array range.
        map.put("alpha", 1);
        map.put("beta", 2);
        assertTrue(map.containsKey("alpha"));
        assertTrue(map.containsKey("beta"));
        assertFalse(map.containsKey("gamma"));
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] key=''{0}'' expected={1}")
    @MethodSource("unsortedArrayProvider")
    void containsKey_ArrayUnsorted(String key, boolean expected) {
        // Unordered compact array (default configuration)
        CompactMap<String, Integer> map = new CompactMap<>() {

            @Override
            protected int compactSize() {
                return 5;
            }

            @Override
            protected Map<String, Integer> getNewMap() {
                return new LinkedHashMap<>();
            }

            @Override
            protected String getSingleValueKey() {
                return "unused";
            }
        };
        map.put("alpha", 10);
        map.put("beta", 20);
        // The internal storage is still an Object[] because size <= compactSize.
        assertEquals(expected, map.containsKey(key));
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] key=''{0}'' expected={1}")
    @MethodSource("sortedArrayProvider")
    void containsKey_ArraySorted(String key, boolean expected) {
        CompactMap<String, Integer> map = CompactMap.<String, Integer>builder().sortedOrder().compactSize(// stay in compact‑array mode
        10).build();
        map.put("beta", 2);
        // insertion order is irrelevant; map keeps keys sorted
        map.put("alpha", 1);
        assertEquals(expected, map.containsKey(key));
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] key=''{0}'' expected={1}")
    @MethodSource("reverseArrayProvider")
    void containsKey_ArrayReverse(String key, boolean expected) {
        CompactMap<String, Integer> map = CompactMap.<String, Integer>builder().reverseOrder().compactSize(10).build();
        map.put("gamma", 3);
        map.put("delta", 4);
        map.put("epsilon", 5);
        assertEquals(expected, map.containsKey(key));
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] key=''{0}'' expected={1}")
    @MethodSource("caseInsensitiveArrayProvider")
    void containsKey_ArrayCaseInsensitive(String key, boolean expected) {
        CompactMap<String, Integer> map = CompactMap.<String, Integer>builder().caseSensitive(// case‑insensitive
        false).compactSize(10).build();
        map.put("alpha", 100);
        map.put("beta", 200);
        assertEquals(expected, map.containsKey(key));
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] key=''{0}'' expected={1}")
    @MethodSource("backingMapProvider")
    void containsKey_BackingMapParameterized(String key, boolean expected) {
        CompactMap<String, String> map = new CompactMap<>() {

            @Override
            protected // transition after 3 entries
            int // transition after 3 entries
            compactSize() {
                return 2;
            }

            @Override
            protected Map<String, String> getNewMap() {
                return new LinkedHashMap<>();
            }

            @Override
            protected String getSingleValueKey() {
                return "unused";
            }
        };
        map.put("key1", "v1");
        map.put("key2", "v2");
        // now internal storage is a Map
        map.put("key3", "v3");
        assertEquals(expected, map.containsKey(key));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void containsKey_NullKey_PresentReturnsTrue() {
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put(null, 42);
        assertTrue(map.containsKey(null));
    }

    @Test
    void containsKey_NullKey_AbsentReturnsFalse() {
        CompactMap<String, Integer> map = new CompactMap<>();
        // No null key inserted.
        assertFalse(map.containsKey(null));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void containsKey_MismatchedKeyType_ReturnsFalse() {
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("one", 1);
        map.put("two", 2);
        // Searching with an Integer should never be considered equal.
        assertFalse(map.containsKey(123));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void containsKey_SortedNonComparable_ThrowsClassCastException() {
        CompactMap<Integer, String> map = CompactMap.<Integer, String>builder().sortedOrder().compactSize(10).build();
        // Insert Integer keys (which are Comparable, but we will query with a String)
        map.put(1, "one");
        map.put(2, "two");
        // The comparator created for sorted ordering will try to compare the
        // String argument with Integer keys, leading to a ClassCastException.
        assertThrows(ClassCastException.class, () -> map.containsKey("nonComparable"));
    }
}
