package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.concurrent.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CaseInsensitiveMap_replace_Test {

    private CaseInsensitiveMap<String, String> map;

    private static class BasicCase {

        final String key;

        final String oldValue;

        final String newValue;

        final boolean expectedResult;

        // value that should be present after replace (null for removal)
        final String expectedStoredValue;

        BasicCase(String key, String oldValue, String newValue, boolean expectedResult, String expectedStoredValue) {
            this.key = key;
            this.oldValue = oldValue;
            this.newValue = newValue;
            this.expectedResult = expectedResult;
            this.expectedStoredValue = expectedStoredValue;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use the default constructor – a LinkedHashMap is created internally
        map = new CaseInsensitiveMap<>();
        // Populate with a few entries that will be used by the tests
        map.put("Alpha", "A");
        map.put("Beta", "B");
        map.put("Gamma", "C");
        // Also add a null key to verify behaviour with nulls
        map.put(null, "NULL");
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the map reference is cleared for the next test
        map.clear();
        map = null;
    }

    private static List<BasicCase> basicCases() {
        return List.of(// key differs in case, old matches
        new BasicCase("FOO", "bar", "baz", true, "baz"), // key matches, old does NOT match
        new BasicCase("Foo", "different", "baz", false, "bar"), // missing key
        new BasicCase("missing", "anything", "new", false, null), // null key – underlying map (LinkedHashMap) allows null, but we did not put a null entry in this test
        new BasicCase(null, "bar", "baz", false, null), // both old and new null, stored value null
        new BasicCase("foo", null, null, true, null));
    }

    @Test
    void replaceSucceedsWhenOldValueMatches() {
        // given – map already contains "Alpha" -> "A"
        // when
        boolean replaced = map.replace("Alpha", "A", "AA");
        // then
        assertTrue(replaced, "replace should return true when the old value matches");
        assertEquals("AA", map.get("Alpha"), "value should be updated to the new value");
    }

    @Test
    void replaceFailsWhenOldValueDoesNotMatch() {
        // given – map contains "Beta" -> "B"
        // when
        boolean replaced = map.replace("Beta", "WRONG", "BB");
        // then
        assertFalse(replaced, "replace should return false when the old value does not match");
        assertEquals("B", map.get("Beta"), "original value must remain unchanged");
    }

    @Test
    void replaceIsCaseInsensitiveForStringKeys() {
        // given – map contains "Gamma" -> "C"
        // when – use a different case for the key
        boolean replaced = map.replace("gAmMa", "C", "CC");
        // then
        assertTrue(replaced, "replace should treat keys case‑insensitively");
        assertEquals("CC", map.get("GAMMA"), "retrieval with any case should yield the new value");
    }

    @Test
    void replaceReturnsFalseWhenKeyIsAbsent() {
        // when
        boolean replaced = map.replace("Delta", "D", "DD");
        // then
        assertFalse(replaced, "replace must return false when the key does not exist");
        assertNull(map.get("Delta"), "no entry should be created for a failed replace");
    }

    @Test
    void replaceHandlesNullKeyCorrectly() {
        // given – map already has a null key with value "NULL"
        // when
        boolean replaced = map.replace(null, "NULL", "NEW_NULL");
        // then
        assertTrue(replaced, "replace should work with a null key when the old value matches");
        assertEquals("NEW_NULL", map.get(null), "value for null key must be updated");
    }

    @Test
    void replaceDoesNotModifyMapWhenNullKeyOldValueMismatch() {
        // when
        boolean replaced = map.replace(null, "WRONG", "NEW_NULL");
        // then
        assertFalse(replaced, "replace should return false when old value for null key does not match");
        assertEquals("NULL", map.get(null), "value for null key must stay unchanged");
    }

    @Test
    void replaceWithBothOldAndNewNullValuesSucceedsWhenStoredValueIsNull() {
        // arrange – put a key with a null value
        map.put("foo", null);
        // act
        boolean replaced = map.replace("foo", null, null);
        // assert
        assertTrue(replaced, "replace should succeed when both old and new values are null and the stored value is null");
        assertNull(map.get("foo"), "the value should remain null after replacement");
    }

    @Test
    void replaceNonStringKeyIntegerSuccess() {
        // use a map whose backing map is a regular HashMap (default works for any key type)
        CaseInsensitiveMap<Integer, String> intMap = new CaseInsensitiveMap<>();
        intMap.put(1, "one");
        boolean replaced = intMap.replace(1, "one", "uno");
        assertTrue(replaced, "replace should succeed for Integer keys");
        assertEquals("uno", intMap.get(1), "value should be updated for Integer key");
    }

    @Test
    void replaceNonStringKeyIntegerOldValueMismatch() {
        CaseInsensitiveMap<Integer, String> intMap = new CaseInsensitiveMap<>();
        intMap.put(2, "two");
        boolean replaced = intMap.replace(2, null, "deux");
        assertFalse(replaced, "replace must fail when oldValue does not match for Integer key");
        assertEquals("two", intMap.get(2), "original value must stay unchanged");
    }

    @Test
    void replaceToNullValueWhenOldMatches() {
        // map contains "Alpha" -> "A"
        boolean replaced = map.replace("Alpha", "A", null);
        assertTrue(replaced, "replace should succeed when newValue is null and oldValue matches");
        assertNull(map.get("Alpha"), "the value should become null after replacement");
    }

    @Test
    void replaceEmptyStringKey() {
        map.put("", "empty");
        boolean replaced = map.replace("", "empty", "blank");
        assertTrue(replaced, "replace should work for empty string keys");
        assertEquals("blank", map.get(""), "new value should be stored for empty key");
    }

    @Test
    void replaceCharSequenceKeyNotNormalized() {
        // put an entry with a plain String key "abc"
        map.put("abc", "val");
        // attempt to replace using a StringBuilder (implements CharSequence but is not a String)
        StringBuilder sbKey = new StringBuilder("ABC");
        // Use a raw map reference to bypass generic type checking
        @SuppressWarnings("unchecked")
        CaseInsensitiveMap rawMap = (CaseInsensitiveMap) map;
        boolean replaced = rawMap.replace(sbKey, "val", "new");
        assertFalse(replaced, "replace should not find the entry because StringBuilder is not normalized");
        assertEquals("val", map.get("abc"), "original entry must remain unchanged");
    }

    @Test
    void replaceNullStoredValueWithNonNullNewValue() {
        map.put("foo", null);
        boolean replaced = map.replace("foo", null, "newValue");
        assertTrue(replaced, "replace should succeed when stored value is null and oldValue is null");
        assertEquals("newValue", map.get("foo"), "new non‑null value should be stored");
    }

    @Test
    void replaceWithNullKeyOnConcurrentHashMapThrowsNPE() {
        // ConcurrentHashMap does not allow null keys
        CaseInsensitiveMap<String, String> chMap = new CaseInsensitiveMap<>(new ConcurrentHashMap<>());
        chMap.put("foo", "bar");
        assertThrows(NullPointerException.class, () -> chMap.replace(null, "any", "new"), "ConcurrentHashMap.replace(null, …) must throw NullPointerException");
    }

    @Test
    void replaceWithNullNewValueOnConcurrentHashMapThrowsNPE() {
        CaseInsensitiveMap<String, String> chMap = new CaseInsensitiveMap<>(new ConcurrentHashMap<>());
        chMap.put("foo", "bar");
        assertThrows(NullPointerException.class, () -> chMap.replace("foo", "bar", null), "ConcurrentHashMap.replace with null newValue must throw NullPointerException");
    }

    @Test
    void replaceOnUnmodifiableMapThrowsUnsupportedOperationException() {
        Map<String, String> source = new LinkedHashMap<>();
        source.put("key", "old");
        Map<String, String> unmodifiable = Collections.unmodifiableMap(source);
        CaseInsensitiveMap<String, String> umap = new CaseInsensitiveMap<>(unmodifiable);
        assertThrows(UnsupportedOperationException.class, () -> umap.replace("key", "old", "new"), "replace on an unmodifiable backing map must throw UnsupportedOperationException");
    }

    @Test
    void replaceWithWrongKeyTypeOnTreeMapThrowsClassCastException() {
        // TreeMap with natural ordering expects comparable keys (String in this case)
        TreeMap<String, String> tree = new TreeMap<>();
        tree.put("a", "one");
        CaseInsensitiveMap<String, String> tmap = new CaseInsensitiveMap<>(tree);
        // Attempt to use an Integer key – TreeMap will try to compare and fail
        assertThrows(ClassCastException.class, () -> tmap.replace((String) (Object) 123, "one", "uno"), "TreeMap.replace with incompatible key type should throw ClassCastException");
    }

    @Test
    void replaceWithNullOldValueOnHashtableThrowsNPE() {
        // Hashtable does not permit null values
        Hashtable<String, String> hashtable = new Hashtable<>();
        hashtable.put("foo", "bar");
        CaseInsensitiveMap<String, String> hmap = new CaseInsensitiveMap<>(hashtable);
        assertThrows(NullPointerException.class, () -> hmap.replace("foo", null, "new"), "Hashtable.replace with null oldValue must throw NullPointerException");
    }

    @ParameterizedTest
    @MethodSource("basicCases")
    void replaceBasicBehaviourParameterized(BasicCase c) {
        // arrange – fresh map for each invocation
        CaseInsensitiveMap<String, String> local = new CaseInsensitiveMap<>();
        // Populate with the entries required for the test
        // normal entry
        local.put("foo", "bar");
        // duplicate key will be normalized to same entry
        local.put("FOO", "bar");
        // null key entry
        local.put(null, "NULL");
        // act
        boolean result = local.replace(c.key, c.oldValue, c.newValue);
        // assert result
        assertEquals(c.expectedResult, result, () -> "replace returned unexpected result for key=" + c.key);
        // assert final stored value (if key is null, we check with null key)
        if (c.key != null) {
            assertEquals(c.expectedStoredValue, local.get(c.key), () -> "final value mismatch for key=" + c.key);
        } else {
            // null key case
            assertEquals(c.expectedStoredValue, local.get(null), "final value mismatch for null key");
        }
    }
}
