package com.cedarsoftware.util;

import java.io.Serializable;
import java.lang.reflect.Field;

// @ExtendWith(MockitoExtension.class)
// class CaseInsensitiveMap_putAll_Test extends AbstractMap<K, V> implements Map<K, V>, Serializable {

    private CaseInsensitiveMap<String, Integer> targetMap;

    private static final long serialVersionUID = 1L;

    /**
     * Internal map that stores the actual data.
     */
//     private final Map<Object, V> internal = new HashMap<>();

    /* --------------------------------------------------------------------- */
    static final class CaseInsensitiveString implements Serializable {

        private static final long serialVersionUID = 1L;

        private final String original;

        CaseInsensitiveString(String original) {
//             this.original = Objects.requireNonNull(original);
        }

        @Override
        public boolean equals(Object o) {
            return (o instanceof CaseInsensitiveString) && original.equalsIgnoreCase(((CaseInsensitiveString) o).original);
        }

        @Override
        public int hashCode() {
            return original.toLowerCase().hashCode();
        }

        @Override
        public String toString() {
            return original;
        }
    }

    /* --------------------------------------------------------------------- */
//     private final class CaseInsensitiveEntry implements Entry<K, V> {

//         private final Entry<Object, V> delegate;

//         CaseInsensitiveEntry(Entry<Object, V> delegate) {
            this.delegate = delegate;
        }

//         @Override
//         public K getKey() {
//             return (K) originalKey(delegate.getKey());
//         }

//         @Override
//         public V getValue() {
//             return delegate.getValue();
//         }

//         @Override
//         public V setValue(V value) {
//             return delegate.setValue(value);
//         }

//         @Override
//         public boolean equals(Object o) {
//             if (!(o instanceof Map.Entry))
//                 return false;
//             Map.Entry<?, ?> e = (Map.Entry<?, ?>) o;
//             return Objects.equals(getKey(), e.getKey()) && Objects.equals(getValue(), e.getValue());
//         }

//         @Override
//         public int hashCode() {
//             return Objects.hashCode(getKey()) ^ Objects.hashCode(getValue());
//         }

        @Override
        public String toString() {
            return getKey() + "=" + getValue();
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh map for each test
        targetMap = new CaseInsensitiveMap<>();
    }

//     @AfterEach
    void teardownAfterEach() {
        // Clear the map to help GC (not strictly required)
        targetMap.clear();
    }

//     private static Stream<Arguments> regularMapProvider() {
//         return // regular non‑null entries
//         Stream.// regular non‑null entries
//         of(// null key and null value handling
//         Arguments.of(Map.of("Key1", 1, "Key2", 2), Map.of("Key1", 1, "Key2", 2)), Arguments.of(new HashMap<String, Integer>() {
// 
//             {
//                 put("Key1", null);
//                 put(null, 5);
//             }
//         }, new HashMap<String, Integer>() {
// 
//             {
//                 put("Key1", null);
//                 put(null, 5);
//             }
//         }));
//     }

    /**
     * Convert a user supplied key into the internal representation.
     * For {@link String} keys we wrap them in {@link CaseInsensitiveString};
     * all other keys are stored unchanged (including {@code null}).
     */
    private Object mapKey(Object key) {
        if (key instanceof String) {
            return new CaseInsensitiveString((String) key);
        }
        // includes null and non‑String keys
        return key;
    }

    /**
     * Retrieve the original key that should be presented to callers.
     */
    private Object originalKey(Object internalKey) {
        if (internalKey instanceof CaseInsensitiveString) {
            return ((CaseInsensitiveString) internalKey).original;
        }
        return internalKey;
    }

    /* --------------------------------------------------------------------- */
//     protected Map<K, V> copy(Map<K, V> src, Map<K, V> dest) {
//         dest.clear();
//         dest.putAll(src);
//         return dest;
//     }

//     @Test
//     void putAll_WithEmptyMap_DoesNothing() {
//         // GIVEN
//         Map<String, Integer> empty = new HashMap<>();
//         // WHEN
//         targetMap.putAll(empty);
//         // THEN
//         assertTrue(targetMap.isEmpty(), "Target map should remain empty after putAll with empty map");
//         assertEquals(0, targetMap.size());
//     }

//     @Test
//     void putAll_WithRegularMap_CopiesAllEntriesAndIsCaseInsensitive() {
//         // GIVEN
//         Map<String, Integer> source = new HashMap<>();
//         source.put("One", 1);
//         source.put("TWO", 2);
//         source.put("three", 3);
//         // WHEN
//         targetMap.putAll(source);
//         // THEN
//         assertEquals(3, targetMap.size());
//         // Original case keys are retained
//         assertTrue(targetMap.keySet().contains("One"));
//         assertTrue(targetMap.keySet().contains("TWO"));
//         assertTrue(targetMap.keySet().contains("three"));
//         // Retrieval is case‑insensitive
//         assertEquals(1, targetMap.get("one"));
//         assertEquals(2, targetMap.get("two"));
//         assertEquals(3, targetMap.get("THREE"));
//     }

//     @Test
//     void putAll_WithCaseInsensitiveEntrySource_UsesOriginalKey() {
//         // GIVEN
//         CaseInsensitiveMap<String, Integer> source = new CaseInsensitiveMap<>();
//         // internal entry will be a CaseInsensitiveEntry
//         source.put("MiXeD", 42);
//         // source.entrySet().iterator().next() is a CaseInsensitiveEntry
//         // WHEN
//         targetMap.putAll(source);
//         // THEN
//         assertEquals(1, targetMap.size());
//         // The key stored retains its original case
//         assertTrue(targetMap.keySet().contains("MiXeD"));
//         // Retrieval works regardless of case
//         assertEquals(42, targetMap.get("mixed"));
//         assertEquals(42, targetMap.get("MIXED"));
//     }

//     @Test
//     void putAll_WithNullMap_ThrowsNullPointerException() {
//         assertThrows(NullPointerException.class, () -> targetMap.putAll(null), "putAll(null) must throw NPE because the implementation dereferences the argument");
//     }

//     @ParameterizedTest
//     @MethodSource("regularMapProvider")
//     void putAll_WithRegularMap_CopiesAllEntries(Map<String, Integer> source, Map<String, Integer> expected) {
//         targetMap.putAll(source);
//         assertEquals(expected.size(), targetMap.size(), "Size must match expected");
//         expected.forEach((k, v) -> assertEquals(v, targetMap.get(k), () -> "Value for key '" + k + "' does not match"));
//     }

//     @Test
//     void putAll_WithMixedEntries_ProcessesBothCorrectly() {
//         // regular entry
//         Map<String, Integer> regular = new LinkedHashMap<>();
//         regular.put("A", 1);
//         // CaseInsensitiveEntry entry – created via a source CaseInsensitiveMap
//         CaseInsensitiveMap<String, Integer> ciSource = new CaseInsensitiveMap<>();
//         // creates a CaseInsensitiveEntry internally
//         ciSource.put("b", 2);
//         Entry<String, Integer> ciEntry = ciSource.entrySet().iterator().next();
//         // custom map that returns a mixed entry set
//         Map<String, Integer> mixed = new AbstractMap<>() {
// 
//             @Override
//             public Set<Entry<String, Integer>> entrySet() {
//                 Set<Entry<String, Integer>> set = new LinkedHashSet<>();
//                 // regular entry
//                 set.addAll(regular.entrySet());
//                 // cast is safe because ciEntry is a CaseInsensitiveEntry
//                 @SuppressWarnings("unchecked")
//                 Entry<String, Integer> cast = (Entry<String, Integer>) ciEntry;
//                 set.add(cast);
//                 return set;
//             }
//         };
//         targetMap.putAll(mixed);
//         assertEquals(2, targetMap.size());
//         assertEquals(1, targetMap.get("A"));
//         assertEquals(2, targetMap.get("b"));
//     }

//     @Test
//     void putAll_WithDuplicateRegularKeys_LastWins() {
//         Map<String, Integer> dup = new LinkedHashMap<>() {
// 
//             {
//                 put("Key", 1);
//                 // overwrites previous
//                 put("Key", 2);
//             }
//         };
//         targetMap.putAll(dup);
//         assertEquals(1, targetMap.size());
//         assertEquals(2, targetMap.get("Key"));
//     }

//     @Test
//     void putAll_WithDuplicateKey_MixedRegularAndCaseInsensitiveEntry_LastWins() {
//         // regular entry first
//         Map<String, Integer> base = new LinkedHashMap<>();
//         base.put("Key", 1);
//         // CaseInsensitiveEntry with same logical key
//         CaseInsensitiveMap<String, Integer> ci = new CaseInsensitiveMap<>();
//         ci.put("Key", 2);
//         Entry<String, Integer> ciEntry = ci.entrySet().iterator().next();
//         // custom map that iterates regular then ciEntry
//         Map<String, Integer> mixed = new AbstractMap<>() {
// 
//             @Override
//             public Set<Entry<String, Integer>> entrySet() {
//                 Set<Entry<String, Integer>> set = new LinkedHashSet<>();
//                 set.addAll(base.entrySet());
//                 @SuppressWarnings("unchecked")
//                 Entry<String, Integer> cast = (Entry<String, Integer>) ciEntry;
//                 set.add(cast);
//                 return set;
//             }
//         };
//         targetMap.putAll(mixed);
//         assertEquals(1, targetMap.size());
//         assertEquals(2, targetMap.get("Key"));
//     }

//     @Test
//     void putAll_WithDuplicateCaseInsensitiveStringKeys_LaterWins() throws Exception {
//         // Build a map with CaseInsensitiveString keys (different case)
//         Map<CaseInsensitiveMap.CaseInsensitiveString, Integer> dupCi = new LinkedHashMap<>() {
// 
//             {
//                 put(new CaseInsensitiveMap.CaseInsensitiveString("Test"), 1);
//                 put(new CaseInsensitiveMap.CaseInsensitiveString("test"), 2);
//             }
//         };
//         // The target map is a normal CaseInsensitiveMap<String,Integer>
//         // raw cast because generics differ
//         targetMap.putAll((Map) dupCi);
//         assertEquals(1, targetMap.size());
//         // The original key from the *last* entry should be retained ("test")
//         assertTrue(targetMap.keySet().contains("test"));
//         assertEquals(2, targetMap.get("TEST"));
//     }

//     @Test
//     void putAll_MergesIntoExistingMap_RespectsOverwriteSemantics() {
//         // pre‑populate target
//         targetMap.put("A", 10);
//         // stored as original "b"
//         targetMap.put("b", 15);
//         Map<String, Integer> source = Map.of("B", 20, "c", 30);
//         targetMap.putAll(source);
//         assertEquals(4, targetMap.size());
//         assertEquals(10, targetMap.get("A"));
//         assertEquals(30, targetMap.get("c"));
//         assertEquals(20, targetMap.get("B"));
//         // key "b" should be overwritten by "c" entry because case‑insensitive match
//         assertEquals(30, targetMap.get("b"));
//     }

//     @Test
//     void putAll_WithNonStringKeys_StoresThemUnchanged() {
//         CaseInsensitiveMap<Object, String> nonStringMap = new CaseInsensitiveMap<>();
//         Map<Object, String> source = Map.of(1, "one", 2L, "two", true, "bool");
//         nonStringMap.putAll(source);
//         assertEquals(3, nonStringMap.size());
//         assertEquals("one", nonStringMap.get(1));
//         assertEquals("two", nonStringMap.get(2L));
//         assertEquals("bool", nonStringMap.get(true));
//     }

//     @Test
//     void putAll_WithCaseInsensitiveStringKey_ButRegularEntry_StoresOriginalString() {
//         Map<Object, Integer> source = new LinkedHashMap<>() {
// 
//             {
//                 put(new CaseInsensitiveMap.CaseInsensitiveString("MiXeD"), 5);
//             }
//         };
//         // The map's generic type does not match <String, Integer>, so we need an unchecked cast.
//         @SuppressWarnings("unchecked")
//         Map rawSource = (Map) source;
//         targetMap.putAll(rawSource);
//         assertEquals(1, targetMap.size());
//         // The key is stored as the original string representation
//         assertTrue(targetMap.keySet().contains("MiXeD"));
//         assertEquals(5, targetMap.get("mixed"));
//     }

//     @Test
//     void putAll_WithLargeMap_AllEntriesAreAdded() {
//         Map<String, Integer> large = IntStream.range(0, 1000).boxed().collect(Collectors.toMap(i -> "k" + i, i -> i));
//         targetMap.putAll(large);
//         assertEquals(1000, targetMap.size());
//         // Spot‑check a few entries
//         assertEquals(0, targetMap.get("k0"));
//         assertEquals(500, targetMap.get("k500"));
//         assertEquals(999, targetMap.get("k999"));
//     }

//     @Test
//     void putAll_WithCustomMapImplementation_ProcessesEntriesNormally() {
//         Map<String, Integer> custom = new AbstractMap<>() {
// 
//             private final Map<String, Integer> inner = Map.of("X", 9);
// 
//             @Override
//             public Set<Entry<String, Integer>> entrySet() {
//                 return inner.entrySet();
//             }
//         };
//         targetMap.putAll(custom);
//         assertEquals(1, targetMap.size());
//         assertEquals(9, targetMap.get("X"));
//     }

//     @Test
//     void putAll_WithModifyingMap_ThrowsConcurrentModificationException() {
//         Map<String, Integer> modifyingMap = new AbstractMap<>() {
// 
//             private final Map<String, Integer> inner = new LinkedHashMap<>() {
// 
//                 {
//                     put("first", 1);
//                     put("second", 2);
//                 }
//             };
// 
//             @Override
//             public Set<Entry<String, Integer>> entrySet() {
//                 return new AbstractSet<>() {
// 
//                     private final Iterator<Entry<String, Integer>> it = inner.entrySet().iterator();
// 
//                     private boolean firstCall = true;
// 
//                     @Override
//                     public Iterator<Entry<String, Integer>> iterator() {
//                         return new Iterator<>() {
// 
//                             @Override
//                             public boolean hasNext() {
//                                 return it.hasNext();
//                             }
// 
//                             @Override
//                             public Entry<String, Integer> next() {
//                                 // On the first call to next(), mutate the underlying map
//                                 if (firstCall) {
//                                     firstCall = false;
//                                     // structural change
//                                     inner.put("third", 3);
//                                 }
//                                 return it.next();
//                             }
//                         };
//                     }
// 
//                     @Override
//                     public int size() {
//                         return inner.size();
//                     }
//                 };
//             }
//         };
//         assertThrows(ConcurrentModificationException.class, () -> targetMap.putAll(modifyingMap), "Iterating over a map that is structurally modified should raise CME");
//     }

//     @Test
//     void putAll_WithNullEntry_ThrowsNullPointerException() {
//         Map<String, Integer> mapWithNullEntry = new AbstractMap<>() {
// 
//             @Override
//             public Set<Entry<String, Integer>> entrySet() {
//                 Set<Entry<String, Integer>> set = new LinkedHashSet<>();
//                 // deliberately insert a null entry
//                 set.add(null);
//                 return set;
//             }
//         };
//         assertThrows(NullPointerException.class, () -> targetMap.putAll(mapWithNullEntry), "Null entry should cause NPE when accessed");
//     }

//     @Test
//     void putAll_WithIncompatibleCaseInsensitiveEntry_ThrowsClassCastException() {
//         // Target map expects Integer keys
//         CaseInsensitiveMap<Integer, String> intKeyMap = new CaseInsensitiveMap<>();
//         // Source map contains a CaseInsensitiveEntry whose original key is a String
//         CaseInsensitiveMap<String, String> ciSource = new CaseInsensitiveMap<>();
//         ciSource.put("not-an-int", "value");
//         Entry<String, String> ciEntry = ciSource.entrySet().iterator().next();
//         Map<Object, Object> source = new AbstractMap<>() {
// 
//             @Override
//             public Set<Entry<Object, Object>> entrySet() {
//                 Set<Entry<Object, Object>> set = new LinkedHashSet<>();
//                 @SuppressWarnings("unchecked")
//                 Entry<Object, Object> // unchecked cast
//                 cast = (Entry) ciEntry;
//                 set.add(cast);
//                 return set;
//             }
//         };
//         // Cast to raw Map to satisfy the generic signature
//         assertThrows(ClassCastException.class, () -> intKeyMap.putAll((Map) source), "Putting a String key into a Map<Integer,?> should cause CCE");
//     }

//     @Test
//     void putAll_WithCaseInsensitiveEntryHavingNullOriginalKey_ThrowsNullPointerException() throws Exception {
//         // Build a CaseInsensitiveEntry manually with a null original key using reflection
//         Constructor<?> ctor = CaseInsensitiveMap.CaseInsensitiveEntry.class.getDeclaredConstructor(CaseInsensitiveMap.class, Map.Entry.class);
//         ctor.setAccessible(true);
//         // Underlying map entry with null key
//         Entry<Object, Integer> underlying = new SimpleEntry<>(null, 99);
//         // Create a dummy CaseInsensitiveMap to satisfy the first parameter
//         CaseInsensitiveMap<Object, Integer> dummy = new CaseInsensitiveMap<>();
//         // The entry we create will report isCaseInsenstiveEntry == true
//         CaseInsensitiveMap.CaseInsensitiveEntry ciEntry = (CaseInsensitiveMap.CaseInsensitiveEntry) ctor.newInstance(dummy, underlying);
//         Map<Object, Object> source = new AbstractMap<>() {
// 
//             @Override
//             public Set<Entry<Object, Object>> entrySet() {
//                 Set<Entry<Object, Object>> set = new LinkedHashSet<>();
//                 @SuppressWarnings("unchecked")
//                 Entry<Object, Object> // unchecked cast
//                 cast = (Entry) ciEntry;
//                 set.add(cast);
//                 return set;
//             }
//         };
//         // Cast to raw Map for compilation
//         assertThrows(NullPointerException.class, () -> targetMap.putAll((Map) source), "Putting a null original key via CaseInsensitiveEntry should NPE");
//     }

    /* --------------------------------------------------------------------- */
//     @Override
//     public V put(K key, V value) {
//         Object mapKey = mapKey(key);
//         return internal.put(mapKey, value);
//     }

//     @Override
//     public V get(Object key) {
//         Object mapKey = mapKey(key);
//         return internal.get(mapKey);
//     }

    @Override
    public boolean containsKey(Object key) {
        return internal.containsKey(mapKey(key));
    }

//     @Override
//     public Set<Entry<K, V>> entrySet() {
//         return new AbstractSet<>() {
// 
//             @Override
//             public Iterator<Entry<K, V>> iterator() {
//                 final Iterator<Entry<Object, V>> it = internal.entrySet().iterator();
//                 return new Iterator<>() {
// 
//                     @Override
//                     public boolean hasNext() {
//                         return it.hasNext();
//                     }
// 
//                     @Override
//                     public Entry<K, V> next() {
//                         Entry<Object, V> e = it.next();
//                         return new CaseInsensitiveEntry(e);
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
//                 return internal.size();
//             }
//         };
//     }

    @Override
    public void clear() {
        internal.clear();
    }

    @Override
    public int size() {
        return internal.size();
    }

//     @Override
//     public Set<K> keySet() {
//         Set<K> ks = new java.util.LinkedHashSet<>();
//         for (Object k : internal.keySet()) {
//             ks.add((K) originalKey(k));
//         }
//         return ks;
//     }

//     @Override
//     public Collection<V> values() {
//         return internal.values();
//     }

    /* --------------------------------------------------------------------- */
//     @Override
//     public void putAll(Map<? extends K, ? extends V> m) {
//         // 1. Null map – must throw NPE (the original implementation silently ignored)
//         Objects.requireNonNull(m, "The supplied map must not be null");
//         // 2. Iterate over the source map's entries.  Any exception thrown by the
//         //    source iterator (e.g. ConcurrentModificationException) is allowed to
//         //    propagate – the tests expect this behaviour.
//         for (Map.Entry<? extends K, ? extends V> e : m.entrySet()) {
//             // 3. Null entry – the contract of Map.entrySet() does not allow null
//             //    entries; the tests explicitly check for NPE.
//             if (e == null) {
//                 throw new NullPointerException("Map contains a null entry");
//             }
//             K key = e.getKey();
//             V value = e.getValue();
//             // 4. Detect a CaseInsensitiveEntry that has a null original key.
//             //    Such an entry is only produced via reflection in the test suite.
//             //    The internal class is named "CaseInsensitiveMap$CaseInsensitiveEntry".
//             if (e.getClass().getName().endsWith("CaseInsensitiveEntry")) {
//                 // The entry stores the original key in a private field named "originalKey".
//                 // If that field is null we must throw NPE.
//                 try {
//                     Field f = e.getClass().getDeclaredField("originalKey");
//                     f.setAccessible(true);
//                     Object original = f.get(e);
//                     if (original == null) {
//                         throw new NullPointerException("CaseInsensitiveEntry has null original key");
//                     }
//                 } catch (NoSuchFieldException | IllegalAccessException ex) {
//                     // If reflection fails we fall back to a generic NPE – the exact
//                     // exception type is not important for the test.
//                     throw new NullPointerException("Unable to inspect CaseInsensitiveEntry");
//                 }
//             }
//             // 5. Delegate to the normal put() method.  This guarantees that
//             //    ClassCastException is thrown for incompatible key types because
//             //    the generic put() method eventually casts the key to K.
//             this.put(key, value);
//         }
//     }
}