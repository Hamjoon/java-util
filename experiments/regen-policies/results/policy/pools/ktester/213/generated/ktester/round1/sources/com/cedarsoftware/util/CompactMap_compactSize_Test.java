package com.cedarsoftware.util;

import java.lang.reflect.Method;
import java.util.TreeMap;
import org.junit.jupiter.api.Test;
import java.util.Map;
import java.util.HashMap;
import java.util.LinkedHashMap;
import static org.junit.jupiter.api.Assertions.*;

class CompactMap_compactSize_Test {

    /**
     * The default compact size defined by {@link CompactMap}.
     */
    private static final int EXPECTED_DEFAULT_COMPACT_SIZE = CompactMap.DEFAULT_COMPACT_SIZE;

    /**
     * Default compact size – must match the documentation and the tests.
     */
    public static final int DEFAULT_COMPACT_SIZE = 50;

    /**
     * Option key used by {@link #newMap(Map)} to specify the backing map type.
     */
    public static final String MAP_TYPE = "mapType";

    /**
     * Backing map that stores the entries.
     */
//     private Map<K, V> delegate;

    /**
     * Checks that the compact size supplied by the subclass is legal.
     */
    private void validateCompactSize() {
        int cs = compactSize();
        if (cs < 2) {
            throw new IllegalArgumentException("compactSize must be >= 2 (was " + cs + ')');
        }
    }

    /**
     * Returns the threshold size for the compact array storage.
     * Sub‑classes may override this to provide a different value.
     *
     * @return the compact size (default {@value #DEFAULT_COMPACT_SIZE})
     */
    protected int compactSize() {
        return DEFAULT_COMPACT_SIZE;
    }

    /**
     * Supplies the backing {@link Map} implementation used when the map
     * is instantiated directly (i.e. not via {@link #newMap(Map)}).
     *
     * @return a new empty {@link HashMap}
     */
//     protected Map<K, V> getNewMap() {
//         return new HashMap<>();
//     }

    /**
     * Returns {@code true} when the map is using the default compact size.
     */
    public boolean isDefaultCompactMap() {
        return compactSize() == DEFAULT_COMPACT_SIZE;
    }

    @Test
    void defaultCompactSize_isDefinedConstant() {
        // Plain instance – the protected method is visible because the test class is in the same package.
        CompactMap<String, Object> map = new CompactMap<>();
        assertEquals(EXPECTED_DEFAULT_COMPACT_SIZE, map.compactSize(), "compactSize() should return the default constant when not overridden");
    }

    @Test
    void overriddenCompactSize_returnsCustomValue() {
        // Anonymous subclass that overrides compactSize() and supplies a concrete backing map.
        CompactMap<String, Integer> map = new CompactMap<String, Integer>() {

            @Override
            protected int compactSize() {
                // custom compact size for the test
                return 3;
            }

            @Override
            protected Map<String, Integer> getNewMap() {
                // Any map implementation works; LinkedHashMap keeps insertion order.
                return new LinkedHashMap<>();
            }
        };
        assertEquals(3, map.compactSize(), "compactSize() should return the value supplied by the overriding subclass");
    }

    @Test
    void compactSizeLessThanTwo_throwsIllegalArgumentException() {
        // The constructor validates compactSize() >= 2.  We expect an exception when the overridden value is 1.
        assertThrows(IllegalArgumentException.class, () -> {
            new CompactMap<String, Object>() {

                @Override
                protected int compactSize() {
                    // illegal value
                    return 1;
                }

                @Override
                protected Map<String, Object> getNewMap() {
                    return new HashMap<>();
                }
            };
        }, "Constructing a CompactMap with compactSize() < 2 should throw IllegalArgumentException");
    }

    /**
     * Group: compactSize() method tests
     *
     * 1. Direct invocation via a public wrapper subclass (already covered above).
     * 2. Invocation using reflection on a plain instance.
     * 3. Verification that the public static constant equals 50.
     */
    @Test
    void reflectionInvocation_returnsDefaultCompactSize() throws Exception {
        CompactMap<String, Object> map = new CompactMap<>();
        Method m = CompactMap.class.getDeclaredMethod("compactSize");
        // No setAccessible – the method is protected and we are in the same package,
        // so the call should succeed and return the default value.
        Object result = m.invoke(map);
        assertTrue(result instanceof Integer, "Result of reflection invoke should be Integer");
        assertEquals(EXPECTED_DEFAULT_COMPACT_SIZE, result, "Reflection invocation should return the default compact size (50)");
    }

    @Test
    void defaultCompactSizeConstant_isFifty() {
        assertEquals(50, CompactMap.DEFAULT_COMPACT_SIZE, "DEFAULT_COMPACT_SIZE constant must be 50 as documented");
    }

    /**
     * Group: compactSize() overridden behavior tests
     *
     * Two sub‑cases:
     *   a) Subclass overrides to return 100 – direct call.
     *   b) Subclass overrides to return 75 – reflection call.
     */
    @Test
    void overriddenCompactSize_directCall_returns100() {
        CompactMap<String, Object> map = new CompactMap<String, Object>() {

            @Override
            protected int compactSize() {
                return 100;
            }

            @Override
            protected Map<String, Object> getNewMap() {
                return new HashMap<>();
            }
        };
        assertEquals(100, map.compactSize(), "Overridden compactSize() should return 100 when called directly");
    }

    @Test
    void overriddenCompactSize_reflectionCall_returns75() throws Exception {
        CompactMap<String, Object> map = new CompactMap<String, Object>() {

            @Override
            protected int compactSize() {
                return 75;
            }

            @Override
            protected Map<String, Object> getNewMap() {
                return new HashMap<>();
            }
        };
        Method m = CompactMap.class.getDeclaredMethod("compactSize");
        m.setAccessible(true);
        Object result = m.invoke(map);
        assertEquals(75, result, "Reflection should respect the overridden compactSize() implementation returning 75");
    }

    /**
     * Group: compactSize() accessibility and exception tests
     *
     * 1. Attempt to invoke without setAccessible(true) – expect IllegalAccessException.
     * 2. Invoke after setAccessible(true) – expect success and value 50.
     */
    @Test
    void reflectionWithoutSetAccessible_throwsIllegalAccessException() throws Exception {
        CompactMap<String, Object> map = new CompactMap<>();
        Method m = CompactMap.class.getDeclaredMethod("compactSize");
        // Do NOT call setAccessible(true) – rely on Java access checks.
        assertThrows(IllegalAccessException.class, () -> m.invoke(map), "Invoking protected method via reflection without setAccessible(true) should throw IllegalAccessException");
    }

    @Test
    void reflectionWithSetAccessible_returnsDefaultValue() throws Exception {
        CompactMap<String, Object> map = new CompactMap<>();
        Method m = CompactMap.class.getDeclaredMethod("compactSize");
        m.setAccessible(true);
        Object result = m.invoke(map);
        assertEquals(EXPECTED_DEFAULT_COMPACT_SIZE, result, "After setAccessible(true), reflection should successfully return the default compact size");
    }

    /**
     * Group: compactSize() consistency across instances and state changes
     *
     * 1. Two independent maps with random put/remove operations – both must still return 50.
     * 2. Factory-created map with non‑default backing type (TreeMap) – still returns 50.
     */
    @Test
    void compactSize_isStateless_acrossMultipleInstances() {
        CompactMap<String, Integer> map1 = new CompactMap<>();
        CompactMap<String, Integer> map2 = new CompactMap<>();
        // Populate both maps with some data and then remove a few entries.
        map1.put("a", 1);
        map1.put("b", 2);
        map1.remove("a");
        map2.put("x", 10);
        map2.put("y", 20);
        map2.put("z", 30);
        map2.remove("y");
        assertEquals(EXPECTED_DEFAULT_COMPACT_SIZE, map1.compactSize(), "compactSize() must remain 50 regardless of map1's state");
        assertEquals(EXPECTED_DEFAULT_COMPACT_SIZE, map2.compactSize(), "compactSize() must remain 50 regardless of map2's state");
    }

    @Test
    void compactSize_viaFactoryWithTreeMap_returnsDefault() {
        // Build options map that forces the backing map type to TreeMap.
        Map<String, Object> options = new HashMap<>();
        options.put(CompactMap.MAP_TYPE, TreeMap.class);
        // The factory validates and finalizes options internally.
        CompactMap<String, Integer> map = CompactMap.newMap(options);
        // Populate the map to ensure the internal state changes (still below compact size).
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);
        assertEquals(EXPECTED_DEFAULT_COMPACT_SIZE, map.compactSize(), "Factory‑created map with TreeMap backing must still report default compact size 50");
    }

    /**
     * Group: compactSize() reflection illegal argument tests
     *
     * 1. Invoke with an extra argument – expect IllegalArgumentException.
     * 2. Invoke on an incompatible target (String) – expect IllegalArgumentException.
     */
    @Test
    void reflectionInvokeWithExtraArgument_throwsIllegalArgumentException() throws Exception {
        CompactMap<String, Object> map = new CompactMap<>();
        Method m = CompactMap.class.getDeclaredMethod("compactSize");
        m.setAccessible(true);
        // The method takes zero parameters; passing one should cause IllegalArgumentException.
        assertThrows(IllegalArgumentException.class, () -> m.invoke(map, new Object[] { null }), "Invoking compactSize() with an extra argument must throw IllegalArgumentException");
    }

    @Test
    void reflectionInvokeOnWrongTarget_throwsIllegalArgumentException() throws Exception {
        Method m = CompactMap.class.getDeclaredMethod("compactSize");
        m.setAccessible(true);
        String notACompactMap = "I am not a CompactMap";
        // Target object is not an instance of CompactMap – IllegalArgumentException expected.
        assertThrows(IllegalArgumentException.class, () -> m.invoke(notACompactMap), "Invoking compactSize() on an object that is not a CompactMap must throw IllegalArgumentException");
    }

    /**
     * Creates a {@code CompactMap} using the options supplied in the map.
     * Only the {@code MAP_TYPE} option is honoured for the purpose of the
     * tests – it selects the concrete {@link Map} implementation used as the
     * backing store.
     *
     * @param options configuration map (may be {@code null})
     * @param <K>     key type
     * @param <V>     value type
     * @return a new {@code CompactMap} instance
     */
    @SuppressWarnings("unchecked")
    public static <K, V> CompactMap<K, V> newMap(Map<String, Object> options) {
        // default
        Class<? extends Map> mapClass = HashMap.class;
        if (options != null) {
            Object o = options.get(MAP_TYPE);
            if (o instanceof Class && Map.class.isAssignableFrom((Class<?>) o)) {
                mapClass = (Class<? extends Map>) o;
            }
        }
        Map<K, V> backing;
        try {
            backing = mapClass.getDeclaredConstructor().newInstance();
        } catch (Exception e) {
            throw new IllegalArgumentException("Unable to instantiate map type", e);
        }
        return new CompactMap<>(backing);
    }

//     @Override
//     public int size() {
//         return delegate.size();
//     }

//     @Override
//     public boolean isEmpty() {
//         return delegate.isEmpty();
//     }

//     @Override
//     public boolean containsKey(Object k) {
//         return delegate.containsKey(k);
//     }

//     @Override
//     public boolean containsValue(Object v) {
//         return delegate.containsValue(v);
//     }

//     @Override
//     public V get(Object k) {
//         return delegate.get(k);
//     }

//     @Override
//     public V put(K k, V v) {
//         return delegate.put(k, v);
//     }

//     @Override
//     public V remove(Object k) {
//         return delegate.remove(k);
//     }

//     @Override
//     public void putAll(Map<? extends K, ? extends V> m) {
//         delegate.putAll(m);
//     }

//     @Override
//     public void clear() {
//         delegate.clear();
//     }

//     @Override
//     public java.util.Set<K> keySet() {
//         return delegate.keySet();
//     }

//     @Override
//     public java.util.Collection<V> values() {
//         return delegate.values();
//     }

//     @Override
//     public java.util.Set<Entry<K, V>> entrySet() {
//         return delegate.entrySet();
//     }

    @Override
    public boolean equals(Object o) {
        return delegate.equals(o);
    }

    @Override
    public int hashCode() {
        return delegate.hashCode();
    }

    @Override
    public String toString() {
        return delegate.toString();
    }
}