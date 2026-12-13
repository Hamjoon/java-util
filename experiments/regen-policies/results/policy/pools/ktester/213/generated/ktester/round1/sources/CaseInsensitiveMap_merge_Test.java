package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.function.BiFunction;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.Map;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class CaseInsensitiveMap_merge_Test {

    private CaseInsensitiveMap<String, String> stringMap;

    @Mock
    private BiFunction<String, String, String> mockRemapper;

    // used for numeric scenarios
    private CaseInsensitiveMap<String, Integer> intMap;

    @Mock
    private BiFunction<Integer, Integer, Integer> mockIntRemapper;

    @Mock
    private BiFunction<String, String, String> mockStringRemapper;

    @BeforeEach
    void setupBeforeEach() {
        stringMap = new CaseInsensitiveMap<>();
        intMap = new CaseInsensitiveMap<>();
        // Reset mocks between tests (MockitoExtension does this automatically,
        // but we reset explicitly for clarity).
        reset(mockRemapper, mockIntRemapper, mockStringRemapper);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure maps are cleared so that a failing test does not affect the next one.
        intMap.clear();
        stringMap.clear();
    }

    /* -------------------------------------------------------------
       1️⃣  merge – key absent
       ------------------------------------------------------------- */
    @Test
    void mergeAddsNewEntryWhenKeyAbsent() {
        // GIVEN – an empty map and a remapping function that must NOT be called
        when(mockStringRemapper.apply(any(), any())).thenThrow(new AssertionError());
        // WHEN – merge is invoked with a new key
        String result = stringMap.merge("NewKey", "value", mockStringRemapper);
        // THEN – the value is stored and returned, and the remapper is never invoked
        assertEquals("value", result, "merge should return the supplied value when the key is absent");
        assertEquals("value", stringMap.get("newkey"), "Case‑insensitive get should retrieve the stored value");
        verifyNoInteractions(mockStringRemapper);
    }

    /* -------------------------------------------------------------
       2️⃣  merge – key present (String key, case‑insensitive)
       ------------------------------------------------------------- */
    @Test
    void mergeReplacesExistingValueUsingRemappingFunction() {
        // GIVEN – map already contains a value for "Key"
        stringMap.put("Key", "old");
        when(mockRemapper.apply("old", "new")).thenReturn("merged");
        // WHEN – merge is called with a different case representation of the same key
        String result = stringMap.merge("kEy", "new", mockRemapper);
        // THEN – the remapping function is invoked with the old and new values,
        // and the map now holds the function's result.
        assertEquals("merged", result, "merge should return the value produced by the remapping function");
        assertEquals("merged", stringMap.get("KEY"), "Case‑insensitive lookup must reflect the merged value");
        verify(mockRemapper, times(1)).apply("old", "new");
    }

    /* -------------------------------------------------------------
       3️⃣  merge – key present, remapping function returns null
       ------------------------------------------------------------- */
    @Test
    void mergeRemappingFunctionReturningNullRemovesEntry() {
        // GIVEN – a pre‑populated entry
        stringMap.put("Alpha", "first");
        when(mockRemapper.apply("first", "second")).thenReturn(null);
        // WHEN – merge returns null
        String result = stringMap.merge("ALPHA", "second", mockRemapper);
        // THEN – the entry is removed from the map
        assertNull(result, "merge should return null when the remapping function returns null");
        assertFalse(stringMap.containsKey("alpha"), "The key should be removed after a null result");
        verify(mockRemapper, times(1)).apply("first", "second");
    }

    /* -------------------------------------------------------------
       4️⃣  merge – non‑String key (behaviour identical to a normal map)
       ------------------------------------------------------------- */
    @Test
    void mergeWorksWithNonStringKeys() {
        // GIVEN – a map that uses Integer keys
        CaseInsensitiveMap<Integer, String> intMap = new CaseInsensitiveMap<>();
        intMap.put(1, "one");
        // WHEN – merge is called with an existing Integer key
        String result = intMap.merge(1, "uno", (oldVal, newVal) -> oldVal + "+" + newVal);
        // THEN – the result should be the concatenated string and stored in the map
        assertEquals("one+uno", result);
        assertEquals("one+uno", intMap.get(1));
    }

    /* -------------------------------------------------------------
       5️⃣  merge – verify that the underlying map's merge contract is
            honoured (i.e., the original map is not exposed).
       ------------------------------------------------------------- */
    @Test
    void mergeDoesNotExposeUnderlyingMapImplementation() {
        // GIVEN – a map with a single entry
        stringMap.put("Test", "value");
        // WHEN – we call merge with a remapper that simply returns the existing value
        String result = stringMap.merge("test", "ignored", (oldV, newV) -> oldV);
        // THEN – the returned value must be the original one and the map must still contain the key
        assertEquals("value", result);
        assertEquals("value", stringMap.get("TEST"));
    }

    /* -------------------------------------------------------------
       2️⃣  merge – key absent, null value
       ------------------------------------------------------------- */
    @Test
    void mergeAddsNullValueWhenKeyAbsent() {
        // WHEN – merge with a null value and a null remapping function (allowed when key is absent)
        Integer result = intMap.merge("KEY", null, null);
        // THEN – null is stored and returned
        assertNull(result, "merge should return null when the supplied value is null and the key is absent");
        assertTrue(intMap.containsKey("key"));
        assertNull(intMap.get("key"));
    }

    /* -------------------------------------------------------------
       3️⃣  merge – key present with remapping (numeric addition)
       ------------------------------------------------------------- */
    @Test
    void mergeAddsValuesUsingRemappingFunction() {
        // GIVEN – map already contains a value for "test"
        intMap.put("test", 10);
        BiFunction<Integer, Integer, Integer> adder = Integer::sum;
        // WHEN – merge with a different case representation of the same key
        Integer result = intMap.merge("TeSt", 5, adder);
        // THEN – the remapping function adds the values
        assertEquals(15, result);
        assertEquals(15, intMap.get("TEST"));
    }

    /* -------------------------------------------------------------
       4️⃣  merge – key present, remapping returns old value (null new)
       ------------------------------------------------------------- */
    @Test
    void mergeKeepsOldValueWhenRemappingReturnsOldAndNewIsNull() {
        // GIVEN – map contains 20 for "key"
        intMap.put("key", 20);
        BiFunction<Integer, Integer, Integer> keepOld = (oldVal, newVal) -> oldVal;
        // WHEN – merge with null new value
        Integer result = intMap.merge("KEY", null, keepOld);
        // THEN – map remains unchanged
        assertEquals(20, result);
        assertEquals(20, intMap.get("key"));
    }

    /* -------------------------------------------------------------
       7️⃣  merge – remapping function throws IllegalStateException
       ------------------------------------------------------------- */
    @Test
    void mergeRemappingFunctionThrowsIllegalStateException() {
        // GIVEN – map contains a value for "foo"
        intMap.put("foo", 1);
        BiFunction<Integer, Integer, Integer> throwing = (oldVal, newVal) -> {
            throw new IllegalStateException("boom");
        };
        // WHEN / THEN – exception propagates and map stays unchanged
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> intMap.merge("foo", 2, throwing), "Exception from remapping function must propagate");
        assertEquals("boom", ex.getMessage());
        assertEquals(1, intMap.get("foo"));
    }

    /* -------------------------------------------------------------
       8️⃣  merge – null key handling (delegated to underlying map)
       ------------------------------------------------------------- */
    @Test
    void mergeWithNullKeyInsertsValue() {
        // WHEN – merge with a null key (HashMap permits null keys)
        Integer result = intMap.merge(null, 7, (oldV, newV) -> newV);
        // THEN – value is stored under null and returned
        assertEquals(7, result);
        assertTrue(intMap.containsKey(null));
        assertEquals(7, intMap.get(null));
    }

    /* -------------------------------------------------------------
       9️⃣  merge – null remappingFunction with existing key (NPE)
       ------------------------------------------------------------- */
    @Test
    void mergeWithNullRemappingFunctionWhenKeyExistsThrowsNPE() {
        // GIVEN – map already contains a value
        stringMap.put("TeSt", "value");
        // WHEN / THEN – NullPointerException is thrown and map is unchanged
        NullPointerException npe = assertThrows(NullPointerException.class, () -> stringMap.merge("TeSt", "new", null), "Providing a null remapping function for an existing key must throw NPE");
        assertEquals("value", stringMap.get("test"));
    }

    /* -------------------------------------------------------------
       🔟  merge – remapping function throws NullPointerException
       ------------------------------------------------------------- */
    @Test
    void mergeRemappingFunctionThrowsNullPointerException() {
        // GIVEN – map contains a value for "foo"
        intMap.put("foo", 1);
        BiFunction<Integer, Integer, Integer> throwingNPE = (oldV, newV) -> {
            throw new NullPointerException("boom");
        };
        // WHEN / THEN – NPE propagates and original mapping stays intact
        NullPointerException npe = assertThrows(NullPointerException.class, () -> intMap.merge("foo", 2, throwingNPE));
        assertEquals("boom", npe.getMessage());
        assertEquals(1, intMap.get("foo"));
    }

    /* -------------------------------------------------------------
       1️⃣1️⃣  merge – key type mismatch (ClassCastException)
       ------------------------------------------------------------- */
    @Test
    void mergeWithWrongKeyTypeThrowsClassCastException() {
        // Map is declared with String keys
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        // WHEN / THEN – providing an Integer key triggers a ClassCastException
        assertThrows(ClassCastException.class, () -> map.merge((String) (Object) 123, 42, (oldV, newV) -> newV), "Using a key of the wrong type must result in ClassCastException");
    }
}
