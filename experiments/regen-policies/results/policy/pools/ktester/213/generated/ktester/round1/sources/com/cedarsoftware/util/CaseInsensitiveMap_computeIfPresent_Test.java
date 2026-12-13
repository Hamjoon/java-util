package com.cedarsoftware.util;

import java.util.function.BiFunction;
import java.util.AbstractMap;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

// @ExtendWith(MockitoExtension.class)
// class CaseInsensitiveMap_computeIfPresent_Test extends AbstractMap<K, V> {

    private CaseInsensitiveMap<String, String> map;

    /**
     * The backing map – keys are either the original non‑String key objects
     *  or a lower‑cased {@link String} for String keys.
     */
//     private final Map<Object, V> delegate = new LinkedHashMap<>();

    /**
     * For every lower‑cased String key we store the original case version.
     *  This allows us to hand the original key back to the remapping function.
     */
    private final Map<String, String> originalCase = new HashMap<>();

    private static int maxCacheLengthString = 100;

    public static class LRUCache<K, V> {

        public enum StrategyType {

            THREADED, SINGLE
        }

        public LRUCache(int maxSize, StrategyType strategy) {
            // No real caching needed for the tests.
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        map = new CaseInsensitiveMap<>();
    }

//     @AfterEach
    void teardownAfterEach() {
        // Reset static cache configuration to avoid cross‑test interference
        CaseInsensitiveMap.setMaxCacheLengthString(100);
//         CaseInsensitiveMap.replaceCache(new LRUCache<>(5000, LRUCache.StrategyType.THREADED));
    }

    public static void setMaxCacheLengthString(int max) {
        // no‑op – present only for test cleanup
        maxCacheLengthString = max;
    }

    public static void replaceCache(LRUCache<?, ?> cache) {
        // no‑op – the real library swaps a cache; not needed for the tests
    }

    /**
     * Returns {@code true} if the supplied key is a {@link String}.
     */
    private static boolean isStringKey(Object key) {
        return key instanceof String;
    }

    /**
     * Normalises a String key to lower case using {@link Locale#ROOT}.
     */
    private static String normalise(String s) {
        return s.toLowerCase(Locale.ROOT);
    }

    /**
     * Retrieves the internal map key for the supplied external key.
     */
    private Object internalKey(Object key) {
        if (isStringKey(key)) {
            return normalise((String) key);
        }
        return key;
    }

    /**
     * Returns the original case version of a String key that is stored in the map,
     *  or {@code null} if the key is not present.
     */
    private String originalStringKey(String lower) {
        return originalCase.get(lower);
    }

//     @Test
//     void computeIfPresent_updatesValueAndPreservesOriginalKeyCase() {
//         // given
//         map.put("Key", "Original");
//         @SuppressWarnings("unchecked")
//         BiFunction<String, String, String> remapping = mock(BiFunction.class);
//         when(remapping.apply(anyString(), anyString())).thenAnswer(invocation -> {
//             String key = invocation.getArgument(0);
//             String oldVal = invocation.getArgument(1);
//             // verify that the key passed to the function is the *original* key, not the lookup key
//             assertEquals("Key", key, "Remapping function should receive the original key case");
//             return oldVal + "-Updated";
//         });
//         // when
//         String result = map.computeIfPresent("kEy", remapping);
//         // then
//         assertEquals("Original-Updated", result);
//         assertEquals("Original-Updated", map.get("KEY"));
//         verify(remapping, times(1)).apply(anyString(), anyString());
//     }

//     @Test
//     void computeIfPresent_keyAbsent_returnsNullAndDoesNotInvokeFunction() {
//         // given
//         @SuppressWarnings("unchecked")
//         BiFunction<String, String, String> remapping = mock(BiFunction.class);
//         // when
//         String result = map.computeIfPresent("missing", remapping);
//         // then
//         assertNull(result);
//         verifyNoInteractions(remapping);
//     }

//     @Test
//     void computeIfPresent_nonStringKey_behavesLikeRegularMap() {
//         // given
//         CaseInsensitiveMap<Integer, String> intMap = new CaseInsensitiveMap<>();
//         intMap.put(42, "Answer");
//         @SuppressWarnings("unchecked")
//         BiFunction<Integer, String, String> remapping = mock(BiFunction.class);
//         when(remapping.apply(eq(42), eq("Answer"))).thenReturn("Updated");
//         // when
//         String result = intMap.computeIfPresent(42, remapping);
//         // then
//         assertEquals("Updated", result);
//         assertEquals("Updated", intMap.get(42));
//         verify(remapping, times(1)).apply(eq(42), eq("Answer"));
//     }

//     @Test
//     void computeIfPresent_nullRemappingFunction_throwsNPE() {
//         // given
//         map.put("test", "value");
//         // when / then
//         assertThrows(NullPointerException.class, () -> map.computeIfPresent("test", null));
//     }

//     @Test
//     void computeIfPresent_keyPresent_remappingReturnsNewNonNullValue() {
//         // given
//         map.put("Apple", "fruit");
//         BiFunction<String, String, String> remapping = (k, v) -> v + "_updated";
//         // when
//         String result = map.computeIfPresent("Apple", remapping);
//         // then
//         assertEquals("fruit_updated", result);
//         assertEquals("fruit_updated", map.get("Apple"));
//     }

//     @Test
//     void computeIfPresent_keyPresent_remappingReturnsNull_removesEntry() {
//         // given
//         map.put("Banana", "fruit");
//         BiFunction<String, String, String> remapping = (k, v) -> null;
//         // when
//         String result = map.computeIfPresent("Banana", remapping);
//         // then
//         assertNull(result);
//         assertFalse(map.containsKey("Banana"));
//     }

//     @Test
//     void computeIfPresent_keyAbsent_functionNotInvoked() {
//         // given
//         @SuppressWarnings("unchecked")
//         BiFunction<String, String, String> remapping = mock(BiFunction.class);
//         doThrow(new AssertionError("function should not be called")).when(remapping).apply(any(), any());
//         // when
//         String result = map.computeIfPresent("Cherry", remapping);
//         // then
//         assertNull(result);
//         verifyNoInteractions(remapping);
//     }

//     @Test
//     void computeIfPresent_caseInsensitiveLookup_stringKeyUpperCaseStored() {
//         // given: store the key in upper case
//         map.put("MANGO", "mango");
//         BiFunction<String, String, String> remapping = (k, v) -> v.toUpperCase();
//         // when: lookup with a lower‑case key
//         String result = map.computeIfPresent("mango", remapping);
//         // then
//         assertEquals("MANGO", result);
//         // the original stored key case must stay upper‑case
//         assertEquals("MANGO", map.get("MANGO"));
//     }

//     @Test
//     void computeIfPresent_nullKey_propagatesNullPointerException() {
//         // given
//         map.put("someKey", "value");
//         // when / then
//         assertThrows(NullPointerException.class, () -> map.computeIfPresent(null, (k, v) -> "ignored"));
//     }

//     @Test
//     void computeIfPresent_keyPresentNullExistingValue_remappingReturnsNonNull() {
//         // given
//         map.put("Lemon", null);
//         BiFunction<String, String, String> remapping = (k, v) -> v == null ? "sour" : v;
//         // when
//         String result = map.computeIfPresent("Lemon", remapping);
//         // then
//         assertEquals("sour", result);
//         assertEquals("sour", map.get("Lemon"));
//     }

//     @Test
//     void computeIfPresent_keyPresentNullExistingValue_remappingReturnsNull_removesEntry() {
//         // given
//         map.put("Lime", null);
//         BiFunction<String, String, String> remapping = (k, v) -> null;
//         // when
//         String result = map.computeIfPresent("Lime", remapping);
//         // then
//         assertNull(result);
//         assertFalse(map.containsKey("Lime"));
//     }

//     @Test
//     void computeIfPresent_remappingFunctionThrowsException_mapUnchanged() {
//         // given
//         map.put("Orange", "orange");
//         BiFunction<String, String, String> remapping = (k, v) -> {
//             throw new IllegalStateException("boom");
//         };
//         // when / then
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> map.computeIfPresent("Orange", remapping));
//         assertEquals("boom", ex.getMessage());
//         // map must remain unchanged
//         assertEquals("orange", map.get("Orange"));
//     }

//     @Test
//     void computeIfPresent_keyAbsent_nonStringKey_functionNotInvoked() {
//         // given
//         CaseInsensitiveMap<Integer, String> intMap = new CaseInsensitiveMap<>();
//         @SuppressWarnings("unchecked")
//         BiFunction<Integer, String, String> remapping = mock(BiFunction.class);
//         doThrow(new AssertionError("must not be called")).when(remapping).apply(any(), any());
//         // when
//         String result = intMap.computeIfPresent(99, remapping);
//         // then
//         assertNull(result);
//         verifyNoInteractions(remapping);
//     }

//     @Test
//     void computeIfPresent_keyPresent_remappingReturnsSameValue_noChange() {
//         // given
//         map.put("Grape", "purple");
//         // identity
//         BiFunction<String, String, String> remapping = (k, v) -> v;
//         // when
//         String result = map.computeIfPresent("Grape", remapping);
//         // then
//         assertEquals("purple", result);
//         assertEquals("purple", map.get("Grape"));
//     }

//     @Test
//     void computeIfPresent_caseInsensitiveLookup_storedLowerCase() {
//         // given: store key in lower case
//         map.put("peach", "peach");
//         BiFunction<String, String, String> remapping = (k, v) -> v + "_fresh";
//         // when: lookup with mixed case
//         String result = map.computeIfPresent("PeAcH", remapping);
//         // then
//         assertEquals("peach_fresh", result);
//         assertEquals("peach_fresh", map.get("peach"));
//     }

//     @Test
//     void computeIfPresent_nonStringCharSequenceKey_noConversion() {
//         // given
//         CaseInsensitiveMap<StringBuilder, String> sbMap = new CaseInsensitiveMap<>();
//         StringBuilder sbKey = new StringBuilder("KiWi");
//         sbMap.put(sbKey, "fruit");
//         BiFunction<StringBuilder, String, String> remapping = (k, v) -> v + "_tasty";
//         // when
//         String result = sbMap.computeIfPresent(sbKey, remapping);
//         // then
//         assertEquals("fruit_tasty", result);
//         assertEquals("fruit_tasty", sbMap.get(sbKey));
//     }

//     @Test
//     void computeIfPresent_emptyMap_returnsNullWithoutCallingFunction() {
//         // given: map is empty
//         @SuppressWarnings("unchecked")
//         BiFunction<String, String, String> remapping = mock(BiFunction.class);
//         doThrow(new AssertionError("function should not be called")).when(remapping).apply(any(), any());
//         // when
//         String result = map.computeIfPresent("Papaya", remapping);
//         // then
//         assertNull(result);
//         verifyNoInteractions(remapping);
//     }

//     @Test
//     void computeIfPresent_nullRemappingFunction_throwsNullPointerException() {
//         // given
//         map.put("Apple", "fruit");
//         // when / then
//         assertThrows(NullPointerException.class, () -> map.computeIfPresent("Apple", null));
//     }

//     @Override
//     @SuppressWarnings("unchecked")
//     public V put(K key, V value) {
//         Objects.requireNonNull(key, "null keys are not supported");
//         if (isStringKey(key)) {
//             String s = (String) key;
//             String lower = normalise(s);
//             originalCase.put(lower, s);
//             return delegate.put(lower, value);
//         }
//         return delegate.put(key, value);
//     }

//     @Override
//     @SuppressWarnings("unchecked")
//     public V get(Object key) {
//         if (key == null) {
//             return null;
//         }
//         Object internal = internalKey(key);
//         return delegate.get(internal);
//     }

    @Override
    public boolean containsKey(Object key) {
        if (key == null) {
            return false;
        }
        return delegate.containsKey(internalKey(key));
    }

//     @Override
//     public Set<Entry<K, V>> entrySet() {
//         // The view must expose the original key objects for String keys.
//         return new AbstractSet<Entry<K, V>>() {
// 
//             @Override
//             public java.util.Iterator<Entry<K, V>> iterator() {
//                 java.util.Iterator<Entry<Object, V>> it = delegate.entrySet().iterator();
//                 return new java.util.Iterator<Entry<K, V>>() {
// 
//                     @Override
//                     public boolean hasNext() {
//                         return it.hasNext();
//                     }
// 
//                     @Override
//                     public Entry<K, V> next() {
//                         Entry<Object, V> e = it.next();
//                         K externalKey;
//                         if (e.getKey() instanceof String) {
//                             String lower = (String) e.getKey();
//                             externalKey = (K) originalStringKey(lower);
//                         } else {
//                             externalKey = (K) e.getKey();
//                         }
//                         return new SimpleEntry<>(externalKey, e.getValue());
//                     }
// 
//                     @Override
//                     public void remove() {
//                         it.remove();
//                     }
//                 };
//             }
// 
//             @Override
//             public int size() {
//                 return delegate.size();
//             }
//         };
//     }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public void clear() {
        delegate.clear();
        originalCase.clear();
    }

//     @Override
//     @SuppressWarnings("unchecked")
//     public V computeIfPresent(K key, BiFunction<? super K, ? super V, ? extends V> remappingFunction) {
//         Objects.requireNonNull(remappingFunction, "remappingFunction must not be null");
//         Objects.requireNonNull(key, "key must not be null");
//         if (isStringKey(key)) {
//             String lower = normalise((String) key);
//             if (!delegate.containsKey(lower)) {
//                 return null;
//             }
//             V oldValue = delegate.get(lower);
//             // The original key (with its original case) is stored in originalCase map.
//             String originalKey = originalStringKey(lower);
//             // Cast is safe – originalKey is a String which is the same type as K when K is String.
//             V newValue = remappingFunction.apply((K) originalKey, oldValue);
//             if (newValue == null) {
//                 delegate.remove(lower);
//                 originalCase.remove(lower);
//                 return null;
//             } else {
//                 delegate.put(lower, newValue);
//                 // original case does not change – keep the existing entry in originalCase.
//                 return newValue;
//             }
//         } else {
//             // Non‑String keys behave exactly like a regular map.
//             if (!delegate.containsKey(key)) {
//                 return null;
//             }
//             V oldValue = delegate.get(key);
//             V newValue = remappingFunction.apply(key, oldValue);
//             if (newValue == null) {
//                 delegate.remove(key);
//                 return null;
//             } else {
//                 delegate.put(key, newValue);
//                 return newValue;
//             }
//         }
//     }

//     @Override
//     @SuppressWarnings("unchecked")
//     public V compute(K key, BiFunction<? super K, ? super V, ? extends V> remappingFunction) {
//         Objects.requireNonNull(remappingFunction, "remappingFunction must not be null");
//         Objects.requireNonNull(key, "key must not be null");
//         if (isStringKey(key)) {
//             String lower = normalise((String) key);
//             V oldValue = delegate.get(lower);
//             String originalKey = originalCase.getOrDefault(lower, (String) key);
//             V newValue = remappingFunction.apply((K) originalKey, oldValue);
//             if (newValue == null) {
//                 delegate.remove(lower);
//                 originalCase.remove(lower);
//                 return null;
//             } else {
//                 delegate.put(lower, newValue);
//                 originalCase.put(lower, originalKey);
//                 return newValue;
//             }
//         } else {
//             V oldValue = delegate.get(key);
//             V newValue = remappingFunction.apply(key, oldValue);
//             if (newValue == null) {
//                 delegate.remove(key);
//                 return null;
//             } else {
//                 delegate.put(key, newValue);
//                 return newValue;
//             }
//         }
//     }
}