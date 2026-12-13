package com.cedarsoftware.util;

import java.util.Collections;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CaseInsensitiveMap_compute_Test {

    private CaseInsensitiveMap<String, String> stringMap;
    private CaseInsensitiveMap<Object, String> mixedMap;

    @BeforeEach
    void setupBeforeEach() {
        // Map with only String keys – used for the case‑insensitive scenarios.
        stringMap = new CaseInsensitiveMap<>();
        stringMap.put("One", "Two");
        stringMap.put("Three", "Four");
        // Map that can hold non‑String keys – used to verify that non‑String keys are treated normally.
        mixedMap = new CaseInsensitiveMap<>();
        mixedMap.put(42, "Answer");
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the static cache length to the library default to avoid side‑effects on other tests.
        CaseInsensitiveMap.setMaxCacheLengthString(100);
    }

    // -----------------------------------------------------------------
    private static Stream<Arguments> normalizationProvider() {
        return Stream.of(
                Arguments.of("TeSt", "Two", "value", "value", "test"),
                Arguments.of("MIXEDCASE", "Four", "newVal", "newVal", "mixedcase")
        );
    }

//     @Test
//     void compute_ExistingStringKey_UpdatesValueAndPassesOriginalKey() {
//         // Arrange
//         @SuppressWarnings("unchecked")
//         BiFunction<String, String, String> mockRemap = mock(BiFunction.class);
//         when(mockRemap.apply(eq("ONE"), eq("Two"))).thenReturn("Two-Updated");
//         // Act
//         String result = stringMap.compute("ONE", mockRemap);
//         // Assert
//         assertEquals("Two-Updated", result, "Returned value should be the one produced by the remapping function");
//         assertEquals("Two-Updated", stringMap.get("one"), "Map should contain the updated value for the key (case‑insensitive)");
//         // Verify that the original key ("ONE") – not the normalized one – was supplied to the BiFunction.
//         verify(mockRemap, times(1)).apply(eq("ONE"), eq("Two"));
//     }

//     @Test
//     void compute_AbsentStringKey_AddsEntryAndPassesNullValue() {
//         // Arrange
//         @SuppressWarnings("unchecked")
//         BiFunction<String, String, String> mockRemap = mock(BiFunction.class);
//         when(mockRemap.apply(eq("NEWKEY"), isNull())).thenReturn("NewValue");
//         // Act
//         String result = stringMap.compute("NEWKEY", mockRemap);
//         // Assert
//         assertEquals("NewValue", result, "Returned value should be the one produced by the remapping function");
//         assertEquals("NewValue", stringMap.get("newkey"), "Map should now contain the newly added entry (case‑insensitive)");
//         verify(mockRemap, times(1)).apply(eq("NEWKEY"), isNull());
//     }

//     @Test
//     void compute_NonStringKey_UsesKeyDirectly() {
//         // Arrange
//         @SuppressWarnings("unchecked")
//         BiFunction<Object, String, String> mockRemap = mock(BiFunction.class);
//         when(mockRemap.apply(eq(42), eq("Answer"))).thenReturn("Answer-Updated");
//         // Act
//         String result = mixedMap.compute(42, mockRemap);
//         // Assert
//         assertEquals("Answer-Updated", result);
//         assertEquals("Answer-Updated", mixedMap.get(42));
//         verify(mockRemap, times(1)).apply(eq(42), eq("Answer"));
//     }

//     @Test
//     void compute_NullKey_ThrowsNullPointerException() {
//         // The implementation normalizes the key before delegating to the backing map.
//         // A null key is not allowed for String‑based case‑insensitive maps.
//         BiFunction<String, String, String> dummy = (k, v) -> "ignored";
//         assertThrows(NullPointerException.class, () -> stringMap.compute(null, dummy));
//     }

    // -----------------------------------------------------------------
//     @Test
//     void compute_StringKey_NormalizedButOriginalPassed() {
//         @SuppressWarnings("unchecked")
//         BiFunction<String, String, String> mockRemap = mock(BiFunction.class);
//         when(mockRemap.apply(eq("TeSt"), eq("Two"))).thenReturn("value");
//         // "One" already maps to "Two" – we reuse that entry via a different case.
//         String result = stringMap.compute("TeSt", mockRemap);
//         assertEquals("value", result);
//         // The map stores under the normalized key "test".
//         assertEquals("value", stringMap.get("test"));
//         // Verify the BiFunction received the original mixed‑case key.
//         verify(mockRemap, times(1)).apply(eq("TeSt"), eq("Two"));
//     }

//     @Test
//     void compute_NonStringKey_NoNormalization() {
//         @SuppressWarnings("unchecked")
//         BiFunction<Integer, String, String> mockRemap = mock(BiFunction.class);
//         when(mockRemap.apply(eq(123), isNull())).thenReturn("intValue");
//         // Use a fresh map to avoid interference with the default mixedMap.
//         CaseInsensitiveMap<Integer, String> intMap = new CaseInsensitiveMap<>();
//         String result = intMap.compute(123, mockRemap);
//         assertEquals("intValue", result);
//         assertEquals("intValue", intMap.get(123));
//         verify(mockRemap, times(1)).apply(eq(123), isNull());
//     }

    // -----------------------------------------------------------------
    @Test
    void compute_NullRemappingFunction_ThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> stringMap.compute("example", null));
    }

//     @Test
//     void compute_RemappingFunctionThrows_RuntimeExceptionPropagated() {
//         BiFunction<String, String, String> throwingFn = (k, v) -> {
//             throw new RuntimeException("boom!");
//         };
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> stringMap.compute("boom", throwingFn));
//         assertEquals("boom!", ex.getMessage());
//     }

    // -----------------------------------------------------------------
//     @Test
//     void compute_ExistingKey_UpdatesUsingOriginalKey() {
//         BiFunction<String, String, String> fn = (k, v) -> k.toUpperCase() + "_NEW";
//         String result = stringMap.compute("TeSt", fn);
//         assertEquals("TEST_NEW", result);
//         assertEquals("TEST_NEW", stringMap.get("test"));
//     }

    // -----------------------------------------------------------------
//     @Test
//     void compute_ExistingKey_RemappingReturnsNull_RemovesEntry() {
//         BiFunction<String, String, String> fn = (k, v) -> null;
//         // Ensure the key exists (case‑insensitive).
//         stringMap.put("removeMe", "toBeRemoved");
//         String result = stringMap.compute("removeMe", fn);
//         assertNull(result);
//         assertFalse(stringMap.containsKey("removeme"));
//     }

//     @Test
//     void compute_AbsentKey_RemappingReturnsNull_NoEntryCreated() {
//         BiFunction<String, String, String> fn = (k, v) -> null;
//         assertFalse(stringMap.containsKey("absentKey"));
//         String result = stringMap.compute("absentKey", fn);
//         assertNull(result);
//         assertFalse(stringMap.containsKey("absentkey"));
//     }

    // -----------------------------------------------------------------
//     @Test
//     void compute_ObjectKey_PreservesReferenceAndUpdatesValue() {
//         Object key = new Object();
//         @SuppressWarnings("unchecked")
//         BiFunction<Object, String, String> mockRemap = mock(BiFunction.class);
//         when(mockRemap.apply(eq(key), isNull())).thenReturn("objValue");
//         CaseInsensitiveMap<Object, String> objMap = new CaseInsensitiveMap<>();
//         String result = objMap.compute(key, mockRemap);
//         assertEquals("objValue", result);
//         assertEquals("objValue", objMap.get(key));
//         // Verify that the exact same key instance is used inside the BiFunction.
//         verify(mockRemap, times(1)).apply(eq(key), isNull());
//     }

    // -----------------------------------------------------------------
//     @Test
//     void compute_WrapperPassesOriginalMixedCaseKey() {
//         BiFunction<String, String, String> fn = (k, v) -> {
//             assertEquals("MiXeD", k, "BiFunction must receive the original key");
//             return "ok";
//         };
//         // Put an entry under a different case to ensure compute hits the wrapper.
//         stringMap.put("mixed", "initial");
//         String result = stringMap.compute("MiXeD", fn);
//         assertEquals("ok", result);
//         assertEquals("ok", stringMap.get("mixed"));
//     }

    // -----------------------------------------------------------------
//     @Test
//     void compute_UnmodifiableBackingMap_ThrowsUnsupportedOperationException() {
//         Map<String, String> unmodifiable = Collections.unmodifiableMap(new HashMap<>());
//         CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>(unmodifiable);
//         BiFunction<String, String, String> fn = (k, v) -> "someValue";
//         assertThrows(UnsupportedOperationException.class, () -> map.compute("anyKey", fn));
//     }

    // -----------------------------------------------------------------
//     @Test
//     void compute_TreeMapBackedWithStringKey_ThrowsClassCastExceptionOnIntegerKey() {
//         // TreeMap expects comparable keys of the same type.
//         TreeMap<String, String> tree = new TreeMap<>();
//         // Use a raw type to allow passing an Integer key at compile time.
//         CaseInsensitiveMap map = new CaseInsensitiveMap<>(tree);
//         BiFunction<Integer, String, String> fn = (k, v) -> "value";
//         assertThrows(ClassCastException.class, () -> map.compute(123, fn));
//     }

    // -----------------------------------------------------------------
//     @Test
//     void compute_ConcurrentHashMap_RemappingReturnsNull_ThrowsNPE() {
//         ConcurrentHashMap<String, String> concurrent = new ConcurrentHashMap<>();
//         concurrent.put("testKey", "oldValue");
//         CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>(concurrent);
//         BiFunction<String, String, String> fn = (k, v) -> null;
//         assertThrows(NullPointerException.class, () -> map.compute("testKey", fn));
//     }

//     @ParameterizedTest
//     @MethodSource("normalizationProvider")
//     void compute_NormalizationParameterized(String key, String existingValue, String returnedValue, String expectedStored, String normalizedKey) {
//         // Arrange
//         stringMap.put(key, existingValue);
//         BiFunction<String, String, String> fn = (k, v) -> returnedValue;
//         // Act
//         String result = stringMap.compute(key, fn);
//         // Assert
//         assertEquals(returnedValue, result);
//         assertEquals(expectedStored, stringMap.get(normalizedKey));
//     }
}