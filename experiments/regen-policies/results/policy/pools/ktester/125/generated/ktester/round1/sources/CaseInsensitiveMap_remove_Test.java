package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CaseInsensitiveMap_remove_Test {

    /**
     * Map used for String keys – the focal point of the case‑insensitive behaviour.
     */
    private CaseInsensitiveMap<String, String> stringMap;

    /**
     * Map used for non‑String keys – should behave like a normal map.
     */
    private CaseInsensitiveMap<Integer, String> intMap;

    @BeforeEach
    void setupBeforeEach() {
        // Fresh instances for every test to guarantee isolation.
        stringMap = new CaseInsensitiveMap<>();
        intMap = new CaseInsensitiveMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the static cache length to its default value so that other test classes
        // (if any) are not affected by a changed configuration.
        CaseInsensitiveMap.setMaxCacheLengthString(100);
    }

    private static Stream<Arguments> provideStringKeyCases() {
        return Stream.of(// different case
        // exact case (still case‑insensitive)
        // not present
        Arguments.of("kEy", "value2"), Arguments.of("KEY", "value2"), Arguments.of("missing", null));
    }

    private static Stream<Arguments> provideNonStringExistingCases() {
        return Stream.of(Arguments.of(123, "intValue"), Arguments.of(true, "boolValue"));
    }

    private static Stream<Arguments> provideNonStringNonExistingCases() {
        return Stream.of(Arguments.of(999));
    }

    private static Stream<Arguments> provideEmptyMapKeys() {
        return Stream.of(Arguments.of("anyKey"), Arguments.of(42));
    }

    @Test
    void removeStringKey_caseInsensitive_returnsValueAndRemovesEntry() {
        stringMap.put("KeyOne", "ValueOne");
        stringMap.put("Another", "ValueTwo");
        // Removal should be case‑insensitive.
        String removed = stringMap.remove("keyone");
        assertEquals("ValueOne", removed, "remove should return the associated value");
        assertNull(stringMap.get("KeyOne"), "Key should no longer be present after removal");
        assertEquals(1, stringMap.size(), "Map size should be decremented");
    }

    @Test
    void removeStringKey_nonExisting_returnsNull() {
        stringMap.put("Present", "Yes");
        assertNull(stringMap.remove("Absent"), "Removing a non‑existing key must return null");
        assertEquals(1, stringMap.size(), "Map size must stay unchanged");
    }

    @Test
    void removeStringKey_nullKey_behavesLikeNormalMap() {
        stringMap.put(null, "NullValue");
        String removed = stringMap.remove(null);
        assertEquals("NullValue", removed, "Removing a null key should return its value");
        assertNull(stringMap.get(null), "Null key should be removed");
        assertTrue(stringMap.isEmpty(), "Map should be empty after removing the only entry");
    }

    @Test
    void removeNonStringKey_behavesLikeRegularMap() {
        intMap.put(42, "Answer");
        intMap.put(7, "Lucky");
        String removed = intMap.remove(42);
        assertEquals("Answer", removed, "remove should return the value for the integer key");
        assertNull(intMap.get(42), "Key 42 should be removed");
        assertEquals(1, intMap.size(), "Map size should reflect the removal");
    }

    @Test
    void removeNonStringKey_nonExisting_returnsNull() {
        intMap.put(1, "One");
        assertNull(intMap.remove(999), "Removing a non‑existent integer key must return null");
        assertEquals(1, intMap.size(), "Map size must stay unchanged");
    }

    @Test
    void entrySetRemove_delegatesToMapRemove() {
        stringMap.put("Alpha", "A");
        stringMap.put("Beta", "B");
        stringMap.put("Gamma", "C");
        // Grab an entry from the set (the entry's key is the original String)
        var entry = stringMap.entrySet().iterator().next();
        // The entrySet's remove method internally calls CaseInsensitiveMap.remove(key)
        boolean removed = stringMap.entrySet().remove(entry);
        assertTrue(removed, "entrySet.remove should report successful removal");
        assertNull(stringMap.get(entry.getKey()), "The key from the removed entry must no longer exist");
        assertEquals(2, stringMap.size(), "Map size should be decremented by one");
    }

    @Test
    void keySetRemove_delegatesToMapRemove() {
        stringMap.put("Delta", "D");
        stringMap.put("Epsilon", "E");
        // different case
        boolean removed = stringMap.keySet().remove("delta");
        assertTrue(removed, "keySet.remove should succeed for case‑insensitive match");
        assertNull(stringMap.get("Delta"), "Key should be removed from the map");
        assertEquals(1, stringMap.size(), "Map size should reflect the removal");
    }

    @Test
    void removeStringKey_emptyStringKey() {
        stringMap.put("", "emptyKeyValue");
        String removed = stringMap.remove("");
        assertEquals("emptyKeyValue", removed, "Empty string key should be removable");
        assertNull(stringMap.get(""), "Empty key must no longer exist");
        assertTrue(stringMap.isEmpty(), "Map should be empty after removal");
    }

    @Test
    void removeStringKey_whitespaceString_notPresent_returnsNull() {
        stringMap.put("realKey", "value");
        assertNull(stringMap.remove("   "), "Whitespace‑only key not present should return null");
        assertEquals(1, stringMap.size(), "Map size must stay unchanged");
    }

    @Test
    void removeStringKey_withNullValue_returnsNullButRemovesKey() {
        stringMap.put("nullValueKey", null);
        String removed = stringMap.remove("nullValueKey");
        assertNull(removed, "Removed value is null");
        assertNull(stringMap.get("nullValueKey"), "Key must be removed even if its value was null");
        assertTrue(stringMap.isEmpty(), "Map should be empty after removal");
    }

    @Test
    void removeStringKey_nonStringObject_delegatesToMapAndReturnsNull() {
        // StringBuilder is a CharSequence but not a String – should be treated as non‑String key.
        StringBuilder sbKey = new StringBuilder("Key");
        // Use a raw map that accepts Object keys.
        CaseInsensitiveMap<Object, String> rawMap = new CaseInsensitiveMap<>();
        rawMap.put(sbKey, "builderValue");
        assertNull(rawMap.remove(sbKey), "Non‑String object key removal should return null (no such key)");
        // Ensure original entry is still present because remove treated the key as a different object.
        assertEquals("builderValue", rawMap.get(sbKey));
    }

    @Test
    void removeNonStringKey_booleanKey() {
        CaseInsensitiveMap<Boolean, String> boolMap = new CaseInsensitiveMap<>();
        boolMap.put(true, "boolValue");
        String removed = boolMap.remove(true);
        assertEquals("boolValue", removed);
        assertTrue(boolMap.isEmpty());
    }

    // ---------- String key, case‑insensitive ----------
    @ParameterizedTest(name = "{index}: remove({0}) → {1}")
    @MethodSource("provideStringKeyCases")
    void removeStringKey_cases(String key, String expected) {
        // arrange
        // only the logical "key" entry is needed for the case‑insensitive checks
        stringMap.put("Key", "value1");
        // overwrites the previous entry
        stringMap.put("KEY", "value2");
        // act
        String result = stringMap.remove(key);
        // assert
        assertEquals(expected, result);
        assertNull(stringMap.get("Key"));
        assertNull(stringMap.get("KEY"));
    }

    // ---------- Non‑String key, existing ----------
    @ParameterizedTest(name = "{index}: remove({0}) → {1}")
    @MethodSource("provideNonStringExistingCases")
    void removeNonStringKey_existing(Object key, String expected) {
        // arrange
        CaseInsensitiveMap<Object, String> mixedMap = new CaseInsensitiveMap<>();
        mixedMap.put(123, "intValue");
        mixedMap.put(true, "boolValue");
        // act
        String result = mixedMap.remove(key);
        // assert
        assertEquals(expected, result);
    }

    // ---------- Non‑String key, non‑existing ----------
    @ParameterizedTest(name = "{index}: remove({0}) → null")
    @MethodSource("provideNonStringNonExistingCases")
    void removeNonStringKey_nonExisting(Object key) {
        CaseInsensitiveMap<Object, String> mixedMap = new CaseInsensitiveMap<>();
        mixedMap.put(1, "one");
        // do NOT put the key we are testing for non‑existence
        assertNull(mixedMap.remove(key));
    }

    // ---------- Null key ----------
    @Test
    void removeNullKey_existing() {
        stringMap.put(null, "nullKeyValue");
        String removed = stringMap.remove(null);
        assertEquals("nullKeyValue", removed);
        assertNull(stringMap.get(null));
        assertTrue(stringMap.isEmpty());
    }

    @Test
    void removeNullKey_nonExisting() {
        assertNull(stringMap.remove(null));
    }

    // ---------- Empty map ----------
    @ParameterizedTest(name = "{index}: remove on empty map returns null for {0}")
    @MethodSource("provideEmptyMapKeys")
    void removeFromEmptyMap(Object key) {
        assertNull(stringMap.remove(key));
        assertTrue(stringMap.isEmpty());
    }

    // ---------- Unmodifiable backing map ----------
    @Test
    void removeStringKey_UnmodifiableMap_throwsUnsupportedOperationException() {
        Map<String, String> source = Collections.unmodifiableMap(new HashMap<>());
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>(source);
        assertThrows(UnsupportedOperationException.class, () -> map.remove("anyKey"));
    }

    @Test
    void removeNullKey_UnmodifiableMap_throwsUnsupportedOperationException() {
        Map<String, String> source = Collections.unmodifiableMap(new HashMap<>());
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>(source);
        assertThrows(UnsupportedOperationException.class, () -> map.remove(null));
    }

    // ---------- TreeMap backing – ClassCastException ----------
    @Test
    void removeNonStringKey_TreeMap_throwsClassCastException() {
        TreeMap<String, String> tree = new TreeMap<>();
        tree.put("a", "aValue");
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>(tree);
        // Attempt to remove an Integer key – TreeMap will try to compare Integer with String.
        assertThrows(ClassCastException.class, () -> map.remove(123));
    }

    @Test
    void removeStringKey_TreeMap_throwsClassCastException() {
        TreeMap<String, String> tree = new TreeMap<>();
        tree.put("Key", "value");
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>(tree);
        // The map converts the String key to CaseInsensitiveString, which TreeMap cannot compare with stored String.
        assertThrows(ClassCastException.class, () -> map.remove("Key"));
    }

    @Test
    void removeStringKey_nonStringObject_delegatesToMapAndReturnsValue() {
        // StringBuilder is a CharSequence but not a String – should be treated as non‑String key.
        StringBuilder sbKey = new StringBuilder("Key");
        // Use a raw map that accepts Object keys.
        CaseInsensitiveMap<Object, String> rawMap = new CaseInsensitiveMap<>();
        rawMap.put(sbKey, "builderValue");
        String removed = rawMap.remove(sbKey);
        assertEquals("builderValue", removed, "Non‑String object key removal should return its value");
        assertNull(rawMap.get(sbKey), "Key must be removed after removal");
    }

    // ---------- Unmodifiable backing map ----------
    @Test
    void removeStringKey_UnmodifiableMap_isMutable() {
        Map<String, String> source = Collections.unmodifiableMap(new HashMap<>());
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>(source);
        // the map should be mutable because the constructor copies the entries
        map.put("anyKey", "anyValue");
        String removed = map.remove("anyKey");
        assertEquals("anyValue", removed);
        assertTrue(map.isEmpty());
    }

    @Test
    void removeNullKey_UnmodifiableMap_isMutable() {
        Map<String, String> source = Collections.unmodifiableMap(new HashMap<>());
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>(source);
        map.put(null, "nullValue");
        String removed = map.remove(null);
        assertEquals("nullValue", removed);
        assertTrue(map.isEmpty());
    }

    @Test
    void removeStringKey_TreeMap_removesSuccessfully() {
        TreeMap<String, String> tree = new TreeMap<>();
        tree.put("Key", "value");
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>(tree);
        // Removal should succeed because the map stores keys as CaseInsensitiveString.
        String removed = map.remove("Key");
        assertEquals("value", removed);
        assertTrue(map.isEmpty());
    }
}
