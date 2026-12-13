package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class CaseInsensitiveMap_equals_Test {

    private CaseInsensitiveMap<String, String> caseMap;

    private Map<String, String> plainMap;

    @BeforeEach
    void setupBeforeEach() {
        caseMap = new CaseInsensitiveMap<>();
        plainMap = new HashMap<>();
        // Populate both maps with the same data (case‑insensitive keys)
        caseMap.put("One", "Alpha");
        caseMap.put("Two", "Beta");
        caseMap.put("Three", "Gamma");
        plainMap.put("ONE", "Alpha");
        plainMap.put("two", "Beta");
        plainMap.put("ThReE", "Gamma");
    }

    @AfterEach
    void teardownAfterEach() {
        caseMap.clear();
        plainMap.clear();
    }

    @AfterAll
    static void teardownAfterAll() {
        // Reset static cache configuration to default for other test suites
        CaseInsensitiveMap.setMaxCacheLengthString(100);
    }

    private static Stream<Arguments> branchCoverageProvider() {
        // Helper to build a CaseInsensitiveMap from a literal map definition
        CaseInsensitiveMap<String, Object> map1 = new CaseInsensitiveMap<>();
        map1.put("a", "1");
        map1.put("b", "2");
        CaseInsensitiveMap<String, Object> map2 = new CaseInsensitiveMap<>();
        map2.put("x", "10");
        map2.put("y", "20");
        CaseInsensitiveMap<String, Object> map3 = new CaseInsensitiveMap<>();
        map3.put("Key1", "V1");
        CaseInsensitiveMap<String, Object> map4 = new CaseInsensitiveMap<>();
        map4.put("Alpha", "A");
        CaseInsensitiveMap<String, Object> map5 = new CaseInsensitiveMap<>();
        map5.put("Key", "value");
        // Empty map for the “same instance” case – we use the same object for both parameters
        CaseInsensitiveMap<String, Object> emptyMap = new CaseInsensitiveMap<>();
        return Stream.of(// same instance
        Arguments.of(map1, map1, true, "The argument is the same instance as the map under test; should return true via early check."), // other not a Map
        Arguments.of(emptyMap, new Object(), false, "Argument is not a Map; should return false because instanceof check fails."), // different size
        Arguments.of(map2, Collections.singletonMap("x", "10"), false, "Other map size differs; size check should cause false."), // key missing in this map
        Arguments.of(map3, Collections.singletonMap("Key2", "V1"), false, "Other map contains a key not present in mapUnderTest; should return false."), // same key, different value
        Arguments.of(map4, Collections.singletonMap("Alpha", "B"), false, "Keys match but values differ; Objects.equals should detect inequality."), // case‑insensitive key match
        Arguments.of(map5, Collections.singletonMap("key", "value"), true, "CaseInsensitiveMap treats keys case‑insensitively; should return true."), // both null values
        Arguments.of(mapWithEntry("A", null), mapWithEntry("A", null), true, "Both maps contain a null value for the same key; should be equal."), // null vs non‑null value
        Arguments.of(mapWithEntry("A", null), mapWithEntry("A", "notNull"), false, "One map has null value, the other non‑null; should be unequal."));
    }

    private static CaseInsensitiveMap<String, Object> mapWithEntry(String key, Object value) {
        CaseInsensitiveMap<String, Object> map = new CaseInsensitiveMap<>();
        map.put(key, value);
        return map;
    }

    private static Stream<Arguments> additionalCoverageProvider() {
        // Empty maps – both empty should be equal
        CaseInsensitiveMap<String, Object> emptyCaseMap = new CaseInsensitiveMap<>();
        Map<String, Object> emptyPlainMap = new HashMap<>();
        // TreeMap with different case keys and order
        CaseInsensitiveMap<String, Object> mapTree = new CaseInsensitiveMap<>();
        mapTree.put("a", "1");
        mapTree.put("B", "2");
        TreeMap<String, Object> treeMap = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        treeMap.put("A", "1");
        treeMap.put("b", "2");
        // Null key handling
        CaseInsensitiveMap<String, Object> mapNullKey = new CaseInsensitiveMap<>();
        mapNullKey.put(null, "value");
        Map<String, Object> mapNullKeyString = new HashMap<>();
        // string "NULL", not a real null
        mapNullKeyString.put("NULL", "value");
        // Array values – reference equality should make them unequal
        CaseInsensitiveMap<String, Object> mapArray = new CaseInsensitiveMap<>();
        mapArray.put("arr", new int[] { 1, 2, 3 });
        Map<String, Object> mapArrayOther = new HashMap<>();
        mapArrayOther.put("arr", new int[] { 1, 2, 3 });
        // List values – List.equals performs element‑wise comparison, should be equal
        CaseInsensitiveMap<String, Object> mapList = new CaseInsensitiveMap<>();
        mapList.put("list", Arrays.asList(1, 2, 3));
        Map<String, Object> mapListOther = new HashMap<>();
        mapListOther.put("list", Arrays.asList(1, 2, 3));
        // LinkedHashMap with reversed insertion order
        CaseInsensitiveMap<String, Object> mapLinked = new CaseInsensitiveMap<>();
        mapLinked.put("X", "x");
        mapLinked.put("Y", "y");
        LinkedHashMap<String, Object> linkedMap = new LinkedHashMap<>();
        linkedMap.put("Y", "y");
        linkedMap.put("X", "x");
        return Stream.of(// Both maps empty
        Arguments.of(emptyCaseMap, emptyPlainMap, true, "Both maps are empty; should be equal."), // Different implementation (TreeMap) with case differences
        Arguments.of(mapTree, treeMap, true, "Other map is a TreeMap with same logical entries but different key case and order; should be equal."), // Real null key vs string "NULL"
        Arguments.of(mapNullKey, mapNullKeyString, false, "mapUnderTest has a real null key, other uses the string \"NULL\"; should be unequal."), // Array values – reference inequality
        Arguments.of(mapArray, mapArrayOther, false, "Both maps store array values with identical contents but different instances; Objects.equals on arrays uses reference equality, so should be false."), // List values – element‑wise equality
        Arguments.of(mapList, mapListOther, true, "Both maps store List objects with equal contents; List.equals returns true."), // LinkedHashMap with reversed order
        Arguments.of(mapLinked, linkedMap, true, "Other map is a LinkedHashMap with entries inserted in a different order; order should not affect equality."));
    }

    @Test
    void equalsSameInstance() {
        assertTrue(caseMap.equals(caseMap), "Map should be equal to itself");
    }

    @Test
    void equalsNull() {
        assertFalse(caseMap.equals(null), "Map should not be equal to null");
    }

    @Test
    void equalsDifferentType() {
        assertFalse(caseMap.equals("not a map"), "Map should not be equal to an object of another type");
    }

    @Test
    void equalsDifferentSize() {
        Map<String, String> smaller = new HashMap<>();
        smaller.put("One", "Alpha");
        assertFalse(caseMap.equals(smaller), "Maps with different sizes must not be equal");
    }

    @Test
    void equalsSameContentCaseInsensitive() {
        assertTrue(caseMap.equals(plainMap), "Maps with same entries (ignoring key case) should be equal");
    }

    @Test
    void equalsSameContentDifferentOrder() {
        // Order should not affect equality
        Map<String, String> shuffled = new HashMap<>();
        shuffled.put("THREE", "Gamma");
        shuffled.put("ONE", "Alpha");
        shuffled.put("two", "Beta");
        assertTrue(caseMap.equals(shuffled), "Order of entries must not affect equality");
    }

    @Test
    void equalsDifferentValues() {
        Map<String, String> differentValues = new HashMap<>(plainMap);
        differentValues.put("ONE", "DIFFERENT");
        assertFalse(caseMap.equals(differentValues), "Maps with different values must not be equal");
    }

    @Test
    void equalsWithNonStringKeys() {
        CaseInsensitiveMap<Object, Object> mixedMap = new CaseInsensitiveMap<>();
        mixedMap.put(1, "one");
        mixedMap.put("Key", "value");
        mixedMap.put(null, "nullVal");
        Map<Object, Object> other = new HashMap<>();
        other.put(1, "one");
        // case‑insensitive handling for the string key
        other.put("key", "value");
        other.put(null, "nullVal");
        assertTrue(mixedMap.equals(other), "Maps containing non‑String keys should compare normally");
    }

    @Test
    void equalsWithNullValues() {
        caseMap.put("NullKey", null);
        plainMap.put("nullkey", null);
        assertTrue(caseMap.equals(plainMap), "Maps with null values should be considered equal when keys match");
    }

    @Test
    void equalsWhenOtherMapIsCaseInsensitiveMap() {
        CaseInsensitiveMap<String, String> other = new CaseInsensitiveMap<>();
        other.put("one", "Alpha");
        other.put("TWO", "Beta");
        other.put("three", "Gamma");
        assertTrue(caseMap.equals(other), "Equality should work when both maps are CaseInsensitiveMap instances");
    }

    @Test
    void equalsWithDifferentBackingMapTypes() {
        // Create a regular HashMap with the same entries
        Map<String, String> hashMap = new HashMap<>(plainMap);
        assertTrue(caseMap.equals(hashMap), "Equality must be independent of the backing map implementation");
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("branchCoverageProvider")
    void equalsBranchCoverage(CaseInsensitiveMap<String, Object> mapUnderTest, Object other, boolean expected, String description) {
        // The description is used only for readability in the test name.
        assertEquals(expected, mapUnderTest.equals(other), description);
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("additionalCoverageProvider")
    void equalsAdditionalCoverage(CaseInsensitiveMap<String, Object> mapUnderTest, Map<String, Object> other, boolean expected, String description) {
        assertEquals(expected, mapUnderTest.equals(other), description);
    }
}
