package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.concurrent.*;

@ExtendWith(MockitoExtension.class)
class CaseInsensitiveMap_remove_2_Test {

    /**
     * Map used in most test cases – case‑insensitive for {@link String} keys.
     */
    private CaseInsensitiveMap<String, String> stringMap;

    /**
     * Map used to verify behaviour with non‑String keys.
     */
    private CaseInsensitiveMap<Object, String> mixedMap;

    private static class BasicCase {

        final Object key;

        final Object value;

        final boolean expectedResult;

        final String description;

        BasicCase(Object key, Object value, boolean expectedResult, String description) {
            this.key = key;
            this.value = value;
            this.expectedResult = expectedResult;
            this.description = description;
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // Ensure the global cache is in a known state for all tests.
        CaseInsensitiveMap.setMaxCacheLengthString(100);
        CaseInsensitiveMap.replaceCache(new LRUCache<>(5000, LRUCache.StrategyType.THREADED));
    }

    @BeforeEach
    void setupBeforeEach() {
        // Populate a map with a few entries that differ only by case.
        stringMap = new CaseInsensitiveMap<>();
        stringMap.put("One", "Two");
        stringMap.put("Three", "Four");
        stringMap.put("Five", "Six");
        // null key
        stringMap.put(null, "NullValue");
        // null value
        stringMap.put("NullValueKey", null);
        // Populate a map that contains non‑String keys.
        mixedMap = new CaseInsensitiveMap<>();
        mixedMap.put(1, "One");
        mixedMap.put(2, "Two");
        mixedMap.put("A", "Alpha");
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset static configuration after each test to avoid cross‑test contamination.
        CaseInsensitiveMap.setMaxCacheLengthString(100);
        CaseInsensitiveMap.replaceCache(new LRUCache<>(5000, LRUCache.StrategyType.THREADED));
    }

    private static List<BasicCase> basicCases() {
        return List.of(// key exists case‑insensitively and value matches
        new BasicCase("TeStKey", 123, true, "Key exists (case‑insensitive) and value matches – should succeed"), // key exists but value differs
        new BasicCase("testkey", 999, false, "Key exists but supplied value differs – should fail"), // missing key
        new BasicCase("missingKey", 123, false, "Key does not exist – should fail"), // both key and value null, map has no null key
        new BasicCase(null, null, false, "Both key/value null with no null entry – should fail"), // key exists, stored value non‑null, supplied null
        new BasicCase("TeStKey", null, false, "Key exists but supplied null value does not match stored non‑null – should fail"));
    }

    @Test
    void removeStringKeyCaseInsensitiveSuccess() {
        // Act
        boolean removed = stringMap.remove("ONE", "Two");
        // Assert
        assertTrue(removed, "remove should return true when key (case‑insensitive) and value match");
        assertNull(stringMap.get("One"), "Entry should no longer be present after successful removal");
        assertEquals(4, stringMap.size(), "Map size should decrease by one after successful removal");
    }

    @Test
    void removeNonStringKeySuccess() {
        // Act
        boolean removed = mixedMap.remove(1, "One");
        // Assert
        assertTrue(removed, "remove should succeed for non‑String keys when value matches");
        assertNull(mixedMap.get(1), "Key 1 should be removed");
        assertEquals(2, mixedMap.size(), "Map size should reflect the removal of the integer key");
    }

    @Test
    void removeNullKeySuccess() {
        // Act
        boolean removed = stringMap.remove(null, "NullValue");
        // Assert
        assertTrue(removed, "remove should succeed for a null key when value matches");
        assertNull(stringMap.get(null), "Null key should be removed");
        assertEquals(4, stringMap.size(), "Map size should reflect removal of the null key");
    }

    @Test
    void removeNullValueSuccess() {
        // Act
        boolean removed = stringMap.remove("NullValueKey", null);
        // Assert
        assertTrue(removed, "remove should succeed when the stored value is null");
        assertNull(stringMap.get("NullValueKey"), "Entry with null value should be removed");
        assertEquals(4, stringMap.size(), "Map size should reflect removal of the entry with a null value");
    }

    @Test
    void removeStringKeyWrongValueFails() {
        // Act
        boolean removed = stringMap.remove("ONE", "WrongValue");
        // Assert
        assertFalse(removed, "remove should return false when the value does not match");
        assertEquals("Two", stringMap.get("One"), "Original entry must remain unchanged when removal fails");
        assertEquals(5, stringMap.size(), "Map size must stay the same after a failed removal");
    }

    @Test
    void removeNonStringKeyWrongValueFails() {
        // Act
        boolean removed = mixedMap.remove(2, "Incorrect");
        // Assert
        assertFalse(removed, "remove should fail for non‑String key when value does not match");
        assertEquals("Two", mixedMap.get(2), "Entry must remain when removal fails due to mismatched value");
        assertEquals(3, mixedMap.size(), "Map size must stay unchanged after failed removal");
    }

    @Test
    void removeMissingKeyReturnsFalse() {
        // Act
        boolean removed = stringMap.remove("NonExistent", "Anything");
        // Assert
        assertFalse(removed, "remove should return false when the key is not present");
        assertEquals(5, stringMap.size(), "Map size must remain unchanged when attempting to remove a missing key");
    }

    @Test
    void removeNullKeyWrongValueFails() {
        // Act
        boolean removed = stringMap.remove(null, "Wrong");
        // Assert
        assertFalse(removed, "remove should fail for null key when the associated value does not match");
        assertEquals("NullValue", stringMap.get(null), "Existing null‑key entry must stay intact after failed removal");
        assertEquals(5, stringMap.size(), "Map size must stay unchanged after failed removal of null key");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("basicCases")
    void removeBasicFunctionality(BasicCase c) {
        // Arrange: a fresh map containing a single entry "TeStKey" -> 123
        CaseInsensitiveMap<String, Object> map = new CaseInsensitiveMap<>();
        map.put("TeStKey", 123);
        // Act
        boolean result = map.remove(c.key, c.value);
        // Assert
        assertEquals(c.expectedResult, result, c.description);
        if (c.expectedResult) {
            assertNull(map.get("TeStKey"), "Entry should have been removed");
            assertEquals(0, map.size(), "Map should be empty after successful removal");
        } else {
            assertEquals(123, map.get("TeStKey"), "Entry must remain unchanged");
            assertEquals(1, map.size(), "Map size must stay unchanged after failed removal");
        }
    }

    @Test
    void removeNullKeyWithNonNullValueWhenKeyAbsent() {
        // Map does NOT contain a null key (stringMap already has a null key, so create a fresh one)
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("A", "a");
        boolean removed = map.remove(null, "123");
        assertFalse(removed, "Removing with null key and non‑null value when key absent must return false");
        assertEquals(1, map.size(), "Map size must stay unchanged");
    }

    @Test
    void removeNullStoredValueMatchesSuppliedNull() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("NullValKey", null);
        boolean removed = map.remove("NullValKey", null);
        assertTrue(removed, "Removal should succeed when stored value is null and supplied value is null");
        assertNull(map.get("NullValKey"), "Entry must be gone");
        assertEquals(0, map.size(), "Map should be empty after removal");
    }

    @Test
    void removeNullStoredValueWithNonNullSuppliedValue() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("NullValKey", null);
        boolean removed = map.remove("NullValKey", "someValue");
        assertFalse(removed, "Removal must fail when stored value is null but supplied value is non‑null");
        assertNull(map.get("NullValKey"), "Entry should still be present with null value");
        assertEquals(1, map.size(), "Map size must stay unchanged");
    }

    @Test
    void removeNonStringKeyPresent() {
        CaseInsensitiveMap<Object, String> map = new CaseInsensitiveMap<>();
        map.put(42, "answer");
        boolean removed = map.remove(42, "answer");
        assertTrue(removed, "Removal of existing non‑String key with matching value must succeed");
        assertNull(map.get(42), "Key 42 should be gone");
        assertEquals(0, map.size());
    }

    @Test
    void removeNonStringKeyAbsent() {
        CaseInsensitiveMap<Object, String> map = new CaseInsensitiveMap<>();
        map.put(1, "one");
        boolean removed = map.remove(99, "missing");
        assertFalse(removed, "Removal must return false when non‑String key is absent");
        assertEquals(1, map.size(), "Map size must stay unchanged");
    }

    @Test
    void removeFromEmptyMapReturnsFalse() {
        CaseInsensitiveMap<String, String> empty = new CaseInsensitiveMap<>();
        boolean removed = empty.remove("anyKey", "anyValue");
        assertFalse(removed, "Removing from an empty map must return false");
        assertEquals(0, empty.size());
    }

    @Test
    void removeNullKeyOnHashtableThrowsNPE() {
        // Hashtable does not allow null keys
        Hashtable<String, String> ht = new Hashtable<>();
        ht.put("key", "value");
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>(ht);
        assertThrows(NullPointerException.class, () -> map.remove(null, "someValue"), "Hashtable should throw NPE for null key");
    }

    @Test
    void removeNullKeyOnTreeMapThrowsNPE() {
        // TreeMap (natural ordering) disallows null keys
        TreeMap<String, String> tm = new TreeMap<>();
        tm.put("a", "A");
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>(tm);
        assertThrows(NullPointerException.class, () -> map.remove(null, "any"), "TreeMap should throw NPE for null key");
    }

    @Test
    void removeNullKeyOnConcurrentHashMapThrowsNPE() {
        // ConcurrentHashMap disallows null keys
        ConcurrentHashMap<String, String> chm = new ConcurrentHashMap<>();
        chm.put("k", "v");
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>(chm);
        assertThrows(NullPointerException.class, () -> map.remove(null, "value"), "ConcurrentHashMap should throw NPE for null key");
    }

    @Test
    void removeNullValueOnConcurrentHashMapThrowsNPE() {
        // ConcurrentHashMap disallows null values
        ConcurrentHashMap<String, String> chm = new ConcurrentHashMap<>();
        chm.put("someKey", "someValue");
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>(chm);
        assertThrows(NullPointerException.class, () -> map.remove("someKey", null), "ConcurrentHashMap should throw NPE for null value");
    }

    @Test
    void removeIncompatibleKeyTypeOnTreeMapThrowsClassCastException() {
        // TreeMap expects keys that are mutually comparable (String in this case)
        TreeMap<String, String> tm = new TreeMap<>();
        tm.put("a", "A");
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>(tm);
        // The map's generic type is <String, String>, but we deliberately pass an Integer.
        // The underlying TreeMap will attempt to compare the Integer with existing String keys,
        // resulting in a ClassCastException.
        assertThrows(ClassCastException.class, () -> map.remove(123, "any"), "TreeMap should throw CCE when key type is incompatible");
    }

    @Test
    void removeOnUnmodifiableMapThrowsUnsupportedOperationException() {
        Map<String, String> base = new HashMap<>();
        base.put("key", "value");
        Map<String, String> unmodifiable = Collections.unmodifiableMap(base);
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>(unmodifiable);
        assertThrows(UnsupportedOperationException.class, () -> map.remove("key", "value"), "Unmodifiable map should throw UOE on remove");
    }
}
