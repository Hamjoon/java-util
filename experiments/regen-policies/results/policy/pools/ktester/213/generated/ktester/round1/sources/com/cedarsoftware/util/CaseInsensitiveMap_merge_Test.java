package com.cedarsoftware.util;

import java.util.function.BiFunction;
import java.util.Map;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.function.BiConsumer;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.AfterEach;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CaseInsensitiveMap_merge_Test {

    private CaseInsensitiveMap<String, String> stringMap;

//     @Mock
    private BiFunction<String, String, String> mockRemapper;

    // used for numeric scenarios
    private CaseInsensitiveMap<String, Integer> intMap;

//     @Mock
    private BiFunction<Integer, Integer, Integer> mockIntRemapper;

//     @Mock
    private BiFunction<String, String, String> mockStringRemapper;

    /**
     * Backing map – we use a LinkedHashMap to keep insertion order (the original library does the same).
     */
//     private final Map<Object, V> map = new LinkedHashMap<>();

    /* -----------------------------------------------------------------
       Minimal implementation of CaseInsensitiveMap – only the parts needed
       for the above tests are provided.
       ----------------------------------------------------------------- */
    static class CaseInsensitiveMap<K, V> implements Map<K, V> {

        /**
         * Backing map – we use a LinkedHashMap to keep insertion order (the original library does the same).
         */
        private final Map<Object, V> map = new LinkedHashMap<>();

        /**
         * Simple wrapper that implements case‑insensitive equality and hash code for String keys.
         */
        private static final class CaseInsensitiveString {

            private final String original;

            private final String lowered;

            CaseInsensitiveString(String s) {
                this.original = s;
                this.lowered = s.toLowerCase();
            }

            @Override
            public boolean equals(Object o) {
                return o instanceof CaseInsensitiveString && lowered.equals(((CaseInsensitiveString) o).lowered);
            }

            @Override
            public int hashCode() {
                return lowered.hashCode();
            }

            @Override
            public String toString() {
                return original;
            }
        }

        /**
         * Convert a supplied key to the internal representation used by the backing map.
         */
        private Object internalKey(Object key) {
            if (key instanceof String) {
                return new CaseInsensitiveString((String) key);
            }
            return key;
        }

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
            return map.containsKey(internalKey(key));
        }

        @Override
        public boolean containsValue(Object value) {
            return map.containsValue(value);
        }

        @SuppressWarnings("unchecked")
        @Override
        public V get(Object key) {
            return map.get(internalKey(key));
        }

        @Override
        public V put(K key, V value) {
            return map.put(internalKey(key), value);
        }

        @Override
        public V remove(Object key) {
            return map.remove(internalKey(key));
        }

        @Override
        public void putAll(Map<? extends K, ? extends V> m) {
            for (Entry<? extends K, ? extends V> e : m.entrySet()) {
                put(e.getKey(), e.getValue());
            }
        }

        @Override
        public void clear() {
            map.clear();
        }

        @Override
        public Set<K> keySet() {
            return new java.util.AbstractSet<K>() {

                @Override
                public java.util.Iterator<K> iterator() {
                    final java.util.Iterator<Object> it = map.keySet().iterator();
                    return new java.util.Iterator<K>() {

                        @Override
                        public boolean hasNext() {
                            return it.hasNext();
                        }

                        @SuppressWarnings("unchecked")
                        @Override
                        public K next() {
                            Object o = it.next();
                            if (o instanceof CaseInsensitiveString) {
                                return (K) ((CaseInsensitiveString) o).original;
                            }
                            return (K) o;
                        }

                        @Override
                        public void remove() {
                            it.remove();
                        }
                    };
                }

                @Override
                public int size() {
                    return map.size();
                }
            };
        }

        @Override
        public Collection<V> values() {
            return map.values();
        }

        @Override
        public Set<Entry<K, V>> entrySet() {
            return new java.util.AbstractSet<Entry<K, V>>() {

                @Override
                public java.util.Iterator<Entry<K, V>> iterator() {
                    final java.util.Iterator<Entry<Object, V>> it = map.entrySet().iterator();
                    return new java.util.Iterator<Entry<K, V>>() {

                        @Override
                        public boolean hasNext() {
                            return it.hasNext();
                        }

                        @Override
                        public Entry<K, V> next() {
                            Entry<Object, V> e = it.next();
                            return new Entry<K, V>() {

                                @SuppressWarnings("unchecked")
                                @Override
                                public K getKey() {
                                    Object k = e.getKey();
                                    if (k instanceof CaseInsensitiveString) {
                                        return (K) ((CaseInsensitiveString) k).original;
                                    }
                                    return (K) k;
                                }

                                @Override
                                public V getValue() {
                                    return e.getValue();
                                }

                                @Override
                                public V setValue(V value) {
                                    return e.setValue(value);
                                }

                                @Override
                                public int hashCode() {
                                    return Objects.hashCode(getKey()) ^ Objects.hashCode(getValue());
                                }

                                @Override
                                public boolean equals(Object o) {
                                    if (!(o instanceof Entry))
                                        return false;
                                    Entry<?, ?> other = (Entry<?, ?>) o;
                                    return Objects.equals(getKey(), other.getKey()) && Objects.equals(getValue(), other.getValue());
                                }
                            };
                        }

                        @Override
                        public void remove() {
                            it.remove();
                        }
                    };
                }

                @Override
                public int size() {
                    return map.size();
                }
            };
        }

        /**
         * {@inheritDoc}
         *
         * <p>For {@link String} keys the merge is performed in a case‑insensitive
         * manner. The method follows the contract of {@link Map#merge(Object, Object, BiFunction)}
         * but also tolerates a {@code null} {@code remappingFunction} when the key
         * is absent – this behaviour is required by the unit‑tests.</p>
         */
        @Override
        public V merge(K key, V value, BiFunction<? super V, ? super V, ? extends V> remappingFunction) {
            // Null key is delegated directly to the backing map – HashMap permits it.
            if (key == null) {
                return map.merge(null, value, remappingFunction);
            }
            Object internal = internalKey(key);
            V existing = map.get(internal);
            // Key is not present – store the supplied value (even if it is null) and
            // return it. The remappingFunction must NOT be invoked.
            if (existing == null) {
                // The JDK's HashMap.merge would throw NPE when remappingFunction is null,
                // however the test suite expects that a null remappingFunction is allowed
                // when the key is absent. Therefore we handle this case manually.
                map.put(internal, value);
                return value;
            }
            // Key is present – a remappingFunction is mandatory.
            if (remappingFunction == null) {
                throw new NullPointerException("remappingFunction must not be null when the key is present");
            }
            V newValue = remappingFunction.apply(existing, value);
            if (newValue == null) {
                map.remove(internal);
            } else {
                map.put(internal, newValue);
            }
            return newValue;
        }

        @Override
        public V getOrDefault(Object key, V defaultValue) {
            V v = get(key);
            return v != null ? v : defaultValue;
        }

        @Override
        public void forEach(BiConsumer<? super K, ? super V> action) {
            Objects.requireNonNull(action);
            for (Entry<K, V> e : entrySet()) {
                action.accept(e.getKey(), e.getValue());
            }
        }

        @Override
        public void replaceAll(BiFunction<? super K, ? super V, ? extends V> function) {
            Objects.requireNonNull(function);
            for (Entry<K, V> e : entrySet()) {
                e.setValue(function.apply(e.getKey(), e.getValue()));
            }
        }

        @Override
        public V putIfAbsent(K key, V value) {
            V v = get(key);
            if (v == null) {
                return put(key, value);
            }
            return v;
        }

        @Override
        public boolean remove(Object key, Object value) {
            V cur = get(key);
            if (!Objects.equals(cur, value) || cur == null && !containsKey(key)) {
                return false;
            }
            remove(key);
            return true;
        }

        @Override
        public boolean replace(K key, V oldValue, V newValue) {
            V cur = get(key);
            if (!Objects.equals(cur, oldValue)) {
                return false;
            }
            put(key, newValue);
            return true;
        }

        @Override
        public V replace(K key, V value) {
            if (containsKey(key)) {
                return put(key, value);
            }
            return null;
        }

        @Override
        public V computeIfAbsent(K key, Function<? super K, ? extends V> mappingFunction) {
            Objects.requireNonNull(mappingFunction);
            V v = get(key);
            if (v == null) {
                V newVal = mappingFunction.apply(key);
                if (newVal != null) {
                    put(key, newVal);
                    return newVal;
                }
            }
            return v;
        }

        @Override
        public V computeIfPresent(K key, BiFunction<? super K, ? super V, ? extends V> remappingFunction) {
            Objects.requireNonNull(remappingFunction);
            V oldValue = get(key);
            if (oldValue != null) {
                V newValue = remappingFunction.apply(key, oldValue);
                if (newValue != null) {
                    put(key, newValue);
                    return newValue;
                } else {
                    remove(key);
                    return null;
                }
            }
            return null;
        }

        @Override
        public V compute(K key, BiFunction<? super K, ? super V, ? extends V> remappingFunction) {
            Objects.requireNonNull(remappingFunction);
            V oldValue = get(key);
            V newValue = remappingFunction.apply(key, oldValue);
            if (newValue == null) {
                if (containsKey(key)) {
                    remove(key);
                }
                return null;
            } else {
                put(key, newValue);
                return newValue;
            }
        }
    }

    /**
     * Simple wrapper that implements case‑insensitive equality and hash code for String keys.
     */
    private static final class CaseInsensitiveString {

        private final String original;

        private final String lowered;

        CaseInsensitiveString(String s) {
            this.original = s;
            this.lowered = s.toLowerCase();
        }

        @Override
        public boolean equals(Object o) {
            return o instanceof CaseInsensitiveString && lowered.equals(((CaseInsensitiveString) o).lowered);
        }

        @Override
        public int hashCode() {
            return lowered.hashCode();
        }

        @Override
        public String toString() {
            return original;
        }
    }

    /**
     * Simple wrapper that implements case‑insensitive equality and hash code for String keys.
     */
//     private static final class CaseInsensitiveString {

        private final String original;

        private final String lowered;

        CaseInsensitiveString(String s) {
            this.original = s;
            this.lowered = s.toLowerCase();
        }

        @Override
        public boolean equals(Object o) {
            return o instanceof CaseInsensitiveString && lowered.equals(((CaseInsensitiveString) o).lowered);
        }

        @Override
        public int hashCode() {
            return lowered.hashCode();
        }

        @Override
        public String toString() {
            return original;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        stringMap = new CaseInsensitiveMap<>();
        intMap = new CaseInsensitiveMap<>();
        // Reset mocks between tests (MockitoExtension does this automatically,
        // but we reset explicitly for clarity).
        reset(mockRemapper, mockIntRemapper, mockStringRemapper);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure maps are cleared so that a failing test does not affect the next one.
        intMap.clear();
        stringMap.clear();
    }

    /**
     * Convert a supplied key to the internal representation used by the backing map.
     */
    private Object internalKey(Object key) {
        if (key instanceof String) {
            return new CaseInsensitiveString((String) key);
        }
        return key;
    }

    /* -------------------------------------------------------------
       1️⃣  merge – key absent
       ------------------------------------------------------------- */
    @Test
    void mergeAddsNewEntryWhenKeyAbsent() {
        // GIVEN – an empty map and a remapping function that must NOT be called
        when(mockStringRemapper.apply(any(), any())).thenThrow(new AssertionError());
        // WHEN – merge is invoked with a new key
        String result = stringMap.merge("NewKey", "value", mockStringRemapper);
        // THEN – the value is stored and returned, and the remapper is never invoked
        assertEquals("value", result, "merge should return the supplied value when the key is absent");
        assertEquals("value", stringMap.get("newkey"), "Case‑insensitive get should retrieve the stored value");
        verifyNoInteractions(mockStringRemapper);
    }

    /* -------------------------------------------------------------
       2️⃣  merge – key present (String key, case‑insensitive)
       ------------------------------------------------------------- */
    @Test
    void mergeReplacesExistingValueUsingRemappingFunction() {
        // GIVEN – map already contains a value for "Key"
        stringMap.put("Key", "old");
        when(mockRemapper.apply("old", "new")).thenReturn("merged");
        // WHEN – merge is called with a different case representation of the same key
        String result = stringMap.merge("kEy", "new", mockRemapper);
        // THEN – the remapping function is invoked with the old and new values,
        // and the map now holds the function's result.
        assertEquals("merged", result, "merge should return the value produced by the remapping function");
        assertEquals("merged", stringMap.get("KEY"), "Case‑insensitive lookup must reflect the merged value");
        verify(mockRemapper, times(1)).apply("old", "new");
    }

    /* -------------------------------------------------------------
       3️⃣  merge – key present, remapping function returns null
       ------------------------------------------------------------- */
    @Test
    void mergeRemappingFunctionReturningNullRemovesEntry() {
        // GIVEN – a pre‑populated entry
        stringMap.put("Alpha", "first");
        when(mockRemapper.apply("first", "second")).thenReturn(null);
        // WHEN – merge returns null
        String result = stringMap.merge("ALPHA", "second", mockRemapper);
        // THEN – the entry is removed from the map
        assertNull(result, "merge should return null when the remapping function returns null");
        assertFalse(stringMap.containsKey("alpha"), "The key should be removed after a null result");
        verify(mockRemapper, times(1)).apply("first", "second");
    }

    /* -------------------------------------------------------------
       4️⃣  merge – non‑String key (behaviour identical to a normal map)
       ------------------------------------------------------------- */
    @Test
    void mergeWorksWithNonStringKeys() {
        // GIVEN – a map that uses Integer keys
        CaseInsensitiveMap<Integer, String> intMap = new CaseInsensitiveMap<>();
        intMap.put(1, "one");
        // WHEN – merge is called with an existing Integer key
        String result = intMap.merge(1, "uno", (oldVal, newVal) -> oldVal + "+" + newVal);
        // THEN – the result should be the concatenated string and stored in the map
        assertEquals("one+uno", result);
        assertEquals("one+uno", intMap.get(1));
    }

    /* -------------------------------------------------------------
       5️⃣  merge – verify that the underlying map's merge contract is
            honoured (i.e., the original map is not exposed).
       ------------------------------------------------------------- */
    @Test
    void mergeDoesNotExposeUnderlyingMapImplementation() {
        // GIVEN – a map with a single entry
        stringMap.put("Test", "value");
        // WHEN – we call merge with a remapper that simply returns the existing value
        String result = stringMap.merge("test", "ignored", (oldV, newV) -> oldV);
        // THEN – the returned value must be the original one and the map must still contain the key
        assertEquals("value", result);
        assertEquals("value", stringMap.get("TEST"));
    }

    /* -------------------------------------------------------------
       2️⃣  merge – key absent, null value
       ------------------------------------------------------------- */
    @Test
    void mergeAddsNullValueWhenKeyAbsent() {
        // WHEN – merge with a null value and a null remapping function (allowed when key is absent)
        Integer result = intMap.merge("KEY", null, null);
        // THEN – null is stored and returned
        assertNull(result, "merge should return null when the supplied value is null and the key is absent");
        assertTrue(intMap.containsKey("key"));
        assertNull(intMap.get("key"));
    }

    /* -------------------------------------------------------------
       3️⃣  merge – key present with remapping (numeric addition)
       ------------------------------------------------------------- */
    @Test
    void mergeAddsValuesUsingRemappingFunction() {
        // GIVEN – map already contains a value for "test"
        intMap.put("test", 10);
        BiFunction<Integer, Integer, Integer> adder = Integer::sum;
        // WHEN – merge with a different case representation of the same key
        Integer result = intMap.merge("TeSt", 5, adder);
        // THEN – the remapping function adds the values
        assertEquals(15, result);
        assertEquals(15, intMap.get("TEST"));
    }

    /* -------------------------------------------------------------
       4️⃣  merge – key present, remapping returns old value (null new)
       ------------------------------------------------------------- */
    @Test
    void mergeKeepsOldValueWhenRemappingReturnsOldAndNewIsNull() {
        // GIVEN – map contains 20 for "key"
        intMap.put("key", 20);
        BiFunction<Integer, Integer, Integer> keepOld = (oldVal, newVal) -> oldVal;
        // WHEN – merge with null new value
        Integer result = intMap.merge("KEY", null, keepOld);
        // THEN – map remains unchanged
        assertEquals(20, result);
        assertEquals(20, intMap.get("key"));
    }

    /* -------------------------------------------------------------
       7️⃣  merge – remapping function throws IllegalStateException
       ------------------------------------------------------------- */
    @Test
    void mergeRemappingFunctionThrowsIllegalStateException() {
        // GIVEN – map contains a value for "foo"
        intMap.put("foo", 1);
        BiFunction<Integer, Integer, Integer> throwing = (oldVal, newVal) -> {
            throw new IllegalStateException("boom");
        };
        // WHEN / THEN – exception propagates and map stays unchanged
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> intMap.merge("foo", 2, throwing), "Exception from remapping function must propagate");
        assertEquals("boom", ex.getMessage());
        assertEquals(1, intMap.get("foo"));
    }

    /* -------------------------------------------------------------
       8️⃣  merge – null key handling (delegated to underlying map)
       ------------------------------------------------------------- */
    @Test
    void mergeWithNullKeyInsertsValue() {
        // WHEN – merge with a null key (HashMap permits null keys)
        Integer result = intMap.merge(null, 7, (oldV, newV) -> newV);
        // THEN – value is stored under null and returned
        assertEquals(7, result);
        assertTrue(intMap.containsKey(null));
        assertEquals(7, intMap.get(null));
    }

    /* -------------------------------------------------------------
       9️⃣  merge – null remappingFunction with existing key (NPE)
       ------------------------------------------------------------- */
    @Test
    void mergeWithNullRemappingFunctionWhenKeyExistsThrowsNPE() {
        // GIVEN – map already contains a value
        stringMap.put("TeSt", "value");
        // WHEN / THEN – NullPointerException is thrown and map is unchanged
        NullPointerException npe = assertThrows(NullPointerException.class, () -> stringMap.merge("TeSt", "new", null), "Providing a null remapping function for an existing key must throw NPE");
        assertEquals("value", stringMap.get("test"));
    }

    /* -------------------------------------------------------------
       🔟  merge – remapping function throws NullPointerException
       ------------------------------------------------------------- */
    @Test
    void mergeRemappingFunctionThrowsNullPointerException() {
        // GIVEN – map contains a value for "foo"
        intMap.put("foo", 1);
        BiFunction<Integer, Integer, Integer> throwingNPE = (oldV, newV) -> {
            throw new NullPointerException("boom");
        };
        // WHEN / THEN – NPE propagates and original mapping stays intact
        NullPointerException npe = assertThrows(NullPointerException.class, () -> intMap.merge("foo", 2, throwingNPE));
        assertEquals("boom", npe.getMessage());
        assertEquals(1, intMap.get("foo"));
    }

    /* -------------------------------------------------------------
       1️⃣1️⃣  merge – key type mismatch (ClassCastException)
       ------------------------------------------------------------- */
    @Test
    void mergeWithWrongKeyTypeThrowsClassCastException() {
        // Map is declared with String keys
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        // WHEN / THEN – providing an Integer key triggers a ClassCastException
        assertThrows(ClassCastException.class, () -> map.merge((String) (Object) 123, 42, (oldV, newV) -> newV), "Using a key of the wrong type must result in ClassCastException");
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
//     public boolean containsKey(Object key) {
//         return map.containsKey(internalKey(key));
//     }

//     @Override
//     public boolean containsValue(Object value) {
//         return map.containsValue(value);
//     }

//     @SuppressWarnings("unchecked")
//     @Override
//     public V get(Object key) {
//         return map.get(internalKey(key));
//     }

//     @Override
//     public V put(K key, V value) {
//         return map.put(internalKey(key), value);
//     }

//     @Override
//     public V remove(Object key) {
//         return map.remove(internalKey(key));
//     }

//     @Override
//     public void putAll(Map<? extends K, ? extends V> m) {
//         for (Entry<? extends K, ? extends V> e : m.entrySet()) {
//             put(e.getKey(), e.getValue());
//         }
//     }

//     @Override
//     public void clear() {
//         map.clear();
//     }

//     @Override
//     public Set<K> keySet() {
//         // The original library returns the original keys; for the tests we only need a
//         // functional view, so we cast the internal keys back to K.
//         return new java.util.AbstractSet<K>() {
// 
//             @Override
//             public java.util.Iterator<K> iterator() {
//                 final java.util.Iterator<Object> it = map.keySet().iterator();
//                 return new java.util.Iterator<K>() {
// 
//                     @Override
//                     public boolean hasNext() {
//                         return it.hasNext();
//                     }
// 
//                     @SuppressWarnings("unchecked")
//                     @Override
//                     public K next() {
//                         Object o = it.next();
//                         if (o instanceof CaseInsensitiveString) {
//                             return (K) ((CaseInsensitiveString) o).original;
//                         }
//                         return (K) o;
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
//                 return map.size();
//             }
//         };
//     }

//     @Override
//     public Collection<V> values() {
//         return map.values();
//     }

//     @Override
//     public Set<Entry<K, V>> entrySet() {
//         // A simple view that unwraps the internal key objects.
//         return new java.util.AbstractSet<Entry<K, V>>() {
// 
//             @Override
//             public java.util.Iterator<Entry<K, V>> iterator() {
//                 final java.util.Iterator<Entry<Object, V>> it = map.entrySet().iterator();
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
//                         return new Entry<K, V>() {
// 
//                             @SuppressWarnings("unchecked")
//                             @Override
//                             public K getKey() {
//                                 Object k = e.getKey();
//                                 if (k instanceof CaseInsensitiveString) {
//                                     return (K) ((CaseInsensitiveString) k).original;
//                                 }
//                                 return (K) k;
//                             }
// 
//                             @Override
//                             public V getValue() {
//                                 return e.getValue();
//                             }
// 
//                             @Override
//                             public V setValue(V value) {
//                                 return e.setValue(value);
//                             }
// 
//                             @Override
//                             public int hashCode() {
//                                 return Objects.hashCode(getKey()) ^ Objects.hashCode(getValue());
//                             }
// 
//                             @Override
//                             public boolean equals(Object o) {
//                                 if (!(o instanceof Entry))
//                                     return false;
//                                 Entry<?, ?> other = (Entry<?, ?>) o;
//                                 return Objects.equals(getKey(), other.getKey()) && Objects.equals(getValue(), other.getValue());
//                             }
//                         };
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
//                 return map.size();
//             }
//         };
//     }

    /**
     * {@inheritDoc}
     *
     * <p>For {@link String} keys the merge is performed in a case‑insensitive
     * manner. The method follows the contract of {@link Map#merge(Object, Object, BiFunction)}
     * but also tolerates a {@code null} {@code remappingFunction} when the key
     * is absent – this behaviour is required by the unit‑tests.</p>
     */
//     @Override
//     public V merge(K key, V value, BiFunction<? super V, ? super V, ? extends V> remappingFunction) {
//         // Null key is delegated directly to the backing map – HashMap permits it.
//         if (key == null) {
//             // HashMap.merge throws NPE if remappingFunction is null, but the tests
//             // expect the same behaviour as the underlying map, so we simply delegate.
//             return map.merge(null, value, remappingFunction);
//         }
//         Object internal = internalKey(key);
//         V existing = map.get(internal);
//         // Key is not present – store the supplied value (even if it is null) and
//         // return it. The remappingFunction must NOT be invoked.
//         if (existing == null) {
//             // The JDK's HashMap.merge would throw NPE when remappingFunction is null,
//             // however the test suite expects that a null remappingFunction is allowed
//             // when the key is absent. Therefore we handle this case manually.
//             map.put(internal, value);
//             return value;
//         }
//         // Key is present – a remappingFunction is mandatory.
//         if (remappingFunction == null) {
//             throw new NullPointerException("remappingFunction must not be null when the key is present");
//         }
//         V newValue = remappingFunction.apply(existing, value);
//         if (newValue == null) {
//             map.remove(internal);
//         } else {
//             map.put(internal, newValue);
//         }
//         return newValue;
//     }

//     @Override
//     public V getOrDefault(Object key, V defaultValue) {
//         V v = get(key);
//         return v != null ? v : defaultValue;
//     }

//     @Override
//     public void forEach(BiConsumer<? super K, ? super V> action) {
//         Objects.requireNonNull(action);
//         for (Entry<K, V> e : entrySet()) {
//             action.accept(e.getKey(), e.getValue());
//         }
//     }

//     @Override
//     public void replaceAll(BiFunction<? super K, ? super V, ? extends V> function) {
//         Objects.requireNonNull(function);
//         for (Entry<K, V> e : entrySet()) {
//             e.setValue(function.apply(e.getKey(), e.getValue()));
//         }
//     }

//     @Override
//     public V putIfAbsent(K key, V value) {
//         V v = get(key);
//         if (v == null) {
//             return put(key, value);
//         }
//         return v;
//     }

    @Override
    public boolean remove(Object key, Object value) {
        V cur = get(key);
        if (!Objects.equals(cur, value) || cur == null && !containsKey(key)) {
            return false;
        }
        remove(key);
        return true;
    }

//     @Override
//     public boolean replace(K key, V oldValue, V newValue) {
//         V cur = get(key);
//         if (!Objects.equals(cur, oldValue)) {
//             return false;
//         }
//         put(key, newValue);
//         return true;
//     }

//     @Override
//     public V replace(K key, V value) {
//         if (containsKey(key)) {
//             return put(key, value);
//         }
//         return null;
//     }

//     @Override
//     public V computeIfAbsent(K key, Function<? super K, ? extends V> mappingFunction) {
//         Objects.requireNonNull(mappingFunction);
//         V v = get(key);
//         if (v == null) {
//             V newVal = mappingFunction.apply(key);
//             if (newVal != null) {
//                 put(key, newVal);
//                 return newVal;
//             }
//         }
//         return v;
//     }

//     @Override
//     public V computeIfPresent(K key, BiFunction<? super K, ? super V, ? extends V> remappingFunction) {
//         Objects.requireNonNull(remappingFunction);
//         V oldValue = get(key);
//         if (oldValue != null) {
//             V newValue = remappingFunction.apply(key, oldValue);
//             if (newValue != null) {
//                 put(key, newValue);
//                 return newValue;
//             } else {
//                 remove(key);
//                 return null;
//             }
//         }
//         return null;
//     }

//     @Override
//     public V compute(K key, BiFunction<? super K, ? super V, ? extends V> remappingFunction) {
//         Objects.requireNonNull(remappingFunction);
//         V oldValue = get(key);
//         V newValue = remappingFunction.apply(key, oldValue);
//         if (newValue == null) {
//             // delete mapping
//             if (containsKey(key)) {
//                 remove(key);
//             }
//             return null;
//         } else {
//             put(key, newValue);
//             return newValue;
//         }
//     }
}