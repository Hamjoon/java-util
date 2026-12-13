package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
import java.util.concurrent.*;

@ExtendWith(MockitoExtension.class)
class CaseInsensitiveMap_replace_2_Test {

    private CaseInsensitiveMap<String, String> stringMap;

    private CaseInsensitiveMap<Integer, String> intMap;

    @BeforeAll
    static void setupBeforeAll() {
        // Ensure the default cache length is restored for the whole suite.
        CaseInsensitiveMap.setMaxCacheLengthString(100);
        CaseInsensitiveMap.replaceCache(new LRUCache<>(5000, LRUCache.StrategyType.THREADED));
    }

    @BeforeEach
    void setupBeforeEach() {
        // Fresh maps for each test to avoid cross‑test contamination.
        stringMap = new CaseInsensitiveMap<>();
        intMap = new CaseInsensitiveMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the maps – not strictly required because a new instance is created for each test,
        // but it makes the intent explicit.
        stringMap.clear();
        intMap.clear();
    }

    @AfterAll
    static void teardownAfterAll() {
        // Restore defaults in case other test classes rely on them.
        CaseInsensitiveMap.setMaxCacheLengthString(100);
        CaseInsensitiveMap.replaceCache(new LRUCache<>(5000, LRUCache.StrategyType.THREADED));
    }

    /**
     * The library provides a constructor that accepts a source map to decide the backing
     * implementation. If such a constructor does not exist, reflection could be used,
     * but for the purpose of these tests we assume it exists.
     */
    private <K, V> CaseInsensitiveMap<K, V> newCaseInsensitiveMap(Map<K, V> source) {
        return new CaseInsensitiveMap<>(source);
    }

    @Test
    void replaceExistingStringKeyIsCaseInsensitive() {
        // given
        stringMap.put("KeyOne", "First");
        // when
        String previous = stringMap.replace("kEyOnE", "Second");
        // then
        assertEquals("First", previous, "replace should return the previous value");
        assertEquals("Second", stringMap.get("KEYONE"), "value should be replaced regardless of key case");
        assertEquals("Second", stringMap.get("keyone"), "case‑insensitive lookup must reflect the new value");
    }

    @Test
    void replaceNonExistingKeyReturnsNullAndDoesNotCreateEntry() {
        // given – map is empty
        // when
        String result = stringMap.replace("AbsentKey", "NewValue");
        // then
        assertNull(result, "replace should return null when the key is not present");
        assertFalse(stringMap.containsKey("AbsentKey"), "map must not contain the key after a failed replace");
    }

    @Test
    void replaceWithNonStringKeyBehavesLikeRegularMap() {
        // given
        intMap.put(42, "Answer");
        // when
        String previous = intMap.replace(42, "Universe");
        // then
        assertEquals("Answer", previous, "replace should return the previous value for non‑String keys");
        assertEquals("Universe", intMap.get(42), "value should be updated for the exact key object");
    }

    @Test
    void replaceNullKeyWorksLikeStandardMap() {
        // given
        stringMap.put(null, "NullValue");
        // when
        String previous = stringMap.replace(null, "NewNullValue");
        // then
        assertEquals("NullValue", previous, "replace should return the previous value for a null key");
        assertEquals("NewNullValue", stringMap.get(null), "value associated with null key must be updated");
    }

    @Test
    void replaceDoesNotAffectOtherEntries() {
        // given
        stringMap.put("Alpha", "A");
        stringMap.put("Beta", "B");
        // when
        String previous = stringMap.replace("ALPHA", "AA");
        // then
        assertEquals("A", previous);
        assertEquals("AA", stringMap.get("alpha"));
        assertEquals("B", stringMap.get("beta"), "other entries must remain unchanged");
    }

    @Test
    void replaceExistingKeyReturnsPreviousValueAndIsCaseInsensitive() {
        // description: map already contains "test" -> "oldValue"
        stringMap.put("test", "oldValue");
        String previous = stringMap.replace("TeSt", "newValue");
        assertEquals("oldValue", previous, "should return the old value");
        assertEquals("newValue", stringMap.get("TEST"));
    }

    @Test
    void replaceWithNullValueReturnsPreviousAndStoresNull() {
        // description: key present, new value is null
        stringMap.put("keyWithNull", "previousValue");
        String previous = stringMap.replace("keyWithNull", null);
        assertEquals("previousValue", previous, "should return the previous non‑null value");
        assertNull(stringMap.get("keywithnull"), "value should now be null");
    }

    @Test
    void replaceExistingKeyWithSameValueReturnsThatValue() {
        // description: replace with identical value
        stringMap.put("CaseKey", "sameValue");
        String previous = stringMap.replace("CaseKey", "sameValue");
        assertEquals("sameValue", previous, "should return the same value that was already stored");
        assertEquals("sameValue", stringMap.get("casekey"));
    }

    @Test
    void replaceExistingKeyWherePreviousValueIsNull() {
        // description: previous value null, new non‑null value
        stringMap.put("nullValueKey", null);
        String previous = stringMap.replace("nullValueKey", "newValue");
        assertNull(previous, "previous value should be null");
        assertEquals("newValue", stringMap.get("nullvaluekey"));
    }

    @Test
    void replaceNullKeyWhenNullKeyExists() {
        // description: map already has null key
        stringMap.put(null, "oldNullKeyValue");
        String previous = stringMap.replace(null, "newNullKeyValue");
        assertEquals("oldNullKeyValue", previous);
        assertEquals("newNullKeyValue", stringMap.get(null));
    }

    @Test
    void replaceNullKeyAndNullValueWhenNullKeyExists() {
        // description: replace null key's value with null
        stringMap.put(null, "oldNullKeyValue");
        String previous = stringMap.replace(null, null);
        assertEquals("oldNullKeyValue", previous);
        assertNull(stringMap.get(null), "value should become null");
    }

    @Test
    void replaceNonExistingKeyDoesNotChangeMapSize() {
        // description: ensure size unchanged after failed replace
        stringMap.put("present", "value");
        int sizeBefore = stringMap.size();
        String result = stringMap.replace("absentKey", "someValue");
        assertNull(result);
        assertEquals(sizeBefore, stringMap.size(), "size must stay the same after replace on missing key");
    }

    @Test
    void replaceWithNonStringKeyIntegerReturnsPrevious() {
        // description: integer key, normal map behaviour
        intMap.put(123, "oldIntValue");
        String previous = intMap.replace(123, "intValue");
        assertEquals("oldIntValue", previous);
        assertEquals("intValue", intMap.get(123));
    }

    @Test
    void replaceNullKeyOnHashtableThrowsNullPointerException() {
        // description: Hashtable does not allow null keys
        Map<String, String> hashtable = new Hashtable<>();
        hashtable.put("a", "b");
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>(hashtable);
        assertThrows(NullPointerException.class, () -> map.replace(null, "someValue"), "Hashtable.replace(null, …) should throw NPE and propagate");
    }

    @Test
    void replaceNullValueOnConcurrentHashMapThrowsNullPointerException() {
        // description: ConcurrentHashMap rejects null values
        Map<String, String> chm = new ConcurrentHashMap<>();
        chm.put("someKey", "old");
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>(chm);
        assertThrows(NullPointerException.class, () -> map.replace("someKey", null), "ConcurrentHashMap.replace(key, null) should throw NPE");
    }

    @Test
    void replaceOnUnmodifiableMapThrowsUnsupportedOperationException() {
        // description: backing map is unmodifiable
        Map<String, String> source = Collections.unmodifiableMap(new HashMap<>());
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>(source);
        assertThrows(UnsupportedOperationException.class, () -> map.replace("anyKey", "newVal"), "Mutating operation on unmodifiable map must throw UOE");
    }

    @Test
    void replaceWithNonComparableKeyOnTreeMapThrowsClassCastException() {
        // description: TreeMap requires Comparable keys
        Map<Object, String> tree = new TreeMap<>();
        // TreeMap is empty – we just need it as backing map
        CaseInsensitiveMap<Object, String> map = new CaseInsensitiveMap<>(tree);
        Object nonComparable = new Object();
        assertThrows(ClassCastException.class, () -> map.replace(nonComparable, "val"), "TreeMap.replace(non‑Comparable) should throw CCE");
    }

    @Test
    void verifyConvertKeyIsApplied_caseInsensitiveLookup() {
        // description: underlying map stores lower‑cased key; replace must find it
        // Populate map using a lower‑cased key directly via put (which also normalises)
        stringMap.put("mixedcase", "old");
        // Now call replace with a different case
        String previous = stringMap.replace("MiXeDCase", "new");
        assertEquals("old", previous);
        assertEquals("new", stringMap.get("MIXEDCASE"));
    }
}
