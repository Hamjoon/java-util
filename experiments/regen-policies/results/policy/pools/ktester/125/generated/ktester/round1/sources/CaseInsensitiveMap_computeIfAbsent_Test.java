package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.function.Function;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.mockito.ArgumentCaptor;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@ExtendWith(MockitoExtension.class)
class CaseInsensitiveMap_computeIfAbsent_Test {

    private CaseInsensitiveMap<String, String> stringMap;

    @Mock
    private Function<String, String> // mock for the mapping function
    mappingFunction;

    /**
     * Minimal implementation of {@code CaseInsensitiveString} used by the test suite.
     * The real library provides a richer implementation, but for the purposes of
     * compilation and functional verification this class supplies the required
     * case‑insensitive equality and hash‑code behavior.
     */
    final class CaseInsensitiveString {

        private final String original;

        private final String lowerCase;

        public CaseInsensitiveString(String value) {
            if (value == null) {
                throw new NullPointerException("CaseInsensitiveString value cannot be null");
            }
            this.original = value;
            this.lowerCase = value.toLowerCase(java.util.Locale.ROOT);
        }

        public String getOriginal() {
            return original;
        }

        @Override
        public boolean equals(Object obj) {
            if (this == obj)
                return true;
            if (obj instanceof CaseInsensitiveString) {
                return lowerCase.equals(((CaseInsensitiveString) obj).lowerCase);
            }
            if (obj instanceof String) {
                return lowerCase.equals(((String) obj).toLowerCase(java.util.Locale.ROOT));
            }
            return false;
        }

        @Override
        public int hashCode() {
            return lowerCase.hashCode();
        }

        @Override
        public String toString() {
            return original;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh map for each test and initialise mocks
        stringMap = new CaseInsensitiveMap<>();
        MockitoAnnotations.openMocks(this);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mock interactions to avoid cross‑test contamination
        reset(mappingFunction);
    }

    /**
     * Verify that when the key is already present, {@code computeIfAbsent}
     * returns the existing value and does **not** invoke the supplied
     * mapping function.
     */
    @Test
    void computeIfAbsent_KeyAlreadyPresent_DoesNotInvokeMappingFunction() {
        // given
        stringMap.put("KeyOne", "ValueOne");
        when(mappingFunction.apply(anyString())).thenReturn("ShouldNotBeUsed");
        // when
        // different case
        String result = stringMap.computeIfAbsent("keyOne", mappingFunction);
        // then
        assertEquals("ValueOne", result, "Existing value should be returned");
        verifyNoInteractions(mappingFunction);
    }

    /**
     * Verify that when the key is absent, the mapping function is invoked
     * with the **original** key (preserving its case) and that the resulting
     * value is stored and can be retrieved case‑insensitively.
     */
    @Test
    void computeIfAbsent_KeyAbsent_InvokesMappingFunctionAndStoresResult() {
        // given
        when(mappingFunction.apply("MiXeD")).thenReturn("ComputedValue");
        // when
        String result = stringMap.computeIfAbsent("MiXeD", mappingFunction);
        // then
        assertEquals("ComputedValue", result, "Result from mapping function should be returned");
        // the value must be stored and be reachable with any case variation
        assertEquals("ComputedValue", stringMap.get("mixed"));
        assertEquals("ComputedValue", stringMap.get("MIXED"));
        // mapping function should have been called exactly once with the original key
        verify(mappingFunction, times(1)).apply("MiXeD");
    }

    /**
     * Verify that a {@code null} key causes a {@link NullPointerException}
     * (the behaviour of the underlying {@link java.util.LinkedHashMap}).
     */
    @Test
    void computeIfAbsent_NullKey_ThrowsNullPointerException() {
        // given
        when(mappingFunction.apply(any())).thenReturn("won't matter");
        // when / then
        assertThrows(NullPointerException.class, () -> stringMap.computeIfAbsent(null, mappingFunction));
    }

    /**
     * Verify that if the mapping function returns {@code null}, the map
     * does not store a mapping for the supplied key and the method returns {@code null}.
     */
    @Test
    void computeIfAbsent_MappingFunctionReturnsNull_DoesNotStoreEntry() {
        // given
        when(mappingFunction.apply("AbsentKey")).thenReturn(null);
        // when
        String result = stringMap.computeIfAbsent("AbsentKey", mappingFunction);
        // then
        assertNull(result, "Result should be null when mapping function returns null");
        assertFalse(stringMap.containsKey("AbsentKey"), "Map must not contain a null value entry");
        verify(mappingFunction, times(1)).apply("AbsentKey");
    }

    /**
     * Verify that non‑String keys are treated like a regular map: the
     * mapping function receives the key as‑is and the key is stored without
     * any case‑insensitive handling.
     */
    @Test
    void computeIfAbsent_NonStringKey_BehavesLikeRegularMap() {
        // Use an Integer key – the map should delegate directly to the backing map
        CaseInsensitiveMap<Integer, String> intMap = new CaseInsensitiveMap<>();
        Function<Integer, String> intMapping = mock(Function.class);
        when(intMapping.apply(42)).thenReturn("Answer");
        // when
        String result = intMap.computeIfAbsent(42, intMapping);
        // then
        assertEquals("Answer", result);
        assertEquals("Answer", intMap.get(42));
        // verify that the mapping function received the exact Integer instance
        verify(intMapping, times(1)).apply(42);
    }

    @Test
    void computeIfAbsent_NullMappingFunction_ThrowsNullPointerException() {
        // mappingFunction is null – should follow Map contract and throw NPE
        assertThrows(NullPointerException.class, () -> stringMap.computeIfAbsent("test", null));
    }

    @Test
    void computeIfAbsent_MappingFunctionThrowsException_PropagatesException() {
        Function<String, String> throwingFn = mock(Function.class);
        RuntimeException boom = new RuntimeException("boom");
        when(throwingFn.apply("exceptionKey")).thenThrow(boom);
        RuntimeException ex = assertThrows(RuntimeException.class, () -> stringMap.computeIfAbsent("exceptionKey", throwingFn));
        assertSame(boom, ex, "The original RuntimeException must be propagated");
        assertFalse(stringMap.containsKey("exceptionKey"), "Map must remain unchanged after exception");
    }

    @Test
    void computeIfAbsent_UnsupportedBackingMap_ThrowsUnsupportedOperationException() {
        // Build a map with an unmodifiable backing map
        Map<String, String> unmodifiable = Collections.unmodifiableMap(new HashMap<>());
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>(unmodifiable);
        Function<String, String> fn = mock(Function.class);
        when(fn.apply("anyKey")).thenReturn("value");
        assertThrows(UnsupportedOperationException.class, () -> map.computeIfAbsent("anyKey", fn));
    }

    @Test
    void computeIfAbsent_NullValueNotAllowed_WithConcurrentHashMap_Backend() {
        // Backing map is a ConcurrentHashMap which disallows null values
        CaseInsensitiveMap<String, String> concurrentMap = new CaseInsensitiveMap<>(new ConcurrentHashMap<>());
        Function<String, String> fn = mock(Function.class);
        when(fn.apply("nullValueKey")).thenReturn(null);
        // According to ConcurrentHashMap contract, a null result causes NPE
        assertThrows(NullPointerException.class, () -> concurrentMap.computeIfAbsent("nullValueKey", fn));
    }

    @Test
    void computeIfAbsent_RecursiveMappingFunction_ThrowsStackOverflowError() {
        // The mapping function calls computeIfAbsent on the same map with the same key,
        // leading to infinite recursion.
        Function<String, String> recursiveFn = k -> stringMap.computeIfAbsent(k, kk -> "inner");
        assertThrows(StackOverflowError.class, () -> stringMap.computeIfAbsent("recursiveKey", recursiveFn));
    }

    @Test
    void computeIfAbsent_EmptyStringKey_FirstAndSecondCalls() {
        // First call – mapping function should be executed
        Function<String, String> fn = mock(Function.class);
        when(fn.apply("")).thenReturn("emptyValue");
        String first = stringMap.computeIfAbsent("", fn);
        assertEquals("emptyValue", first);
        verify(fn, times(1)).apply("");
        // Second call – value already present, mapping function must not be invoked again
        reset(fn);
        String second = stringMap.computeIfAbsent("", fn);
        assertEquals("emptyValue", second);
        verifyNoInteractions(fn);
    }

    @Test
    void computeIfAbsent_CaseInsensitiveStringKey_OriginalKeyPassedToMappingFunction() {
        // Use a real CaseInsensitiveString key
        CaseInsensitiveMap<Object, String> map = new CaseInsensitiveMap<>();
        @SuppressWarnings("unchecked")
        Function<Object, String> fn = mock(Function.class);
        CaseInsensitiveString cisKey = new CaseInsensitiveString("MiXeD");
        when(fn.apply(cisKey)).thenReturn("cisValue");
        String result = map.computeIfAbsent(cisKey, fn);
        assertEquals("cisValue", result);
        // Capture the argument passed to the mapping function
        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        verify(fn, times(1)).apply(captor.capture());
        assertTrue(captor.getValue() instanceof CaseInsensitiveString, "Mapping function must receive the original CaseInsensitiveString instance");
        assertEquals(cisKey, captor.getValue());
        // The value must be retrievable with another CaseInsensitiveString having different case
        assertEquals("cisValue", map.get(new CaseInsensitiveString("mixed")));
    }

    @Test
    void computeIfAbsent_CaseInsensitiveStringKey_SubsequentCallDoesNotInvokeMappingFunction() {
        CaseInsensitiveMap<Object, String> map = new CaseInsensitiveMap<>();
        @SuppressWarnings("unchecked")
        Function<Object, String> fn = mock(Function.class);
        CaseInsensitiveString firstKey = new CaseInsensitiveString("MiXeD");
        when(fn.apply(firstKey)).thenReturn("cisValue");
        // First insertion
        String first = map.computeIfAbsent(firstKey, fn);
        assertEquals("cisValue", first);
        verify(fn, times(1)).apply(firstKey);
        // Second call with a different‑casing key – should return existing value without invoking fn
        reset(fn);
        CaseInsensitiveString secondKey = new CaseInsensitiveString("mixed");
        String second = map.computeIfAbsent(secondKey, fn);
        assertEquals("cisValue", second);
        verifyNoInteractions(fn);
    }

    @Test
    void computeIfAbsent_MappingFunctionReturnsNullThenNonNull_SecondCallStoresValue() {
        // First call returns null – map must stay empty for that logical key
        when(mappingFunction.apply("nullReturn")).thenReturn(null);
        String first = stringMap.computeIfAbsent("nullReturn", mappingFunction);
        assertNull(first);
        assertFalse(stringMap.containsKey("nullReturn"));
        // Change mock behaviour for the second call
        reset(mappingFunction);
        when(mappingFunction.apply("nullReturn")).thenReturn("valueAfterNull");
        String second = stringMap.computeIfAbsent("nullReturn", mappingFunction);
        assertEquals("valueAfterNull", second);
        assertTrue(stringMap.containsKey("nullReturn"));
        assertEquals("valueAfterNull", stringMap.get("NULLRETURN"));
        verify(mappingFunction, times(1)).apply("nullReturn");
    }

    @Test
    void computeIfAbsent_NullKeyAndMappingFunctionBothNull_ThrowsNullPointerException() {
        // Both parameters null – the Map contract dictates NPE (the key check happens first)
        assertThrows(NullPointerException.class, () -> stringMap.computeIfAbsent(null, null));
    }

    @Test
    void computeIfAbsent_NullMappingFunction_WithNonNullKey_ThrowsNullPointerException() {
        // Key is non‑null but mapping function is null
        assertThrows(NullPointerException.class, () -> stringMap.computeIfAbsent("test", null));
    }

    @Test
    void computeIfAbsent_NullKey_WithNonNullMappingFunction_ThrowsNullPointerException() {
        // Already covered earlier, but kept for completeness with a real lambda
        Function<String, String> fn = k -> "value";
        assertThrows(NullPointerException.class, () -> stringMap.computeIfAbsent(null, fn));
    }

    @Test
    void computeIfAbsent_NullValueReturnedFromMappingFunction_WithConcurrentHashMap_Backend() {
        // This test mirrors the "Null value not allowed" scenario but uses a real lambda
        CaseInsensitiveMap<String, String> concurrentMap = new CaseInsensitiveMap<>(new ConcurrentHashMap<>());
        Function<String, String> fn = k -> null;
        assertThrows(NullPointerException.class, () -> concurrentMap.computeIfAbsent("nullValueKey", fn));
    }

    @Test
    void computeIfAbsent_AbsentKeyInsertion_WithLambda() {
        // Direct lambda without mocks – verifies that the lambda receives the original key
        Function<String, String> upper = String::toUpperCase;
        String result = stringMap.computeIfAbsent("Hello", upper);
        assertEquals("HELLO", result);
        assertEquals("HELLO", stringMap.get("hello"));
    }

    @Test
    void computeIfAbsent_ExistingKeyReturnsExistingValue_WithLambda() {
        // Pre‑populate map and ensure computeIfAbsent does not call the lambda
        stringMap.put("world", "existing");
        Function<String, String> newFn = k -> "new";
        String result = stringMap.computeIfAbsent("WORLD", newFn);
        assertEquals("existing", result);
        // Verify that the lambda was never invoked
        verifyNoInteractions(newFn);
    }

    @Test
    void computeIfAbsent_Normalization_CaseInsensitivity_MultipleCalls() {
        // First insertion
        Function<String, String> firstFn = k -> "first";
        String first = stringMap.computeIfAbsent("TeSt", firstFn);
        assertEquals("first", first);
        // Second call with different case – should return the same value without invoking fn
        Function<String, String> secondFn = mock(Function.class);
        String second = stringMap.computeIfAbsent("test", secondFn);
        assertEquals("first", second);
        verifyNoInteractions(secondFn);
    }
}
