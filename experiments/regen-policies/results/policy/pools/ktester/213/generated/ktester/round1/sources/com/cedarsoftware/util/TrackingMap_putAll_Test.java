package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class TrackingMap_putAll_Test {

    private TrackingMap<String, String> realTrackingMap;

    private TrackingMap<String, String> mockTrackingMap;

    @Mock
    private Map<String, String> // injected by Mockito
    mockInternalMap;

    @BeforeEach
    void setupBeforeEach() {
        // Real instance backed by a mutable HashMap – used for functional assertions
        realTrackingMap = new TrackingMap(new HashMap<>());
        // Instance that delegates to a Mockito mock – used to verify delegation behavior
        mockTrackingMap = new TrackingMap(mockInternalMap);
    }

    @AfterEach
    void teardownAfterEach() {
        realTrackingMap = null;
        mockTrackingMap = null;
    }

    private static Stream<Arguments> normalBehaviorProvider() {
        // 1. non‑empty map
        Map<String, Integer> map1 = Map.of("a", 1, "b", 2);
        Map<String, Integer> expected1 = Map.of("a", 1, "b", 2);
        // 2. empty map – map already empty
        Map<String, Integer> map2 = Collections.emptyMap();
        Map<String, Integer> expected2 = Collections.emptyMap();
        // 3. null value entry
        Map<String, Integer> map3 = new HashMap<>();
        map3.put("x", null);
        Map<String, Integer> expected3 = new HashMap<>();
        expected3.put("x", null);
        // 4. null key entry (HashMap permits it)
        Map<String, Integer> map4 = new HashMap<>();
        map4.put(null, 5);
        Map<String, Integer> expected4 = new HashMap<>();
        expected4.put(null, 5);
        // 5. overwrite existing entry
        Map<String, Integer> map5 = Map.of("k", 10);
        Map<String, Integer> expected5 = Map.of("k", 10);
        // Build arguments
        return Stream.of(Arguments.of("putAll with a non‑empty map should copy all entries", map1, expected1, 2), Arguments.of("putAll with an empty map should leave the internal map unchanged", map2, expected2, 0), Arguments.of("putAll should accept entries with null values", map3, expected3, 1), Arguments.of("putAll should accept a null key if the wrapped map permits it", map4, expected4, 1), Arguments.of("When the internal map already contains a key, putAll should replace the value", map5, expected5, 1));
    }

    /**
     * Verify that {@code putAll} correctly copies all entries from the source map
     * into the tracking map and that the tracking map reports the expected size
     * and contents.
     */
    @Test
    void putAllCopiesEntries() {
        Map<String, String> source = new HashMap<>();
        source.put("alpha", "A");
        source.put("beta", "B");
        source.put("gamma", "C");
        realTrackingMap.putAll(source);
        assertEquals(3, realTrackingMap.size(), "Size should reflect all copied entries");
        assertEquals("A", realTrackingMap.get("alpha"));
        assertEquals("B", realTrackingMap.get("beta"));
        assertEquals("C", realTrackingMap.get("gamma"));
    }

    /**
     * Verify that {@code putAll} overwrites existing keys with the values from the source map.
     */
    @Test
    void putAllOverwritesExistingKeys() {
        realTrackingMap.put("key", "oldValue");
        Map<String, String> source = new HashMap<>();
        source.put("key", "newValue");
        source.put("other", "value2");
        realTrackingMap.putAll(source);
        assertEquals(2, realTrackingMap.size(), "Map should contain two distinct keys after overwrite");
        assertEquals("newValue", realTrackingMap.get("key"));
        assertEquals("value2", realTrackingMap.get("other"));
    }

    /**
     * Verify that calling {@code putAll} with an empty map leaves the tracking map unchanged.
     */
    @Test
    void putAllWithEmptyMapDoesNotChangeState() {
        realTrackingMap.put("x", "X");
        realTrackingMap.put("y", "Y");
        Map<String, String> empty = new HashMap<>();
        realTrackingMap.putAll(empty);
        assertEquals(2, realTrackingMap.size(), "Size should remain unchanged");
        assertEquals("X", realTrackingMap.get("x"));
        assertEquals("Y", realTrackingMap.get("y"));
    }

    /**
     * Verify that {@code putAll} delegates to the underlying map's {@code putAll}
     * method when the backing map is a mock. This ensures the wrapper does not
     * introduce its own copy‑logic.
     */
    @Test
    void putAllDelegatesToInternalMap() {
        Map<String, String> source = new HashMap<>();
        source.put("one", "1");
        source.put("two", "2");
        mockTrackingMap.putAll(source);
        verify(mockInternalMap, times(1)).putAll(source);
    }

    /**
     * Verify that passing {@code null} to {@code putAll} results in a {@link NullPointerException}
     * (the underlying {@code Map.putAll} contract). The wrapper does not perform its own null‑check.
     */
    @Test
    void putAllNullArgumentThrowsException() {
        assertThrows(NullPointerException.class, () -> realTrackingMap.putAll(null));
    }

    /* -------------------------------------------------------------
     * Parameterized tests for the "Normal behavior - adding entries"
     * ------------------------------------------------------------- */
//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("normalBehaviorProvider")
//     void putAllNormalBehavior(String description, Map<String, Integer> source, Map<String, Integer> expectedContents, int expectedSize) {
//         realTrackingMap.putAll(source);
//         assertEquals(expectedSize, realTrackingMap.size(), "Size after putAll should match expected");
//         assertEquals(expectedContents, realTrackingMap.getWrappedMap(), "Internal map contents should match expected after putAll");
//     }

    /* -------------------------------------------------------------
     * Self‑reference test
     * ------------------------------------------------------------- */
//     @Test
//     void putAllSelfReferenceNoOp() {
//         realTrackingMap.put("a", 1);
//         realTrackingMap.put("b", 2);
//         Map<String, Integer> before = new HashMap<>(realTrackingMap.getWrappedMap());
//         realTrackingMap.putAll(realTrackingMap.getWrappedMap());
//         assertEquals(before, realTrackingMap.getWrappedMap(), "Calling putAll with the internal map itself should be a no‑op");
//         assertEquals(2, realTrackingMap.size());
//     }

    /* -------------------------------------------------------------
     * Mixed null keys and values
     * ------------------------------------------------------------- */
//     @Test
//     void putAllMixedNullKeysAndValues() {
//         Map<String, Integer> source = new LinkedHashMap<>();
//         source.put(null, null);
//         source.put("p", null);
//         // duplicate null key – last wins
//         source.put(null, 7);
//         realTrackingMap.putAll(source);
//         Map<String, Integer> expected = new HashMap<>();
//         expected.put(null, 7);
//         expected.put("p", null);
//         assertEquals(2, realTrackingMap.size());
//         assertEquals(expected, realTrackingMap.getWrappedMap(), "Map should contain the last value for duplicate null key and the null value entry");
//     }

    /* -------------------------------------------------------------
     * Overwrite multiple existing entries
     * ------------------------------------------------------------- */
//     @Test
//     void putAllOverwriteMultipleExistingEntries() {
//         realTrackingMap.put("a", 1);
//         realTrackingMap.put("b", 2);
//         realTrackingMap.put("d", 4);
//         Map<String, Integer> source = new HashMap<>();
//         source.put("a", 10);
//         source.put("b", 20);
//         source.put("c", 30);
//         realTrackingMap.putAll(source);
//         Map<String, Integer> expected = new HashMap<>();
//         expected.put("a", 10);
//         expected.put("b", 20);
//         expected.put("c", 30);
//         expected.put("d", 4);
//         assertEquals(4, realTrackingMap.size());
//         assertEquals(expected, realTrackingMap.getWrappedMap(), "Existing keys should be overwritten, new key added, others unchanged");
//     }

    /* -------------------------------------------------------------
     * Underlying map is unmodifiable
     * ------------------------------------------------------------- */
    @Test
    void putAllOnUnmodifiableWrappedMapThrowsUnsupportedOperationException() {
        Map<String, Integer> unmodifiable = Collections.unmodifiableMap(new HashMap<>());
        TrackingMap tm = new TrackingMap(unmodifiable);
        Map<String, Integer> source = Map.of("x", 1);
        assertThrows(UnsupportedOperationException.class, () -> tm.putAll(source), "putAll on an unmodifiable underlying map must propagate UnsupportedOperationException");
    }

    /* -------------------------------------------------------------
     * Large map performance hint
     * ------------------------------------------------------------- */
    @Test
    void putAllLargeMapHandlesAllEntries() {
        int count = 10_000;
        Map<Integer, Integer> largeSource = new HashMap<>(count);
        for (int i = 0; i < count; i++) {
            largeSource.put(i, i * 2);
        }
        TrackingMap tm = new TrackingMap(new HashMap<>());
        tm.putAll(largeSource);
        assertEquals(count, tm.size(), "All entries should be present after putAll");
        assertEquals(0, tm.get(0));
        assertEquals(19998, tm.get(9999));
    }

    /* -------------------------------------------------------------
     * Hashtable – null key/value handling
     * ------------------------------------------------------------- */
    @Test
    void putAllWithHashtableNullKeyThrowsException() {
        Hashtable<String, Integer> hashtable = new Hashtable<>();
        TrackingMap tm = new TrackingMap(hashtable);
        Map<String, Integer> source = new HashMap<>();
        source.put(null, 1);
        assertThrows(NullPointerException.class, () -> tm.putAll(source), "Hashtable should reject null keys, propagating NullPointerException");
    }

    @Test
    void putAllWithHashtableNullValueThrowsException() {
        Hashtable<String, Integer> hashtable = new Hashtable<>();
        TrackingMap tm = new TrackingMap(hashtable);
        Map<String, Integer> source = new HashMap<>();
        source.put("a", null);
        assertThrows(NullPointerException.class, () -> tm.putAll(source), "Hashtable should reject null values, propagating NullPointerException");
    }

    @Test
    void putAllNullArgumentThrowsExceptionExisting() {
        assertThrows(NullPointerException.class, () -> realTrackingMap.putAll(null));
    }
}