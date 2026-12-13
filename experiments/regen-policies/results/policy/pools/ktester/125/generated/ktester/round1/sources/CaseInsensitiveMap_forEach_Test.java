package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import java.util.function.BiConsumer;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.*;
import java.util.ConcurrentModificationException;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CaseInsensitiveMap_forEach_Test {

    private CaseInsensitiveMap<String, String> stringMap;

    @Mock
    private BiConsumer<String, String> mockConsumer;

    private CaseInsensitiveMap<Integer, String> intMap;

    @BeforeEach
    void setupBeforeEach() {
        // Map with String keys (case‑insensitive)
        stringMap = new CaseInsensitiveMap<>();
        stringMap.put("One", "Alpha");
        stringMap.put("TWO", "Beta");
        stringMap.put("Three", "Gamma");
        // Map with non‑String keys
        intMap = new CaseInsensitiveMap<>();
        intMap.put(1, "One");
        intMap.put(2, "Two");
        intMap.put(3, "Three");
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references – helps GC and isolates tests
        stringMap = null;
        intMap = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        // Reset static cache configuration to defaults (mirrors other test classes)
        CaseInsensitiveMap.setMaxCacheLengthString(100);
    }

    @Test
    void forEach_UnwrapsCaseInsensitiveStringKeys() {
        // Act
        stringMap.forEach(mockConsumer);
        // Assert – verify that the consumer received the original keys (preserving case)
        verify(mockConsumer).accept("One", "Alpha");
        verify(mockConsumer).accept("TWO", "Beta");
        verify(mockConsumer).accept("Three", "Gamma");
        verifyNoMoreInteractions(mockConsumer);
    }

    @Test
    void forEach_HandlesNonStringKeysWithoutUnwrapping() {
        // Use a fresh mock for clarity
        BiConsumer<Integer, String> intConsumer = mock(BiConsumer.class);
        // Act
        intMap.forEach(intConsumer);
        // Assert – keys are passed through unchanged
        verify(intConsumer).accept(1, "One");
        verify(intConsumer).accept(2, "Two");
        verify(intConsumer).accept(3, "Three");
        verifyNoMoreInteractions(intConsumer);
    }

    @Test
    void forEach_NullConsumerThrowsNPE() {
        assertThrows(NullPointerException.class, () -> stringMap.forEach(null));
    }

    @Test
    void forEach_IteratesOverAllEntriesEvenWhenMapIsEmpty() {
        CaseInsensitiveMap<String, String> emptyMap = new CaseInsensitiveMap<>();
        BiConsumer<String, String> emptyConsumer = mock(BiConsumer.class);
        emptyMap.forEach(emptyConsumer);
        verifyNoInteractions(emptyConsumer);
    }

    /**
     * 1. Normal (non‑wrapped) keys **
     */
    @Test
    void forEach_NormalKey_SingleEntry() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("Apple", 1);
        List<Map.Entry<String, Integer>> captured = new ArrayList<>();
        map.forEach((k, v) -> captured.add(new AbstractMap.SimpleEntry<>(k, v)));
        assertEquals(1, captured.size());
        assertEquals("Apple", captured.get(0).getKey());
        assertEquals(1, captured.get(0).getValue());
    }

    @Test
    void forEach_NormalKey_EmptyMap() {
        CaseInsensitiveMap<String, Integer> empty = new CaseInsensitiveMap<>();
        List<Map.Entry<String, Integer>> captured = new ArrayList<>();
        empty.forEach((k, v) -> captured.add(new AbstractMap.SimpleEntry<>(k, v)));
        assertTrue(captured.isEmpty(), "Consumer should not be invoked for an empty map");
    }

    /**
     * 2. Wrapped CaseInsensitiveString keys **
     */
    @Test
    void forEach_WrappedKey_SingleEntry() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        // Insert directly into the backing map to bypass the wrapper logic
        @SuppressWarnings("unchecked")
        Map raw = (Map) map.getWrappedMap();
        raw.put(new CaseInsensitiveMap.CaseInsensitiveString("Banana"), 2);
        List<Map.Entry<String, Integer>> captured = new ArrayList<>();
        map.forEach((k, v) -> captured.add(new AbstractMap.SimpleEntry<>(k, v)));
        assertEquals(1, captured.size());
        assertEquals("Banana", captured.get(0).getKey());
        assertEquals(2, captured.get(0).getValue());
    }

    @Test
    void forEach_WrappedKey_MultipleEntries_Unordered() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        @SuppressWarnings("unchecked")
        Map raw = (Map) map.getWrappedMap();
        raw.put(new CaseInsensitiveMap.CaseInsensitiveString("KeyOne"), 10);
        raw.put(new CaseInsensitiveMap.CaseInsensitiveString("KeyTwo"), 20);
        raw.put(new CaseInsensitiveMap.CaseInsensitiveString("KeyThree"), 30);
        List<Map.Entry<String, Integer>> captured = new ArrayList<>();
        map.forEach((k, v) -> captured.add(new AbstractMap.SimpleEntry<>(k, v)));
        // Convert to a set for order‑agnostic comparison
        Set<Map.Entry<String, Integer>> expected = Set.of(new AbstractMap.SimpleEntry<>("KeyOne", 10), new AbstractMap.SimpleEntry<>("KeyTwo", 20), new AbstractMap.SimpleEntry<>("KeyThree", 30));
        assertEquals(expected, new HashSet<>(captured));
    }

    /**
     * 3. Mixed key types (String and non‑String) **
     */
    @Test
    void forEach_MixedKeyTypes() {
        CaseInsensitiveMap<Object, Object> map = new CaseInsensitiveMap<>();
        // Wrapped String key
        @SuppressWarnings("unchecked")
        Map raw = (Map) map.getWrappedMap();
        raw.put(new CaseInsensitiveMap.CaseInsensitiveString("Alpha"), 100);
        // Plain Integer key
        map.put(42, "Answer");
        // Normal String key (not wrapped because we use put)
        map.put("Beta", 200);
        List<Map.Entry<Object, Object>> captured = new ArrayList<>();
        map.forEach((k, v) -> captured.add(new AbstractMap.SimpleEntry<>(k, v)));
        Set<Map.Entry<Object, Object>> expected = Set.of(new AbstractMap.SimpleEntry<>("Alpha", 100), new AbstractMap.SimpleEntry<>(42, "Answer"), new AbstractMap.SimpleEntry<>("Beta", 200));
        assertEquals(expected, new HashSet<>(captured));
    }

    /**
     * 4. Null keys handling **
     */
    @Test
    void forEach_NullKeyIsPassedUnchanged() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put(null, "nullKeyValue");
        List<Map.Entry<String, String>> captured = new ArrayList<>();
        map.forEach((k, v) -> captured.add(new AbstractMap.SimpleEntry<>(k, v)));
        assertEquals(1, captured.size());
        assertNull(captured.get(0).getKey());
        assertEquals("nullKeyValue", captured.get(0).getValue());
    }

    /**
     * 5. Null values handling **
     */
    @Test
    void forEach_NullValueIsPreserved() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        @SuppressWarnings("unchecked")
        Map raw = (Map) map.getWrappedMap();
        raw.put(new CaseInsensitiveMap.CaseInsensitiveString("Gamma"), null);
        List<Map.Entry<String, String>> captured = new ArrayList<>();
        map.forEach((k, v) -> captured.add(new AbstractMap.SimpleEntry<>(k, v)));
        assertEquals(1, captured.size());
        assertEquals("Gamma", captured.get(0).getKey());
        assertNull(captured.get(0).getValue());
    }

    /**
     * 6. Consumer throws exception (propagation) **
     */
    @Test
    void forEach_ConsumerThrows_ExceptionPropagates() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("X", 1);
        map.put("Y", 2);
        BiConsumer<String, Integer> throwingConsumer = mock(BiConsumer.class);
        doThrow(new IllegalStateException("boom")).when(throwingConsumer).accept("X", 1);
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> map.forEach(throwingConsumer));
        assertEquals("boom", ex.getMessage());
        // Verify that the consumer was invoked only for the first entry before the exception
        verify(throwingConsumer, times(1)).accept("X", 1);
        verifyNoMoreInteractions(throwingConsumer);
    }

    /**
     * 7. Modification of map during iteration **
     */
    @Test
    void forEach_ModifyMapDuringIteration_ThrowsCME() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("A", 1);
        map.put("B", 2);
        BiConsumer<String, Integer> modifier = (k, v) -> {
            // Mutate the map on the first call
            if ("A".equals(k)) {
                map.put("C", 3);
            }
        };
        assertThrows(ConcurrentModificationException.class, () -> map.forEach(modifier));
    }

    /**
     * 8. Order preservation with LinkedHashMap backing **
     */
    @Test
    void forEach_OrderPreserved_WithLinkedHashMapBacking() {
        // Default backing map is a LinkedHashMap (as per API docs)
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("First", 1);
        map.put("Second", 2);
        map.put("Third", 3);
        List<String> observedOrder = new ArrayList<>();
        map.forEach((k, v) -> observedOrder.add(k));
        assertEquals(List.of("First", "Second", "Third"), observedOrder, "Iteration order should match insertion order for LinkedHashMap backing");
    }

    /**
     * 9. ClassCastException due to wrapped key type mismatch **
     */
    @Test
    void forEach_WrappedKeyTypeMismatch_ThrowsClassCastException() {
        CaseInsensitiveMap<Integer, String> map = new CaseInsensitiveMap<>();
        // Insert a raw CaseInsensitiveString into the underlying map
        @SuppressWarnings("unchecked")
        Map raw = (Map) map.getWrappedMap();
        raw.put(new CaseInsensitiveMap.CaseInsensitiveString("123"), "value");
        // The forEach implementation will try to cast the unwrapped String "123" to Integer
        assertThrows(ClassCastException.class, () -> map.forEach((k, v) -> {
            // No-op; we just want the iteration to trigger the cast
        }));
    }

    /**
     * 10. ClassCastException due to non‑wrapped key type mismatch **
     */
    @Test
    void forEach_NonWrappedKeyTypeMismatch_ThrowsClassCastException() {
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        // Directly insert an Integer key into the backing map
        @SuppressWarnings("unchecked")
        Map raw = (Map) map.getWrappedMap();
        raw.put(42, 100);
        // The forEach implementation will assign the Integer key to a variable of type String
        assertThrows(ClassCastException.class, () -> map.forEach((k, v) -> {
            // No-op; iteration itself triggers the cast
        }));
    }
}
