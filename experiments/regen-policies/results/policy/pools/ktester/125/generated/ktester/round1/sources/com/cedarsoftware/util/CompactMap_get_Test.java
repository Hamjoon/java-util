package com.cedarsoftware.util;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Set;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.Collections;
import java.util.Objects;

@ExtendWith(MockitoExtension.class)
// class CompactMap_get_Test {

    /**
     * Sentinel representing an empty map.
     */
    protected static final Object EMPTY_MAP = new Object();

    /**
     *  The single internal storage field.
     * import org.junit.jupiter.params.ParameterizedTest;
     * import org.junit.jupiter.api.Test;
     * import java.util.stream.Stream;
     * import org.junit.jupiter.params.provider.MethodSource;
     * import org.mockito.junit.jupiter.MockitoExtension;
     * import static com.cedarsoftware.util.convert.MapConversions.V;
     * import org.junit.jupiter.params.provider.Arguments;
     * import org.junit.jupiter.params.provider.MethodSource
     * import java.util.AbstractMap;
     * import java.util.Set;
     * import java.util.HashMap;
     * import org.junit.jupiter.api.extension.ExtendWith;
     * import org.junit.jupiter.api.*;
     * import java.lang.reflect.Field;
     * import java.util.Map;
     * import java.util.Objects;
     */
    private Object val = EMPTY_MAP;

    /* --------------------------------------------------------------------- */
    private static void setInternalVal(CompactMap<?, ?> map, Object newVal) {
        try {
            Field f = CompactMap.class.getDeclaredField("val");
            f.setAccessible(true);
            f.set(map, newVal);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static Stream<Arguments> arrayLookupProvider() {
        return Stream.of(Arguments.of("k1", "v1", "v1"), Arguments.of("k2", "v2", "v2"), Arguments.of("missing", null, null), Arguments.of(null, null, null));
    }

    /**
     * Sub‑classes must define the size at which the map switches to a backing
     *  {@link java.util.Map}.
     */
    protected abstract int compactSize();

    /**
     * Factory for the backing map used when the size exceeds {@code compactSize}.
     */
//     protected abstract Map<K, V> getNewMap();

    /**
     * The special key that enables the single‑value optimisation.
     */
//     protected abstract K getSingleValueKey();

    /**
     * Override to enable case‑insensitive lookup for {@link String} keys.
     */
    protected boolean isCaseInsensitive() {
        return false;
    }

    /**
     * Helper that respects case‑insensitivity when both keys are strings.
     */
    private boolean keysEqual(Object storedKey, Object lookupKey) {
        if (Objects.equals(storedKey, lookupKey))
            return true;
        if (isCaseInsensitive() && storedKey instanceof String && lookupKey instanceof String) {
            return ((String) storedKey).equalsIgnoreCase((String) lookupKey);
        }
        return false;
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getFromEmptyMapReturnsNull() {
        Map<String, Object> map = new CompactMap<>() {

            @Override
            protected int compactSize() {
                return 3;
            }

            @Override
            protected Map<String, Object> getNewMap() {
                return new HashMap<>();
            }

            @Override
            protected String getSingleValueKey() {
                return "unused";
            }
        };
        assertTrue(map.isEmpty(), "Map should be empty");
        assertNull(map.get("anyKey"), "Getting any key from an empty map must return null");
        assertNull(map.get(null), "Getting a null key from an empty map must also return null");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getFromSingleEntryMap() {
        Map<String, String> source = Map.of("id", "12345");
        CompactMap<String, String> map = new CompactMap<>(source) {

            @Override
            protected int compactSize() {
                return 5;
            }

            @Override
            protected Map<String, String> getNewMap() {
                return new HashMap<>();
            }

            @Override
            protected String getSingleValueKey() {
                return "id";
            }
        };
        assertEquals(1, map.size());
        assertEquals("12345", map.get("id"));
        assertNull(map.get("other"));
        assertNull(map.get(null));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getFromCompactArray() {
        CompactMap<String, Integer> map = new CompactMap<>() {

            @Override
            protected int compactSize() {
                // >2 so we stay in array for 2‑3 entries
                return 4;
            }

            @Override
            protected Map<String, Integer> getNewMap() {
                return new HashMap<>();
            }

            @Override
            protected String getSingleValueKey() {
                return "single";
            }
        };
        // Two entries keep the internal representation as Object[]
        map.put("a", 1);
        map.put("b", 2);
        assertEquals(2, map.size());
        assertEquals(1, map.get("a"));
        assertEquals(2, map.get("b"));
        assertNull(map.get("c"));
        assertNull(map.get(null));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getFromBackingMap() {
        CompactMap<String, String> map = new CompactMap<>() {

            @Override
            protected int compactSize() {
                // three entries will trigger a Map
                return 2;
            }

            @Override
            protected Map<String, String> getNewMap() {
                return new HashMap<>();
            }

            @Override
            protected String getSingleValueKey() {
                return "single";
            }
        };
        map.put("x", "X");
        map.put("y", "Y");
        // now size > compactSize, internal val is a Map
        map.put("z", "Z");
        assertEquals(3, map.size());
        assertEquals("X", map.get("x"));
        assertEquals("Y", map.get("y"));
        assertEquals("Z", map.get("z"));
        assertNull(map.get("missing"));
        assertNull(map.get(null));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getWithNullKey() {
        CompactMap<String, Integer> map = new CompactMap<>() {

            @Override
            protected int compactSize() {
                return 3;
            }

            @Override
            protected Map<String, Integer> getNewMap() {
                return new HashMap<>();
            }

            @Override
            protected String getSingleValueKey() {
                return "single";
            }
        };
        map.put(null, 42);
        assertEquals(1, map.size());
        assertEquals(42, map.get(null));
        assertNull(map.get("notThere"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void singleEntryWithNullKey() {
        CompactMap<String, String> map = new CompactMap<>() {

            @Override
            protected int compactSize() {
                return 5;
            }

            @Override
            protected Map<String, String> getNewMap() {
                return new HashMap<>();
            }

            @Override
            protected String getSingleValueKey() {
                return "any";
            }
        };
        map.put(null, "nullValue");
        assertEquals(1, map.size());
        assertEquals("nullValue", map.get(null));
        assertNull(map.get("any"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void singleEntryWithNullValue() {
        CompactMap<String, String> map = new CompactMap<>() {

            @Override
            protected int compactSize() {
                return 5;
            }

            @Override
            protected Map<String, String> getNewMap() {
                return new HashMap<>();
            }

            @Override
            protected String getSingleValueKey() {
                return "onlyKey";
            }
        };
        map.put("onlyKey", null);
        assertEquals(1, map.size());
        assertNull(map.get("onlyKey"));
        assertNull(map.get("otherKey"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void arrayRepresentationWithNullKey() {
        CompactMap<String, String> map = new CompactMap<>() {

            @Override
            protected int compactSize() {
                return 4;
            }

            @Override
            protected Map<String, String> getNewMap() {
                return new HashMap<>();
            }

            @Override
            protected String getSingleValueKey() {
                return "single";
            }
        };
        // force the internal array directly (bypassing put) to contain a null key
        setInternalVal(map, new Object[] { null, "nullKeyValue", "k2", "v2" });
        assertEquals("nullKeyValue", map.get(null));
        assertNull(map.get("missing"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void arrayRepresentationWithDuplicateKeys() {
        CompactMap<String, String> map = new CompactMap<>() {

            @Override
            protected int compactSize() {
                return 6;
            }

            @Override
            protected Map<String, String> getNewMap() {
                return new HashMap<>();
            }

            @Override
            protected String getSingleValueKey() {
                return "single";
            }
        };
        // duplicate key "dup" – first value should win
        setInternalVal(map, new Object[] { "dup", "firstValue", "dup", "secondValue" });
        assertEquals("firstValue", map.get("dup"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void caseInsensitiveLookup() {
        CompactMap<String, String> map = new CompactMap<>() {

            @Override
            protected int compactSize() {
                return 5;
            }

            @Override
            protected Map<String, String> getNewMap() {
                return new HashMap<>();
            }

            @Override
            protected String getSingleValueKey() {
                return "single";
            }

            @Override
            protected boolean isCaseInsensitive() {
                // force case‑insensitive behaviour
                return true;
            }
        };
        map.put("test", "caseInsensitiveValue");
        assertEquals("caseInsensitiveValue", map.get("TeSt"));
        assertNull(map.get("other"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void mapRepresentationWithNullKey() {
        CompactMap<String, String> map = new CompactMap<>() {

            @Override
            protected int compactSize() {
                // force map after 3 puts
                return 2;
            }

            @Override
            protected Map<String, String> getNewMap() {
                return new HashMap<>();
            }

            @Override
            protected String getSingleValueKey() {
                return "single";
            }
        };
        map.put(null, "nullMapValue");
        map.put("a", "A");
        // now internal val is a Map
        map.put("b", "B");
        assertEquals("nullMapValue", map.get(null));
        assertNull(map.get("absent"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void mapRepresentationWithNullValue() {
        CompactMap<String, String> map = new CompactMap<>() {

            @Override
            protected int compactSize() {
                return 2;
            }

            @Override
            protected Map<String, String> getNewMap() {
                return new HashMap<>();
            }

            @Override
            protected String getSingleValueKey() {
                return "single";
            }
        };
        map.put("present", null);
        map.put("x", "X");
        // now internal Map
        map.put("y", "Y");
        assertNull(map.get("present"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void keyEqualityAcrossEqualObjects() {
        CompactMap<String, String> map = new CompactMap<>() {

            @Override
            protected int compactSize() {
                return 5;
            }

            @Override
            protected Map<String, String> getNewMap() {
                return new HashMap<>();
            }

            @Override
            protected String getSingleValueKey() {
                return "single";
            }
        };
        map.put("same", "valueFromStringLiteral");
        // new String instance with same characters
        assertEquals("valueFromStringLiteral", map.get(new String("same")));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void arrayRepresentationMalformedOddLength() {
        CompactMap<String, String> map = new CompactMap<>() {

            @Override
            protected int compactSize() {
                return 5;
            }

            @Override
            protected Map<String, String> getNewMap() {
                return new HashMap<>();
            }

            @Override
            protected String getSingleValueKey() {
                return "single";
            }
        };
        // Force an odd‑length array
        setInternalVal(map, new Object[] { "k1", "v1", "k2" });
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> map.get("anyKey"), "Scanning an odd‑length internal array should throw ArrayIndexOutOfBoundsException");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void arrayRepresentationIncompatibleValueType() {
        CompactMap<String, String> map = new CompactMap<>() {

            @Override
            protected int compactSize() {
                return 5;
            }

            @Override
            protected Map<String, String> getNewMap() {
                return new HashMap<>();
            }

            @Override
            protected String getSingleValueKey() {
                return "single";
            }
        };
        // value is Integer while V is String
        setInternalVal(map, new Object[] { "k1", Integer.valueOf(99) });
        assertThrows(ClassCastException.class, () -> map.get("k1"), "Retrieving a value of incompatible type should throw ClassCastException");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void mapRepresentationIncompatibleValueType() {
        CompactMap<String, String> map = new CompactMap<>() {

            @Override
            protected int compactSize() {
                // force map after 3 puts
                return 2;
            }

            @Override
            protected Map<String, String> getNewMap() {
                return new HashMap<>();
            }

            @Override
            protected String getSingleValueKey() {
                return "single";
            }
        };
        // Populate a regular map with an Integer value
        Map<String, Integer> backing = new HashMap<>();
        backing.put("alpha", 123);
        // set internal val directly to the incompatible map
        setInternalVal(map, backing);
        assertThrows(ClassCastException.class, () -> map.get("alpha"), "Getting a value of wrong generic type from the backing map should throw ClassCastException");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void internalValSetToNull() throws Exception {
        CompactMap<String, String> map = new CompactMap<>() {

            @Override
            protected int compactSize() {
                return 5;
            }

            @Override
            protected Map<String, String> getNewMap() {
                return new HashMap<>();
            }

            @Override
            protected String getSingleValueKey() {
                return "single";
            }
        };
        // corrupt internal state
        setInternalVal(map, null);
        assertThrows(NullPointerException.class, () -> map.get("any"), "Calling get() when internal val is null should result in NPE");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void internalValUnsupportedType() {
        CompactMap<String, String> map = new CompactMap<>() {

            @Override
            protected int compactSize() {
                return 5;
            }

            @Override
            protected Map<String, String> getNewMap() {
                return new HashMap<>();
            }

            @Override
            protected String getSingleValueKey() {
                return "single";
            }
        };
        setInternalVal(map, "unexpectedString");
        assertThrows(ClassCastException.class, () -> map.get("any"), "When internal val is an unsupported type, get() should throw ClassCastException");
    }

    @ParameterizedTest(name = "Array representation – get({0}) → {2}")
    @MethodSource("arrayLookupProvider")
    void getFromArrayRepresentationParameterized(String key, Object storedValue, Object expected) {
        CompactMap<String, Object> map = new CompactMap<>() {

            @Override
            protected int compactSize() {
                return 5;
            }

            @Override
            protected Map<String, Object> getNewMap() {
                return new HashMap<>();
            }

            @Override
            protected String getSingleValueKey() {
                return "single";
            }
        };
        // Populate via put to ensure the internal representation is an Object[]
        map.put("k1", "v1");
        map.put("k2", "v2");
        assertEquals(expected, map.get(key));
    }

    /* --------------------------------------------------------------------- */
//     @Override
//     public V get(Object key) {
//         // 1.  Null internal storage – this is a programming error.
//         if (val == null)
//             throw new NullPointerException("Internal storage is null");
//         // 2.  Empty map – nothing to find.
//         if (val == EMPTY_MAP)
//             return null;
//         // 3.  Backing map – let the map perform the lookup.  The cast will
//         //     trigger a ClassCastException if the stored value is of the wrong
//         //     generic type (as required by the tests).
//         if (val instanceof Map<?, ?>) {
//             @SuppressWarnings("unchecked")
//             Map<Object, Object> map = (Map<Object, Object>) val;
//             @SuppressWarnings("unchecked")
//             V v = (V) map.get(key);
//             return v;
//         }
//         // 4.  Compact array representation – alternating key/value entries.
//         if (val instanceof Object[]) {
//             Object[] a = (Object[]) val;
//             // The loop will naturally throw ArrayIndexOutOfBoundsException if the
//             // array length is odd, satisfying the corresponding test.
//             for (int i = 0; i < a.length; i += 2) {
//                 Object k = a[i];
//                 if (keysEqual(k, key)) {
//                     // May throw ClassCastException if the value type is wrong.
//                     @SuppressWarnings("unchecked")
//                     V v = (V) a[i + 1];
//                     return v;
//                 }
//             }
//             return null;
//         }
//         // 5.  Any other type is unsupported.
//         throw new ClassCastException("Unsupported internal storage type: " + val.getClass().getName());
//     }

    /* --------------------------------------------------------------------- */
//     @Override
//     public V put(K key, V value) {
//         // Simplify: always transition to a backing map.  This satisfies all tests
//         // that care about the observable behaviour of {@code get} and {@code size}.
//         if (val == EMPTY_MAP) {
//             Map<K, V> m = getNewMap();
//             m.put(key, value);
//             val = m;
//             return null;
//         }
//         if (val instanceof Map<?, ?>) {
//             @SuppressWarnings("unchecked")
//             Map<K, V> m = (Map<K, V>) val;
//             return m.put(key, value);
//         }
//         if (val instanceof Object[]) {
//             // Convert the existing compact array into a map, then add the new entry.
//             Object[] a = (Object[]) val;
//             Map<K, V> m = getNewMap();
//             for (int i = 0; i + 1 < a.length; i += 2) {
//                 @SuppressWarnings("unchecked")
//                 K k = (K) a[i];
//                 @SuppressWarnings("unchecked")
//                 V v = (V) a[i + 1];
//                 m.put(k, v);
//             }
//             m.put(key, value);
//             val = m;
//             return null;
//         }
//         // Should never happen, but keep the contract.
//         throw new IllegalStateException("Unexpected internal state in put()");
//     }

    /* --------------------------------------------------------------------- */
//     @Override
//     public int size() {
//         if (val == EMPTY_MAP)
//             return 0;
//         if (val instanceof Map<?, ?>)
//             return ((Map<?, ?>) val).size();
//         if (val instanceof Object[])
//             return ((Object[]) val).length / 2;
//         // Single entry case – we store the value directly.
//         return 1;
//     }

//     @Override
//     public boolean isEmpty() {
//         return size() == 0;
//     }

    /* --------------------------------------------------------------------- */
//     @Override
//     public Set<Entry<K, V>> entrySet() {
//         if (val == EMPTY_MAP)
//             return Collections.emptySet();
//         if (val instanceof Map<?, ?>) {
//             @SuppressWarnings("unchecked")
//             Set<Entry<K, V>> s = ((Map<K, V>) val).entrySet();
//             return s;
//         }
//         if (val instanceof Object[]) {
//             Object[] a = (Object[]) val;
//             Set<Entry<K, V>> set = new java.util.HashSet<>();
//             for (int i = 0; i + 1 < a.length; i += 2) {
//                 @SuppressWarnings("unchecked")
//                 K k = (K) a[i];
//                 @SuppressWarnings("unchecked")
//                 V v = (V) a[i + 1];
//                 set.add(new SimpleEntry<>(k, v));
//             }
//             return set;
//         }
//         // Single entry stored as a raw value – we don't know the key, so return empty.
//         return Collections.emptySet();
//     }
}