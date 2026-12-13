package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.AbstractMap.SimpleEntry;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class CompactMap_putAll_Test {

    /**
     * The map under test – created fresh for each test method.
     */
    private CompactMap<String, Object> map;

    /**
     * Small compact size to force a transition to a backing map quickly.
     */
    private static final int TEST_COMPACT_SIZE = 3;

    @BeforeEach
    void setupBeforeEach() {
        // Create a CompactMap with deterministic behaviour.
        map = new CompactMap<>() {

            @Override
            protected int compactSize() {
                return TEST_COMPACT_SIZE;
            }

            @Override
            protected Map<String, Object> getNewMap() {
                // Use a LinkedHashMap so ordering is predictable.
                return new LinkedHashMap<>();
            }

            @Override
            protected String getSingleValueKey() {
                // The key used for the single‑value optimisation – not relevant for the tests,
                // but required to avoid a NullPointerException in the base class.
                return "value";
            }
        };
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the map is cleared between tests in case a test forgets to do it.
        map.clear();
    }

    private static Stream<Arguments> nullOrEmptyMapProvider() {
        return Stream.of(Arguments.of(null), Arguments.of(Collections.emptyMap()));
    }

    private static Stream<Arguments> standardPutAllProvider() {
        Map<String, Object> map1 = Map.of("a", 1, "b", 2, "c", 3);
        Map<String, Object> map2 = new HashMap<>() {

            {
                put("x", "X");
                put("y", "Y");
            }
        };
        return Stream.of(Arguments.of(map1), Arguments.of(map2));
    }

    @Test
    void putAll_nullMap_doesNothing() {
        // Given an empty CompactMap
        assertTrue(map.isEmpty());
        // When putAll is invoked with a null argument
        map.putAll(null);
        // Then the map remains empty
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
    }

    @Test
    void putAll_emptyMap_doesNothing() {
        // Given an empty CompactMap and an empty source map
        Map<String, Object> source = Collections.emptyMap();
        assertTrue(source.isEmpty());
        // When putAll is invoked
        map.putAll(source);
        // Then the CompactMap stays empty
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
    }

    @Test
    void putAll_singleEntry_addedCorrectly() {
        // Given a source map with one entry
        Map<String, Object> source = new HashMap<>();
        source.put("alpha", 1);
        // When putAll is invoked
        map.putAll(source);
        // Then the entry is present and size is 1
        assertEquals(1, map.size());
        assertEquals(1, map.get("alpha"));
    }

    @Test
    void putAll_multipleEntries_addedAndOverwritten() {
        // Populate the CompactMap with an initial entry
        map.put("existing", "old");
        assertEquals(1, map.size());
        // Source map contains a new key and a key that collides with the existing one
        Map<String, Object> source = new LinkedHashMap<>();
        source.put("newKey", 42);
        // should overwrite the previous value
        source.put("existing", "new");
        // When putAll is invoked
        map.putAll(source);
        // Then the map contains three entries (the original is overwritten, not duplicated)
        assertEquals(2, map.size());
        assertEquals("new", map.get("existing"));
        assertEquals(42, map.get("newKey"));
    }

    @Test
    void putAll_allowsNullValues() {
        // Source map with a null value
        Map<String, Object> source = new HashMap<>();
        source.put("nullValue", null);
        source.put("present", "yes");
        // When putAll is invoked
        map.putAll(source);
        // Then the null value is stored and can be retrieved
        assertEquals(2, map.size());
        assertTrue(map.containsKey("nullValue"));
        assertNull(map.get("nullValue"));
        assertEquals("yes", map.get("present"));
    }

    @Test
    void putAll_doesNotModifySourceMap() {
        // Create a mutable source map and keep a reference to its original size
        Map<String, Object> source = new HashMap<>();
        source.put("a", 1);
        source.put("b", 2);
        int originalSize = source.size();
        // When putAll is invoked
        map.putAll(source);
        // Then the source map is unchanged
        assertEquals(originalSize, source.size());
        assertEquals(1, source.get("a"));
        assertEquals(2, source.get("b"));
    }

    @Test
    void putAll_withUnmodifiableMap_works() {
        // Create an unmodifiable view CompactMap_putAll_Testa map
        Map<String, Object> mutable = new HashMap<>();
        mutable.put("x", "xVal");
        mutable.put("y", "yVal");
        Map<String, Object> source = Collections.unmodifiableMap(mutable);
        // When putAll is invoked
        map.putAll(source);
        // Then the entries are copied into the CompactMap
        assertEquals(2, map.size());
        assertEquals("xVal", map.get("x"));
        assertEquals("yVal", map.get("y"));
    }

    /**
     * Null or empty source maps – both should leave the CompactMap unchanged.
     */
    @ParameterizedTest(name = "{index}: source={0}")
    @MethodSource("nullOrEmptyMapProvider")
    void putAll_nullOrEmptyMap_cases(Map<String, Object> source) {
        // Pre‑condition: map is empty
        assertTrue(map.isEmpty());
        // Act
        map.putAll(source);
        // Assert: still empty
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
    }

    /**
     * Standard putAll scenarios – non‑empty source maps should be fully copied.
     */
    @ParameterizedTest(name = "{index}: source={0}")
    @MethodSource("standardPutAllProvider")
    void putAll_standardCases(Map<String, Object> source) {
        // Act
        map.putAll(source);
        // Assert size matches source size and all entries are present
        assertEquals(source.size(), map.size());
        source.forEach((k, v) -> assertEquals(v, map.get(k), "Value for key '" + k + "' does not match"));
    }

    /**
     * Duplicate key replacement – existing keys should be overwritten,
     * new keys added, and final size reflect unique keys only.
     */
    @Test
    void putAll_duplicateKeyReplacement() {
        // Arrange: pre‑populate the map with three keys
        map.put("k1", "old1");
        map.put("k2", "old2");
        map.put("k3", "old3");
        assertEquals(3, map.size());
        // Source map contains a duplicate key (k1) with a new value and a brand‑new key (k4)
        Map<String, Object> source = Map.of("k1", "new1", "k4", "new4");
        // Act
        map.putAll(source);
        // Assert: size is 4 (k1 overwritten, k4 added)
        assertEquals(4, map.size());
        assertEquals("new1", map.get("k1"));
        assertEquals("old2", map.get("k2"));
        assertEquals("old3", map.get("k3"));
        assertEquals("new4", map.get("k4"));
    }

    /**
     * Null keys and null values are allowed – they should be stored exactly as provided.
     */
    @Test
    void putAll_nullKeyAndNullValue() {
        Map<String, Object> source = new HashMap<>() {

            {
                put(null, "nullKey");
                put("nullValue", null);
            }
        };
        // Act
        map.putAll(source);
        // Assert
        assertEquals(2, map.size());
        assertTrue(map.containsKey(null));
        assertEquals("nullKey", map.get(null));
        assertTrue(map.containsKey("nullValue"));
        assertNull(map.get("nullValue"));
    }

    /**
     * Inserting a large map (1000 entries) verifies that putAll iterates over
     * the entire collection without overflow or premature termination.
     */
    @Test
    void putAll_largeMapInsertion() {
        // Build a map with 1,000 entries
        Map<String, Integer> largeMap = IntStream.range(0, 1000).boxed().collect(Collectors.toMap(i -> "k" + i, i -> i));
        // Act
        map.putAll(largeMap);
        // Assert overall size
        assertEquals(1000, map.size());
        // Spot‑check first and last entries
        assertEquals(0, map.get("k0"));
        assertEquals(999, map.get("k999"));
    }

    /**
     * A custom {@link AbstractMap} implementation that returns a singleton
     * entry set is used to ensure that putAll works with maps that provide
     * their own iterator implementation.
     */
    @Test
    void putAll_mapWithSelfReference() {
        // Custom map exposing a single entry via entrySet()
        Map<String, Integer> selfRefMap = new AbstractMap<>() {

            @Override
            public Set<Entry<String, Integer>> entrySet() {
                return Collections.singleton(new SimpleEntry<>("self", 42));
            }
        };
        // Act
        map.putAll(selfRefMap);
        // Assert
        assertEquals(1, map.size());
        assertEquals(42, map.get("self"));
    }
}