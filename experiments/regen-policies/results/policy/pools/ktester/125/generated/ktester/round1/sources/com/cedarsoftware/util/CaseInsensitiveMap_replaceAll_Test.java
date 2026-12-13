package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.Map;
import java.util.function.BiFunction;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.ConcurrentModificationException;
import java.util.HashMap;
import java.util.concurrent.ConcurrentHashMap;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CaseInsensitiveMap_replaceAll_Test {

    private CaseInsensitiveMap<String, String> stringMap;

    private CaseInsensitiveMap<Object, String> mixedMap;

    private CaseInsensitiveMap<String, Integer> intMap;

    @BeforeEach
    void setupBeforeEach() {
        // Map with only String keys – case‑insensitive handling is exercised
        stringMap = new CaseInsensitiveMap<>();
        stringMap.put("One", "1");
        stringMap.put("Two", "2");
        stringMap.put("Three", "3");
        // Map that also contains a non‑String key to verify that replaceAll works unchanged for them
        mixedMap = new CaseInsensitiveMap<>();
        mixedMap.put("Alpha", "A");
        mixedMap.put(42, "Answer");
        // Integer map for the numeric replaceAll tests
        intMap = new CaseInsensitiveMap<>();
        intMap.put("One", 1);
        intMap.put("Two", 2);
        intMap.put("Three", 3);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset static configuration that could affect other tests
        CaseInsensitiveMap.setMaxCacheLengthString(100);
    }

    /* -------------------------------------------------------------
     *  Helper method to inject a custom backing map via reflection.
     * ------------------------------------------------------------- */
    private static void injectBackingMap(CaseInsensitiveMap<?, ?> target, Map<?, ?> backing) throws Exception {
        Field mapField = CaseInsensitiveMap.class.getDeclaredField("map");
        mapField.setAccessible(true);
        mapField.set(target, backing);
    }

    @Test
    void replaceAllUpdatesValuesUsingOriginalKey_ForStringKeys() {
        // Given: a BiFunction that creates a new value based on the original key (preserving its case)
        BiFunction<String, String, String> updater = (k, v) -> k.toUpperCase() + "_" + v;
        // When: replaceAll is invoked
        stringMap.replaceAll(updater);
        // Then: each value should reflect the original key's case (upper‑cased) and the old value
        assertEquals("ONE_1", stringMap.get("ONE"));
        // case‑insensitive lookup still works
        assertEquals("ONE_1", stringMap.get("one"));
        assertEquals("TWO_2", stringMap.get("Two"));
        assertEquals("THREE_3", stringMap.get("THREE"));
        // The map size must remain unchanged
        assertEquals(3, stringMap.size());
    }

    @Test
    void replaceAllHandlesNonStringKeys_UnchangedBehaviour() {
        // Given: a BiFunction that appends the key's toString() to the value
        BiFunction<Object, String, String> updater = (k, v) -> v + "|" + k.toString();
        // When: replaceAll is called on a map that contains a non‑String key
        mixedMap.replaceAll(updater);
        // Then: String key is processed like any other key
        assertEquals("A|Alpha", mixedMap.get("ALPHA"));
        // Non‑String key should receive the same treatment (key is passed unchanged to the function)
        assertEquals("Answer|42", mixedMap.get(42));
        // Size must stay the same
        assertEquals(2, mixedMap.size());
    }

    @Test
    void replaceAllAllowsFunctionToReturnNullValues() {
        // Given: a BiFunction that returns null for a specific key
        BiFunction<String, String, String> nullifier = (k, v) -> "Two".equalsIgnoreCase(k) ? null : v;
        // When
        stringMap.replaceAll(nullifier);
        // Then
        assertEquals("1", stringMap.get("One"));
        // value replaced with null
        assertNull(stringMap.get("Two"));
        assertEquals("3", stringMap.get("Three"));
        // null values are still entries
        assertEquals(3, stringMap.size());
    }

    @Test
    void replaceAllDoesNotAlterKeyObjects() {
        // Capture the underlying key objects before replacement
        Map.Entry<String, String> entryOne = stringMap.entrySet().stream().filter(e -> e.getKey().equalsIgnoreCase("One")).findFirst().orElseThrow();
        Object originalKeyObject = entryOne.getKey();
        // Perform replaceAll
        stringMap.replaceAll((k, v) -> v + "_changed");
        // Verify that the key object reference is unchanged (the map still stores the same logical key)
        Object afterKeyObject = stringMap.entrySet().stream().filter(e -> e.getKey().equalsIgnoreCase("One")).findFirst().orElseThrow().getKey();
        assertSame(originalKeyObject, afterKeyObject);
    }

    @Test
    void replaceAll_incrementIntegerValues() {
        // BiFunction: (k, v) -> v + 1
        BiFunction<String, Integer, Integer> inc = (k, v) -> v + 1;
        intMap.replaceAll(inc);
        assertEquals(2, intMap.get("One"));
        assertEquals(3, intMap.get("Two"));
        assertEquals(4, intMap.get("Three"));
        assertEquals(3, intMap.size());
    }

    @Test
    void replaceAll_keyLengthPlusValue() {
        // BiFunction: (k, v) -> k.length() + v
        BiFunction<String, Integer, Integer> fn = (k, v) -> k.length() + v;
        intMap.replaceAll(fn);
        // "One".length() == 3, 3+1 = 4
        assertEquals(4, intMap.get("One"));
        // "Two".length() == 3, 3+2 = 5
        assertEquals(5, intMap.get("Two"));
        // "Three".length() == 5, 5+3 = 8
        assertEquals(8, intMap.get("Three"));
    }

    @Test
    void replaceAll_propagatesUncheckedException() {
        BiFunction<String, Integer, Integer> explode = (k, v) -> {
            throw new IllegalStateException("boom");
        };
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> intMap.replaceAll(explode));
        assertEquals("boom", ex.getMessage());
    }

    @Test
    void replaceAll_onEmptyMapDoesNothing() {
        CaseInsensitiveMap<String, Integer> empty = new CaseInsensitiveMap<>();
        // Function would double the value – but there are no entries
        BiFunction<String, Integer, Integer> doubler = (k, v) -> v * 2;
        empty.replaceAll(doubler);
        assertTrue(empty.isEmpty(), "Empty map should stay empty after replaceAll");
    }

    @Test
    void replaceAll_nullFunctionThrowsNPE() {
        assertThrows(NullPointerException.class, () -> intMap.replaceAll(null));
    }

    @Test
    void replaceAll_mixedKeyMapMultiplyValues() {
        // Create a map whose values are Integer so that multiplication makes sense
        CaseInsensitiveMap<Object, Integer> mixedIntMap = new CaseInsensitiveMap<>();
        mixedIntMap.put("Apple", 3);
        mixedIntMap.put(42, 40);
        // Function multiplies each value by 10
        BiFunction<Object, Integer, Integer> timesTen = (k, v) -> v * 10;
        mixedIntMap.replaceAll(timesTen);
        // String key should have been unwrapped before being passed to the function
        assertEquals(30, mixedIntMap.get("Apple"));
        // Non‑String key is passed unchanged
        assertEquals(400, mixedIntMap.get(42));
        assertEquals(2, mixedIntMap.size());
    }

    @Test
    void replaceAll_functionReturnsNullForSpecificKey() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("a", 1);
        map.put("b", 2);
        BiFunction<String, Integer, Integer> nullifyA = (k, v) -> "a".equalsIgnoreCase(k) ? null : v;
        map.replaceAll(nullifyA);
        assertNull(map.get("a"));
        assertEquals(2, map.get("b"));
        // null values are still stored as entries
        assertEquals(2, map.size());
    }

    @Test
    void replaceAll_identityFunctionLeavesMapUnchanged() {
        CaseInsensitiveMap<String, Integer> original = new CaseInsensitiveMap<>();
        original.put("same", 5);
        BiFunction<String, Integer, Integer> identity = (k, v) -> v;
        original.replaceAll(identity);
        assertEquals(5, original.get("same"));
        assertEquals(1, original.size());
    }

    @Test
    void replaceAll_propagatesNullPointerExceptionFromFunction() {
        BiFunction<String, Integer, Integer> explode = (k, v) -> {
            throw new NullPointerException("null boom");
        };
        NullPointerException ex = assertThrows(NullPointerException.class, () -> intMap.replaceAll(explode));
        assertEquals("null boom", ex.getMessage());
    }

    @Test
    void replaceAll_singleEntryAfterCaseInsensitiveOverwrite() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("Key", 5);
        // This put overwrites the previous entry because keys are case‑insensitive
        map.put("key", 5);
        BiFunction<String, Integer, Integer> addFive = (k, v) -> v + 5;
        map.replaceAll(addFive);
        // Only one entry should exist and its value should be 10
        assertEquals(10, map.get("Key"));
        assertEquals(1, map.size());
    }

    @Test
    void replaceAll_unsupportedBackingMapPropagatesUOE() throws Exception {
        // Create an unmodifiable backing map
        Map<String, Integer> source = new HashMap<>();
        source.put("x", 1);
        Map<String, Integer> unmodifiable = Collections.unmodifiableMap(source);
        // Build a CaseInsensitiveMap that uses the unmodifiable map as its backing store.
        // The constructor that accepts a source map is not visible in the snippet,
        // so we use reflection to inject the map after construction.
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        injectBackingMap(map, unmodifiable);
        BiFunction<String, Integer, Integer> inc = (k, v) -> v + 1;
        assertThrows(UnsupportedOperationException.class, () -> map.replaceAll(inc));
    }

    @Test
    void replaceAll_concurrentMapRejectsNullValues() throws Exception {
        // Build a CaseInsensitiveMap backed by a ConcurrentHashMap (which forbids null values)
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        injectBackingMap(map, new ConcurrentHashMap<>());
        map.put("alpha", 1);
        map.put("beta", 2);
        BiFunction<String, Integer, Integer> alwaysNull = (k, v) -> null;
        // ConcurrentHashMap#replaceAll throws NPE when the remapping function returns null
        assertThrows(NullPointerException.class, () -> map.replaceAll(alwaysNull));
    }
}
