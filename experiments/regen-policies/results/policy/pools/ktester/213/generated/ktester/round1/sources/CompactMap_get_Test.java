package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static com.cedarsoftware.util.CompactMap.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class CompactMap_get_Test {

    /**
     * Map used for the majority of tests (unordered, case‑sensitive, compactSize = 3).
     */
    private CompactMap<String, Integer> unorderedMap;

    /**
     * Map configured for sorted ordering (case‑insensitive) – used to test binary search path.
     */
    private CompactMap<String, Integer> sortedMap;

    /**
     * Map that will switch to a backing {@link java.util.HashMap} (> compactSize).
     */
    private CompactMap<String, Integer> backingMap;

    @BeforeEach
    void setupBeforeEach() {
        /* -------------------------------------------------------------
         *  unorderedMap – default configuration (unordered, case‑sensitive)
         *  compactSize = 3 so that 2 entries stay in the compact array.
         * ------------------------------------------------------------- */
        unorderedMap = new CompactMap<String, Integer>() {

            @Override
            protected int compactSize() {
                return 3;
            }

            @Override
            protected Map<String, Integer> getNewMap() {
                return new HashMap<>();
            }

            @Override
            protected String getOrdering() {
                return UNORDERED;
            }

            @Override
            protected boolean isCaseInsensitive() {
                return false;
            }

            @Override
            protected String getSingleValueKey() {
                return "id";
            }
        };
        /* -------------------------------------------------------------
         *  sortedMap – sorted ordering, case‑insensitive.
         *  compactSize = 5 so we can keep up to 4 entries in the array.
         * ------------------------------------------------------------- */
        sortedMap = new CompactMap<String, Integer>() {

            @Override
            protected int compactSize() {
                return 5;
            }

            @Override
            protected Map<String, Integer> getNewMap() {
                return new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
            }

            @Override
            protected String getOrdering() {
                return SORTED;
            }

            @Override
            protected boolean isCaseInsensitive() {
                return true;
            }

            @Override
            protected String getSingleValueKey() {
                return "id";
            }
        };
        /* -------------------------------------------------------------
         *  backingMap – will exceed compactSize and therefore use a
         *  regular HashMap as the backing store.
         * ------------------------------------------------------------- */
        backingMap = new CompactMap<String, Integer>() {

            @Override
            protected int compactSize() {
                // any insertion beyond 2 forces a backing map
                return 2;
            }

            @Override
            protected Map<String, Integer> getNewMap() {
                return new HashMap<>();
            }

            @Override
            protected String getOrdering() {
                return UNORDERED;
            }

            @Override
            protected boolean isCaseInsensitive() {
                return false;
            }

            @Override
            protected String getSingleValueKey() {
                return "id";
            }
        };
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear maps to aid GC and to ensure no cross‑test contamination.
        unorderedMap.clear();
        sortedMap.clear();
        backingMap.clear();
    }

    /* -----------------------------------------------------------------
     *  2. Helper to inject a custom internal representation via reflection.
     * ----------------------------------------------------------------- */
    private static void injectVal(CompactMap<?, ?> map, Object value) {
        try {
            Field f = CompactMap.class.getDeclaredField("val");
            f.setAccessible(true);
            f.set(map, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static Stream<Arguments> unorderedLinearScanProvider() {
        return Stream.of(Arguments.of("b", 2), Arguments.of("c", null));
    }

    private static Stream<Arguments> sortedBinarySearchProvider() {
        return Stream.of(Arguments.of("b", 20), Arguments.of("z", null));
    }

    private static Stream<Arguments> reverseBinarySearchProvider() {
        return Stream.of(Arguments.of("b", 20), Arguments.of("z", null));
    }

    private static Stream<Arguments> backingMapProvider() {
        return Stream.of(Arguments.of("x", 100), Arguments.of("y", null));
    }

    private static Stream<Arguments> sortedCaseInsensitiveProvider() {
        return Stream.of(Arguments.of("B", 20), Arguments.of("Z", null));
    }

    private static Stream<Arguments> unorderedNullKeyProvider() {
        return Stream.of(Arguments.of(null, "nullValue"), Arguments.of("absent", null));
    }

    private static Stream<Arguments> sortedNonStringKeysProvider() {
        return Stream.of(Arguments.of(42, "answer"), Arguments.of(7, null));
    }

    private static Stream<Arguments> unorderedDuplicateKeysProvider() {
        return Stream.of(Arguments.of("dup", "first"), Arguments.of("missing", null));
    }

    private static Stream<Arguments> sortedDuplicateKeysProvider() {
        return Stream.of(Arguments.of("dup", "second"), Arguments.of("absent", null));
    }

    private static Stream<Arguments> unorderedCaseSensitiveProvider() {
        return Stream.of(Arguments.of("B", null), Arguments.of("b", 5));
    }

    private static Stream<Arguments> unrecognizedOrderingProvider() {
        return Stream.of(Arguments.of("x", 10), Arguments.of("y", null));
    }

    private static Stream<Arguments> oddLengthArrayProvider() {
        return Stream.of(Arguments.of("anyKey", ArrayIndexOutOfBoundsException.class), Arguments.of(null, ArrayIndexOutOfBoundsException.class));
    }

    /* -------------------------------------------------------------
     *  1. Empty map – get should always return null.
     * ------------------------------------------------------------- */
    @Test
    void getFromEmptyMapReturnsNull() {
        assertNull(unorderedMap.get("anyKey"));
        assertNull(sortedMap.get("anyKey"));
        assertNull(backingMap.get("anyKey"));
    }

    /* -------------------------------------------------------------
     *  2. Single‑entry map – the internal optimisation stores the
     *     value directly (val is not an array nor a Map).
     * ------------------------------------------------------------- */
    @Test
    void getFromSingleEntryMap() {
        // Use the configured single‑value key ("id")
        unorderedMap.put("id", 42);
        assertEquals(42, unorderedMap.get("id"));
        assertNull(unorderedMap.get("other"));
    }

    /* -------------------------------------------------------------
     *  3. Compact array (unsorted) – linear search path.
     * ------------------------------------------------------------- */
    @Test
    void getFromCompactArray_Unordered() {
        unorderedMap.put("a", 1);
        // size == 2 → stays in compact array
        unorderedMap.put("b", 2);
        assertEquals(1, unorderedMap.get("a"));
        assertEquals(2, unorderedMap.get("b"));
        assertNull(unorderedMap.get("c"));
    }

    /* -------------------------------------------------------------
     *  4. Compact array (sorted) – binary‑search path.
     * ------------------------------------------------------------- */
    @Test
    void getFromCompactArray_Sorted() {
        // Insert keys in random order; the map will keep them sorted internally.
        sortedMap.put("delta", 4);
        sortedMap.put("alpha", 1);
        sortedMap.put("charlie", 3);
        // size == 4 (still < compactSize 5)
        sortedMap.put("bravo", 2);
        // Verify that binary search works for all keys
        assertEquals(1, sortedMap.get("alpha"));
        assertEquals(2, sortedMap.get("bravo"));
        assertEquals(3, sortedMap.get("charlie"));
        assertEquals(4, sortedMap.get("delta"));
        // Non‑existent key
        assertNull(sortedMap.get("echo"));
    }

    /* -------------------------------------------------------------
     *  5. Backing map (> compactSize) – delegation to the internal Map.
     * ------------------------------------------------------------- */
    @Test
    void getFromBackingMap() {
        // Insert three entries → triggers switch to backing HashMap (compactSize = 2)
        backingMap.put("one", 1);
        backingMap.put("two", 2);
        backingMap.put("three", 3);
        assertEquals(1, backingMap.get("one"));
        assertEquals(2, backingMap.get("two"));
        assertEquals(3, backingMap.get("three"));
        assertNull(backingMap.get("four"));
    }

    /* -------------------------------------------------------------
     *  6. Case‑insensitive lookup when the map is configured as such.
     * ------------------------------------------------------------- */
    @Test
    void caseInsensitiveLookup() {
        sortedMap.put("Key", 100);
        // Different case – should still find the entry because the map is case‑insensitive
        assertEquals(100, sortedMap.get("kEy"));
        // Original case also works
        assertEquals(100, sortedMap.get("Key"));
    }

    /* -------------------------------------------------------------
     *  7. Verify that get does not modify the map (no side‑effects).
     * ------------------------------------------------------------- */
    @Test
    void getDoesNotMutateMap() {
        unorderedMap.put("x", 10);
        unorderedMap.put("y", 20);
        int sizeBefore = unorderedMap.size();
        // Repeated gets
        for (int i = 0; i < 5; i++) {
            assertEquals(10, unorderedMap.get("x"));
            assertEquals(20, unorderedMap.get("y"));
            assertNull(unorderedMap.get("z"));
        }
        assertEquals(sizeBefore, unorderedMap.size(), "Map size must remain unchanged after get()");
    }

    /* ---------- Array – Unordered Linear Scan ---------- */
    @ParameterizedTest(name = "[{index}] key={0} → expected={1}")
    @MethodSource("unorderedLinearScanProvider")
    void unorderedLinearScan(Object key, Integer expected) {
        CompactMap<String, Integer> map = new CompactMap<String, Integer>() {

            @Override
            protected int compactSize() {
                return 10;
            }

            @Override
            protected Map<String, Integer> getNewMap() {
                return new HashMap<>();
            }

            @Override
            protected String getOrdering() {
                return UNORDERED;
            }

            @Override
            protected boolean isCaseInsensitive() {
                return false;
            }

            @Override
            protected String getSingleValueKey() {
                return "id";
            }
        };
        // Force internal array: ["a",1,"b",2]
        injectVal(map, new Object[] { "a", 1, "b", 2 });
        assertEquals(expected, map.get(key));
    }

    /* ---------- Array – Sorted Binary Search ---------- */
    @ParameterizedTest(name = "[{index}] key={0} → expected={1}")
    @MethodSource("sortedBinarySearchProvider")
    void sortedBinarySearch(Object key, Integer expected) {
        CompactMap<String, Integer> map = new CompactMap<String, Integer>() {

            @Override
            protected int compactSize() {
                return 10;
            }

            @Override
            protected Map<String, Integer> getNewMap() {
                return new TreeMap<>();
            }

            @Override
            protected String getOrdering() {
                return SORTED;
            }

            @Override
            protected boolean isCaseInsensitive() {
                return false;
            }

            @Override
            protected String getSingleValueKey() {
                return "id";
            }
        };
        // Force sorted internal array: ["a",10,"b",20,"c",30]
        injectVal(map, new Object[] { "a", 10, "b", 20, "c", 30 });
        assertEquals(expected, map.get(key));
    }

    /* ---------- Array – Reverse Binary Search ---------- */
    @ParameterizedTest(name = "[{index}] key={0} → expected={1}")
    @MethodSource("reverseBinarySearchProvider")
    void reverseBinarySearch(Object key, Integer expected) {
        CompactMap<String, Integer> map = new CompactMap<String, Integer>() {

            @Override
            protected int compactSize() {
                return 10;
            }

            @Override
            protected Map<String, Integer> getNewMap() {
                return new TreeMap<>();
            }

            @Override
            protected String getOrdering() {
                return REVERSE;
            }

            @Override
            protected boolean isCaseInsensitive() {
                return false;
            }

            @Override
            protected String getSingleValueKey() {
                return "id";
            }
        };
        // Reverse‑ordered internal array (still sorted, but comparator is reversed):
        // ["a",10,"b",20,"c",30]
        injectVal(map, new Object[] { "a", 10, "b", 20, "c", 30 });
        assertEquals(expected, map.get(key));
    }

    /* ---------- Map Backing (> compactSize) ---------- */
    @ParameterizedTest(name = "[{index}] key={0} → expected={1}")
    @MethodSource("backingMapProvider")
    void backingMapLookup(Object key, Integer expected) {
        CompactMap<String, Integer> map = new CompactMap<String, Integer>() {

            // force map backing immediately
            @Override
            protected int compactSize() {
                return 1;
            }

            @Override
            protected Map<String, Integer> getNewMap() {
                return new HashMap<>();
            }

            @Override
            protected String getOrdering() {
                return UNORDERED;
            }

            @Override
            protected boolean isCaseInsensitive() {
                return false;
            }

            @Override
            protected String getSingleValueKey() {
                return "id";
            }
        };
        // Directly inject a HashMap with the required entries.
        Map<String, Integer> backing = new HashMap<>();
        backing.put("x", 100);
        injectVal(map, backing);
        assertEquals(expected, map.get(key));
    }

    /* ---------- Empty Map (val == EMPTY_MAP) ---------- */
    @Test
    void emptyMapAlwaysReturnsNull() {
        CompactMap<String, Integer> map = new CompactMap<String, Integer>() {

            @Override
            protected int compactSize() {
                return 10;
            }

            @Override
            protected Map<String, Integer> getNewMap() {
                return new HashMap<>();
            }

            @Override
            protected String getOrdering() {
                return UNORDERED;
            }

            @Override
            protected boolean isCaseInsensitive() {
                return false;
            }

            @Override
            protected String getSingleValueKey() {
                return "id";
            }
        };
        // Ensure the sentinel is in place (default state)
        assertNull(map.get("any"));
    }

    /* ---------- Single Entry (size == 1) ---------- */
    @Test
    void singleEntryLookup() throws Exception {
        CompactMap<String, String> map = new CompactMap<String, String>() {

            @Override
            protected int compactSize() {
                return 10;
            }

            @Override
            protected Map<String, String> getNewMap() {
                return new HashMap<>();
            }

            @Override
            protected String getOrdering() {
                return UNORDERED;
            }

            @Override
            protected boolean isCaseInsensitive() {
                return false;
            }

            @Override
            protected String getSingleValueKey() {
                return "singleKey";
            }
        };
        // Directly set logical single key/value (bypass put)
        Field f = CompactMap.class.getDeclaredField("val");
        f.setAccessible(true);
        // the actual value stored for the single entry
        f.set(map, "singleValue");
        // The map's internal helpers will treat the logical key as "singleKey"
        assertEquals("singleValue", map.get("singleKey"));
        assertNull(map.get("otherKey"));
    }

    /* ---------- Array – Sorted Case‑Insensitive ---------- */
    @ParameterizedTest(name = "[{index}] key={0} → expected={1}")
    @MethodSource("sortedCaseInsensitiveProvider")
    void sortedCaseInsensitiveLookup(Object key, Integer expected) {
        CompactMap<String, Integer> map = new CompactMap<String, Integer>() {

            @Override
            protected int compactSize() {
                return 10;
            }

            @Override
            protected Map<String, Integer> getNewMap() {
                return new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
            }

            @Override
            protected String getOrdering() {
                return SORTED;
            }

            @Override
            protected boolean isCaseInsensitive() {
                return true;
            }

            @Override
            protected String getSingleValueKey() {
                return "id";
            }
        };
        // Sorted array with a single entry ("b",20)
        injectVal(map, new Object[] { "b", 20 });
        assertEquals(expected, map.get(key));
    }

    /* ---------- Array – Unordered Null Key ---------- */
    @ParameterizedTest(name = "[{index}] key={0} → expected={1}")
    @MethodSource("unorderedNullKeyProvider")
    void unorderedNullKeyLookup(Object key, String expected) {
        CompactMap<String, String> map = new CompactMap<String, String>() {

            @Override
            protected int compactSize() {
                return 10;
            }

            @Override
            protected Map<String, String> getNewMap() {
                return new HashMap<>();
            }

            @Override
            protected String getOrdering() {
                return UNORDERED;
            }

            @Override
            protected boolean isCaseInsensitive() {
                return false;
            }

            @Override
            protected String getSingleValueKey() {
                return "id";
            }
        };
        // Array with a null key at index 0
        injectVal(map, new Object[] { null, "nullValue", "present", "yes" });
        assertEquals(expected, map.get(key));
    }

    /* ---------- Map Backing – Null Key ---------- */
    @Test
    void backingMapNullKeyLookup() throws Exception {
        CompactMap<String, Integer> map = new CompactMap<String, Integer>() {

            @Override
            protected int compactSize() {
                return 1;
            }

            @Override
            protected Map<String, Integer> getNewMap() {
                return new HashMap<>();
            }

            @Override
            protected String getOrdering() {
                return UNORDERED;
            }

            @Override
            protected boolean isCaseInsensitive() {
                return false;
            }

            @Override
            protected String getSingleValueKey() {
                return "id";
            }
        };
        Map<String, Integer> backing = new HashMap<>();
        backing.put(null, 999);
        injectVal(map, backing);
        assertEquals(999, map.get(null));
        assertNull(map.get("missing"));
    }

    /* ---------- Array – Sorted Non‑String Keys ---------- */
    @ParameterizedTest(name = "[{index}] key={0} → expected={1}")
    @MethodSource("sortedNonStringKeysProvider")
    void sortedNonStringKeyLookup(Object key, String expected) {
        CompactMap<Integer, String> map = new CompactMap<Integer, String>() {

            @Override
            protected int compactSize() {
                return 10;
            }

            @Override
            protected Map<Integer, String> getNewMap() {
                return new TreeMap<>();
            }

            @Override
            protected String getOrdering() {
                return SORTED;
            }

            @Override
            protected boolean isCaseInsensitive() {
                return false;
            }

            // The key type is Integer, so the single‑value key must be an Integer (or null).
            @Override
            protected Integer getSingleValueKey() {
                return null;
            }
        };
        // Sorted array with a single integer key/value pair
        injectVal(map, new Object[] { 42, "answer" });
        assertEquals(expected, map.get(key));
    }

    /* ---------- Array – Unordered Duplicate Keys ---------- */
    @ParameterizedTest(name = "[{index}] key={0} → expected={1}")
    @MethodSource("unorderedDuplicateKeysProvider")
    void unorderedDuplicateKeyLookup(Object key, String expected) {
        CompactMap<String, String> map = new CompactMap<String, String>() {

            @Override
            protected int compactSize() {
                return 10;
            }

            @Override
            protected Map<String, String> getNewMap() {
                return new HashMap<>();
            }

            @Override
            protected String getOrdering() {
                return UNORDERED;
            }

            @Override
            protected boolean isCaseInsensitive() {
                return false;
            }

            @Override
            protected String getSingleValueKey() {
                return "id";
            }
        };
        // Duplicate "dup" keys – linear scan should return the first occurrence.
        injectVal(map, new Object[] { "dup", "first", "other", "x", "dup", "second" });
        assertEquals(expected, map.get(key));
    }

    /* ---------- Array – Sorted Duplicate Keys ---------- */
    @ParameterizedTest(name = "[{index}] key={0} → expected={1}")
    @MethodSource("sortedDuplicateKeysProvider")
    void sortedDuplicateKeyLookup(Object key, String expected) {
        CompactMap<String, String> map = new CompactMap<String, String>() {

            @Override
            protected int compactSize() {
                return 10;
            }

            @Override
            protected Map<String, String> getNewMap() {
                return new TreeMap<>();
            }

            @Override
            protected String getOrdering() {
                return SORTED;
            }

            @Override
            protected boolean isCaseInsensitive() {
                return false;
            }

            @Override
            protected String getSingleValueKey() {
                return "id";
            }
        };
        // Sorted array with duplicate "dup" keys – binary search may land on any match;
        // the implementation returns the value at the found index, which for this data
        // is the later entry ("second").
        injectVal(map, new Object[] { "dup", "first", "mid", "m", "dup", "second" });
        assertEquals(expected, map.get(key));
    }

    /* ---------- Array – Unordered Case‑Sensitive ---------- */
    @ParameterizedTest(name = "[{index}] key={0} → expected={1}")
    @MethodSource("unorderedCaseSensitiveProvider")
    void unorderedCaseSensitiveLookup(Object key, Integer expected) {
        CompactMap<String, Integer> map = new CompactMap<String, Integer>() {

            @Override
            protected int compactSize() {
                return 10;
            }

            @Override
            protected Map<String, Integer> getNewMap() {
                return new HashMap<>();
            }

            @Override
            protected String getOrdering() {
                return UNORDERED;
            }

            @Override
            protected boolean isCaseInsensitive() {
                return false;
            }

            @Override
            protected String getSingleValueKey() {
                return "id";
            }
        };
        injectVal(map, new Object[] { "b", 5 });
        assertEquals(expected, map.get(key));
    }

    /* ---------- Array – Unrecognized Ordering Falls Back to Linear Scan ---------- */
    @ParameterizedTest(name = "[{index}] key={0} → expected={1}")
    @MethodSource("unrecognizedOrderingProvider")
    void unrecognizedOrderingFallsBack(Object key, Integer expected) {
        CompactMap<String, Integer> map = new CompactMap<String, Integer>() {

            @Override
            protected int compactSize() {
                return 10;
            }

            @Override
            protected Map<String, Integer> getNewMap() {
                return new HashMap<>();
            }

            // unknown ordering
            @Override
            protected String getOrdering() {
                return "foo";
            }

            @Override
            protected boolean isCaseInsensitive() {
                return false;
            }

            @Override
            protected String getSingleValueKey() {
                return "id";
            }
        };
        injectVal(map, new Object[] { "x", 10, "y", 20 });
        assertEquals(expected, map.get(key));
    }

    /* ---------- Array – Odd Length Throws Exception ---------- */
    @ParameterizedTest(name = "[{index}] key={0} → expects {1}")
    @MethodSource("oddLengthArrayProvider")
    void oddLengthArrayThrowsException(Object key, Class<? extends Throwable> expectedException) {
        CompactMap<String, Integer> map = new CompactMap<String, Integer>() {

            @Override
            protected int compactSize() {
                return 10;
            }

            @Override
            protected Map<String, Integer> getNewMap() {
                return new HashMap<>();
            }

            @Override
            protected String getOrdering() {
                return UNORDERED;
            }

            @Override
            protected boolean isCaseInsensitive() {
                return false;
            }

            @Override
            protected String getSingleValueKey() {
                return "id";
            }
        };
        // Odd‑length array: ["k1","v1","k2"] – the loop will attempt to read index 3.
        injectVal(map, new Object[] { "k1", "v1", "k2" });
        assertThrows(expectedException, () -> map.get(key));
    }
}
