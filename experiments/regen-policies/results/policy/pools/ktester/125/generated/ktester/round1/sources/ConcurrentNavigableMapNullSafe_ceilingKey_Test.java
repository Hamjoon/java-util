package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableMapNullSafe_ceilingKey_Test {

    private ConcurrentNavigableMapNullSafe<String, Integer> map;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh map for each test
        map = new ConcurrentNavigableMapNullSafe<>();
        // Populate with a deterministic ordering
        map.put("apple", 1);
        map.put("banana", 2);
        map.put("cherry", 3);
        // Null key is allowed and is considered *last* in the natural order
        map.put(null, 99);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern consistent
        map = null;
    }

    // ---------- Empty map behavior ----------
    private static Stream<Arguments> emptyMapProvider() {
        return Stream.of(Arguments.of(10, null, "non‑null key on empty map"), Arguments.of(null, null, "null key on empty map"));
    }

    // ---------- Key present in map ----------
    private static Stream<Arguments> keyPresentProvider() {
        return Stream.of(Arguments.of(3, 3, "exact match"), Arguments.of(1, 1, "first key"));
    }

    // ---------- Key not present – lower than some entries ----------
    private static Stream<Arguments> keyNotPresentProvider() {
        return Stream.of(Arguments.of(2, 3, "between 1 and 3"), Arguments.of(4, 5, "between 3 and 5"));
    }

    // ---------- Mixed type keys (String) ----------
    private static Stream<Arguments> mixedStringProvider() {
        return Stream.of(Arguments.of("banana", "banana", "exact match"), Arguments.of("apple", "banana", "next higher"), Arguments.of("zebra", null, "greater than any key"), Arguments.of(null, "apple", "null key returns first"));
    }

    // ---------- Single-element map behavior ----------
    private static Stream<Arguments> singleElementProvider() {
        return Stream.of(Arguments.of(42, 42, "exact match"), Arguments.of(10, 42, "lower than sole element"), Arguments.of(100, null, "greater than sole element"));
    }

    // ---------- Map containing only null key ----------
    private static Stream<Arguments> onlyNullProvider() {
        return Stream.of(Arguments.of(null, null, "null key returns null"), Arguments.of(5, null, "non‑null key returns null"));
    }

    // ---------- Custom comparator – descending integers ----------
    private static Stream<Arguments> descendingIntProvider() {
        return Stream.of(Arguments.of(2, 1, "2 → 1 (descending order)"), Arguments.of(5, 5, "exact match"), Arguments.of(0, null, "no ceiling"));
    }

    // ---------- Custom comparator – case‑insensitive strings ----------
    private static Stream<Arguments> caseInsensitiveStringProvider() {
        return Stream.of(Arguments.of("apple", "Apple", "case‑insensitive exact match"), Arguments.of("apricot", "banana", "next higher"), Arguments.of("zoo", null, "greater than any"));
    }

    // ---------- Extreme integer values ----------
    private static Stream<Arguments> extremeIntProvider() {
        return Stream.of(Arguments.of(Integer.MIN_VALUE, Integer.MIN_VALUE, "exact MIN_VALUE"), Arguments.of(-1, 0, "-1 between MIN_VALUE and 0"), Arguments.of(Integer.MAX_VALUE, Integer.MAX_VALUE, "exact MAX_VALUE"), Arguments.of(Integer.MAX_VALUE - 1, Integer.MAX_VALUE, "just below MAX_VALUE"));
    }

    @Test
    void ceilingKey_exactMatch() {
        // The ceiling of an existing key should be the key itself
        assertEquals("banana", map.ceilingKey("banana"));
    }

    @Test
    void ceilingKey_betweenExistingKeys() {
        // The smallest key greater than the supplied key should be returned
        assertEquals("banana", map.ceilingKey("apricot"));
        assertEquals("cherry", map.ceilingKey("blue"));
    }

    @Test
    void ceilingKey_greaterThanAllNonNullKeys() {
        // When the supplied key is greater than any non‑null key,
        // the method should return the null key (which is considered last)
        assertNull(map.ceilingKey("zebra"));
        // Explicitly request the ceiling of null – null is the last key,
        // so the ceiling of null is null itself
        assertNull(map.ceilingKey(null));
    }

    @Test
    void ceilingKey_nullKeyWhenMapContainsNull() {
        // Null is a valid key; its ceiling is itself
        assertNull(map.ceilingKey(null));
    }

    @Test
    void ceilingKey_nullKeyWhenMapDoesNotContainNull() {
        // Remove the null entry and verify behavior
        map.remove(null);
        // With no null key present, ceiling(null) should be the first (lowest) key
        assertEquals("apple", map.ceilingKey(null));
    }

    @Test
    void ceilingKey_withCustomComparator() {
        // Use a map with a reverse order comparator to ensure the implementation
        // respects the comparator supplied at construction time.
        Comparator<String> reverse = Comparator.reverseOrder();
        ConcurrentNavigableMapNullSafe<String, Integer> reverseMap = new ConcurrentNavigableMapNullSafe<>(reverse);
        reverseMap.put("a", 1);
        reverseMap.put("b", 2);
        reverseMap.put("c", 3);
        // null is still considered last in the view
        reverseMap.put(null, 99);
        // In reverse order, the ceiling of "b" is "b" (exact match)
        assertEquals("b", reverseMap.ceilingKey("b"));
        // In reverse order, the ceiling of "aa" (which sorts after "a") is "a"
        assertEquals("a", reverseMap.ceilingKey("aa"));
        // The ceiling of a key greater than any existing key ("z") is null
        assertNull(reverseMap.ceilingKey("z"));
    }

    @ParameterizedTest(name = "Empty map – key={0} → expected=null ({2})")
    @MethodSource("emptyMapProvider")
    void ceilingKey_emptyMap(Object key, Object expected, String _desc) {
        ConcurrentNavigableMapNullSafe<Object, Integer> emptyMap = new ConcurrentNavigableMapNullSafe<>();
        assertNull(emptyMap.ceilingKey(key));
    }

    @ParameterizedTest(name = "Key present – key={0} → expected={1} ({2})")
    @MethodSource("keyPresentProvider")
    void ceilingKey_keyPresent(Integer key, Integer expected, String _desc) {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(1, "one");
        intMap.put(3, "three");
        intMap.put(5, "five");
        assertEquals(expected, intMap.ceilingKey(key));
    }

    @ParameterizedTest(name = "Key not present – key={0} → expected={1} ({2})")
    @MethodSource("keyNotPresentProvider")
    void ceilingKey_keyNotPresent(Integer key, Integer expected, String _desc) {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(1, "one");
        intMap.put(3, "three");
        intMap.put(5, "five");
        assertEquals(expected, intMap.ceilingKey(key));
    }

    // ---------- Key greater than any entry ----------
    @Test
    void ceilingKey_keyGreaterThanAll() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(1, "one");
        intMap.put(3, "three");
        intMap.put(5, "five");
        assertNull(intMap.ceilingKey(6));
    }

    // ---------- Null key handling (null‑safe wrapper) ----------
    @Test
    void ceilingKey_nullKeyWhenNoNullEntry() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(1, "one");
        intMap.put(2, "two");
        intMap.put(3, "three");
        // No explicit null entry – the wrapper should treat null as before the first key
        assertEquals(1, intMap.ceilingKey(null));
    }

    @ParameterizedTest(name = "String map – key={0} → expected={1} ({2})")
    @MethodSource("mixedStringProvider")
    void ceilingKey_mixedString(String key, String expected, String _desc) {
        // map is prepared in @BeforeEach
        assertEquals(expected, map.ceilingKey(key));
    }

    @ParameterizedTest(name = "Single element – key={0} → expected={1} ({2})")
    @MethodSource("singleElementProvider")
    void ceilingKey_singleElement(Integer key, Integer expected, String _desc) {
        ConcurrentNavigableMapNullSafe<Integer, String> singleMap = new ConcurrentNavigableMapNullSafe<>();
        singleMap.put(42, "answer");
        assertEquals(expected, singleMap.ceilingKey(key));
    }

    @ParameterizedTest(name = "Only null key – key={0} → expected={1} ({2})")
    @MethodSource("onlyNullProvider")
    void ceilingKey_onlyNullKey(Object key, Object expected, String _desc) {
        ConcurrentNavigableMapNullSafe<Object, String> nullOnly = new ConcurrentNavigableMapNullSafe<>();
        nullOnly.put(null, "only");
        assertEquals(expected, nullOnly.ceilingKey(key));
    }

    @ParameterizedTest(name = "Descending int comparator – key={0} → expected={1} ({2})")
    @MethodSource("descendingIntProvider")
    void ceilingKey_descendingIntegers(Integer key, Integer expected, String _desc) {
        Comparator<Integer> descending = Comparator.reverseOrder();
        ConcurrentNavigableMapNullSafe<Integer, String> descMap = new ConcurrentNavigableMapNullSafe<>(descending);
        descMap.put(5, "five");
        descMap.put(3, "three");
        descMap.put(1, "one");
        // null considered last even in descending view
        descMap.put(null, "null");
        assertEquals(expected, descMap.ceilingKey(key));
    }

    @ParameterizedTest(name = "Case‑insensitive comparator – key={0} → expected={1} ({2})")
    @MethodSource("caseInsensitiveStringProvider")
    void ceilingKey_caseInsensitiveStrings(String key, String expected, String _desc) {
        Comparator<String> ci = String.CASE_INSENSITIVE_ORDER;
        ConcurrentNavigableMapNullSafe<String, Integer> ciMap = new ConcurrentNavigableMapNullSafe<>(ci);
        ciMap.put("Apple", 1);
        ciMap.put("banana", 2);
        ciMap.put(null, 99);
        assertEquals(expected, ciMap.ceilingKey(key));
    }

    // ---------- Non‑Comparable key type ----------
    @Test
    void ceilingKey_nonComparableKey_throwsClassCastException() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(1, "one");
        intMap.put(2, "two");
        // Supplying a non‑Comparable key (Object) should cause ClassCastException
        assertThrows(ClassCastException.class, () -> ((ConcurrentNavigableMapNullSafe) intMap).ceilingKey(new Object()));
    }

    @ParameterizedTest(name = "Extreme ints – key={0} → expected={1} ({2})")
    @MethodSource("extremeIntProvider")
    void ceilingKey_extremeIntegers(Integer key, Integer expected, String _desc) {
        ConcurrentNavigableMapNullSafe<Integer, String> map = new ConcurrentNavigableMapNullSafe<>();
        map.put(Integer.MIN_VALUE, "min");
        map.put(0, "zero");
        map.put(Integer.MAX_VALUE, "max");
        assertEquals(expected, map.ceilingKey(key));
    }

    // ---------- Mismatched key type with natural ordering ----------
    @Test
    void ceilingKey_mismatchedKeyTypeNatural_throwsClassCastException() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(1, "one");
        intMap.put(2, "two");
        assertThrows(ClassCastException.class, () -> ((ConcurrentNavigableMapNullSafe) intMap).ceilingKey("stringKey"));
    }

    // ---------- Mismatched key type with custom comparator ----------
    @Test
    void ceilingKey_mismatchedKeyTypeComparator_throwsClassCastException() {
        Comparator<String> ci = String.CASE_INSENSITIVE_ORDER;
        ConcurrentNavigableMapNullSafe<String, Integer> ciMap = new ConcurrentNavigableMapNullSafe<>(ci);
        ciMap.put("Apple", 1);
        ciMap.put("banana", 2);
        // Passing an Integer to a String comparator should cause ClassCastException
        assertThrows(ClassCastException.class, () -> ((ConcurrentNavigableMapNullSafe) ciMap).ceilingKey(123));
    }

    // ---------- Comparator throws IllegalArgumentException ----------
    @Test
    void ceilingKey_comparatorThrowsIllegalArgumentException() {
        Comparator<String> throwingComparator = (a, b) -> {
            if ("badKey".equals(a) || "badKey".equals(b)) {
                throw new IllegalArgumentException("badKey not allowed");
            }
            return a.compareTo(b);
        };
        ConcurrentNavigableMapNullSafe<String, Integer> map = new ConcurrentNavigableMapNullSafe<>(throwingComparator);
        map.put("good", 1);
        map.put("another", 2);
        assertThrows(IllegalArgumentException.class, () -> map.ceilingKey("badKey"));
    }

    // ---------- Null key with incompatible comparator ----------
    @Test
    void ceilingKey_nullKeyIncompatibleComparator_throwsClassCastException() {
        // Comparator that blindly casts to String – will fail on the internal sentinel object
        Comparator<Object> unsafeComparator = (a, b) -> ((String) a).compareTo((String) b);
        ConcurrentNavigableMapNullSafe<Object, Integer> map = new ConcurrentNavigableMapNullSafe<>(unsafeComparator);
        // only a null key
        map.put(null, 0);
        // The internal masked null cannot be cast to String, leading to ClassCastException
        assertThrows(ClassCastException.class, () -> ((ConcurrentNavigableMapNullSafe) map).ceilingKey(null));
    }
}
