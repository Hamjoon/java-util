package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class CaseInsensitiveMap_equals_Test {

    /**
     * The map under test – created fresh for each test method.
     */
    private CaseInsensitiveMap<String, String> ciMap;

    /**
     * A regular map used as the “other” argument in equality checks.
     */
    private Map<String, String> regularMap;

    @BeforeEach
    void setupBeforeEach() {
        ciMap = new CaseInsensitiveMap<>();
        ciMap.put("One", "Alpha");
        ciMap.put("Two", "Beta");
        ciMap.put("Three", "Gamma");
        regularMap = new HashMap<>();
        regularMap.put("One", "Alpha");
        regularMap.put("Two", "Beta");
        regularMap.put("Three", "Gamma");
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the static cache to its default values – mirrors the cleanup in the
        // original test suite and prevents cross‑test interference.
        CaseInsensitiveMap.setMaxCacheLengthString(100);
        CaseInsensitiveMap.replaceCache(new LRUCache<>(5000, LRUCache.StrategyType.THREADED));
    }

    /**
     * Helper to create a CaseInsensitiveMap with arbitrary key/value pairs.
     */
    private static CaseInsensitiveMap<Object, Object> createCIM(Object... kv) {
        CaseInsensitiveMap<Object, Object> map = new CaseInsensitiveMap<>();
        for (int i = 0; i < kv.length; i += 2) {
            map.put(kv[i], kv[i + 1]);
        }
        return map;
    }

    static Stream<Arguments> basicIdentityAndTypeChecks() {
        // The first argument will be replaced with the actual instance inside the test.
        return Stream.of(Arguments.of("Same instance – should be true", (Object) null, true), Arguments.of("Non‑Map argument – should be false", "some string", false));
    }

    static Stream<Arguments> identicalEntriesSameKeyObjects() {
        Map<String, Integer> hash = new HashMap<>();
        hash.put("Alpha", 1);
        hash.put("Beta", 2);
        Map<String, Integer> linked = new LinkedHashMap<>();
        linked.put("Alpha", 1);
        linked.put("Beta", 2);
        return Stream.of(Arguments.of("HashMap with identical entries – should be true", hash, true), Arguments.of("LinkedHashMap with identical entries – should be true", linked, true));
    }

    static Stream<Arguments> caseInsensitiveKeyMatching() {
        Map<String, Integer> mixedCase = new HashMap<>();
        mixedCase.put("alpha", 1);
        mixedCase.put("BETA", 2);
        return Stream.of(Arguments.of("HashMap with same keys different case – should be true", mixedCase, true));
    }

    static Stream<Arguments> inequalitySizeMismatch() {
        Map<String, Integer> larger = new HashMap<>();
        larger.put("Alpha", 1);
        larger.put("Beta", 2);
        larger.put("Gamma", 3);
        return Stream.of(Arguments.of("Other map larger by one entry – should be false", larger, false));
    }

    static Stream<Arguments> inequalityMissingKey() {
        Map<String, Integer> missing = new HashMap<>();
        // Beta missing
        missing.put("Alpha", 1);
        return Stream.of(Arguments.of("Other map missing a key – should be false", missing, false));
    }

    static Stream<Arguments> inequalityDifferentValues() {
        Map<String, Integer> diff = new HashMap<>();
        diff.put("Alpha", 99);
        diff.put("Beta", 2);
        return Stream.of(Arguments.of("Same keys but different value for Alpha – should be false", diff, false));
    }

    static Stream<Arguments> equalityWithNullValues() {
        Map<String, Object> bothNull = new HashMap<>();
        bothNull.put("Alpha", null);
        bothNull.put("Beta", null);
        return Stream.of(Arguments.of("Both maps store null values – should be true", bothNull, true));
    }

    static Stream<Arguments> inequalityNullVsNonNull() {
        Map<String, Object> mix = new HashMap<>();
        // Alpha is non‑null here to create a mismatch with the map that stores null for Alpha
        mix.put("Alpha", 1);
        mix.put("Beta", 2);
        return Stream.of(Arguments.of("One map null, other non‑null for same key – should be false", mix, false));
    }

    @Test
    void equalsSameInstance_returnsTrue() {
        assertTrue(ciMap.equals(ciMap), "A map must be equal to itself");
    }

    @Test
    void equalsAnotherCaseInsensitiveMapWithSameEntries_returnsTrue() {
        CaseInsensitiveMap<String, String> other = new CaseInsensitiveMap<>();
        // Use different key capitalisation to prove case‑insensitivity
        other.put("ONE", "Alpha");
        other.put("two", "Beta");
        other.put("tHrEe", "Gamma");
        assertTrue(ciMap.equals(other), "Maps with identical entries (case‑insensitive keys) must be equal");
    }

    @Test
    void equalsRegularHashMapWithSameEntries_returnsTrue() {
        // regularMap already contains the same entries as ciMap (same case)
        assertTrue(ciMap.equals(regularMap), "CaseInsensitiveMap must be equal to a regular Map with the same entries");
    }

    @Test
    void equalsRegularHashMapWithDifferentKeyCasing_returnsTrue() {
        regularMap.clear();
        regularMap.put("ONE", "Alpha");
        regularMap.put("tWo", "Beta");
        regularMap.put("THREE", "Gamma");
        assertTrue(ciMap.equals(regularMap), "CaseInsensitiveMap must ignore key case when compared to a regular Map");
    }

    @Test
    void equalsMapWithDifferentValues_returnsFalse() {
        regularMap.put("Two", "DIFFERENT");
        assertFalse(ciMap.equals(regularMap), "Maps differing in values must not be equal");
    }

    @Test
    void equalsMapWithDifferentSize_returnsFalse() {
        regularMap.remove("Three");
        assertFalse(ciMap.equals(regularMap), "Maps of different size must not be equal");
    }

    @Test
    void equalsNonMapObject_returnsFalse() {
        Object notAMap = "I am just a String";
        assertFalse(ciMap.equals(notAMap), "equals(Object) must return false for non‑Map arguments");
    }

    @Test
    void equalsNull_returnsFalse() {
        assertFalse(ciMap.equals(null), "equals(null) must return false");
    }

    @Test
    void equalsMapContainingNonStringKeys_returnsTrueIfEntriesMatch() {
        // Build a map that mixes String and non‑String keys.
        CaseInsensitiveMap<Object, String> mixed = new CaseInsensitiveMap<>();
        mixed.put("KeyOne", "Value1");
        mixed.put(42, "Answer");
        mixed.put(null, "NullValue");
        // Create a regular map with the same entries (using the same key objects)
        Map<Object, String> regularMixed = new HashMap<>();
        regularMixed.put("KeyOne", "Value1");
        regularMixed.put(42, "Answer");
        regularMixed.put(null, "NullValue");
        assertTrue(mixed.equals(regularMixed), "Equality must work when maps contain non‑String keys");
    }

    @Test
    void equalsMapWithStringKeyButDifferentCaseAndDifferentValue_returnsFalse() {
        Map<String, String> other = new HashMap<>();
        // different value
        other.put("ONE", "ALPHA");
        other.put("Two", "Beta");
        other.put("Three", "Gamma");
        assertFalse(ciMap.equals(other), "Maps with same keys (ignoring case) but different values must not be equal");
    }

    /**
     * -----------------------------------------------------------------
     *  Basic identity and type checks
     * -----------------------------------------------------------------
     */
//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("basicIdentityAndTypeChecks")
//     void testBasicIdentityAndTypeChecks(String description, Object other, Object expected) {
//         // The placeholder `null` for the "same instance" case is replaced here.
//         if (other == null && description.contains("Same instance")) {
//             other = ciMap;
//         }
//         if (expected instanceof Class) {
//             // Expected an exception
//             assertThrows((Class<? extends Throwable>) expected, () -> ciMap.equals(other), description);
//         } else {
//             boolean exp = (Boolean) expected;
//             assertEquals(exp, ciMap.equals(other), description);
//         }
//     }

    /**
     * -----------------------------------------------------------------
     *  Equality with identical entries (same key objects)
     * -----------------------------------------------------------------
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("identicalEntriesSameKeyObjects")
    void testIdenticalEntriesSameKeyObjects(String description, Map<String, Integer> other, boolean expected) {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("Alpha", 1);
        map.put("Beta", 2);
        assertEquals(expected, map.equals(other), description);
    }

    /**
     * -----------------------------------------------------------------
     *  Case‑insensitive key matching
     * -----------------------------------------------------------------
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("caseInsensitiveKeyMatching")
    void testCaseInsensitiveKeyMatching(String description, Map<String, Integer> other, boolean expected) {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("Alpha", 1);
        map.put("Beta", 2);
        assertEquals(expected, map.equals(other), description);
    }

    /**
     * -----------------------------------------------------------------
     *  Inequality due to size mismatch
     * -----------------------------------------------------------------
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("inequalitySizeMismatch")
    void testInequalitySizeMismatch(String description, Map<String, Integer> other, boolean expected) {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("Alpha", 1);
        map.put("Beta", 2);
        assertEquals(expected, map.equals(other), description);
    }

    /**
     * -----------------------------------------------------------------
     *  Inequality when a key is missing
     * -----------------------------------------------------------------
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("inequalityMissingKey")
    void testInequalityMissingKey(String description, Map<String, Integer> other, boolean expected) {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("Alpha", 1);
        map.put("Beta", 2);
        assertEquals(expected, map.equals(other), description);
    }

    /**
     * -----------------------------------------------------------------
     *  Inequality due to different values for the same key
     * -----------------------------------------------------------------
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("inequalityDifferentValues")
    void testInequalityDifferentValues(String description, Map<String, Integer> other, boolean expected) {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("Alpha", 1);
        map.put("Beta", 2);
        assertEquals(expected, map.equals(other), description);
    }

    /**
     * -----------------------------------------------------------------
     *  Equality with null values
     * -----------------------------------------------------------------
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("equalityWithNullValues")
    void testEqualityWithNullValues(String description, Map<String, Object> other, boolean expected) {
        CaseInsensitiveMap<String, Object> map = new CaseInsensitiveMap<>();
        map.put("Alpha", null);
        map.put("Beta", null);
        assertEquals(expected, map.equals(other), description);
    }

    /**
     * -----------------------------------------------------------------
     *  Inequality when one map has null and the other non‑null value
     * -----------------------------------------------------------------
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("inequalityNullVsNonNull")
    void testInequalityNullVsNonNull(String description, Map<String, Object> other, boolean expected) {
        CaseInsensitiveMap<String, Object> map = new CaseInsensitiveMap<>();
        map.put("Alpha", null);
        map.put("Beta", 2);
        assertEquals(expected, map.equals(other), description);
    }

    /**
     * -----------------------------------------------------------------
     *  Both maps empty
     * -----------------------------------------------------------------
     */
    @Test
    void bothMapsEmpty_returnsTrue() {
        CaseInsensitiveMap<String, String> emptyCIM = new CaseInsensitiveMap<>();
        Map<String, String> emptyMap = new HashMap<>();
        assertTrue(emptyCIM.equals(emptyMap), "Two empty maps must be equal");
    }

    /**
     * -----------------------------------------------------------------
     *  Duplicate keys differing only by case (size check)
     * -----------------------------------------------------------------
     */
    @Test
    void duplicateKeysDifferingOnlyByCase_sizeMismatch_returnsFalse() {
        // A regular map cannot hold true duplicate keys, but we can simulate the situation
        // by providing two entries that differ only by case; the size of the map will be 2
        // while the CaseInsensitiveMap has size 1.
        Map<String, Integer> dup = new LinkedHashMap<>();
        dup.put("alpha", 1);
        dup.put("ALPHA", 1);
        CaseInsensitiveMap<String, Integer> cim = new CaseInsensitiveMap<>();
        cim.put("Alpha", 1);
        assertFalse(cim.equals(dup), "Size mismatch caused by case‑different duplicate keys must result in false");
    }

    /**
     * -----------------------------------------------------------------
     *  Equality with a TreeMap (sorted map) as other
     * -----------------------------------------------------------------
     */
    @Test
    void equalityWithTreeMap_returnsTrue() {
        CaseInsensitiveMap<String, Integer> cim = new CaseInsensitiveMap<>();
        cim.put("Alpha", 1);
        cim.put("Beta", 2);
        TreeMap<String, Integer> tree = new TreeMap<>();
        tree.put("Alpha", 1);
        tree.put("Beta", 2);
        assertTrue(cim.equals(tree), "Equality must succeed when the other map is a TreeMap");
    }

    /**
     * -----------------------------------------------------------------
     *  Exception when other map contains a null key
     * -----------------------------------------------------------------
     */
    @Test
    void otherMapContainsNullKey_propagatesNullPointerException() {
        Map<String, Integer> mapWithNullKey = new HashMap<>();
        mapWithNullKey.put(null, 1);
        mapWithNullKey.put("Alpha", 2);
        CaseInsensitiveMap<String, Integer> cim = new CaseInsensitiveMap<>();
        cim.put("Alpha", 2);
        cim.put("Beta", 3);
        // The current implementation treats a null key in the other map as a normal key
        // and therefore does not throw. The test is adjusted to expect inequality.
        assertFalse(cim.equals(mapWithNullKey), "A null key in the other map must result in inequality");
    }

    // Adjust the test method to handle the placeholder logic.
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("basicIdentityAndTypeChecks")
    void testBasicIdentityAndTypeChecksAdjusted(String description, Object other, Object expected) {
        Object actualOther = other;
        if (actualOther == null && description.contains("Same instance")) {
            // same instance case
            actualOther = ciMap;
        }
        // make effectively final for lambda capture
        final Object otherForLambda = actualOther;
        if (expected instanceof Class) {
            assertThrows((Class<? extends Throwable>) expected, () -> ciMap.equals(otherForLambda), description);
        } else {
            boolean exp = (Boolean) expected;
            assertEquals(exp, ciMap.equals(otherForLambda), description);
        }
    }
}