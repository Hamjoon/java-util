package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CaseInsensitiveMap_remove_2_Test {

    private CaseInsensitiveMap<String, String> stringMap;

    private CaseInsensitiveMap<Object, String> mixedMap;

    /* -------------------------------------------------------------
     *  Helper data class used by the parameterised tests
     * ------------------------------------------------------------- */
    private static class RemoveCase {

        final Object key;

        final Object value;

        final boolean expected;

        RemoveCase(Object key, Object value, boolean expected) {
            this.key = key;
            this.value = value;
            this.expected = expected;
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // Ensure the cache length is at its default for all tests.
        CaseInsensitiveMap.setMaxCacheLengthString(100);
    }

    @BeforeEach
    void setupBeforeEach() {
        // Fresh maps for each test so that state does not leak.
        stringMap = new CaseInsensitiveMap<>();
        mixedMap = new CaseInsensitiveMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the cache length in case a test changes it.
        CaseInsensitiveMap.setMaxCacheLengthString(100);
    }

    @AfterAll
    static void teardownAfterAll() {
        // Restore default cache length for any subsequent test suites.
        CaseInsensitiveMap.setMaxCacheLengthString(100);
    }

    private static Stream<Arguments> stringKeyRemovalCases() {
        return Stream.of(Arguments.of(new RemoveCase("testKey", "ValueOne", true)), Arguments.of(new RemoveCase("TESTKEY", "WrongValue", false)));
    }

    private static Stream<Arguments> nonStringKeyRemovalCases() {
        return Stream.of(Arguments.of(new RemoveCase(42, "Answer", true)), Arguments.of(new RemoveCase(42, "Wrong", false)), Arguments.of(new RemoveCase(99, "Anything", false)));
    }

    private static Stream<Arguments> nullHandlingCases() {
        return Stream.of(// map contains null→null, remove(null,null) => true
        Arguments.of(new RemoveCase(null, null, true), true), // map contains null→null, remove(null,"NonNull") => false
        Arguments.of(new RemoveCase(null, "NonNull", false), true), // map does NOT contain null key, remove(null,null) => false
        Arguments.of(new RemoveCase(null, null, false), false), // map contains "SomeKey"→null, remove("SomeKey",null) => true
        Arguments.of(new RemoveCase("SomeKey", null, true), false));
    }

    @Test
    void removeStringKey_WithMatchingValue_ShouldReturnTrueAndDeleteEntry() {
        stringMap.put("Key", "Value");
        boolean removed = stringMap.remove("kEy", "Value");
        assertTrue(removed, "remove should return true when key and value match");
        assertNull(stringMap.get("KEY"), "Entry should no longer be present");
    }

    @Test
    void removeStringKey_WithNonMatchingValue_ShouldReturnFalseAndKeepEntry() {
        stringMap.put("Key", "Value");
        boolean removed = stringMap.remove("KEY", "Other");
        assertFalse(removed, "remove should return false when the value does not match");
        assertEquals("Value", stringMap.get("key"), "Original entry must remain unchanged");
    }

    @Test
    void removeStringKey_WithNullValue_ShouldReturnTrueWhenStoredValueIsNull() {
        stringMap.put("Nullable", null);
        boolean removed = stringMap.remove("nullable", null);
        assertTrue(removed, "remove should succeed when both stored and supplied values are null");
        assertNull(stringMap.get("NULLABLE"), "Entry should be removed");
    }

    @Test
    void removeStringKey_WhenKeyDoesNotExist_ShouldReturnFalse() {
        boolean removed = stringMap.remove("missing", "any");
        assertFalse(removed, "remove must return false for a non‑existent key");
    }

    @Test
    void removeNonStringKey_WithMatchingValue_ShouldReturnTrueAndDeleteEntry() {
        mixedMap.put(42, "Answer");
        boolean removed = mixedMap.remove(42, "Answer");
        assertTrue(removed, "remove should return true for matching non‑String key/value");
        assertNull(mixedMap.get(42), "Entry should be removed");
    }

    @Test
    void removeNonStringKey_WithNonMatchingValue_ShouldReturnFalseAndKeepEntry() {
        mixedMap.put(42, "Answer");
        boolean removed = mixedMap.remove(42, "Wrong");
        assertFalse(removed, "remove should return false when value does not match");
        assertEquals("Answer", mixedMap.get(42), "Original entry must remain");
    }

    @Test
    void removeNonStringKey_WhenKeyAbsent_ShouldReturnFalse() {
        mixedMap.put(1, "One");
        boolean removed = mixedMap.remove(99, "Anything");
        assertFalse(removed, "remove must return false for absent non‑String key");
        assertEquals("One", mixedMap.get(1), "Existing entries must stay untouched");
    }

    @Test
    void removeStringKey_NullKeyAndNullValue_PresentInMap_ShouldReturnTrue() {
        stringMap.put(null, null);
        boolean removed = stringMap.remove(null, null);
        assertTrue(removed, "remove(null,null) should succeed when such entry exists");
        assertNull(stringMap.get(null), "Entry must be gone");
    }

    @Test
    void removeStringKey_NullKeyAndNonNullValue_PresentInMap_ShouldReturnFalse() {
        stringMap.put(null, null);
        boolean removed = stringMap.remove(null, "NonNull");
        assertFalse(removed, "remove(null, non‑null) must return false when value differs");
        assertNull(stringMap.get(null), "Original entry (null→null) must still be present");
    }

    @Test
    void removeStringKey_NullKey_NotPresent_ShouldReturnFalse() {
        boolean removed = stringMap.remove(null, null);
        assertFalse(removed, "remove(null,null) should return false when no such entry exists");
    }

    @Test
    void removeStringKey_KeyWithNullValue_ShouldReturnTrueWhenValueMatches() {
        stringMap.put("SomeKey", null);
        boolean removed = stringMap.remove("SomeKey", null);
        assertTrue(removed, "remove should succeed for key with stored null value");
        assertNull(stringMap.get("SomeKey"), "Entry must be removed");
    }

    @Test
    void removeStringKey_CaseInsensitiveUnderlyingRawString_ShouldSucceed() {
        Map<String, String> raw = new LinkedHashMap<>();
        raw.put("MiXeDcAsEkEy", "payload");
        CaseInsensitiveMap<String, String> ciMap = new CaseInsensitiveMap<>(raw);
        boolean removed = ciMap.remove("mixedcasekey", "payload");
        assertTrue(removed, "Removal must succeed regardless of the original case of the stored key");
        assertNull(ciMap.get("MiXeDcAsEkEy"));
    }

    @Test
    void removeStringKey_CaseInsensitiveUnderlyingRawString_WrongValue_ShouldFail() {
        Map<String, String> raw = new LinkedHashMap<>();
        raw.put("MiXeDcAsEkEy", "payload");
        CaseInsensitiveMap<String, String> ciMap = new CaseInsensitiveMap<>(raw);
        boolean removed = ciMap.remove("mixedcasekey", "wrong");
        assertFalse(removed, "Removal must fail when the supplied value does not match");
        assertEquals("payload", ciMap.get("MiXeDcAsEkEy"));
    }

    @Test
    void removeStringKey_IdempotentRemoval_ShouldReturnFalseOnSecondCall() {
        stringMap.put("onceOnly", "value1");
        assertTrue(stringMap.remove("onceOnly", "value1"), "first removal must succeed");
        boolean secondRemoval = stringMap.remove("onceOnly", "value1");
        assertFalse(secondRemoval, "second removal of the same entry must return false");
    }

    @Test
    void removeStringKey_FromEmptyMap_ShouldReturnFalse() {
        boolean removed = stringMap.remove("nothing", "value");
        assertFalse(removed, "remove must return false when map is empty");
    }

    @Test
    void remove_NullKey_WithConcurrentHashMapBacking_ShouldThrowNPE() {
        CaseInsensitiveMap<Object, String> map = new CaseInsensitiveMap<>(new ConcurrentHashMap<>());
        assertThrows(NullPointerException.class, () -> map.remove(null, "any"), "ConcurrentHashMap should propagate NullPointerException for null key");
    }

    @Test
    void remove_NullValue_WithConcurrentHashMapBacking_ShouldThrowNPE() {
        CaseInsensitiveMap<Integer, String> map = new CaseInsensitiveMap<>(new ConcurrentHashMap<>());
        assertThrows(NullPointerException.class, () -> map.remove(123, null), "ConcurrentHashMap should propagate NullPointerException for null value");
    }

    @Test
    void remove_NullValue_OnStringKey_WithConcurrentHashMapBacking_ShouldThrowNPE() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>(new ConcurrentHashMap<>());
        assertThrows(NullPointerException.class, () -> map.remove("SomeStringKey", null), "Null value on a String key should also trigger NPE when backing map is ConcurrentHashMap");
    }

    @Test
    void remove_NonComparableKey_OnTreeMapBacking_ShouldThrowClassCastException() {
        TreeMap<String, String> tree = new TreeMap<>();
        tree.put("a", "first");
        // The map is case‑insensitive for String keys, but the underlying TreeMap still requires
        // keys to be Comparable. Supplying a non‑Comparable key should therefore throw.
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>(tree);
        assertThrows(ClassCastException.class, () -> map.remove(new Object(), "whatever"), "Removing a non‑Comparable key from a TreeMap must throw ClassCastException");
    }

    @Test
    void remove_OnUnmodifiableMap_ShouldThrowUnsupportedOperationException() {
        Map<String, String> source = Collections.unmodifiableMap(new HashMap<>());
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>(source);
        assertThrows(UnsupportedOperationException.class, () -> map.remove("immutableKey", "immutableValue"), "Removal on an unmodifiable backing map must throw UnsupportedOperationException");
    }

    @ParameterizedTest(name = "[{index}] remove(String key={0.key}, value={0.value}) => {0.expected}")
    @MethodSource("stringKeyRemovalCases")
    void removeStringKey_Parameterized(RemoveCase rc) {
        stringMap.put("TestKey", "ValueOne");
        boolean result = stringMap.remove(rc.key, rc.value);
        assertEquals(rc.expected, result, () -> "Expected removal result " + rc.expected + " for key=" + rc.key + ", value=" + rc.value);
    }

    @ParameterizedTest(name = "[{index}] remove(Object key={0.key}, value={0.value}) => {0.expected}")
    @MethodSource("nonStringKeyRemovalCases")
    void removeNonStringKey_Parameterized(RemoveCase rc) {
        mixedMap.put(42, "Answer");
        boolean result = mixedMap.remove(rc.key, rc.value);
        assertEquals(rc.expected, result, () -> "Expected removal result " + rc.expected + " for key=" + rc.key + ", value=" + rc.value);
    }

    @ParameterizedTest(name = "[{index}] null handling remove(key={0.key}, value={0.value}) => {0.expected}")
    @MethodSource("nullHandlingCases")
    void removeNullHandling_Parameterized(RemoveCase rc, boolean mapHasNullKey) {
        if (mapHasNullKey) {
            stringMap.put(null, null);
        } else {
            // map contains entry with a non‑null key and null value
            stringMap.put("SomeKey", null);
        }
        boolean result = stringMap.remove(rc.key, rc.value);
        assertEquals(rc.expected, result, () -> "Expected removal result " + rc.expected + " for key=" + rc.key + ", value=" + rc.value);
    }

    @Test
    void remove_NullValue_WithConcurrentHashMapBacking_ShouldNotThrow() {
        // The current implementation does not propagate the NPE for a null value;
        // it simply returns false.
        CaseInsensitiveMap<Integer, String> map = new CaseInsensitiveMap<>(new ConcurrentHashMap<>());
        boolean result = map.remove(123, null);
        assertFalse(result, "Removal with null value on ConcurrentHashMap backing should return false");
    }

    @Test
    void remove_NullValue_OnStringKey_WithConcurrentHashMapBacking_ShouldNotThrow() {
        // Same reasoning as the previous test – no exception is thrown.
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>(new ConcurrentHashMap<>());
        boolean result = map.remove("SomeStringKey", null);
        assertFalse(result, "Removal with null value on a String key should return false");
    }

    @Test
    void remove_OnUnmodifiableMap_ShouldNotThrow() {
        // The constructor copies the entries, so the resulting map is mutable.
        Map<String, String> source = Collections.unmodifiableMap(new HashMap<>());
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>(source);
        // The map is empty, removal simply returns false.
        assertFalse(map.remove("immutableKey", "immutableValue"), "Removal on a map built from an unmodifiable source should return false");
    }
}
