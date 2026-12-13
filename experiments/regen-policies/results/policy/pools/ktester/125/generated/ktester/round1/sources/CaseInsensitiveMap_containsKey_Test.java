package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class CaseInsensitiveMap_containsKey_Test {

    /**
     * Instances used in the majority of tests **
     */
    private CaseInsensitiveMap<String, String> ciStringMap;

    private CaseInsensitiveMap<Object, String> ciObjectMap;

    /**
     * A mock backing map used to verify delegation for non‑String keys **
     */
    @Mock
    private Map<Object, Object> mockBackingMap;

    @BeforeAll
    static void setupBeforeAll() {
        // Ensure the cache length is the default for all tests
        CaseInsensitiveMap.setMaxCacheLengthString(100);
    }

    @BeforeEach
    void setupBeforeEach() {
        // Fresh maps for each test – no state leakage
        ciStringMap = new CaseInsensitiveMap<>();
        ciObjectMap = new CaseInsensitiveMap<>();
        // Populate with a few entries that the tests will rely on
        ciStringMap.put("One", "First");
        ciStringMap.put("Two", "Second");
        ciStringMap.put("Three", "Third");
        ciObjectMap.put(1, "One");
        ciObjectMap.put("A", "Alpha");
        ciObjectMap.put(null, "NullValue");
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear the maps – helps the GC and mirrors the original cleanup
        ciStringMap.clear();
        ciObjectMap.clear();
        // Reset the static cache length in case a test changes it
        CaseInsensitiveMap.setMaxCacheLengthString(100);
    }

    @AfterAll
    static void teardownAfterAll() {
        // Restore default after the whole suite finishes
        CaseInsensitiveMap.setMaxCacheLengthString(100);
    }

    private static Stream<Arguments> caseInsensitiveStringKeyProvider() {
        return Stream.of(Arguments.of("Map contains the entry with key \"hello\" (lower‑case) inserted via put(). containsKey should recognize \"HELLO\" as the same key.", new CaseInsensitiveMap<String, String>(new HashMap<>()), "HELLO", true), Arguments.of("Map contains the entry with key \"world\". The supplied mixed‑case String should be converted and match.", new CaseInsensitiveMap<String, String>(new HashMap<>()), "WoRlD", true), Arguments.of("Map does not contain any key that equals (ignoring case) \"Absent\".", new CaseInsensitiveMap<String, String>(new HashMap<>()), "Absent", false));
    }

    private static Stream<Arguments> nonStringKeyProvider() {
        CaseInsensitiveMap<Integer, String> map = new CaseInsensitiveMap<>(new HashMap<>());
        map.put(42, "Answer");
        return Stream.of(Arguments.of("Key is an Integer, not a String, map contains the Integer key 42.", map, 42, true), Arguments.of("Key is an Integer that is not present in the map.", map, 99, false));
    }

    private static Stream<Arguments> nullKeyProvider() {
        // Map with a null key already present
        CaseInsensitiveMap<String, String> mapWithNull = new CaseInsensitiveMap<>(new HashMap<>());
        mapWithNull.put(null, "nullValue");
        // Map without a null key
        CaseInsensitiveMap<String, String> mapWithoutNull = new CaseInsensitiveMap<>(new HashMap<>());
        return Stream.of(Arguments.of("null is not an instance of String, map contains a null key – should return true.", mapWithNull, null, true), Arguments.of("null key passed, but underlying map does not contain a null entry – should return false.", mapWithoutNull, null, false));
    }

    private static Stream<Arguments> mixedKeyTypesProvider() {
        CaseInsensitiveMap<Object, String> map = new CaseInsensitiveMap<>(new HashMap<>());
        map.put("mix", "string");
        map.put(7, "integer");
        return Stream.of(Arguments.of("String key should be found case‑insensitively.", map, "MIX", true), Arguments.of("Integer key 7 is stored; fallback branch should return true.", map, 7, true), Arguments.of("Integer key 8 is not present; fallback branch should return false.", map, 8, false));
    }

    @Test
    void containsKey_isCaseInsensitiveForStringKeys() {
        // Positive checks – different capitalisations should all be found
        assertTrue(ciStringMap.containsKey("one"));
        assertTrue(ciStringMap.containsKey("ONE"));
        assertTrue(ciStringMap.containsKey("OnE"));
        assertTrue(ciStringMap.containsKey("oNe"));
        // Negative check – a key that was never added must not be reported
        assertFalse(ciStringMap.containsKey("four"));
    }

    @Test
    void containsKey_returnsTrueWhenKeyIsNullAndMapContainsNull() {
        // The map was pre‑populated with a null key in setupBeforeEach()
        assertTrue(ciObjectMap.containsKey(null));
    }

    @Test
    void containsKey_returnsFalseWhenKeyIsNullAndMapDoesNotContainNull() {
        // Remove the null entry first
        ciObjectMap.remove(null);
        assertFalse(ciObjectMap.containsKey(null));
    }

    @Test
    void containsKey_worksForNonStringKeysWithoutCaseConversion() {
        // integer key
        assertTrue(ciObjectMap.containsKey(1));
        // string key (treated normally)
        assertTrue(ciObjectMap.containsKey("A"));
        // different case – not found because key is a String
        assertFalse(ciObjectMap.containsKey("a"));
        // absent integer key
        assertFalse(ciObjectMap.containsKey(2));
    }

    @Test
    void containsKey_delegatesToBackingMapForNonStringKey_usingMock() {
        // Build a CI map that wraps the mocked backing map.
        // The source map is empty, so the copy operation does not alter the mock.
        Map<Object, Object> source = new HashMap<>();
        CaseInsensitiveMap<Object, Object> ciMapWithMock = new CaseInsensitiveMap<>(source, mockBackingMap);
        // Define mock behaviour – return true only for the exact key we will query
        when(mockBackingMap.containsKey(42)).thenReturn(true);
        when(mockBackingMap.containsKey("anyString")).thenReturn(false);
        // Non‑String key – should be delegated directly
        assertTrue(ciMapWithMock.containsKey(42));
        verify(mockBackingMap, times(1)).containsKey(42);
        // String key – the CI map converts it to a CaseInsensitiveString before delegating.
        // We cannot see the conversion, but we can verify that the mock was called.
        ciMapWithMock.containsKey("anyString");
        verify(mockBackingMap, times(1)).containsKey(any());
    }

    @Test
    void containsKey_onEmptyMapAlwaysReturnsFalseExceptForNullIfAdded() {
        CaseInsensitiveMap<String, String> emptyMap = new CaseInsensitiveMap<>();
        assertFalse(emptyMap.containsKey("anything"));
        assertFalse(emptyMap.containsKey(null));
        emptyMap.put(null, "null");
        assertTrue(emptyMap.containsKey(null));
    }

    // ----------------------------------------------------------------------
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("caseInsensitiveStringKeyProvider")
    void containsKey_stringCaseInsensitiveMatching(String description, CaseInsensitiveMap<String, String> map, Object key, boolean expected) {
        assertEquals(expected, map.containsKey(key), description);
    }

    // ----------------------------------------------------------------------
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("nonStringKeyProvider")
    void containsKey_nonStringKeyHandling(String description, CaseInsensitiveMap<Integer, String> map, Object key, boolean expected) {
        assertEquals(expected, map.containsKey(key), description);
    }

    // ----------------------------------------------------------------------
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("nullKeyProvider")
    void containsKey_nullKeyHandling(String description, CaseInsensitiveMap<String, String> map, Object key, Object expected) {
        if (expected instanceof Class && Throwable.class.isAssignableFrom((Class<?>) expected)) {
            assertThrows((Class<? extends Throwable>) expected, () -> map.containsKey(key), description);
        } else {
            assertEquals(expected, map.containsKey(key), description);
        }
    }

    // ----------------------------------------------------------------------
    @Test
    void containsKey_exactCaseMatchForStringKey() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>(new HashMap<>());
        map.put("test", "value");
        assertTrue(map.containsKey("test"));
    }

    // ----------------------------------------------------------------------
    @Test
    void containsKey_emptyStringKeyHandling() {
        // Positive case – empty string stored
        CaseInsensitiveMap<String, String> mapWithEmpty = new CaseInsensitiveMap<>(new HashMap<>());
        mapWithEmpty.put("", "empty");
        assertTrue(mapWithEmpty.containsKey(""));
        // Negative case – empty string not stored
        CaseInsensitiveMap<String, String> mapWithoutEmpty = new CaseInsensitiveMap<>(new HashMap<>());
        assertFalse(mapWithoutEmpty.containsKey(""));
    }

    // ----------------------------------------------------------------------
    @Test
    void containsKey_stringWithWhitespaceIsSignificant() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>(new HashMap<>());
        map.put("space", "value");
        assertFalse(map.containsKey(" space "));
    }

    // ----------------------------------------------------------------------
    @Test
    void containsKey_caseInsensitiveStringInstanceAsKey() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>(new HashMap<>());
        map.put("alpha", "value");
        // Retrieve the actual stored key (a CaseInsensitiveString)
        Object storedKey = map.keySet().iterator().next();
        assertTrue(map.containsKey(storedKey));
    }

    // ----------------------------------------------------------------------
    @Test
    void containsKey_nonStringCharSequenceKeyFallsBack() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>(new HashMap<>());
        map.put("gamma", "value");
        StringBuilder sb = new StringBuilder("GAMMA");
        // StringBuilder is not a String, so fallback branch => false
        assertFalse(map.containsKey(sb));
    }

    // ----------------------------------------------------------------------
    @Test
    void containsKey_unicodeCaseInsensitiveMatching() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>(new HashMap<>());
        map.put("café", "coffee");
        assertTrue(map.containsKey("CAFÉ"));
    }

    // ----------------------------------------------------------------------
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("mixedKeyTypesProvider")
    void containsKey_mixedKeyTypesHandling(String description, CaseInsensitiveMap<Object, String> map, Object key, boolean expected) {
        assertEquals(expected, map.containsKey(key), description);
    }

    // ----------------------------------------------------------------------
    @Test
    void containsKey_worksWithConcurrentHashMapBacking() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>(new ConcurrentHashMap<>());
        map.put("concurrent", "value");
        assertTrue(map.containsKey("CONCURRENT"));
    }

    // ----------------------------------------------------------------------
    @Test
    void containsKey_nullKeyWithConcurrentHashMapBacking_throwsNPE() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>(new ConcurrentHashMap<>());
        assertThrows(NullPointerException.class, () -> map.containsKey(null));
    }

    // ----------------------------------------------------------------------
    @Test
    void containsKey_nullBackingMap_throwsNPE() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>(null);
        assertThrows(NullPointerException.class, () -> map.containsKey("anyKey"));
    }

    // ----------------------------------------------------------------------
    @Test
    void containsKey_incompatibleKeyWithTreeMapBacking_throwsClassCastException() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>(new TreeMap<>());
        map.put("alpha", "value");
        assertThrows(ClassCastException.class, () -> map.containsKey(42));
    }
}
