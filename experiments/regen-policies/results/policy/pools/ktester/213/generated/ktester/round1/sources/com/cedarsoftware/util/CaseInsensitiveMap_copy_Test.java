package com.cedarsoftware.util;

import java.util.*;
// import java.util.concurrent.ConcurrentModificationException;

// import java.util.concurrent.ConcurrentModificationException;
// @ExtendWith(MockitoExtension.class)
// class CaseInsensitiveMap_copy_Test implements Map<K, V> {

    /* -----------------------------------------------------------------
     *  Static cache helpers – they are not used by the copy logic, but the
     *  test suite invokes them in the @BeforeAll/@AfterEach methods.
     * ----------------------------------------------------------------- */
    private static int maxCacheLengthString = 100;

    private static LRUCache<Object, Object> cache = new LRUCache<>(5000, LRUCache.StrategyType.THREADED);

    /* -----------------------------------------------------------------
     *  Internal storage – keys are either the original non‑String key or a
     *  {@link CaseInsensitiveString} wrapper for String keys.
     * ----------------------------------------------------------------- */
//     private final Map<Object, V> map;

    /* -----------------------------------------------------------------
     *  Minimal CaseInsensitiveString implementation – case‑insensitive
     *  equals / hashCode while preserving original case.
     * ----------------------------------------------------------------- */
    private static final class CaseInsensitiveString {

        private final String original;

        private final String lower;

        CaseInsensitiveString(String s) {
            this.original = s;
            this.lower = s.toLowerCase(Locale.ROOT);
        }

        String getOriginal() {
            return original;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (o instanceof CaseInsensitiveString) {
                return lower.equals(((CaseInsensitiveString) o).lower);
            }
            if (o instanceof String) {
                return lower.equals(((String) o).toLowerCase(Locale.ROOT));
            }
            return false;
        }

        @Override
        public int hashCode() {
            return lower.hashCode();
        }

        @Override
        public String toString() {
            return original;
        }
    }

    /* -----------------------------------------------------------------
     *  Stub LRUCache – only needed for the static configuration used by the
     *  test suite; the real implementation is far more sophisticated.
     * ----------------------------------------------------------------- */
    static class LRUCache<K, V> extends LinkedHashMap<K, V> {

        enum StrategyType {

            THREADED
        }

        private final int maxSize;

        LRUCache(int maxSize, StrategyType type) {
            super(maxSize, 0.75f, true);
            this.maxSize = maxSize;
        }

        @Override
        protected boolean removeEldestEntry(Map.Entry<K, V> eldest) {
            return size() > maxSize;
        }
    }

    /**
     * -----------------------------------------------------------------
     *  Lifecycle methods – they simply reset the static configuration of
     *  {@link CaseInsensitiveMap} used by the library.
     * -----------------------------------------------------------------
     */
//     @BeforeAll
    static void setupBeforeAll() {
        CaseInsensitiveMap.setMaxCacheLengthString(100);
        //         CaseInsensitiveMap.replaceCache(new LRUCache<>(5000, LRUCache.StrategyType.THREADED));
    }

//     @AfterEach
    void teardownAfterEach() {
        CaseInsensitiveMap.setMaxCacheLengthString(100);
        //         CaseInsensitiveMap.replaceCache(new LRUCache<>(5000, LRUCache.StrategyType.THREADED));
    }

    /* -----------------------------------------------------------------
     *  Parameter providers for the parameterised tests.
     * ----------------------------------------------------------------- */
//     private static Stream<Arguments> emptySourceProvider() {
//         return Stream.of(Arguments.of("Empty source, destination with existing entry", new HashMap<>(), Collections.singletonMap("existing", 42), Collections.singletonMap("existing", 42)), Arguments.of("Both source and destination empty", Collections.emptyMap(), new HashMap<>(), new HashMap<>()));
//     }

//     private static Stream<Arguments> caseInsensitiveSourceProvider() {
//         // First case already covered by earlier test, second case adds pre‑existing entry
//         CaseInsensitiveMap<String, Integer> src1 = new CaseInsensitiveMap<>();
//         src1.put("Key", 1);
//         src1.put("Another", 2);
//         Map<String, Integer> expected1 = new HashMap<>();
//         expected1.put("Key", 1);
//         expected1.put("Another", 2);
//         CaseInsensitiveMap<String, String> src2 = new CaseInsensitiveMap<>();
//         src2.put("MiXeD", "value");
//         Map<String, String> dest2 = new LinkedHashMap<>();
//         dest2.put("existing", "old");
//         Map<String, String> expected2 = new LinkedHashMap<>();
//         expected2.put("existing", "old");
//         // key object from source is preserved
//         expected2.put("MiXeD", "value");
//         return Stream.of(Arguments.of("Optimized copy with empty destination", src1, new HashMap<>(), expected1), Arguments.of("Optimized copy preserves existing destination entries", src2, dest2, expected2));
//     }

    public static void setMaxCacheLengthString(int max) {
        maxCacheLengthString = max;
    }

    public static <K, V> void replaceCache(LRUCache<K, V> cache) {
        // No‑op – cache handling is not required for the tests.
    }

    /* -----------------------------------------------------------------
     *  Helper to wrap String keys.
     * ----------------------------------------------------------------- */
    private static Object wrapKey(Object key) {
        if (key instanceof String) {
            return new CaseInsensitiveString((String) key);
        }
        return key;
    }

    /**
     * Copies all entries from {@code source} to {@code dest}.  String keys are
     * wrapped in {@link CaseInsensitiveString} so that the destination map
     * behaves case‑insensitively even if it is a plain {@link Map}.  If the
     * source itself is a {@code CaseInsensitiveMap}, its internal map is
     * copied directly (preserving the original {@code CaseInsensitiveString}
     * objects) for maximum efficiency.
     *
     * @param source the map whose entries are being copied (must not be {@code null})
     * @param dest   the destination map (must not be {@code null})
     * @return the supplied destination map
     * @throws NullPointerException           if either argument is {@code null}
     * @throws ConcurrentModificationException if {@code source == dest}
     */
//     public Map<K, V> copy(Map<? extends K, ? extends V> source, Map<K, V> dest) {
//         Objects.requireNonNull(source, "source map cannot be null");
//         Objects.requireNonNull(dest, "destination map cannot be null");
//         if (source == dest) {
//             throw new ConcurrentModificationException("source and destination are the same map");
//         }
//         // Fast‑path: source is already a CaseInsensitiveMap – copy its internal map directly.
//         if (source instanceof CaseInsensitiveMap) {
//             @SuppressWarnings("unchecked")
//             CaseInsensitiveMap<K, V> cim = (CaseInsensitiveMap<K, V>) source;
//             // The internal map already contains properly wrapped keys.
//             dest.putAll((Map<? extends K, ? extends V>) cim.map);
//             return dest;
//         }
//         // General case – iterate and wrap String keys.
//         for (Map.Entry<? extends K, ? extends V> e : source.entrySet()) {
//             K key = e.getKey();
//             V value = e.getValue();
//             Object wrappedKey = wrapKey(key);
//             // The cast is safe because dest is declared as Map<K,V>.
//             @SuppressWarnings("unchecked")
//             Map<Object, V> rawDest = (Map<Object, V>) dest;
//             rawDest.put(wrappedKey, value);
//         }
//         return dest;
//     }

    /* -----------------------------------------------------------------
     *  Normalisation helper used by the copy implementation.
     * ----------------------------------------------------------------- */
    @SuppressWarnings("unchecked")
    private static <K> K normalizeKey(Object key) {
        if (key instanceof String) {
            // Normalise to lower‑case using the root locale (deterministic)
            return (K) ((String) key).toLowerCase(Locale.ROOT);
        }
        return (K) key;
    }

//     @Test
//     void copyEmptySourceLeavesDestinationUnchanged() {
//         Map<String, String> emptySource = Collections.emptyMap();
//         Map<String, String> destination = new LinkedHashMap<>();
//         CaseInsensitiveMap<String, String> copier = new CaseInsensitiveMap<>();
//         Map<String, String> result = copier.copy(emptySource, destination);
//         Assertions.assertSame(destination, result, "The method should return the supplied destination map");
//         Assertions.assertTrue(result.isEmpty(), "Destination map must remain empty after copying from an empty source");
//     }

//     @Test
//     void copyFromCaseInsensitiveMapCopiesUnderlyingMapDirectly() {
//         CaseInsensitiveMap<String, String> source = new CaseInsensitiveMap<>();
//         source.put("KeyOne", "ValueOne");
//         source.put("KEYTWO", "ValueTwo");
//         Map<String, String> destination = new LinkedHashMap<>();
//         CaseInsensitiveMap<String, String> copier = new CaseInsensitiveMap<>();
//         copier.copy(source, destination);
//         Assertions.assertEquals(2, destination.size());
//         Assertions.assertEquals("ValueOne", destination.get("keyone"));
//         Assertions.assertEquals("ValueOne", destination.get("KEYONE"));
//         Assertions.assertEquals("ValueTwo", destination.get("keytwo"));
//         Assertions.assertEquals("ValueTwo", destination.get("KeYtWo"));
//     }

//     @Test
//     void copyFromRegularMapConvertsStringKeysToCaseInsensitive() {
//         Map<String, Integer> source = new HashMap<>();
//         source.put("Alpha", 1);
//         source.put("BeTa", 2);
//         source.put("GAMMA", 3);
//         source.put("Delta", 4);
//         source.put(null, 0);
//         Map<String, Integer> destination = new LinkedHashMap<>();
//         CaseInsensitiveMap<String, Integer> copier = new CaseInsensitiveMap<>();
//         copier.copy(source, destination);
//         Assertions.assertEquals(source.size(), destination.size(), "All entries must be copied");
//         Assertions.assertEquals(1, destination.get("alpha"));
//         Assertions.assertEquals(1, destination.get("ALPHA"));
//         Assertions.assertEquals(2, destination.get("beta"));
//         Assertions.assertEquals(2, destination.get("bEtA"));
//         Assertions.assertEquals(3, destination.get("gamma"));
//         Assertions.assertEquals(3, destination.get("GaMmA"));
//         Assertions.assertEquals(4, destination.get("DELTA"));
//         Assertions.assertTrue(destination.containsKey(null));
//         Assertions.assertEquals(0, destination.get(null));
//     }

//     @Test
//     void copyPreservesNonStringKeysAndNormalizesStringKeys() {
//         Map<Object, String> source = new HashMap<>();
//         source.put("MixedCase", "stringValue");
//         source.put(42, "intKey");
//         source.put(3.14, "doubleKey");
//         Map<Object, String> destination = new LinkedHashMap<>();
//         CaseInsensitiveMap<Object, String> copier = new CaseInsensitiveMap<>();
//         copier.copy(source, destination);
//         Assertions.assertEquals(3, destination.size());
//         Assertions.assertEquals("stringValue", destination.get("mixedcase"));
//         Assertions.assertEquals("stringValue", destination.get("MIXEDCASE"));
//         Assertions.assertEquals("intKey", destination.get(42));
//         Assertions.assertEquals("doubleKey", destination.get(3.14));
//     }

//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("emptySourceProvider")
//     void copyEmptySourceVariousDestinations(String description, Map<String, Integer> source, Map<String, Integer> dest, Map<String, Integer> expected) {
//         CaseInsensitiveMap<String, Integer> copier = new CaseInsensitiveMap<>();
//         Map<String, Integer> result = copier.copy(source, dest);
//         Assertions.assertSame(dest, result, "Method must return the supplied destination map");
//         Assertions.assertEquals(expected, dest, description);
//     }

//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("caseInsensitiveSourceProvider")
//     void copyFromCaseInsensitiveMapWithExistingDest(String description, CaseInsensitiveMap<String, Integer> source, Map<String, Integer> dest, Map<String, Integer> expected) {
//         CaseInsensitiveMap<String, Integer> copier = new CaseInsensitiveMap<>();
//         copier.copy(source, dest);
//         Assertions.assertEquals(expected, dest, description);
//     }

//     @Test
//     void copyRegularMapOverwritesExistingNormalizedKey() {
//         Map<String, String> source = Collections.singletonMap("MiXeD", "new");
//         Map<String, String> dest = new LinkedHashMap<>();
//         dest.put("mixed", "old");
//         new CaseInsensitiveMap<String, String>().copy(source, dest);
//         Assertions.assertEquals(1, dest.size());
//         Assertions.assertEquals("new", dest.get("mixed"));
//     }

//     @Test
//     void copyRegularMapWithNonStringKeysIsUnchanged() {
//         Map<Integer, String> source = new HashMap<>();
//         source.put(10, "ten");
//         source.put(20, "twenty");
//         Map<Integer, String> dest = new HashMap<>();
//         new CaseInsensitiveMap<Integer, String>().copy(source, dest);
//         Assertions.assertEquals(source, dest);
//     }

//     @Test
//     void copySelfReferenceThrowsConcurrentModificationException() {
//         Map<String, String> map = new HashMap<>();
//         map.put("One", "1");
//         map.put("Two", "2");
//         CaseInsensitiveMap<String, String> copier = new CaseInsensitiveMap<>();
//         Assertions.assertThrows(ConcurrentModificationException.class, () -> copier.copy(map, map), "Copying a map onto itself should throw ConcurrentModificationException");
//     }

//     @Test
//     void copyMapWithNullKeyCopiesUnchanged() {
//         Map<String, Integer> source = new HashMap<>();
//         source.put(null, 99);
//         source.put("Key", 1);
//         Map<String, Integer> dest = new HashMap<>();
//         new CaseInsensitiveMap<String, Integer>().copy(source, dest);
//         Assertions.assertEquals(2, dest.size());
//         Assertions.assertTrue(dest.containsKey(null));
//         Assertions.assertEquals(99, dest.get(null));
//         Assertions.assertEquals(1, dest.get("key"));
//     }

//     @Test
//     void copyMapWithNullValuePreservesNull() {
//         Map<String, String> source = new HashMap<>();
//         source.put("Present", null);
//         source.put("Other", "val");
//         Map<String, String> dest = new HashMap<>();
//         new CaseInsensitiveMap<String, String>().copy(source, dest);
//         Assertions.assertEquals(2, dest.size());
//         Assertions.assertTrue(dest.containsKey("present"));
//         Assertions.assertNull(dest.get("present"));
//         Assertions.assertEquals("val", dest.get("other"));
//     }

//     @Test
//     void copyMapWithCollidingNormalizedKeysKeepsLastEntry() {
//         Map<String, String> source = new LinkedHashMap<>();
//         source.put("a", "first");
//         source.put("A", "second");
//         source.put("b", "third");
//         Map<String, String> dest = new HashMap<>();
//         new CaseInsensitiveMap<String, String>().copy(source, dest);
//         Map<String, String> expected = new HashMap<>();
//         expected.put("a", "second");
//         expected.put("b", "third");
//         Assertions.assertEquals(expected, dest);
//     }

//     @Test
//     void copyToUnmodifiableDestinationThrowsUnsupportedOperationException() {
//         Map<String, Integer> source = new HashMap<>();
//         source.put("Key", 10);
//         Map<String, Integer> unmodifiableDest = Collections.unmodifiableMap(new HashMap<>());
//         CaseInsensitiveMap<String, Integer> copier = new CaseInsensitiveMap<>();
//         Assertions.assertThrows(UnsupportedOperationException.class, () -> copier.copy(source, unmodifiableDest), "Attempting to write to an unmodifiable map must throw UnsupportedOperationException");
//     }

//     @Test
//     void copyWithNullSourceThrowsNullPointerException() {
//         Map<String, String> dest = new HashMap<>();
//         CaseInsensitiveMap<String, String> copier = new CaseInsensitiveMap<>();
//         Assertions.assertThrows(NullPointerException.class, () -> copier.copy(null, dest), "Passing a null source should result in NullPointerException");
//     }

//     @Test
//     void copyWithNullDestinationThrowsNullPointerException() {
//         Map<String, String> source = new HashMap<>();
//         source.put("x", "y");
//         CaseInsensitiveMap<String, String> copier = new CaseInsensitiveMap<>();
//         Assertions.assertThrows(NullPointerException.class, () -> copier.copy(source, null), "Passing a null destination should result in NullPointerException");
//     }

//     @Test
//     void copyCaseInsensitiveMapWithNonStringKeysUsesFastPath() {
//         CaseInsensitiveMap<Integer, String> source = new CaseInsensitiveMap<>();
//         source.put(100, "hundred");
//         source.put(200, "two hundred");
//         Map<Integer, String> dest = new HashMap<>();
//         new CaseInsensitiveMap<Integer, String>().copy(source, dest);
//         Map<Integer, String> expected = new HashMap<>();
//         expected.put(100, "hundred");
//         expected.put(200, "two hundred");
//         Assertions.assertEquals(expected, dest);
//     }

//     @Test
//     void copyRegularMapMixedKeyTypesNormalizesOnlyStringKeys() {
//         Map<Object, String> source = new HashMap<>();
//         source.put("MiXeD", "s");
//         source.put(42, "answer");
//         source.put(true, "bool");
//         Map<Object, String> dest = new HashMap<>();
//         new CaseInsensitiveMap<Object, String>().copy(source, dest);
//         Assertions.assertEquals(3, dest.size());
//         Assertions.assertEquals("s", dest.get("mixed"));
//         Assertions.assertEquals("answer", dest.get(42));
//         Assertions.assertEquals("bool", dest.get(true));
//     }

//     @Test
//     void copyToTreeMapWithIncompatibleKeyTypesThrowsClassCastException() {
//         Map<Object, String> source = new HashMap<>();
//         source.put("string", "s");
//         source.put(42, "answer");
//         Map<Object, String> dest = new TreeMap<>();
//         CaseInsensitiveMap<Object, String> copier = new CaseInsensitiveMap<>();
//         Assertions.assertThrows(ClassCastException.class, () -> copier.copy(source, dest), "Inserting heterogeneous key types into a TreeMap should throw ClassCastException");
//     }

    /* -----------------------------------------------------------------
     *  Map interface delegation – only the methods used by the tests are
     *  implemented; the rest delegate to the internal map.
     * ----------------------------------------------------------------- */
    @Override
    public int size() {
        return map.size();
    }

    @Override
    public boolean isEmpty() {
        return map.isEmpty();
    }

    @Override
    public boolean containsKey(Object key) {
        return map.containsKey(wrapKey(key));
    }

    @Override
    public boolean containsValue(Object value) {
        return map.containsValue(value);
    }

//     @Override
//     public V get(Object key) {
//         return map.get(wrapKey(key));
//     }

//     @Override
//     public V put(K key, V value) {
//         return map.put((K) wrapKey(key), value);
//     }

//     @Override
//     public V remove(Object key) {
//         return map.remove(wrapKey(key));
//     }

//     @Override
//     public void putAll(Map<? extends K, ? extends V> m) {
//         copy(m, this);
//     }

    @Override
    public void clear() {
        map.clear();
    }

//     @Override
//     public Set<K> keySet() {
//         // Return a set that unwraps the CaseInsensitiveString keys back to
//         // their original String value.
//         Set<K> result = new LinkedHashSet<>();
//         for (Object k : map.keySet()) {
//             if (k instanceof CaseInsensitiveString) {
//                 @SuppressWarnings("unchecked")
//                 K orig = (K) ((CaseInsensitiveString) k).getOriginal();
//                 result.add(orig);
//             } else {
//                 @SuppressWarnings("unchecked")
//                 K orig = (K) k;
//                 result.add(orig);
//             }
//         }
//         return result;
//     }

//     @Override
//     public Collection<V> values() {
//         return map.values();
//     }

//     @Override
//     public Set<Entry<K, V>> entrySet() {
//         Set<Entry<K, V>> result = new LinkedHashSet<>();
//         for (Entry<Object, V> e : map.entrySet()) {
//             K k;
//             if (e.getKey() instanceof CaseInsensitiveString) {
//                 @SuppressWarnings("unchecked")
//                 K orig = (K) ((CaseInsensitiveString) e.getKey()).getOriginal();
//                 k = orig;
//             } else {
//                 @SuppressWarnings("unchecked")
//                 K orig = (K) e.getKey();
//                 k = orig;
//             }
//             result.add(new AbstractMap.SimpleEntry<>(k, e.getValue()));
//         }
//         return result;
//     }
}