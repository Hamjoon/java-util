package com.cedarsoftware.util;

import java.util.function.Function;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.ConcurrentHashMap;
import org.junit.jupiter.api.AfterEach;
import java.util.HashMap;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.Collections;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class CaseInsensitiveMap_computeIfAbsent_Test {

    private CaseInsensitiveMap<String, String> stringMap;

//     @Mock
    private Function<String, String> // mock for the mapping function
    mappingFunction;

    /**
     * Backing map – by default a {@link LinkedHashMap}.
     */
//     private final Map<Object, V> map;

    /**
     * Simple case‑insensitive wrapper used for String keys.
     */
    private static final class CaseInsensitiveString {

        private final String original;

        private final String lowerCase;

        CaseInsensitiveString(String value) {
            if (value == null)
                throw new NullPointerException("CaseInsensitiveString value cannot be null");
            this.original = value;
            this.lowerCase = value.toLowerCase(java.util.Locale.ROOT);
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (o instanceof CaseInsensitiveString)
                return lowerCase.equals(((CaseInsensitiveString) o).lowerCase);
            if (o instanceof String)
                return lowerCase.equals(((String) o).toLowerCase(java.util.Locale.ROOT));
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
        // Initialise a fresh map for each test; Mockito annotations are processed by the extension
        stringMap = new CaseInsensitiveMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mock interactions to avoid cross‑test contamination
        reset(mappingFunction);
    }

    /**
     * Convert a user supplied key to the internal representation.
     */
    private Object toInternalKey(Object key) {
        if (key instanceof String)
            return new CaseInsensitiveString((String) key);
        return key;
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
        assertEquals("ComputedValue", stringMap.get("mixed"));
        assertEquals("ComputedValue", stringMap.get("MIXED"));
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
        assertFalse(stringMap.containsKey("AbsentKey"), "Map must not contain a null‑value entry");
        verify(mappingFunction, times(1)).apply("AbsentKey");
    }

    /**
     * Verify that non‑String keys are treated like a regular map: the
     * mapping function receives the key as‑is and the key is stored without
     * any case‑insensitive handling.
     */
    @Test
    void computeIfAbsent_NonStringKey_BehavesLikeRegularMap() {
        CaseInsensitiveMap<Integer, String> intMap = new CaseInsensitiveMap<>();
        @SuppressWarnings("unchecked")
        Function<Integer, String> intMapping = mock(Function.class);
        when(intMapping.apply(42)).thenReturn("Answer");
        // when
        String result = intMap.computeIfAbsent(42, intMapping);
        // then
        assertEquals("Answer", result);
        assertEquals("Answer", intMap.get(42));
        verify(intMapping, times(1)).apply(42);
    }

    @Test
    void computeIfAbsent_NullMappingFunction_ThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> stringMap.computeIfAbsent("test", null));
    }

    @Test
    void computeIfAbsent_MappingFunctionThrowsException_PropagatesException() {
        @SuppressWarnings("unchecked")
        Function<String, String> throwingFn = mock(Function.class);
        RuntimeException boom = new RuntimeException("boom");
        when(throwingFn.apply("exceptionKey")).thenThrow(boom);
        RuntimeException ex = assertThrows(RuntimeException.class, () -> stringMap.computeIfAbsent("exceptionKey", throwingFn));
        assertSame(boom, ex, "The original RuntimeException must be propagated");
        assertFalse(stringMap.containsKey("exceptionKey"), "Map must remain unchanged after exception");
    }

    @Test
    void computeIfAbsent_UnsupportedBackingMap_ThrowsUnsupportedOperationException() {
        Map<String, String> unmodifiable = Collections.unmodifiableMap(new HashMap<>());
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>(unmodifiable);
        @SuppressWarnings("unchecked")
        Function<String, String> fn = mock(Function.class);
        when(fn.apply("anyKey")).thenReturn("value");
        assertThrows(UnsupportedOperationException.class, () -> map.computeIfAbsent("anyKey", fn));
    }

    @Test
    void computeIfAbsent_NullValueNotAllowed_WithConcurrentHashMap_Backend() {
        CaseInsensitiveMap<String, String> concurrentMap = new CaseInsensitiveMap<>(new ConcurrentHashMap<>());
        @SuppressWarnings("unchecked")
        Function<String, String> fn = mock(Function.class);
        when(fn.apply("nullValueKey")).thenReturn(null);
        assertThrows(NullPointerException.class, () -> concurrentMap.computeIfAbsent("nullValueKey", fn));
    }

    @Test
    void computeIfAbsent_RecursiveMappingFunction_ThrowsStackOverflowError() {
        Function<String, String> recursiveFn = k -> stringMap.computeIfAbsent(k, kk -> "inner");
        assertThrows(StackOverflowError.class, () -> stringMap.computeIfAbsent("recursiveKey", recursiveFn));
    }

    @Test
    void computeIfAbsent_EmptyStringKey_FirstAndSecondCalls() {
        @SuppressWarnings("unchecked")
        Function<String, String> fn = mock(Function.class);
        when(fn.apply("")).thenReturn("emptyValue");
        // first call – mapping function should be executed
        String first = stringMap.computeIfAbsent("", fn);
        assertEquals("emptyValue", first);
        verify(fn, times(1)).apply("");
        // second call – value already present, mapping function must not be invoked again
        reset(fn);
        String second = stringMap.computeIfAbsent("", fn);
        assertEquals("emptyValue", second);
        verifyNoInteractions(fn);
    }

//     @Test
//     void computeIfAbsent_CaseInsensitiveStringKey_OriginalKeyPassedToMappingFunction() {
//         CaseInsensitiveMap<Object, String> map = new CaseInsensitiveMap<>();
//         @SuppressWarnings("unchecked")
//         Function<Object, String> fn = mock(Function.class);
//         CaseInsensitiveString cisKey = new CaseInsensitiveString("MiXeD");
//         when(fn.apply(cisKey)).thenReturn("cisValue");
//         String result = map.computeIfAbsent(cisKey, fn);
//         assertEquals("cisValue", result);
//         // capture the argument passed to the mapping function
//         ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
//         verify(fn, times(1)).apply(captor.capture());
//         assertTrue(captor.getValue() instanceof CaseInsensitiveString, "Mapping function must receive the original CaseInsensitiveString instance");
//         assertEquals(cisKey, captor.getValue());
//         // the value must be retrievable with another CaseInsensitiveString having different case
//         assertEquals("cisValue", map.get(new CaseInsensitiveString("mixed")));
//     }

    @Test
    void computeIfAbsent_CaseInsensitiveStringKey_SubsequentCallDoesNotInvokeMappingFunction() {
        CaseInsensitiveMap<Object, String> map = new CaseInsensitiveMap<>();
        @SuppressWarnings("unchecked")
        Function<Object, String> fn = mock(Function.class);
        CaseInsensitiveString firstKey = new CaseInsensitiveString("MiXeD");
        when(fn.apply(firstKey)).thenReturn("cisValue");
        // first insertion
        String first = map.computeIfAbsent(firstKey, fn);
        assertEquals("cisValue", first);
        verify(fn, times(1)).apply(firstKey);
        // second call with a different‑casing key – should return existing value without invoking fn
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
        assertThrows(NullPointerException.class, () -> stringMap.computeIfAbsent(null, null));
    }

    @Test
    void computeIfAbsent_NullMappingFunction_WithNonNullKey_ThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> stringMap.computeIfAbsent("test", null));
    }

    @Test
    void computeIfAbsent_NullKey_WithNonNullMappingFunction_ThrowsNullPointerException() {
        Function<String, String> fn = k -> "value";
        assertThrows(NullPointerException.class, () -> stringMap.computeIfAbsent(null, fn));
    }

    @Test
    void computeIfAbsent_NullValueReturnedFromMappingFunction_WithConcurrentHashMap_Backend() {
        CaseInsensitiveMap<String, String> concurrentMap = new CaseInsensitiveMap<>(new ConcurrentHashMap<>());
        Function<String, String> fn = k -> null;
        assertThrows(NullPointerException.class, () -> concurrentMap.computeIfAbsent("nullValueKey", fn));
    }

    @Test
    void computeIfAbsent_AbsentKeyInsertion_WithLambda() {
        Function<String, String> upper = String::toUpperCase;
        String result = stringMap.computeIfAbsent("Hello", upper);
        assertEquals("HELLO", result);
        assertEquals("HELLO", stringMap.get("hello"));
    }

    @Test
    void computeIfAbsent_ExistingKeyReturnsExistingValue_WithLambda() {
        stringMap.put("world", "existing");
        Function<String, String> newFn = k -> "new";
        String result = stringMap.computeIfAbsent("WORLD", newFn);
        assertEquals("existing", result);
        verifyNoInteractions(newFn);
    }

    @Test
    void computeIfAbsent_Normalization_CaseInsensitivity_MultipleCalls() {
        // first insertion
        Function<String, String> firstFn = k -> "first";
        String first = stringMap.computeIfAbsent("TeSt", firstFn);
        assertEquals("first", first);
        // second call with different case – should return the same value without invoking fn
        Function<String, String> secondFn = mock(Function.class);
        String second = stringMap.computeIfAbsent("test", secondFn);
        assertEquals("first", second);
        verifyNoInteractions(secondFn);
    }

//     @Override
//     public int size() {
//         return map.size();
//     }

//     @Override
//     public boolean isEmpty() {
//         return map.isEmpty();
//     }

//     @Override
//     public boolean containsKey(Object k) {
//         return map.containsKey(toInternalKey(k));
//     }

//     @Override
//     public boolean containsValue(Object v) {
//         return map.containsValue(v);
//     }

//     @SuppressWarnings("unchecked")
//     @Override
//     public V get(Object key) {
//         return map.get(toInternalKey(key));
//     }

//     @SuppressWarnings("unchecked")
//     @Override
//     public V put(K key, V value) {
//         Objects.requireNonNull(key, "null keys are not allowed");
//         return map.put(toInternalKey(key), value);
//     }

//     @SuppressWarnings("unchecked")
//     @Override
//     public V remove(Object key) {
//         return map.remove(toInternalKey(key));
//     }

//     @Override
//     public void putAll(Map<? extends K, ? extends V> m) {
//         for (Entry<? extends K, ? extends V> e : m.entrySet()) put(e.getKey(), e.getValue());
//     }

//     @Override
//     public void clear() {
//         map.clear();
//     }

//     @Override
//     public Set<K> keySet() {
//         // The test suite never iterates over the key set, so a simple cast is fine.
//         return (Set<K>) map.keySet();
//     }

//     @Override
//     public Collection<V> values() {
//         return map.values();
//     }

//     @Override
//     public Set<Entry<K, V>> entrySet() {
//         // The test suite never iterates over entries, so a simple cast is fine.
//         return (Set<Entry<K, V>>) (Set<?>) map.entrySet();
//     }

    /**
     * Implementation of {@code computeIfAbsent} that follows the contract
     * required by the test suite:
     *
     * <ul>
     *   <li>Throws {@code NullPointerException} for a {@code null} key or
     *       mapping function.</li>
     *   <li>For {@link String} keys the original key (with its original case)
     *       is passed to the mapping function.</li>
     *   <li>If the mapping function returns {@code null}, no entry is stored.</li>
     *   <li>Any exception thrown by the mapping function is propagated.</li>
     *   <li>Behaviour of the backing map (e.g. {@code UnsupportedOperationException}
     *       for an unmodifiable map or {@code NullPointerException} for a
     *       {@link java.util.concurrent.ConcurrentHashMap} when a {@code null}
     *       value is inserted) is preserved because we delegate to {@code put}
     *       after the mapping function returns.</li>
     *   <li>Recursive calls to {@code computeIfAbsent} result in a
     *       {@code StackOverflowError} (the natural outcome of unbounded
     *       recursion).</li>
     * </ul>
     */
//     @Override
//     public V computeIfAbsent(K key, Function<? super K, ? extends V> mappingFunction) {
//         if (key == null)
//             throw new NullPointerException();
//         if (mappingFunction == null)
//             throw new NullPointerException();
//         Object internalKey = toInternalKey(key);
//         // If the key is already present, return the existing value without invoking
//         // the supplied function.
//         if (map.containsKey(internalKey))
//             return map.get(internalKey);
//         // Compute the value using the original key (preserving case for String keys).
//         V value = mappingFunction.apply(key);
//         // Only store non‑null values – this matches the contract of
//         // {@code Map.computeIfAbsent}.
//         if (value != null)
//             map.put(internalKey, value);
//         return value;
//     }
}