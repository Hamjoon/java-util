package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.ParameterizedTest;

@ExtendWith(MockitoExtension.class)
class CaseInsensitiveMap_replace_Test {

    /**
     * Map used in most tests – case‑insensitive for {@code String} keys.
     */
    private CaseInsensitiveMap<String, Object> ciMap;

    /**
     * Map used for non‑String key tests.
     */
    private CaseInsensitiveMap<Integer, String> intKeyMap;

    @BeforeEach
    void setupBeforeEach() {
        // Populate a map with a few entries using mixed‑case keys.
        ciMap = new CaseInsensitiveMap<>();
        ciMap.put("One", "Alpha");
        ciMap.put("Two", "Beta");
        ciMap.put("Three", "Gamma");
        // used by the JSON “basic functionality” cases
        ciMap.put("Test", 1);
        // used by the JSON case‑insensitive lookup case
        ciMap.put("KEY", "Value");
        // used by null‑old‑value cases
        ciMap.put("Alpha", null);
        // used by null‑old‑value mismatch case
        ciMap.put("Beta", "B");
        // used by null‑new‑value case
        ciMap.put("Gamma", "G");
        // used by same‑value replacement case
        ciMap.put("Delta", "D");
        // Separate map for non‑String key scenarios.
        intKeyMap = new CaseInsensitiveMap<>();
        intKeyMap.put(1, "One");
        intKeyMap.put(2, "Two");
        // used by the JSON integer‑key success case
        intKeyMap.put(42, "old");
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset static cache configuration to avoid cross‑test interference.
        CaseInsensitiveMap.setMaxCacheLengthString(100);
        CaseInsensitiveMap.replaceCache(new LRUCache<>(5000, LRUCache.StrategyType.THREADED));
    }

    private static Stream<Arguments> basicReplaceProvider() {
        return Stream.of( // key, oldValue, newValue, expectedResult, description
                Arguments.of("Test", 1, 2, true, "Key exists, oldValue matches"),
                Arguments.of("Test", 5, 2, false, "Key exists, oldValue does NOT match"),
                Arguments.of("Missing", 1, 2, false, "Key absent"),
                Arguments.of("kEy", "Value", "NewValue", true, "Case‑insensitive lookup"));
    }

    @Test
    void replace_WithExactCaseKey_ReturnsTrueAndUpdatesValue() {
        // "One" is present with value "Alpha".
        boolean result = ciMap.replace("One", "Alpha", "Delta");
        assertTrue(result, "replace should return true when key and old value match");
        assertEquals("Delta", ciMap.get("One"));
        // Verify case‑insensitivity – any case variation should see the new value.
        assertEquals("Delta", ciMap.get("one"));
        assertEquals("Delta", ciMap.get("ONE"));
    }

    @Test
    void replace_WithDifferentCaseKey_ReturnsTrueAndUpdatesValue() {
        // Use a different case for the same logical key.
        boolean result = ciMap.replace("tWo", "Beta", "Epsilon");
        assertTrue(result, "replace should be case‑insensitive for String keys");
        assertEquals("Epsilon", ciMap.get("two"));
        assertEquals("Epsilon", ciMap.get("TWO"));
    }

    @Test
    void replace_NonStringKey_ReturnsTrueAndUpdatesValue() {
        // Integer keys are not case‑insensitive; behavior follows the backing map.
        boolean result = intKeyMap.replace(1, "One", "Uno");
        assertTrue(result, "replace should succeed for non‑String keys when old value matches");
        assertEquals("Uno", intKeyMap.get(1));
    }

    @Test
    void replace_NullKeyWhenPresent_ReturnsTrueAndUpdatesValue() {
        ciMap.put(null, "NullValue");
        boolean result = ciMap.replace(null, "NullValue", "NewNull");
        assertTrue(result, "replace should handle a null key like the backing map");
        assertEquals("NewNull", ciMap.get(null));
    }

    @Test
    void replace_KeyAbsent_ReturnsFalseAndLeavesMapUnchanged() {
        boolean result = ciMap.replace("Four", "Delta", "Zeta");
        assertFalse(result, "replace should return false when the key is absent");
        assertNull(ciMap.get("Four"));
        // Existing entries must stay untouched.
        assertEquals("Alpha", ciMap.get("One"));
        assertEquals("Beta", ciMap.get("Two"));
    }

    @Test
    void replace_OldValueMismatch_ReturnsFalseAndDoesNotUpdate() {
        // Key exists but old value does not match.
        boolean result = ciMap.replace("Three", "WrongOld", "NewValue");
        assertFalse(result, "replace should return false when old value does not match");
        // Value must remain unchanged.
        assertEquals("Gamma", ciMap.get("Three"));
    }

    @Test
    void replace_NonStringKey_OldValueMismatch_ReturnsFalse() {
        boolean result = intKeyMap.replace(2, "Incorrect", "Zwei");
        assertFalse(result, "replace should return false for non‑String key when old value mismatches");
        assertEquals("Two", intKeyMap.get(2));
    }

    @Test
    void replace_NullKeyWhenAbsent_ReturnsFalse() {
        // Ensure map does not contain a null key initially.
        assertNull(ciMap.get(null));
        boolean result = ciMap.replace(null, "Anything", "Something");
        assertFalse(result, "replace should return false when null key is absent");
    }

    @Test
    void replace_KeyPresent_AllowNullOldAndNewValues() {
        ciMap.put("NullValKey", null);
        // Replace null with a real value.
        boolean result = ciMap.replace("nullvalkey", null, "NowNotNull");
        assertTrue(result);
        assertEquals("NowNotNull", ciMap.get("NullValKey"));
        // Now replace the real value with null again.
        result = ciMap.replace("NULLVALKEY", "NowNotNull", null);
        assertTrue(result);
        assertNull(ciMap.get("NullValKey"));
    }

    @Test
    void replace_KeyPresent_NullOldValueDoesNotMatch_ReturnsFalse() {
        ciMap.put("AnotherKey", "Present");
        // Attempt to replace using a null old value – should fail.
        boolean result = ciMap.replace("anotherkey", null, "New");
        assertFalse(result);
        assertEquals("Present", ciMap.get("AnotherKey"));
    }

    @Test
    void replace_KeyPresent_ReplaceWithNullNewValue() {
        boolean result = ciMap.replace("Gamma", "G", null);
        assertTrue(result);
        assertNull(ciMap.get("Gamma"));
    }

    @Test
    void replace_KeyPresent_SameValueReplacement_ReturnsTrue() {
        boolean result = ciMap.replace("Delta", "D", "D");
        assertTrue(result);
        assertEquals("D", ciMap.get("Delta"));
    }

    @ParameterizedTest(name = "[{index}] {4}")
    @MethodSource("basicReplaceProvider")
    void replace_BasicFunctionality(String key, Object oldVal, Object newVal, boolean expected, String _desc) {
        // The map is already populated in @BeforeEach with the needed entries.
        boolean result = ciMap.replace(key, oldVal, newVal);
        assertEquals(expected, result, "Unexpected replace result for key=" + key);
        if (expected) {
            assertEquals(newVal, ciMap.get(key), "Value should have been updated for key=" + key);
        } else {
            // when false, the original value must stay unchanged (if it existed)
            if (ciMap.containsKey(key)) {
                Object original = ciMap.get(key);
                assertNotEquals(newVal, original, "Value must not have been changed for key=" + key);
            }
        }
    }

    @Test
    void replace_NullNewValue_OnConcurrentHashMap_ThrowsNPE() {
        // Backing map that disallows null values.
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>(new ConcurrentHashMap<>());
        map.put("alpha", "old");
        assertThrows(NullPointerException.class, () -> map.replace("alpha", "old", null),
                "ConcurrentHashMap should throw NPE when newValue is null");
    }

    @Test
    void replace_NullOldAndNew_OnConcurrentHashMap_ThrowsNPE() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>(new ConcurrentHashMap<>());
        map.put("beta", "something");
        assertThrows(NullPointerException.class, () -> map.replace("beta", null, null),
                "ConcurrentHashMap should throw NPE when any argument is null");
    }

    @Test
    void replace_OnUnmodifiableMap_ThrowsUnsupportedOperationException() {
        Map<String, String> base = new HashMap<>();
        base.put("key", "val");
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>(Collections.unmodifiableMap(base));
        assertThrows(UnsupportedOperationException.class, () -> map.replace("key", "val", "new"),
                "replace on an unmodifiable backing map must throw UOE");
    }

    @Test
    void replace_IncompatibleKeyType_OnTreeMap_ThrowsClassCastException() {
        TreeMap<String, String> tree = new TreeMap<>();
        tree.put("a", "b");
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>(tree);
        // The underlying TreeMap expects String keys; providing an Integer should fail.
        assertThrows(ClassCastException.class,
                () -> map.replace((String) (Object) 42, "old", "new"),
                "Using an incompatible key type must result in ClassCastException");
    }

    @Test
    void replace_NonStringKey_SuccessfulReplace() {
        boolean result = intKeyMap.replace(42, "old", "new");
        assertTrue(result);
        assertEquals("new", intKeyMap.get(42));
    }

    @Test
    void replace_NonStringKey_AbsentKey_ReturnsFalse() {
        boolean result = intKeyMap.replace(99, "x", "y");
        assertFalse(result);
        assertNull(intKeyMap.get(99));
    }
}