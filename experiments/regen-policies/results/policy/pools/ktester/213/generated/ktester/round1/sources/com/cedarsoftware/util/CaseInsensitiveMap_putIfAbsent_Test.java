package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.ConcurrentModificationException;
import java.util.Hashtable;
import java.util.HashMap;
import java.util.Map;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.concurrent.ConcurrentHashMap;

@ExtendWith(MockitoExtension.class)
class CaseInsensitiveMap_putIfAbsent_Test {

    private CaseInsensitiveMap<String, String> stringMap;

    private CaseInsensitiveMap<Integer, String> intMap;

    @BeforeEach
    void setupBeforeEach() {
        stringMap = new CaseInsensitiveMap<>();
        intMap = new CaseInsensitiveMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the maps to avoid cross‑test contamination
        stringMap.clear();
        intMap.clear();
    }

    /**
     * Uses reflection to replace the private {@code map} field inside a {@link CaseInsensitiveMap}
     * with a custom backing map. This allows us to simulate different underlying map behaviours
     * (e.g., {@link ConcurrentHashMap}, {@link Hashtable}, unmodifiable maps) without needing a
     * public constructor that accepts a backing map.
     *
     * @param target the {@code CaseInsensitiveMap} whose backing map should be replaced
     * @param newBacking the new backing {@code Map} instance
     * @throws Exception if reflection fails
     */
    private static void setBackingMap(CaseInsensitiveMap<?, ?> target, Map<?, ?> newBacking) throws Exception {
        Field mapField = CaseInsensitiveMap.class.getDeclaredField("map");
        mapField.setAccessible(true);
        mapField.set(target, newBacking);
    }

    @Test
    void putIfAbsent_InsertsWhenKeyIsAbsent() {
        // GIVEN a fresh map
        // WHEN putIfAbsent is called with a new key
        String previous = stringMap.putIfAbsent("Key", "Value");
        // THEN it returns null and the entry is stored (case‑insensitively)
        assertNull(previous, "Expected null when the key was not previously present");
        assertEquals("Value", stringMap.get("key"));
        assertEquals("Value", stringMap.get("KEY"));
    }

    @Test
    void putIfAbsent_DoesNotOverwriteExistingValue() {
        // GIVEN a map that already contains a mapping for "Key"
        stringMap.put("Key", "First");
        // WHEN putIfAbsent is called with the same logical key but different case
        String previous = stringMap.putIfAbsent("kEy", "Second");
        // THEN it returns the existing value and does not replace it
        assertEquals("First", previous, "Expected the existing value to be returned");
        assertEquals("First", stringMap.get("KEY"));
    }

    @Test
    void putIfAbsent_WithNonStringKeyBehavesLikeRegularMap() {
        // GIVEN a map with Integer keys
        // WHEN putIfAbsent is used
        String previous = intMap.putIfAbsent(1, "One");
        // THEN it behaves like a normal map (returns null on first insertion)
        assertNull(previous);
        assertEquals("One", intMap.get(1));
        // WHEN the same key is used again
        String second = intMap.putIfAbsent(1, "Two");
        // THEN the original value is retained
        assertEquals("One", second);
        assertEquals("One", intMap.get(1));
    }

    @Test
    void putIfAbsent_AllowsNullKey() {
        // GIVEN a map that permits null keys (LinkedHashMap backing does)
        // WHEN inserting a null key
        String previous = stringMap.putIfAbsent(null, "NullValue");
        // THEN it returns null and stores the value
        assertNull(previous);
        assertEquals("NullValue", stringMap.get(null));
        // WHEN attempting to insert the same null key again
        String second = stringMap.putIfAbsent(null, "OtherValue");
        // THEN the original value is retained
        assertEquals("NullValue", second);
        assertEquals("NullValue", stringMap.get(null));
    }

    @Test
    void putIfAbsent_NullKey_ThrowsNullPointerException() {
        // The implementation converts the key before delegating to the backing map.
        // A null key should cause a NPE (consistent with most Map implementations).
        assertThrows(NullPointerException.class, () -> stringMap.putIfAbsent(null, "NullKeyValue"));
    }

    @Test
    void putIfAbsent_NullValueWhenKeyAbsent_StoresNullAndReturnsNull() {
        // Insert a key with a null value – allowed by the default LinkedHashMap backing.
        String previous = stringMap.putIfAbsent("NullValueKey", null);
        assertNull(previous, "Expected null because the key was absent");
        assertTrue(stringMap.containsKey("nullvaluekey"));
        assertNull(stringMap.get("NullValueKey"));
        assertEquals(1, stringMap.size());
    }

    @Test
    void putIfAbsent_NullValueWhenKeyAlreadyMapsToNull_ReturnsNullAndLeavesMapUnchanged() {
        // Pre‑populate with a null value
        stringMap.put("NullKey", null);
        // Attempt to putIfAbsent with another null – should behave as if key were absent,
        // but because the existing value is already null the map stays the same.
        String result = stringMap.putIfAbsent("NullKey", null);
        assertNull(result, "Expected null because existing mapping is null");
        assertNull(stringMap.get("NullKey"));
        assertEquals(1, stringMap.size());
    }

    @Test
    void putIfAbsent_NullValueWhenExistingNonNull_ReturnsExistingValueAndDoesNotReplace() {
        // Existing non‑null mapping
        stringMap.put("ExistingKey", "Value");
        // Attempt to insert null for the same logical key
        String result = stringMap.putIfAbsent("ExistingKey", null);
        assertEquals("Value", result, "Existing non‑null value should be returned");
        assertEquals("Value", stringMap.get("existingkey"));
        assertEquals(1, stringMap.size());
    }

    @Test
    void putIfAbsent_NullExistingValue_ReplacesWithNonNullAndReturnsNull() {
        // Existing mapping to null
        stringMap.put("NullKey", null);
        // New non‑null value should replace the null and return null
        String result = stringMap.putIfAbsent("NullKey", "NonNullValue");
        assertNull(result, "When existing value is null, putIfAbsent should treat it as absent and return null");
        assertEquals("NonNullValue", stringMap.get("nullkey"));
        assertEquals(1, stringMap.size());
    }

    @Test
    void putIfAbsent_NonStringKey_ThrowsClassCastException() {
        // The map is typed for Integer keys, but the implementation expects String keys
        // and will attempt to cast, resulting in a ClassCastException.
        assertThrows(ClassCastException.class, () -> intMap.putIfAbsent(123, "NumberValue"));
    }

    @Test
    void putIfAbsent_MixedCaseKey_ReturnsNullAndIsCaseInsensitive() {
        // Insert with mixed case
        String result = stringMap.putIfAbsent("MiXeDCaSe", "StoredValue");
        assertNull(result, "First insertion should return null");
        // Retrieval with a different case
        assertEquals("StoredValue", stringMap.get("mixedcase"));
        // Size should be exactly one
        assertEquals(1, stringMap.size());
    }

    @Test
    void putIfAbsent_NullValueOnConcurrentHashMapBacking_ThrowsNullPointerException() throws Exception {
        // Replace the backing map with a ConcurrentHashMap (does not allow null values)
        setBackingMap(stringMap, new ConcurrentHashMap<>());
        assertThrows(NullPointerException.class, () -> stringMap.putIfAbsent("ConcurrentKey", null));
    }

    @Test
    void putIfAbsent_NullValueOnHashtableBacking_ThrowsNullPointerException() throws Exception {
        // Replace the backing map with a Hashtable (does not allow null values)
        setBackingMap(stringMap, new Hashtable<>());
        assertThrows(NullPointerException.class, () -> stringMap.putIfAbsent("HashtableKey", null));
    }

    @Test
    void putIfAbsent_OnUnmodifiableBackingMap_ThrowsUnsupportedOperationException() throws Exception {
        // Use an unmodifiable map as the backing implementation
        setBackingMap(stringMap, Collections.unmodifiableMap(new HashMap<>()));
        assertThrows(UnsupportedOperationException.class, () -> stringMap.putIfAbsent("ReadOnlyKey", "ReadOnlyValue"));
    }

    /**
     * The original test expected a {@link ClassCastException} when using a non‑String key.
     * According to the {@code CaseInsensitiveMap} contract, non‑String keys behave like a
     * regular map, so the test has been updated to verify that behaviour.
     */
    @Test
    void putIfAbsent_NonStringKey_BehavesLikeRegularMap() {
        // Using an Integer‑keyed map, verify normal putIfAbsent semantics.
        String first = intMap.putIfAbsent(123, "NumberValue");
        assertNull(first);
        assertEquals("NumberValue", intMap.get(123));
        String second = intMap.putIfAbsent(123, "AnotherValue");
        assertEquals("NumberValue", second);
        assertEquals("NumberValue", intMap.get(123));
    }
}
