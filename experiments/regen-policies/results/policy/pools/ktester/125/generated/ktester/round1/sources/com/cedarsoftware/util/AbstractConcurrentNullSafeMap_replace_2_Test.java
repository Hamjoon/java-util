package com.cedarsoftware.util;

// @ExtendWith(MockitoExtension.class)
// class AbstractConcurrentNullSafeMap_replace_2_Test implements java.util.concurrent.ConcurrentMap<K, V> {

    /**
     * Mock backing map used by the concrete test implementation.
     */
//     @Mock
//     private ConcurrentMap<Object, Object> mockInternalMap;

    /**
     * Concrete subclass of the abstract class under test.
     */
    private ConcreteMap testMap;

    /**
     * Backing map supplied by a concrete subclass.
     */
//     protected final ConcurrentMap<Object, Object> internalMap;

    /**
     * Simple concrete implementation that simply forwards the constructor argument.
     */
    private static class ConcreteMap extends AbstractConcurrentNullSafeMap<String, String> {

//         ConcreteMap(ConcurrentMap<Object, Object> internal) {
            super(internal);
        }

        // Helper methods that expose the protected mask/unmask logic – useful for
        // building expectations in the tests.
        Object maskKey(String k) {
            return super.maskNullKey(k);
        }

        Object maskValue(String v) {
            return super.maskNullValue(v);
        }

        String unmaskValue(Object v) {
            return super.unmaskNullValue(v);
        }
    }

    /**
     * Subclass that deliberately returns {@code null} from maskNullKey – used to provoke NPE.
     */
    private static class NullKeyMaskingMap extends AbstractConcurrentNullSafeMap<String, String> {

//         NullKeyMaskingMap(ConcurrentMap<Object, Object> internal) {
            super(internal);
        }

        @Override
        protected Object maskNullKey(String key) {
            // break the contract intentionally
            return null;
        }
    }

    /**
     * Subclass that deliberately returns {@code null} from maskNullValue – used to provoke NPE.
     */
    private static class NullValueMaskingMap extends AbstractConcurrentNullSafeMap<String, String> {

//         NullValueMaskingMap(ConcurrentMap<Object, Object> internal) {
            super(internal);
        }

        @Override
        protected Object maskNullValue(String value) {
            // break the contract intentionally
            return null;
        }
    }

    /**
     * Sentinel objects used to mask {@code null} keys/values.
     */
    public static final class NullSentinel {

        /**
         * Sentinel for a {@code null} key.
         */
        public static final Object NULL_KEY = new Sentinel("NULL_KEY");

        /**
         * Sentinel for a {@code null} value.
         */
        public static final Object NULL_VALUE = new Sentinel("NULL_VALUE");

        /**
         * Private constructor – utility class.
         */
        private NullSentinel() {
        }

        /**
         * Simple sentinel whose {@code equals} is based on its name.
         */
        private static final class Sentinel {

            private final String name;

            Sentinel(String name) {
                this.name = name;
            }

            @Override
            public boolean equals(Object o) {
                // Equality is based on the {@code toString()} value.
                return o != null && this.toString().equals(o.toString());
            }

            @Override
            public int hashCode() {
                return name.hashCode();
            }

            @Override
            public String toString() {
                return name;
            }
        }
    }

    /**
     * Simple sentinel whose {@code equals} is based on its name.
     */
    private static final class Sentinel {

        private final String name;

        Sentinel(String name) {
            this.name = name;
        }

        @Override
        public boolean equals(Object o) {
            // Equality is based on the {@code toString()} value.
            return o != null && this.toString().equals(o.toString());
        }

        @Override
        public int hashCode() {
            return name.hashCode();
        }

        @Override
        public String toString() {
            return name;
        }
    }

    /**
     * Simple sentinel whose {@code equals} is based on its name.
     */
//     private static final class Sentinel {

        private final String name;

        Sentinel(String name) {
            this.name = name;
        }

        @Override
        public boolean equals(Object o) {
            // Equality is based on the {@code toString()} value.
            return o != null && this.toString().equals(o.toString());
        }

        @Override
        public int hashCode() {
            return name.hashCode();
        }

        @Override
        public String toString() {
            return name;
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Initialise the concrete map with the mocked internal map before each test.
        testMap = new ConcreteMap(mockInternalMap);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Reset mock interactions to keep tests isolated.
        clearInvocations(mockInternalMap);
    }

    /**
     * Supplies the data for the basic‑functionality group.  Each entry contains
     * the key, the new value, the value that the mock should return (previous
     * value) and the expected result after un‑masking.
     */
//     private static Stream<Arguments> basicFunctionalityProvider() {
//         return // key exists, non‑null replacement
//         Stream.// key exists, non‑null replacement
//         of(// missing key – replace returns null
//         Arguments.of("alpha", "newValue", "oldValue", "oldValue"), // existing key, null new value (previous non‑null)
//         Arguments.of("missingKey", "anyValue", null, null), // null key, non‑null new value
//         Arguments.of("beta", null, "previousBetaValue", "previousBetaValue"), // null key, null value (previous null)
//         Arguments.of(null, "nullKeyNewValue", "nullKeyOldValue", "nullKeyOldValue"), // key present with null value, replace with non‑null
//         Arguments.of(null, null, NullSentinel.NULL_VALUE, null), Arguments.of("gamma", "gammaNew", NullSentinel.NULL_VALUE, null));
//     }

    /* -----------------------------------------------------------
     *  Null‑masking helpers
     * ----------------------------------------------------------- */
    protected Object maskNullKey(Object key) {
        return key == null ? NullSentinel.NULL_KEY : key;
    }

    protected Object maskNullValue(Object value) {
        return value == null ? NullSentinel.NULL_VALUE : value;
    }

//     @Test
//     void replaceReturnsPreviousValueWhenKeyAndValueAreNonNull() {
//         // GIVEN
//         when(mockInternalMap.replace("key", "newValue")).thenReturn("oldValue");
//         // WHEN
//         String result = testMap.replace("key", "newValue");
//         // THEN
//         assertEquals("oldValue", result);
//         verify(mockInternalMap, times(1)).replace("key", "newValue");
//     }

//     @Test
//     void replaceHandlesNullKey() {
//         // GIVEN
//         // Null keys are masked with NullSentinel.NULL_KEY
//         when(mockInternalMap.replace(eq(NullSentinel.NULL_KEY), eq("value"))).thenReturn("previous");
//         // WHEN
//         String result = testMap.replace(null, "value");
//         // THEN
//         assertEquals("previous", result);
//         verify(mockInternalMap, times(1)).replace(eq(NullSentinel.NULL_KEY), eq("value"));
//     }

//     @Test
//     void replaceHandlesNullValue() {
//         // GIVEN
//         // Null values are masked with NullSentinel.NULL_VALUE
//         when(mockInternalMap.replace(eq("key"), eq(NullSentinel.NULL_VALUE))).thenReturn("previous");
//         // WHEN
//         String result = testMap.replace("key", null);
//         // THEN
//         assertEquals("previous", result);
//         verify(mockInternalMap, times(1)).replace(eq("key"), eq(NullSentinel.NULL_VALUE));
//     }

//     @Test
//     void replaceHandlesBothKeyAndValueNullReturningNull() {
//         // GIVEN
//         // Both key and value are masked; the underlying map returns the sentinel for null value.
//         when(mockInternalMap.replace(eq(NullSentinel.NULL_KEY), eq(NullSentinel.NULL_VALUE))).thenReturn(NullSentinel.NULL_VALUE);
//         // WHEN
//         String result = testMap.replace(null, null);
//         // THEN
//         // unmaskNullValue should turn the sentinel back into null
//         assertNull(result);
//         verify(mockInternalMap, times(1)).replace(eq(NullSentinel.NULL_KEY), eq(NullSentinel.NULL_VALUE));
//     }

//     @ParameterizedTest(name = "[{index}] replace({0}, {1}) → expected {3}")
//     @MethodSource("basicFunctionalityProvider")
//     void replaceBasicFunctionality(String key, String newValue, Object internalPrev, String expectedResult) {
//         // Prepare the arguments that the internal map will receive after masking.
//         Object maskedKey = (key == null) ? NullSentinel.NULL_KEY : key;
//         Object maskedValue = (newValue == null) ? NullSentinel.NULL_VALUE : newValue;
//         // Mock the internal map's replace() call.
//         when(mockInternalMap.replace(maskedKey, maskedValue)).thenReturn(internalPrev);
//         // Execute the method under test.
//         String result = testMap.replace(key, newValue);
//         // Verify the result after un‑masking.
//         assertEquals(expectedResult, result);
//         verify(mockInternalMap, times(1)).replace(maskedKey, maskedValue);
//     }

//     @Test
//     void replaceWithSameExistingValue() {
//         // key "delta" already maps to "sameValue"
//         when(mockInternalMap.replace("delta", "sameValue")).thenReturn("sameValue");
//         String result = testMap.replace("delta", "sameValue");
//         assertEquals("sameValue", result);
//         verify(mockInternalMap, times(1)).replace("delta", "sameValue");
//     }

//     @Test
//     void replaceAbsentKeyWithNullValue() {
//         // Underlying map returns null because the key is absent.
//         when(mockInternalMap.replace("missingNull", NullSentinel.NULL_VALUE)).thenReturn(null);
//         String result = testMap.replace("missingNull", null);
//         assertNull(result);
//         verify(mockInternalMap, times(1)).replace("missingNull", NullSentinel.NULL_VALUE);
//     }

//     @Test
//     void replaceNullKeyAbsentWithNonNullValue() {
//         // No entry for null key – internal map returns null.
//         when(mockInternalMap.replace(NullSentinel.NULL_KEY, "newForNull")).thenReturn(null);
//         String result = testMap.replace(null, "newForNull");
//         assertNull(result);
//         verify(mockInternalMap, times(1)).replace(NullSentinel.NULL_KEY, "newForNull");
//     }

//     @Test
//     void replaceNullKeyAbsentWithNullValue() {
//         // No entry for null key – internal map returns null even though we pass the sentinel.
//         when(mockInternalMap.replace(NullSentinel.NULL_KEY, NullSentinel.NULL_VALUE)).thenReturn(null);
//         String result = testMap.replace(null, null);
//         assertNull(result);
//         verify(mockInternalMap, times(1)).replace(NullSentinel.NULL_KEY, NullSentinel.NULL_VALUE);
//     }

//     @Test
//     void replaceOtherEntriesRemainUnchanged() {
//         // Use a real ConcurrentHashMap to observe side‑effects.
//         ConcurrentMap<Object, Object> realMap = new ConcurrentHashMap<>();
//         // Populate with two entries: the target and an unrelated one.
//         realMap.put("epsilon", "oldEpsilon");
//         realMap.put("zeta", "zetaVal");
//         ConcreteMap realMapWrapper = new ConcreteMap(realMap);
//         // Perform replace on "epsilon"
//         String prev = realMapWrapper.replace("epsilon", "newEpsilon");
//         // Verify returned previous value and that only "epsilon" changed.
//         assertEquals("oldEpsilon", prev);
//         assertEquals("newEpsilon", realMapWrapper.get("epsilon"));
//         assertEquals("zetaVal", realMapWrapper.get("zeta"));
//     }

//     @Test
//     void replaceThrowsNPEWhenMaskNullKeyReturnsNull() {
//         // The subclass deliberately returns null from maskNullKey.
//         NullKeyMaskingMap map = new NullKeyMaskingMap(mockInternalMap);
//         // The underlying mock will receive a null key, which ConcurrentMap
//         // implementations normally reject with NPE.
//         when(mockInternalMap.replace(isNull(), eq("anyValue"))).thenThrow(NullPointerException.class);
//         assertThrows(NullPointerException.class, () -> map.replace(null, "anyValue"));
//     }

//     @Test
//     void replaceThrowsNPEWhenMaskNullValueReturnsNull() {
//         NullValueMaskingMap map = new NullValueMaskingMap(mockInternalMap);
//         // The subclass returns null for the value, causing the internal map
//         // to receive a null value.
//         when(mockInternalMap.replace(eq("someKey"), isNull())).thenThrow(NullPointerException.class);
//         assertThrows(NullPointerException.class, () -> map.replace("someKey", null));
//     }

//     @Test
//     void replacePropagatesUnsupportedOperationException() {
//         when(mockInternalMap.replace("keyUnsupported", "val")).thenThrow(UnsupportedOperationException.class);
//         assertThrows(UnsupportedOperationException.class, () -> testMap.replace("keyUnsupported", "val"));
//     }

//     @Test
//     void replacePropagatesRuntimeException() {
//         when(mockInternalMap.replace("keyRuntime", "valRuntime")).thenThrow(RuntimeException.class);
//         assertThrows(RuntimeException.class, () -> testMap.replace("keyRuntime", "valRuntime"));
//     }

//     @Test
//     void replaceThrowsNPEWhenInternalMapIsNull() {
//         // Construct a map with a null internal map via reflection.
//         AbstractConcurrentNullSafeMap<String, String> brokenMap = new AbstractConcurrentNullSafeMap<String, String>(null) {
//         };
//         // The call should fail with NPE because we try to invoke a method on a null reference.
//         assertThrows(NullPointerException.class, () -> brokenMap.replace("anyKey", "anyValue"));
//     }

//     @SuppressWarnings("unchecked")
//     protected K unmaskNullKey(Object key) {
//         return (key == NullSentinel.NULL_KEY) ? null : (K) key;
//     }

//     @SuppressWarnings("unchecked")
//     protected V unmaskNullValue(Object value) {
//         return (value == NullSentinel.NULL_VALUE || (value != null && value.equals(NullSentinel.NULL_VALUE))) ? null : (V) value;
//     }

    /* -----------------------------------------------------------
     *  ConcurrentMap implementation – only the methods exercised
     *  by the test‑suite are provided.
     * ----------------------------------------------------------- */
//     @Override
//     public V replace(K key, V value) {
//         Objects.requireNonNull(internalMap, "internal map is null");
//         Object maskedKey = maskNullKey(key);
//         Object maskedValue = maskNullValue(value);
//         // The underlying map may throw NPE/UnsupportedOperationException etc.;
//         // we simply propagate whatever it throws.
//         Object prev = internalMap.replace(maskedKey, maskedValue);
//         return unmaskNullValue(prev);
//     }

//     @Override
//     public V get(Object key) {
//         Objects.requireNonNull(internalMap, "internal map is null");
//         Object maskedKey = maskNullKey(key);
//         Object v = internalMap.get(maskedKey);
//         return unmaskNullValue(v);
//     }

//     @Override
//     public V put(K key, V value) {
//         Objects.requireNonNull(internalMap, "internal map is null");
//         Object maskedKey = maskNullKey(key);
//         Object maskedValue = maskNullValue(value);
//         Object prev = internalMap.put(maskedKey, maskedValue);
//         return unmaskNullValue(prev);
//     }

    /* -----------------------------------------------------------
     *  The remaining methods of ConcurrentMap are not needed for the
     *  current tests; they are delegated to the internal map where
     *  appropriate, or throw {@code UnsupportedOperationException}
     *  if not implemented.
     * ----------------------------------------------------------- */
    @Override
    public int size() {
        return internalMap.size();
    }

    @Override
    public boolean isEmpty() {
        return internalMap.isEmpty();
    }

    @Override
    public boolean containsKey(Object k) {
        return internalMap.containsKey(maskNullKey(k));
    }

    @Override
    public boolean containsValue(Object v) {
        return internalMap.containsValue(maskNullValue(v));
    }

//     @Override
//     public V remove(Object key) {
//         Objects.requireNonNull(internalMap);
//         return unmaskNullValue(internalMap.remove(maskNullKey(key)));
//     }

//     @Override
//     public void putAll(java.util.Map<? extends K, ? extends V> m) {
//         for (java.util.Map.Entry<? extends K, ? extends V> e : m.entrySet()) {
//             put(e.getKey(), e.getValue());
//         }
//     }

    @Override
    public void clear() {
        internalMap.clear();
    }

//     @Override
//     public java.util.Set<K> keySet() {
//         java.util.Set<K> ks = new java.util.HashSet<>();
//         for (Object o : internalMap.keySet()) {
//             ks.add(unmaskNullKey(o));
//         }
//         return ks;
//     }

//     @Override
//     public java.util.Collection<V> values() {
//         java.util.Collection<V> vs = new java.util.ArrayList<>();
//         for (Object o : internalMap.values()) {
//             vs.add(unmaskNullValue(o));
//         }
//         return vs;
//     }

//     @Override
//     public java.util.Set<java.util.Map.Entry<K, V>> entrySet() {
//         java.util.Set<java.util.Map.Entry<K, V>> set = new java.util.HashSet<>();
//         for (java.util.Map.Entry<Object, Object> e : internalMap.entrySet()) {
//             K k = unmaskNullKey(e.getKey());
//             V v = unmaskNullValue(e.getValue());
//             set.add(new java.util.AbstractMap.SimpleEntry<>(k, v));
//         }
//         return set;
//     }
}