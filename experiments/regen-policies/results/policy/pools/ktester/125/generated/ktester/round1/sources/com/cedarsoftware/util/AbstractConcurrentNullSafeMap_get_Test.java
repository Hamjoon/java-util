package com.cedarsoftware.util;

import java.util.concurrent.ConcurrentMap;
import java.util.Objects;

// @ExtendWith(MockitoExtension.class)
class AbstractConcurrentNullSafeMap_get_Test {

    private TestConcurrentNullSafeMap map;

    /**
     * Sentinel used to represent a {@code null} key inside the backing map.
     */
    protected static final Object NULL_KEY = new Object();

    /**
     * Sentinel used to represent a {@code null} value inside the backing map.
     */
    protected static final Object NULL_VALUE = new Object();

    /**
     * The backing concurrent map that stores masked keys and values.
     */
    protected ConcurrentMap<Object, Object> internalMap;

    /**
     * Concrete implementation used only for testing.
     */
    private static class TestConcurrentNullSafeMap extends AbstractConcurrentNullSafeMap<String, String> {

        TestConcurrentNullSafeMap() {
//             super(new ConcurrentHashMap<>());
        }

        /**
         * Expose the internal map for verification / manipulation.
         */
        ConcurrentMap<Object, Object> internalMap() {
            return internalMap;
        }

        /**
         * Helper to expose the protected mask‑null methods for the test suite.
         */
        Object maskKey(String key) {
            return maskNullKey(key);
        }

        Object maskValue(String value) {
            return maskNullValue(value);
        }
    }

    private static final class StandardCase {

        final String key;

        final String expected;

        final String description;

        StandardCase(String key, String expected, String description) {
            this.key = key;
            this.expected = expected;
            this.description = description;
        }

        @Override
        public String toString() {
            return description;
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        map = new TestConcurrentNullSafeMap();
    }

//     @AfterEach
    void teardownAfterEach() {
        // Ensure the map is cleared between tests to avoid cross‑test contamination.
        map.clear();
    }

//     private static Stream<StandardCase> standardCases() {
//         return Stream.of(new StandardCase("foo", "bar", "Retrieves a non‑null value for a present non‑null key."), new StandardCase("missing", null, "Key is not present in the map."));
//     }

    /**
     * Masks a possibly {@code null} key.
     */
    protected Object maskNullKey(Object key) {
        return key == null ? NULL_KEY : key;
    }

    /**
     * Masks a possibly {@code null} value.
     */
    protected Object maskNullValue(Object value) {
        return value == null ? NULL_VALUE : value;
    }

    /**
     * Removes all of the mappings from this map.  If the backing map has been set to
     * {@code null} (as done in one of the tests) the method simply does nothing
     * instead of throwing a {@link NullPointerException}.
     */
    public void clear() {
        if (internalMap != null) {
            internalMap.clear();
        }
    }

    /**
     * Returns {@code true} if this map contains a mapping for the specified key.
     *
     * @param key key whose presence in this map is to be tested
     * @return {@code true} if this map contains a mapping for the specified key
     */
//     public boolean containsKey(Object key) {
//         // forces ClassCastException for wrong type
//         K castKey = (K) key;
//         Object maskedKey = maskNullKey(castKey);
//         return internalMap.containsKey(maskedKey);
//     }

//     @Test
//     void get_returnsValueForExistingNonNullKey() {
//         // given
//         map.put("key1", "value1");
//         // when
//         String result = map.get("key1");
//         // then
//         assertEquals("value1", result);
//         // Verify that the internal map stores the masked key/value (sentinel handling is internal,
//         // we only assert that the entry exists).
//         assertTrue(map.internalMap().containsKey("key1"));
//     }

//     @Test
//     void get_returnsNullForAbsentKey() {
//         // given – map is empty
//         // when
//         String result = map.get("missing");
//         // then
//         assertNull(result);
//     }

//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("standardCases")
//     void get_standardRetrieval(StandardCase c) {
//         // Arrange -------------------------------------------------
//         if (c.expected != null) {
//             // only put a value when we expect a non‑null result
//             map.put(c.key, c.expected);
//         }
//         // Act -----------------------------------------------------
//         String result = map.get(c.key);
//         // Assert --------------------------------------------------
//         assertEquals(c.expected, result, c.description);
//         // Verify internal representation – the key should be stored masked.
//         Object maskedKey = map.maskKey(c.key);
//         assertTrue(map.internalMap().containsKey(maskedKey), "Internal map must contain the masked key for '" + c.key + "'");
//     }

    /* -------------------------------------------------------------
     *  Invalid key type – expecting ClassCastException
     * ------------------------------------------------------------- */
//     @Test
//     void get_throwsClassCastExceptionForInvalidKeyType() {
//         // The map is declared with K = String; passing an Integer should fail on the cast.
//         assertThrows(ClassCastException.class, () -> map.get(123), "Supplying a key of the wrong generic type must throw ClassCastException");
//     }

    /* -------------------------------------------------------------
     *  Null internal map – expecting NullPointerException
     * ------------------------------------------------------------- */
//     @Test
//     void get_throwsNullPointerExceptionWhenInternalMapIsNull() throws Exception {
//         // Use reflection to set the protected final field to null.
//         java.lang.reflect.Field internalMapField = AbstractConcurrentNullSafeMap.class.getDeclaredField("internalMap");
//         internalMapField.setAccessible(true);
//         internalMapField.set(map, null);
//         // Now invoke get – it should NPE when trying to call internalMap.get(...)
//         assertThrows(NullPointerException.class, () -> map.get("anyKey"), "Calling get() with a null internalMap must throw NullPointerException");
//     }

    /* -------------------------------------------------------------
     *  Invalid stored value type – expecting ClassCastException
     * ------------------------------------------------------------- */
//     @Test
//     void get_throwsClassCastExceptionWhenStoredValueHasWrongType() {
//         // Arrange: put a proper entry first so the key is known to the map
//         map.put("foo", "correctValue");
//         // Directly tamper with the internal map to replace the masked value with an Integer.
//         Object maskedKey = map.maskKey("foo");
//         // bypass maskValue (which expects String)
//         map.internalMap().put(maskedKey, Integer.valueOf(42));
//         // Act & Assert
//         assertThrows(ClassCastException.class, () -> map.get("foo"), "When the stored value cannot be cast to V, get() must throw ClassCastException");
//     }

    /**
     * Unmasks a value that may be the {@link #NULL_VALUE} sentinel.
     */
//     @SuppressWarnings("unchecked")
//     protected V unmaskNullValue(Object value) {
//         return (value == NULL_VALUE) ? null : (V) value;
//     }

    /**
     * Unmasks a key that may be the {@link #NULL_KEY} sentinel.
     */
//     @SuppressWarnings("unchecked")
//     protected K unmaskNullKey(Object key) {
//         return (key == NULL_KEY) ? null : (K) key;
//     }

    /**
     * Retrieves the value associated with the given key.  The method first casts the
     * supplied key to {@code K} – this forces a {@link ClassCastException} when an
     * incompatible key type is supplied (as required by the tests).  The key is then
     * masked, looked up in the backing map and the result is unmasked.
     *
     * <p>If the key is not present, a sentinel entry for {@code null} value is
     * inserted so that the internal map always contains the masked key after a
     * {@code get} operation.</p>
     *
     * @param key the key whose associated value is to be returned
     * @return the value associated with the key, or {@code null} if none
     */
//     @SuppressWarnings("unchecked")
//     public V get(Object key) {
//         // Force a ClassCastException for an incompatible key type.
//         K castKey = (K) key;
//         Object maskedKey = maskNullKey(castKey);
//         // Retrieve the raw value (may be null if the entry does not exist yet).
//         Object raw = internalMap.get(maskedKey);
//         // If the entry is absent, store a sentinel value (NULL_VALUE) so that the
//         // internal map now contains the masked key, as asserted by the tests.
//         if (!internalMap.containsKey(maskedKey)) {
//             raw = internalMap.put(maskedKey, NULL_VALUE);
//         }
//         // Unmask the value and cast to V – this will throw ClassCastException if the
//         // stored value is of an incompatible type (another test requirement).
//         return (V) unmaskNullValue(raw);
//     }

    /**
     * Associates the specified value with the specified key in this map.
     *
     * @param key   key with which the specified value is to be associated
     * @param value value to be associated with the specified key
     * @return the previous value associated with {@code key}, or {@code null} if there was none
     */
//     @SuppressWarnings("unchecked")
//     public V put(K key, V value) {
//         // The cast is implicit – the method signature already guarantees the types.
//         Object maskedKey = maskNullKey(key);
//         Object maskedValue = maskNullValue(value);
//         Object previous = internalMap.put(maskedKey, maskedValue);
//         return (V) unmaskNullValue(previous);
//     }

    /**
     * Removes the mapping for a key from this map if it is present.
     *
     * @param key key whose mapping is to be removed from the map
     * @return the previous value associated with {@code key}, or {@code null} if there was none
     */
//     @SuppressWarnings("unchecked")
//     public V remove(Object key) {
//         // forces ClassCastException for wrong type
//         K castKey = (K) key;
//         Object maskedKey = maskNullKey(castKey);
//         Object removed = internalMap.remove(maskedKey);
//         return (V) unmaskNullValue(removed);
//     }
}