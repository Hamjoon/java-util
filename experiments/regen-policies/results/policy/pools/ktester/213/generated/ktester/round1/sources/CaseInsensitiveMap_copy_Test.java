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
class CaseInsensitiveMap_copy_Test {

    /**
     * -----------------------------------------------------------------
     *  No external resources are required for these tests, therefore the
     *  lifecycle methods are kept simple. They are present only to satisfy
     *  the template and to illustrate where common test‑wide setup/teardown
     *  would go.
     *  ----------------------------------------------------------------- **
     */
    @BeforeAll
    static void setupBeforeAll() {
        // Example: reset global cache to a known state (mirrors other tests)
        CaseInsensitiveMap.setMaxCacheLengthString(100);
        CaseInsensitiveMap.replaceCache(new LRUCache<>(5000, LRUCache.StrategyType.THREADED));
    }

    @AfterEach
    void teardownAfterEach() {
        // Restore defaults after each test to avoid cross‑test interference.
        CaseInsensitiveMap.setMaxCacheLengthString(100);
        CaseInsensitiveMap.replaceCache(new LRUCache<>(5000, LRUCache.StrategyType.THREADED));
    }

    private static Stream<Arguments> emptySourceProvider() {
        return Stream.of(Arguments.of("Empty source, destination with existing entry", new HashMap<>(), Collections.singletonMap("existing", 42), Collections.singletonMap("existing", 42)), Arguments.of("Both source and destination empty", Collections.emptyMap(), new HashMap<>(), new HashMap<>()));
    }

    private static Stream<Arguments> caseInsensitiveSourceProvider() {
        // First case already covered by earlier test, second case adds pre‑existing entry
        CaseInsensitiveMap<String, Integer> src1 = new CaseInsensitiveMap<>();
        src1.put("Key", 1);
        src1.put("Another", 2);
        Map<String, Integer> expected1 = new HashMap<>();
        expected1.put("Key", 1);
        expected1.put("Another", 2);
        CaseInsensitiveMap<String, String> src2 = new CaseInsensitiveMap<>();
        src2.put("MiXeD", "value");
        Map<String, String> dest2 = new LinkedHashMap<>();
        dest2.put("existing", "old");
        Map<String, String> expected2 = new LinkedHashMap<>();
        expected2.put("existing", "old");
        // key object from source is preserved
        expected2.put("MiXeD", "value");
        return Stream.of(Arguments.of("Optimized copy with empty destination", src1, new HashMap<>(), expected1), Arguments.of("Optimized copy preserves existing destination entries", src2, dest2, expected2));
    }

    /**
     * -----------------------------------------------------------------
     *  Test 1 – copying from an empty source map should leave the
     *  destination map unchanged.
     *  ----------------------------------------------------------------- **
     */
    @Test
    void copyEmptySourceLeavesDestinationUnchanged() {
        // GIVEN
        Map<String, String> emptySource = Collections.emptyMap();
        Map<String, String> destination = new LinkedHashMap<>();
        // WHEN
        CaseInsensitiveMap<String, String> copier = new CaseInsensitiveMap<>();
        Map<String, String> result = copier.copy(emptySource, destination);
        // THEN
        assertSame(destination, result, "The method should return the supplied destination map");
        assertTrue(result.isEmpty(), "Destination map must remain empty after copying from an empty source");
    }

    /**
     * -----------------------------------------------------------------
     *  Test 2 – when the source map is itself a CaseInsensitiveMap the
     *  implementation should copy the underlying map directly (no key
     *  conversion).  The resulting destination map must therefore behave
     *  case‑insensitively.
     *  ----------------------------------------------------------------- **
     */
    @Test
    void copyFromCaseInsensitiveMapCopiesUnderlyingMapDirectly() {
        // GIVEN
        CaseInsensitiveMap<String, String> source = new CaseInsensitiveMap<>();
        source.put("KeyOne", "ValueOne");
        source.put("KEYTWO", "ValueTwo");
        Map<String, String> destination = new LinkedHashMap<>();
        // WHEN
        CaseInsensitiveMap<String, String> copier = new CaseInsensitiveMap<>();
        copier.copy(source, destination);
        // THEN
        // Destination should contain the same number of entries.
        assertEquals(2, destination.size());
        // Because the source was already case‑insensitive, the destination
        // must also be case‑insensitive.
        assertEquals("ValueOne", destination.get("keyone"));
        assertEquals("ValueOne", destination.get("KEYONE"));
        assertEquals("ValueTwo", destination.get("keytwo"));
        assertEquals("ValueTwo", destination.get("KeYtWo"));
    }

    /**
     * -----------------------------------------------------------------
     *  Test 3 – copying from a regular map with String keys must convert
     *  each key using the internal convertKey logic (case‑insensitive).  The
     *  destination map should therefore provide case‑insensitive look‑ups.
     *  ----------------------------------------------------------------- **
     */
    @Test
    void copyFromRegularMapConvertsStringKeysToCaseInsensitive() {
        // GIVEN
        Map<String, Integer> source = new HashMap<>();
        source.put("Alpha", 1);
        source.put("BeTa", 2);
        source.put("GAMMA", 3);
        source.put("Delta", 4);
        // also test a null key (allowed by HashMap)
        source.put(null, 0);
        Map<String, Integer> destination = new LinkedHashMap<>();
        // WHEN
        CaseInsensitiveMap<String, Integer> copier = new CaseInsensitiveMap<>();
        copier.copy(source, destination);
        // THEN
        assertEquals(source.size(), destination.size(), "All entries must be copied");
        // Verify case‑insensitive retrieval
        assertEquals(1, destination.get("alpha"));
        assertEquals(1, destination.get("ALPHA"));
        assertEquals(2, destination.get("beta"));
        assertEquals(2, destination.get("bEtA"));
        assertEquals(3, destination.get("gamma"));
        assertEquals(3, destination.get("GaMmA"));
        assertEquals(4, destination.get("DELTA"));
        // Null key should be preserved unchanged
        assertTrue(destination.containsKey(null));
        assertEquals(0, destination.get(null));
    }

    /**
     * -----------------------------------------------------------------
     *  Test 4 – copying a map that contains non‑String keys must leave those
     *  keys untouched while still applying case‑insensitivity to any
     *  String keys present.
     *  ----------------------------------------------------------------- **
     */
    @Test
    void copyPreservesNonStringKeysAndNormalizesStringKeys() {
        // GIVEN
        Map<Object, String> source = new HashMap<>();
        source.put("MixedCase", "stringValue");
        source.put(42, "intKey");
        source.put(3.14, "doubleKey");
        Map<Object, String> destination = new LinkedHashMap<>();
        // WHEN
        CaseInsensitiveMap<Object, String> copier = new CaseInsensitiveMap<>();
        copier.copy(source, destination);
        // THEN
        assertEquals(3, destination.size());
        // String key is case‑insensitive
        assertEquals("stringValue", destination.get("mixedcase"));
        assertEquals("stringValue", destination.get("MIXEDCASE"));
        // Non‑String keys are unchanged
        assertEquals("intKey", destination.get(42));
        assertEquals("doubleKey", destination.get(3.14));
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("emptySourceProvider")
    void copyEmptySourceVariousDestinations(String description, Map<String, Integer> source, Map<String, Integer> dest, Map<String, Integer> expected) {
        CaseInsensitiveMap<String, Integer> copier = new CaseInsensitiveMap<>();
        Map<String, Integer> result = copier.copy(source, dest);
        assertSame(dest, result, "Method must return the supplied destination map");
        assertEquals(expected, dest, description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("caseInsensitiveSourceProvider")
    void copyFromCaseInsensitiveMapWithExistingDest(String description, CaseInsensitiveMap<String, Integer> source, Map<String, Integer> dest, Map<String, Integer> expected) {
        CaseInsensitiveMap<String, Integer> copier = new CaseInsensitiveMap<>();
        copier.copy(source, dest);
        assertEquals(expected, dest, description);
    }

    // -----------------------------------------------------------------
    @Test
    void copyRegularMapOverwritesExistingNormalizedKey() {
        // GIVEN
        Map<String, String> source = Collections.singletonMap("MiXeD", "new");
        Map<String, String> dest = new LinkedHashMap<>();
        // already normalized key
        dest.put("mixed", "old");
        // WHEN
        new CaseInsensitiveMap<String, String>().copy(source, dest);
        // THEN
        assertEquals(1, dest.size());
        assertEquals("new", dest.get("mixed"));
    }

    // -----------------------------------------------------------------
    @Test
    void copyRegularMapWithNonStringKeysIsUnchanged() {
        // GIVEN
        Map<Integer, String> source = new HashMap<>();
        source.put(10, "ten");
        source.put(20, "twenty");
        Map<Integer, String> dest = new HashMap<>();
        // WHEN
        new CaseInsensitiveMap<Integer, String>().copy(source, dest);
        // THEN
        assertEquals(source, dest);
    }

    // -----------------------------------------------------------------
    @Test
    void copySelfReferenceThrowsConcurrentModificationException() {
        Map<String, String> map = new HashMap<>();
        map.put("One", "1");
        map.put("Two", "2");
        CaseInsensitiveMap<String, String> copier = new CaseInsensitiveMap<>();
        assertThrows(ConcurrentModificationException.class, () -> copier.copy(map, map), "Copying a map onto itself should throw ConcurrentModificationException");
    }

    // -----------------------------------------------------------------
    @Test
    void copyMapWithNullKeyCopiesUnchanged() {
        Map<String, Integer> source = new HashMap<>();
        source.put(null, 99);
        source.put("Key", 1);
        Map<String, Integer> dest = new HashMap<>();
        new CaseInsensitiveMap<String, Integer>().copy(source, dest);
        assertEquals(2, dest.size());
        assertTrue(dest.containsKey(null));
        assertEquals(99, dest.get(null));
        // key normalized
        assertEquals(1, dest.get("key"));
    }

    // -----------------------------------------------------------------
    @Test
    void copyMapWithNullValuePreservesNull() {
        Map<String, String> source = new HashMap<>();
        source.put("Present", null);
        source.put("Other", "val");
        Map<String, String> dest = new HashMap<>();
        new CaseInsensitiveMap<String, String>().copy(source, dest);
        assertEquals(2, dest.size());
        assertTrue(dest.containsKey("present"));
        assertNull(dest.get("present"));
        assertEquals("val", dest.get("other"));
    }

    // -----------------------------------------------------------------
    @Test
    void copyMapWithCollidingNormalizedKeysKeepsLastEntry() {
        Map<String, String> source = new LinkedHashMap<>();
        source.put("a", "first");
        // collides after lower‑casing
        source.put("A", "second");
        source.put("b", "third");
        Map<String, String> dest = new HashMap<>();
        new CaseInsensitiveMap<String, String>().copy(source, dest);
        Map<String, String> expected = new HashMap<>();
        // second overwrites first
        expected.put("a", "second");
        expected.put("b", "third");
        assertEquals(expected, dest);
    }

    // -----------------------------------------------------------------
    @Test
    void copyToUnmodifiableDestinationThrowsUnsupportedOperationException() {
        Map<String, Integer> source = new HashMap<>();
        source.put("Key", 10);
        Map<String, Integer> unmodifiableDest = Collections.unmodifiableMap(new HashMap<>());
        CaseInsensitiveMap<String, Integer> copier = new CaseInsensitiveMap<>();
        assertThrows(UnsupportedOperationException.class, () -> copier.copy(source, unmodifiableDest), "Attempting to write to an unmodifiable map must throw UnsupportedOperationException");
    }

    // -----------------------------------------------------------------
    @Test
    void copyWithNullSourceThrowsNullPointerException() {
        Map<String, String> dest = new HashMap<>();
        CaseInsensitiveMap<String, String> copier = new CaseInsensitiveMap<>();
        assertThrows(NullPointerException.class, () -> copier.copy(null, dest), "Passing a null source should result in NullPointerException");
    }

    // -----------------------------------------------------------------
    @Test
    void copyWithNullDestinationThrowsNullPointerException() {
        Map<String, String> source = new HashMap<>();
        source.put("x", "y");
        CaseInsensitiveMap<String, String> copier = new CaseInsensitiveMap<>();
        assertThrows(NullPointerException.class, () -> copier.copy(source, null), "Passing a null destination should result in NullPointerException");
    }

    // -----------------------------------------------------------------
    @Test
    void copyCaseInsensitiveMapWithNonStringKeysUsesFastPath() {
        CaseInsensitiveMap<Integer, String> source = new CaseInsensitiveMap<>();
        source.put(100, "hundred");
        source.put(200, "two hundred");
        Map<Integer, String> dest = new HashMap<>();
        new CaseInsensitiveMap<Integer, String>().copy(source, dest);
        Map<Integer, String> expected = new HashMap<>();
        expected.put(100, "hundred");
        expected.put(200, "two hundred");
        assertEquals(expected, dest);
    }

    // -----------------------------------------------------------------
    @Test
    void copyRegularMapMixedKeyTypesNormalizesOnlyStringKeys() {
        Map<Object, String> source = new HashMap<>();
        source.put("MiXeD", "s");
        source.put(42, "answer");
        source.put(true, "bool");
        Map<Object, String> dest = new HashMap<>();
        new CaseInsensitiveMap<Object, String>().copy(source, dest);
        assertEquals(3, dest.size());
        assertEquals("s", dest.get("mixed"));
        assertEquals("answer", dest.get(42));
        assertEquals("bool", dest.get(true));
    }

    // -----------------------------------------------------------------
    @Test
    void copyToTreeMapWithIncompatibleKeyTypesThrowsClassCastException() {
        Map<Object, String> source = new HashMap<>();
        source.put("string", "s");
        source.put(42, "answer");
        Map<Object, String> dest = new TreeMap<>();
        CaseInsensitiveMap<Object, String> copier = new CaseInsensitiveMap<>();
        assertThrows(ClassCastException.class, () -> copier.copy(source, dest), "Inserting heterogeneous key types into a TreeMap should throw ClassCastException");
    }
}
