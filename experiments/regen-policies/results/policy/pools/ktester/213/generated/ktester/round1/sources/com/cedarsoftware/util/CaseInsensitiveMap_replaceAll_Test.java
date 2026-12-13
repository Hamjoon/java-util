package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.function.BiFunction;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.*;

@ExtendWith(MockitoExtension.class)
class CaseInsensitiveMap_replaceAll_Test {

    private CaseInsensitiveMap<String, Integer> stringMap;

    private CaseInsensitiveMap<Integer, String> intKeyMap;

    /* -------------------------------------------------
     *  Global test fixture – reset static cache so that
     *  other test classes are not affected.
     * ------------------------------------------------- */
    @BeforeAll
    static void setupBeforeAll() {
        // Ensure the default cache size and length limits are in place.
        CaseInsensitiveMap.setMaxCacheLengthString(100);
        CaseInsensitiveMap.replaceCache(new LRUCache<>(5000, LRUCache.StrategyType.THREADED));
    }

    @BeforeEach
    void setupBeforeEach() {
        // Map with String keys – the focus of the case‑insensitive behaviour.
        stringMap = new CaseInsensitiveMap<>();
        stringMap.put("One", 1);
        stringMap.put("Two", 2);
        // Map with non‑String keys – should be passed through unchanged.
        intKeyMap = new CaseInsensitiveMap<>();
        intKeyMap.put(1, "a");
        intKeyMap.put(2, "b");
    }

    @AfterAll
    static void teardownAfterAll() {
        // Restore defaults – same as in the original test suite.
        CaseInsensitiveMap.setMaxCacheLengthString(100);
        CaseInsensitiveMap.replaceCache(new LRUCache<>(5000, LRUCache.StrategyType.THREADED));
    }

    @Test
    void replaceAll_updatesValuesForStringKeys_andPassesOriginalKey() {
        // -------------------------------------------------
        // GIVEN – a BiFunction mock that adds the key length
        //        to the existing value.
        // -------------------------------------------------
        @SuppressWarnings("unchecked")
        BiFunction<String, Integer, Integer> mockFunction = mock(BiFunction.class);
        when(mockFunction.apply(anyString(), anyInt())).thenAnswer(invocation -> {
            String key = invocation.getArgument(0);
            Integer value = invocation.getArgument(1);
            // simple deterministic transformation
            return value + key.length();
        });
        // -------------------------------------------------
        // WHEN
        // -------------------------------------------------
        stringMap.replaceAll(mockFunction);
        // -------------------------------------------------
        // THEN – verify the function was called with the *original*
        //        keys (not the internal CaseInsensitiveString) and
        //        that the map now holds the transformed values.
        // -------------------------------------------------
        // capture the arguments passed to the mock
        ArgumentCaptor<String> keyCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<Integer> valueCaptor = ArgumentCaptor.forClass(Integer.class);
        verify(mockFunction, times(2)).apply(keyCaptor.capture(), valueCaptor.capture());
        // The order of iteration in a LinkedHashMap is insertion order,
        // which matches the order we added entries above.
        assertEquals("One", keyCaptor.getAllValues().get(0));
        assertEquals(1, valueCaptor.getAllValues().get(0));
        assertEquals("Two", keyCaptor.getAllValues().get(1));
        assertEquals(2, valueCaptor.getAllValues().get(1));
        // Verify the resulting map values
        // case‑insensitive lookup
        assertEquals(1 + "One".length(), stringMap.get("ONE"));
        assertEquals(2 + "Two".length(), stringMap.get("two"));
    }

    @Test
    void replaceAll_updatesValuesForNonStringKeys_andLeavesKeyUntouched() {
        // -------------------------------------------------
        // GIVEN – a simple BiFunction that appends the key to the value.
        // -------------------------------------------------
        BiFunction<Integer, String, String> function = (k, v) -> v.toUpperCase() + "_" + k;
        // -------------------------------------------------
        // WHEN
        // -------------------------------------------------
        intKeyMap.replaceAll(function);
        // -------------------------------------------------
        // THEN – the map values must reflect the transformation,
        //        and the keys themselves must be unchanged.
        // -------------------------------------------------
        assertEquals("A_1", intKeyMap.get(1));
        assertEquals("B_2", intKeyMap.get(2));
        // Ensure that the function was applied exactly twice.
        // (We cannot mock the lambda directly, but we can verify the result.)
        assertEquals(2, intKeyMap.size());
    }

    @Test
    void replaceAll_mixedKeyTypes_assertPlainStringReceived() {
        // Map contains only String keys, but we verify that the BiFunction sees plain Strings.
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("Test", 5);
        map.put("Other", 10);
        @SuppressWarnings("unchecked")
        BiFunction<String, Integer, Integer> mock = mock(BiFunction.class);
        // identity
        when(mock.apply(anyString(), anyInt())).thenAnswer(i -> i.getArgument(1));
        map.replaceAll(mock);
        // Capture the keys passed to the mock and assert they are plain String instances.
        ArgumentCaptor<String> keyCaptor = ArgumentCaptor.forClass(String.class);
        verify(mock, times(2)).apply(keyCaptor.capture(), anyInt());
        for (String capturedKey : keyCaptor.getAllValues()) {
            assertTrue(capturedKey instanceof String);
            // ensure it is not an instance of the internal wrapper (cannot be directly accessed)
            assertFalse(capturedKey.getClass().getName().contains("CaseInsensitiveString"));
        }
        // Values must stay unchanged (identity function)
        assertEquals(5, map.get("test"));
        assertEquals(10, map.get("OTHER"));
    }

    @Test
    void replaceAll_onlyCaseInsensitiveStringKeys_computeBasedOnKey() {
        // All keys are Strings, therefore internally stored as CaseInsensitiveString.
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("alpha", 3);
        map.put("Beta", 4);
        BiFunction<String, Integer, Integer> function = (k, v) -> v * k.length();
        map.replaceAll(function);
        // Expected: "alpha" -> 3 * 5 = 15, "Beta" -> 4 * 4 = 16
        assertEquals(15, map.get("ALPHA"));
        assertEquals(16, map.get("beta"));
    }

    @Test
    void replaceAll_onEmptyMap_doesNotInvokeFunction() {
        CaseInsensitiveMap<String, Integer> empty = new CaseInsensitiveMap<>();
        @SuppressWarnings("unchecked")
        BiFunction<String, Integer, Integer> mock = mock(BiFunction.class);
        empty.replaceAll(mock);
        // No interactions expected
        verifyNoInteractions(mock);
        assertTrue(empty.isEmpty());
    }

    @Test
    void replaceAll_nullBiFunction_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> stringMap.replaceAll(null));
    }

    @Test
    void replaceAll_onlyRegularStringKeys_keyLengthAdded() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("Apple", 10);
        map.put("Banana", 20);
        BiFunction<String, Integer, Integer> function = (k, v) -> v + k.length();
        map.replaceAll(function);
        assertEquals(10 + "Apple".length(), map.get("apple"));
        assertEquals(20 + "Banana".length(), map.get("BANANA"));
    }

    @Test
    void replaceAll_nonStringKeyTypes_keyUnchanged() {
        // Already covered by intKeyMap test, but we repeat here for clarity.
        BiFunction<Integer, String, String> function = (k, v) -> v.toUpperCase() + k;
        intKeyMap.replaceAll(function);
        assertEquals("A1", intKeyMap.get(1));
        assertEquals("B2", intKeyMap.get(2));
    }

    @Test
    void replaceAll_functionReturnsNull_valuesBecomeNull() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("x", 1);
        map.put("y", 2);
        BiFunction<String, Integer, Integer> function = (k, v) -> null;
        map.replaceAll(function);
        assertNull(map.get("X"));
        assertNull(map.get("y"));
    }

    @Test
    void replaceAll_functionThrowsAfterFirstEntry_exceptionPropagatesAndPartialUpdate() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("first", 1);
        map.put("second", 2);
        map.put("third", 3);
        BiFunction<String, Integer, Integer> function = (k, v) -> {
            if ("second".equalsIgnoreCase(k)) {
                throw new IllegalStateException("boom");
            }
            return v + 10;
        };
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> map.replaceAll(function));
        assertEquals("boom", ex.getMessage());
        // first entry should have been updated, second unchanged, third unchanged (replaceAll stops on exception)
        assertEquals(11, map.get("FIRST"));
        assertEquals(2, map.get("second"));
        assertEquals(3, map.get("THIRD"));
    }

    @Test
    void replaceAll_functionReturnsSameValue_mapUnchanged() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("a", 100);
        map.put("b", 200);
        BiFunction<String, Integer, Integer> identity = (k, v) -> v;
        // Capture a snapshot before replaceAll
        Map<String, Integer> before = new HashMap<>(map);
        map.replaceAll(identity);
        // The map should be equal to the snapshot (keys and values unchanged)
        assertEquals(before, map);
    }

    @Test
    void replaceAll_onUnmodifiableBackingMap_throwsUnsupportedOperationException() {
        // Build an unmodifiable backing map and wrap it with CaseInsensitiveMap.
        Map<String, Integer> source = new LinkedHashMap<>();
        source.put("x", 1);
        source.put("y", 2);
        Map<String, Integer> unmodifiable = Collections.unmodifiableMap(source);
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>(unmodifiable);
        BiFunction<String, Integer, Integer> function = (k, v) -> v + 1;
        assertThrows(UnsupportedOperationException.class, () -> map.replaceAll(function));
    }
}
