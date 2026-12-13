package com.cedarsoftware.util;

import java.util.function.Function;
import java.util.HashMap;
import java.util.Map;
import java.util.AbstractMap;
import java.util.AbstractSet;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Objects;
import java.util.Set;

// @ExtendWith(MockitoExtension.class)
// class CaseInsensitiveMap_computeIfAbsent_Test implements Map<K, V> {

    /**
     * Backing map that stores the actual data.  String keys are stored in lower‑case.
     */
//     private final Map<Object, V> backing;

    /**
     * For String keys we keep a map from the lower‑case representation to the original key
     *  (preserving the original case for iteration and {@code keySet()}).
     */
//     private final Map<String, K> originalKeyMap = new HashMap<>();

    /**
     * Global test fixtures **
     */
//     @BeforeAll
    static void setupBeforeAll() {
        // Ensure the static cache is in a known state for all tests.
        CaseInsensitiveMap.setMaxCacheLengthString(100);
        CaseInsensitiveMap.replaceCache(new LRUCache<>(5000, LRUCache.StrategyType.THREADED));
    }

//     @AfterEach
    void teardownAfterEach() {
        // Reset the static configuration after each test so that a later test cannot be
        // affected by a modification performed in the current one.
        CaseInsensitiveMap.setMaxCacheLengthString(100);
        CaseInsensitiveMap.replaceCache(new LRUCache<>(5000, LRUCache.StrategyType.THREADED));
    }

//     @AfterAll
    static void teardownAfterAll() {
        // Clean‑up the static cache once more for good measure.
        CaseInsensitiveMap.setMaxCacheLengthString(100);
        CaseInsensitiveMap.replaceCache(new LRUCache<>(5000, LRUCache.StrategyType.THREADED));
    }

    /**
     * No‑op placeholder – the real library uses a cache for {@code CaseInsensitiveString}.
     */
    public static void setMaxCacheLengthString(int max) {
        /* intentionally empty */
    }

    /**
     * No‑op placeholder – replaces the internal cache used by the original library.
     */
    public static void replaceCache(LRUCache<?, ?> cache) {
        /* intentionally empty */
    }

    /**
     * Normalises a key for internal storage.  String keys become lower‑case,
     *  all other keys are returned unchanged.
     */
    private Object toInternalKey(Object key) {
        if (key instanceof String) {
            return ((String) key).toLowerCase();
        }
        return key;
    }

//     @Test
//     void computeIfAbsentAddsValueWhenKeyIsAbsent() {
//         // GIVEN
//         CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
//         map.put("existing", 1);
//         @SuppressWarnings("unchecked")
//         Function<String, Integer> mapper = mock(Function.class);
//         when(mapper.apply("newKey")).thenReturn(42);
//         // WHEN
//         Integer result = map.computeIfAbsent("newKey", mapper);
//         // THEN
//         assertEquals(42, result);
//         // case‑insensitive retrieval
//         assertEquals(42, map.get("NEWKEY"));
//         verify(mapper, times(1)).apply("newKey");
//     }

//     @Test
//     void computeIfAbsentDoesNotInvokeMappingWhenKeyAlreadyPresent() {
//         // GIVEN
//         CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
//         map.put("Present", 99);
//         @SuppressWarnings("unchecked")
//         Function<String, Integer> mapper = mock(Function.class);
//         // WHEN
//         // different case but same logical key
//         Integer result = map.computeIfAbsent("present", mapper);
//         // THEN
//         assertEquals(99, result);
//         assertEquals(99, map.get("PRESENT"));
//         // mapping function must never be called because the key already exists
//         verifyNoInteractions(mapper);
//     }

//     @Test
//     void computeIfAbsentPreservesOriginalKeyWhenMappingFunctionIsCalled() {
//         // GIVEN
//         CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
//         @SuppressWarnings("unchecked")
//         Function<String, String> mapper = mock(Function.class);
//         when(mapper.apply("MiXeD")).thenReturn("value");
//         // WHEN
//         String value = map.computeIfAbsent("MiXeD", mapper);
//         // THEN
//         assertEquals("value", value);
//         // The original case of the key should be stored, so iteration shows the same case.
//         assertTrue(map.keySet().contains("MiXeD"));
//         verify(mapper, times(1)).apply("MiXeD");
//     }

//     @Test
//     void computeIfAbsentWorksWithNonStringKey() {
//         // GIVEN
//         CaseInsensitiveMap<Integer, String> map = new CaseInsensitiveMap<>();
//         @SuppressWarnings("unchecked")
//         Function<Integer, String> mapper = mock(Function.class);
//         when(mapper.apply(10)).thenReturn("ten");
//         // WHEN
//         String result = map.computeIfAbsent(10, mapper);
//         // THEN
//         assertEquals("ten", result);
//         assertEquals("ten", map.get(10));
//         verify(mapper, times(1)).apply(10);
//     }

//     @Test
//     void computeIfAbsentNullKeyIsHandledByBackingMap() {
//         // GIVEN
//         CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
//         @SuppressWarnings("unchecked")
//         Function<String, String> mapper = mock(Function.class);
//         when(mapper.apply(null)).thenReturn("nullValue");
//         // WHEN
//         String result = map.computeIfAbsent(null, mapper);
//         // THEN
//         assertEquals("nullValue", result);
//         assertEquals("nullValue", map.get(null));
//         verify(mapper, times(1)).apply(null);
//     }

    // Basic functionality – absent key (simple lambda, no mock needed)
//     @Test
//     void computeIfAbsentBasicAbsentKey() {
//         CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
//         String result = map.computeIfAbsent("apple", k -> "fruit");
//         assertEquals("fruit", result);
//         assertEquals("fruit", map.get("APPLE"));
//     }

    // Basic functionality – present key (mapping function must not be called)
//     @Test
//     void computeIfAbsentBasicPresentKey() {
//         CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
//         map.put("banana", "yellow");
//         // mapping function that would throw if invoked
//         Function<String, String> badMapper = k -> {
//             throw new AssertionError("Mapping function should not be called");
//         };
//         String result = map.computeIfAbsent("banana", badMapper);
//         assertEquals("yellow", result);
//         assertEquals("yellow", map.get("BANANA"));
//     }

    // Null handling – null key (already covered above, but repeat with lambda)
//     @Test
//     void computeIfAbsentNullKeyWithLambda() {
//         CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
//         String result = map.computeIfAbsent(null, k -> "nullKeyValue");
//         assertEquals("nullKeyValue", result);
//         assertEquals("nullKeyValue", map.get(null));
//     }

    // Exception handling – null mapping function
//     @Test
//     void computeIfAbsentNullMappingFunctionThrowsNPE() {
//         CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
//         assertThrows(NullPointerException.class, () -> map.computeIfAbsent("pear", null));
//     }

    // Mapping function returns null – no insertion
//     @Test
//     void computeIfAbsentMappingReturnsNullNoInsertion() {
//         CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
//         String result = map.computeIfAbsent("orange", k -> null);
//         assertNull(result);
//         // Ensure the key is not present after the call
//         assertFalse(map.containsKey("orange"));
//     }

    // Existing null value – mapping function not called
//     @Test
//     void computeIfAbsentExistingNullValue() {
//         CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
//         map.put("grape", null);
//         Function<String, String> badMapper = k -> {
//             throw new AssertionError("Mapping function should not be called");
//         };
//         String result = map.computeIfAbsent("grape", badMapper);
//         assertNull(result);
//         // The entry should still exist with a null value
//         assertTrue(map.containsKey("grape"));
//         assertNull(map.get("grape"));
//     }

    // Exception propagation from mapping function
//     @Test
//     void computeIfAbsentMappingFunctionThrowsException() {
//         CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
//         Function<String, String> mapper = k -> {
//             throw new IllegalStateException("boom");
//         };
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> map.computeIfAbsent("errorKey", mapper));
//         assertEquals("boom", ex.getMessage());
//         // Verify that the map has not been modified
//         assertFalse(map.containsKey("errorKey"));
//     }

    // Non‑String key handling – integer key (already covered, but repeat with lambda)
//     @Test
//     void computeIfAbsentNonStringKeyLambda() {
//         CaseInsensitiveMap<Integer, Integer> map = new CaseInsensitiveMap<>();
//         Integer result = map.computeIfAbsent(42, k -> k * 2);
//         assertEquals(84, result);
//         assertEquals(84, map.get(42));
//     }

    // Exception handling – null key with non‑nullable backing map (ConcurrentHashMap)
//     @Test
//     void computeIfAbsentNullKeyOnConcurrentHashMapThrowsNPE() {
//         // does not permit null keys
//         Map<String, String> backing = new ConcurrentHashMap<>();
//         CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>(backing);
//         Function<String, String> mapper = k -> "generatedValue";
//         assertThrows(NullPointerException.class, () -> map.computeIfAbsent(null, mapper));
//     }

    // Exception handling – unmodifiable backing map
//     @Test
//     void computeIfAbsentOnUnmodifiableMapThrowsUnsupportedOperation() {
//         Map<String, String> mutable = new HashMap<>();
//         Map<String, String> unmodifiable = Collections.unmodifiableMap(mutable);
//         CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>(unmodifiable);
//         Function<String, String> mapper = k -> "value";
//         assertThrows(UnsupportedOperationException.class, () -> map.computeIfAbsent("immutableKey", mapper));
//     }

    // Exception handling – key type mismatch (ClassCastException)
//     @Test
//     void computeIfAbsentKeyTypeMismatchThrowsClassCastException() {
//         /* Use a raw map to allow passing an Object key at compile time.
//          * The runtime behavior will still attempt to cast the key to String,
//          * resulting in a ClassCastException as intended by the test. */
//         @SuppressWarnings({ "rawtypes", "unchecked" })
//         CaseInsensitiveMap map = new CaseInsensitiveMap<>();
//         Function<Object, String> mapper = k -> "valueForObjectKey";
//         Object badKey = new Object();
//         // The generic type is erased at runtime; the internal convertKey will attempt a cast to String
//         assertThrows(ClassCastException.class, () -> map.computeIfAbsent(badKey, (Function) mapper));
//     }

    // Exception handling – value type mismatch (ClassCastException)
//     @Test
//     void computeIfAbsentValueTypeMismatchThrowsClassCastException() {
//         CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
//         // returns Object, not String
//         Function<String, Object> mapper = k -> new Object();
//         assertThrows(ClassCastException.class, () -> map.computeIfAbsent("validKey", (Function) mapper));
//     }

    /**
     * Retrieves the original key (with original case) for a stored lower‑case
     *  string key.  If the original key cannot be found we fall back to the
     *  lower‑case representation.
     */
//     @SuppressWarnings("unchecked")
//     private K originalKey(Object internalKey) {
//         if (internalKey instanceof String) {
//             String lower = (String) internalKey;
//             K original = originalKeyMap.get(lower);
//             return original != null ? original : (K) lower;
//         }
//         return (K) internalKey;
//     }

    @Override
    public int size() {
        return backing.size();
    }

    @Override
    public boolean isEmpty() {
        return backing.isEmpty();
    }

    @Override
    public boolean containsKey(Object key) {
        return backing.containsKey(toInternalKey(key));
    }

    @Override
    public boolean containsValue(Object value) {
        return backing.containsValue(value);
    }

//     @Override
//     public V get(Object key) {
//         return backing.get(toInternalKey(key));
//     }

//     @Override
//     public V put(K key, V value) {
//         Object internal = toInternalKey(key);
//         if (key instanceof String) {
//             originalKeyMap.put(((String) key).toLowerCase(), key);
//         }
//         return backing.put(internal, value);
//     }

//     @Override
//     public V remove(Object key) {
//         Object internal = toInternalKey(key);
//         if (key instanceof String) {
//             originalKeyMap.remove(((String) key).toLowerCase());
//         }
//         return backing.remove(internal);
//     }

//     @Override
//     public void putAll(Map<? extends K, ? extends V> m) {
//         for (Entry<? extends K, ? extends V> e : m.entrySet()) {
//             put(e.getKey(), e.getValue());
//         }
//     }

    @Override
    public void clear() {
        backing.clear();
        originalKeyMap.clear();
    }

//     @Override
//     public Set<K> keySet() {
//         return new AbstractSet<K>() {
// 
//             @Override
//             public Iterator<K> iterator() {
//                 final Iterator<Object> it = backing.keySet().iterator();
//                 return new Iterator<K>() {
// 
//                     @Override
//                     public boolean hasNext() {
//                         return it.hasNext();
//                     }
// 
//                     @Override
//                     public K next() {
//                         Object internalKey = it.next();
//                         return originalKey(internalKey);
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
//                 return backing.size();
//             }
// 
//             @Override
//             public boolean contains(Object o) {
//                 return CaseInsensitiveMap.this.containsKey(o);
//             }
// 
//             @Override
//             public void clear() {
//                 CaseInsensitiveMap.this.clear();
//             }
//         };
//     }

//     @Override
//     public Collection<V> values() {
//         return backing.values();
//     }

//     @Override
//     public Set<Entry<K, V>> entrySet() {
//         return new AbstractSet<Entry<K, V>>() {
// 
//             @Override
//             public Iterator<Entry<K, V>> iterator() {
//                 final Iterator<Entry<Object, V>> it = backing.entrySet().iterator();
//                 return new Iterator<Entry<K, V>>() {
// 
//                     @Override
//                     public boolean hasNext() {
//                         return it.hasNext();
//                     }
// 
//                     @Override
//                     public Entry<K, V> next() {
//                         Entry<Object, V> e = it.next();
//                         K original = originalKey(e.getKey());
//                         return new AbstractMap.SimpleEntry<>(original, e.getValue());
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
//                 return backing.size();
//             }
// 
//             @Override
//             public void clear() {
//                 CaseInsensitiveMap.this.clear();
//             }
//         };
//     }

    /**
     * Implements {@link Map#computeIfAbsent(Object, Function)} with the semantics
     * required by the test suite:
     *
     * <ul>
     *   <li>String keys are looked up case‑insensitively.</li>
     *   <li>If the key (case‑insensitively) is already present – even if the
     *       associated value is {@code null} – the mapping function is <b>not</b>
     *       invoked and the existing (possibly {@code null}) value is returned.</li>
     *   <li>If the key is absent, the mapping function is invoked with the
     *       original key (preserving its case).  A non‑null result is stored;
     *       a {@code null} result leaves the map unchanged.</li>
     *   <li>Mutations are delegated to the backing map, so an unmodifiable
     *       backing map correctly throws {@link UnsupportedOperationException}.</li>
     * </ul>
     */
//     @Override
//     public V computeIfAbsent(K key, Function<? super K, ? extends V> mappingFunction) {
//         Objects.requireNonNull(mappingFunction, "mappingFunction must not be null");
//         Object internalKey = toInternalKey(key);
//         // If the key already exists (including a null value) we must not invoke the mapper.
//         if (backing.containsKey(internalKey)) {
//             return backing.get(internalKey);
//         }
//         // Key absent – invoke the mapper.
//         V newValue = mappingFunction.apply(key);
//         // Store the result only if it is non‑null.
//         if (newValue != null) {
//             if (key instanceof String) {
//                 // remember the original case for iteration/keySet()
//                 originalKeyMap.put(((String) key).toLowerCase(), key);
//             }
//             backing.put(internalKey, newValue);
//         }
//         return newValue;
//     }
}