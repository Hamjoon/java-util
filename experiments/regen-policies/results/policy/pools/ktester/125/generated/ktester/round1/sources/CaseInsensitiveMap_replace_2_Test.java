package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

class CaseInsensitiveMap_replace_2_Test {

    private CaseInsensitiveMap<String, String> stringMap;

    private CaseInsensitiveMap<Integer, String> intMap;

    @BeforeEach
    void setupBeforeEach() {
        // Map with String keys – default backing LinkedHashMap
        stringMap = new CaseInsensitiveMap<>();
        stringMap.put("Alpha", "A");
        stringMap.put("Beta", "B");
        stringMap.put("Gamma", "C");
        // Map with non‑String keys to verify normal Map behaviour
        intMap = new CaseInsensitiveMap<>();
        intMap.put(1, "One");
        intMap.put(2, "Two");
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the cache length to its default value so other tests are not affected
        CaseInsensitiveMap.setMaxCacheLengthString(100);
    }

    // Example of how a method source could look; not used in the current class.
    static Stream<Arguments> replaceScenarios() {
        return Stream.of(Arguments.of(new CaseInsensitiveMap<String, String>(), "key", "value", null));
    }

    @Test
    void replaceExistingStringKey_ShouldReturnOldValueAndUpdateEntry() {
        // Act
        // different case
        String previous = stringMap.replace("alpha", "NewA");
        // Assert
        assertEquals("A", previous, "replace should return the previous value");
        assertEquals("NewA", stringMap.get("ALPHA"), "value should be updated for any case variation");
        assertEquals("NewA", stringMap.get("Alpha"), "original case key should also reflect the new value");
    }

    @Test
    void replaceNonExistingStringKey_ShouldReturnNullAndLeaveMapUnchanged() {
        // Act
        String previous = stringMap.replace("Delta", "D");
        // Assert
        assertNull(previous, "replace should return null when the key is not present");
        assertNull(stringMap.get("Delta"), "map should not contain the new key after replace");
        // Existing entries must stay the same
        assertEquals("A", stringMap.get("Alpha"));
        assertEquals("B", stringMap.get("Beta"));
        assertEquals("C", stringMap.get("Gamma"));
    }

    @Test
    void replaceWithNonStringKey_ShouldBehaveLikeRegularMap() {
        // Act
        String previous = intMap.replace(1, "Uno");
        // Assert
        assertEquals("One", previous, "replace should return the previous value for non‑String keys");
        assertEquals("Uno", intMap.get(1), "value should be updated for the integer key");
        assertEquals("Two", intMap.get(2), "other entries must remain unchanged");
    }

    @Test
    void replaceNullKey_ShouldDelegateToBackingMapBehaviour() {
        // Arrange
        CaseInsensitiveMap<String, String> mapWithNull = new CaseInsensitiveMap<>();
        mapWithNull.put(null, "nullValue");
        mapWithNull.put("Key", "value");
        // Act
        String previous = mapWithNull.replace(null, "newNullValue");
        // Assert
        assertEquals("nullValue", previous, "replace should return the previous value for a null key");
        assertEquals("newNullValue", mapWithNull.get(null), "null key should now map to the new value");
        assertEquals("value", mapWithNull.get("key"), "other entries must stay intact");
    }

    @Test
    void replaceIsCaseInsensitiveEvenWhenKeyWasInsertedWithDifferentCase() {
        // Arrange
        stringMap.put("TeSt", "original");
        // Act
        String previous = stringMap.replace("test", "replaced");
        // Assert
        assertEquals("original", previous, "replace should find the entry regardless of case");
        assertEquals("replaced", stringMap.get("TEST"));
        assertEquals("replaced", stringMap.get("TeSt"));
    }

    @Test
    void replaceExistingKey_CaseInsensitive() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("test", "oldValue");
        String previous = map.replace("TeSt", "newValue");
        assertEquals("oldValue", previous);
        assertEquals("newValue", map.get("test"));
    }

    @Test
    void replaceNonExistentKey_ShouldReturnNull() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("alpha", "a");
        String previous = map.replace("missing", "any");
        assertNull(previous);
        assertFalse(map.containsKey("missing"));
        assertEquals("a", map.get("alpha"));
    }

    @Test
    void replaceWithNullKey_ShouldThrowNullPointerException() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("Key", "value");
        assertThrows(NullPointerException.class, () -> map.replace(null, "new"));
    }

    @Test
    void replaceWithNullValue_ShouldStoreNullAndReturnPrevious() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("Key", "present");
        String previous = map.replace("Key", null);
        assertEquals("present", previous);
        assertNull(map.get("key"));
    }

    @Test
    void replaceOnEmptyMap_ShouldReturnNull() {
        CaseInsensitiveMap<String, String> empty = new CaseInsensitiveMap<>();
        String previous = empty.replace("any", "val");
        assertNull(previous);
        assertFalse(empty.containsKey("any"));
    }

    @Test
    void replaceExistingKeyWithSameValue_ShouldReturnPreviousValue() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("example", "value");
        String previous = map.replace("ExAmPlE", "value");
        assertEquals("value", previous);
        assertEquals("value", map.get("example"));
    }

    @Test
    void replaceKeyWhoseCurrentValueIsNull_ShouldReturnNullAndUpdate() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("nullKey", null);
        String previous = map.replace("nullKey", "newValue");
        assertNull(previous);
        assertEquals("newValue", map.get("nullKey"));
    }

    @Test
    void replaceKeyBothOldAndNewValuesNull_ShouldReturnNullAndLeaveNull() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("nullKey", null);
        String previous = map.replace("nullKey", null);
        assertNull(previous);
        assertNull(map.get("nullKey"));
    }

    @Test
    void replaceEmptyStringKey_ShouldReturnOldAndUpdate() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("", "empty");
        String previous = map.replace("", "newEmpty");
        assertEquals("empty", previous);
        assertEquals("newEmpty", map.get(""));
    }

    @Test
    void replaceWhitespaceOnlyKey_ShouldReturnOldAndUpdate() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("   ", "space");
        String previous = map.replace("   ", "newSpace");
        assertEquals("space", previous);
        assertEquals("newSpace", map.get("   "));
    }

    @Test
    void replaceUnicodeKeyWithDifferentCase_ShouldReturnOld() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("café", "old");
        String previous = map.replace("CAFÉ", "new");
        assertEquals("old", previous);
        assertEquals("new", map.get("café"));
    }

    @Test
    void replaceDoesNotAffectOtherEntries() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("a", 1);
        map.put("b", 2);
        Integer previous = map.replace("A", 10);
        assertEquals(Integer.valueOf(1), previous);
        assertEquals(Integer.valueOf(10), map.get("a"));
        assertEquals(Integer.valueOf(2), map.get("b"));
    }

    @Test
    void replaceAfterPutIfAbsent() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.putIfAbsent("Key", "first");
        String previous = map.replace("key", "second");
        assertEquals("first", previous);
        assertEquals("second", map.get("KEY"));
    }

    @Test
    void replaceAfterRemoval_ShouldBehaveAsNonExistent() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("test", "old");
        map.remove("TEST");
        String previous = map.replace("TeSt", "newAfterRemove");
        assertNull(previous);
        assertFalse(map.containsKey("test"));
    }

    @Test
    void replaceNullValueOnConcurrentHashMap_ShouldThrowNullPointerException() {
        Map<String, String> backing = new ConcurrentHashMap<>();
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>(backing);
        map.put("Key", "value");
        assertThrows(NullPointerException.class, () -> map.replace("Key", null));
    }

    @Test
    void replaceNullValueOnHashtable_ShouldThrowNullPointerException() {
        Map<String, String> backing = new Hashtable<>();
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>(backing);
        map.put("Key", "value");
        assertThrows(NullPointerException.class, () -> map.replace("Key", null));
    }

    @Test
    void replaceOnUnmodifiableBackingMap_ShouldThrowUnsupportedOperationException() {
        Map<String, String> modifiable = new HashMap<>();
        Map<String, String> unmodifiable = Collections.unmodifiableMap(modifiable);
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>(unmodifiable);
        // put is also unsupported, so we need to pre‑populate via reflection or by using the constructor that copies.
        // The easiest way is to create the map with a source map that already contains the entry.
        Map<String, String> source = new HashMap<>();
        source.put("any", "old");
        CaseInsensitiveMap<String, String> populated = new CaseInsensitiveMap<>(Collections.unmodifiableMap(source));
        assertThrows(UnsupportedOperationException.class, () -> populated.replace("any", "val"));
    }
}