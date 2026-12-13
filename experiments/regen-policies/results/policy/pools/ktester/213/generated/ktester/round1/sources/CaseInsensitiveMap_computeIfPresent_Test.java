package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.function.BiFunction;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.function.Function;

@ExtendWith(MockitoExtension.class)
class CaseInsensitiveMap_computeIfPresent_Test {

    private CaseInsensitiveMap<String, String> map;

    @BeforeEach
    void setupBeforeEach() {
        map = new CaseInsensitiveMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset static cache configuration to avoid cross‑test interference
        CaseInsensitiveMap.setMaxCacheLengthString(100);
        CaseInsensitiveMap.replaceCache(new LRUCache<>(5000, LRUCache.StrategyType.THREADED));
    }

    @Test
    void computeIfPresent_updatesValueAndPreservesOriginalKeyCase() {
        // given
        map.put("Key", "Original");
        @SuppressWarnings("unchecked")
        BiFunction<String, String, String> remapping = mock(BiFunction.class);
        when(remapping.apply(anyString(), anyString())).thenAnswer(invocation -> {
            String key = invocation.getArgument(0);
            String oldVal = invocation.getArgument(1);
            // verify that the key passed to the function is the *original* key, not the lookup key
            assertEquals("Key", key, "Remapping function should receive the original key case");
            return oldVal + "-Updated";
        });
        // when
        String result = map.computeIfPresent("kEy", remapping);
        // then
        assertEquals("Original-Updated", result);
        assertEquals("Original-Updated", map.get("KEY"));
        verify(remapping, times(1)).apply(anyString(), anyString());
    }

    @Test
    void computeIfPresent_keyAbsent_returnsNullAndDoesNotInvokeFunction() {
        // given
        @SuppressWarnings("unchecked")
        BiFunction<String, String, String> remapping = mock(BiFunction.class);
        // when
        String result = map.computeIfPresent("missing", remapping);
        // then
        assertNull(result);
        verifyNoInteractions(remapping);
    }

    @Test
    void computeIfPresent_nonStringKey_behavesLikeRegularMap() {
        // given
        CaseInsensitiveMap<Integer, String> intMap = new CaseInsensitiveMap<>();
        intMap.put(42, "Answer");
        @SuppressWarnings("unchecked")
        BiFunction<Integer, String, String> remapping = mock(BiFunction.class);
        when(remapping.apply(eq(42), eq("Answer"))).thenReturn("Updated");
        // when
        String result = intMap.computeIfPresent(42, remapping);
        // then
        assertEquals("Updated", result);
        assertEquals("Updated", intMap.get(42));
        verify(remapping, times(1)).apply(eq(42), eq("Answer"));
    }

    @Test
    void computeIfPresent_nullRemappingFunction_throwsNPE() {
        // given
        map.put("test", "value");
        // when / then
        assertThrows(NullPointerException.class, () -> map.computeIfPresent("test", null));
    }

    @Test
    void computeIfPresent_keyPresent_remappingReturnsNewNonNullValue() {
        // given
        map.put("Apple", "fruit");
        BiFunction<String, String, String> remapping = (k, v) -> v + "_updated";
        // when
        String result = map.computeIfPresent("Apple", remapping);
        // then
        assertEquals("fruit_updated", result);
        assertEquals("fruit_updated", map.get("Apple"));
    }

    @Test
    void computeIfPresent_keyPresent_remappingReturnsNull_removesEntry() {
        // given
        map.put("Banana", "fruit");
        BiFunction<String, String, String> remapping = (k, v) -> null;
        // when
        String result = map.computeIfPresent("Banana", remapping);
        // then
        assertNull(result);
        assertFalse(map.containsKey("Banana"));
    }

    @Test
    void computeIfPresent_keyAbsent_functionNotInvoked() {
        // given
        @SuppressWarnings("unchecked")
        BiFunction<String, String, String> remapping = mock(BiFunction.class);
        doThrow(new AssertionError("function should not be called")).when(remapping).apply(any(), any());
        // when
        String result = map.computeIfPresent("Cherry", remapping);
        // then
        assertNull(result);
        verifyNoInteractions(remapping);
    }

    @Test
    void computeIfPresent_caseInsensitiveLookup_stringKeyUpperCaseStored() {
        // given: store the key in upper case
        map.put("MANGO", "mango");
        BiFunction<String, String, String> remapping = (k, v) -> v.toUpperCase();
        // when: lookup with a lower‑case key
        String result = map.computeIfPresent("mango", remapping);
        // then
        assertEquals("MANGO", result);
        // the original stored key case must stay upper‑case
        assertEquals("MANGO", map.get("MANGO"));
    }

    @Test
    void computeIfPresent_nullKey_propagatesNullPointerException() {
        // given
        map.put("someKey", "value");
        // when / then
        assertThrows(NullPointerException.class, () -> map.computeIfPresent(null, (k, v) -> "ignored"));
    }

//     @Test
//     void computeIfPresent_wrapBiFunctionForKey_originalCaseInsensitiveStringPassed() {
//         // given
//         CaseInsensitiveString cisKey = new CaseInsensitiveString("PeAr");
//         map.put(cisKey, "pear");
//         @SuppressWarnings("unchecked")
//         BiFunction<Object, String, String> remapping = mock(BiFunction.class);
//         when(remapping.apply(any(), any())).thenAnswer(invocation -> {
//             Object key = invocation.getArgument(0);
//             assertTrue(key instanceof CaseInsensitiveString, "Remapping function must receive the original CaseInsensitiveString");
//             return invocation.getArgument(1) + "_checked";
//         });
//         // when
//         String result = map.computeIfPresent(new CaseInsensitiveString("PeAr"), remapping);
//         // then
//         assertEquals("pear_checked", result);
//         assertEquals("pear_checked", map.get(cisKey));
//         verify(remapping, times(1)).apply(any(), any());
//     }

    @Test
    void computeIfPresent_keyPresentNullExistingValue_remappingReturnsNonNull() {
        // given
        map.put("Lemon", null);
        BiFunction<String, String, String> remapping = (k, v) -> v == null ? "sour" : v;
        // when
        String result = map.computeIfPresent("Lemon", remapping);
        // then
        assertEquals("sour", result);
        assertEquals("sour", map.get("Lemon"));
    }

    @Test
    void computeIfPresent_keyPresentNullExistingValue_remappingReturnsNull_removesEntry() {
        // given
        map.put("Lime", null);
        BiFunction<String, String, String> remapping = (k, v) -> null;
        // when
        String result = map.computeIfPresent("Lime", remapping);
        // then
        assertNull(result);
        assertFalse(map.containsKey("Lime"));
    }

    @Test
    void computeIfPresent_remappingFunctionThrowsException_mapUnchanged() {
        // given
        map.put("Orange", "orange");
        BiFunction<String, String, String> remapping = (k, v) -> {
            throw new IllegalStateException("boom");
        };
        // when / then
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> map.computeIfPresent("Orange", remapping));
        assertEquals("boom", ex.getMessage());
        // map must remain unchanged
        assertEquals("orange", map.get("Orange"));
    }

    @Test
    void computeIfPresent_keyAbsent_nonStringKey_functionNotInvoked() {
        // given
        CaseInsensitiveMap<Integer, String> intMap = new CaseInsensitiveMap<>();
        @SuppressWarnings("unchecked")
        BiFunction<Integer, String, String> remapping = mock(BiFunction.class);
        doThrow(new AssertionError("must not be called")).when(remapping).apply(any(), any());
        // when
        String result = intMap.computeIfPresent(99, remapping);
        // then
        assertNull(result);
        verifyNoInteractions(remapping);
    }

    @Test
    void computeIfPresent_keyPresent_remappingReturnsSameValue_noChange() {
        // given
        map.put("Grape", "purple");
        // identity
        BiFunction<String, String, String> remapping = (k, v) -> v;
        // when
        String result = map.computeIfPresent("Grape", remapping);
        // then
        assertEquals("purple", result);
        assertEquals("purple", map.get("Grape"));
    }

    @Test
    void computeIfPresent_caseInsensitiveLookup_storedLowerCase() {
        // given: store key in lower case
        map.put("peach", "peach");
        BiFunction<String, String, String> remapping = (k, v) -> v + "_fresh";
        // when: lookup with mixed case
        String result = map.computeIfPresent("PeAcH", remapping);
        // then
        assertEquals("peach_fresh", result);
        assertEquals("peach_fresh", map.get("peach"));
    }

    @Test
    void computeIfPresent_nonStringCharSequenceKey_noConversion() {
        // given
        CaseInsensitiveMap<StringBuilder, String> sbMap = new CaseInsensitiveMap<>();
        StringBuilder sbKey = new StringBuilder("KiWi");
        sbMap.put(sbKey, "fruit");
        BiFunction<StringBuilder, String, String> remapping = (k, v) -> v + "_tasty";
        // when
        String result = sbMap.computeIfPresent(sbKey, remapping);
        // then
        assertEquals("fruit_tasty", result);
        assertEquals("fruit_tasty", sbMap.get(sbKey));
    }

    @Test
    void computeIfPresent_emptyMap_returnsNullWithoutCallingFunction() {
        // given: map is empty
        @SuppressWarnings("unchecked")
        BiFunction<String, String, String> remapping = mock(BiFunction.class);
        doThrow(new AssertionError("function should not be called")).when(remapping).apply(any(), any());
        // when
        String result = map.computeIfPresent("Papaya", remapping);
        // then
        assertNull(result);
        verifyNoInteractions(remapping);
    }

    @Test
    void computeIfPresent_nullRemappingFunction_throwsNullPointerException() {
        // given
        map.put("Apple", "fruit");
        // when / then
        assertThrows(NullPointerException.class, () -> map.computeIfPresent("Apple", null));
    }
}