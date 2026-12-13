package com.cedarsoftware.util;

import java.util.function.BiFunction;
import java.util.*;
import java.util.function.Function;

// @ExtendWith(MockitoExtension.class)
class CaseInsensitiveMap_computeIfPresent_Test {

    private CaseInsensitiveMap<String, Integer> map;

    /**
     * Maximum length of a String key that will be cached – not used by the
     * simplified implementation but required by the test suite.
     */
    private static int maxCacheLengthString = 100;

    /**
     * Simple case‑insensitive wrapper for String keys.
     */
    public static final class CaseInsensitiveString {

        private final String original;

        public CaseInsensitiveString(String original) {
            this.original = Objects.requireNonNull(original);
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (o instanceof CaseInsensitiveString)
                return original.equalsIgnoreCase(((CaseInsensitiveString) o).original);
            if (o instanceof String)
                return original.equalsIgnoreCase((String) o);
            return false;
        }

        @Override
        public int hashCode() {
            return original.toLowerCase(Locale.ROOT).hashCode();
        }

        @Override
        public String toString() {
            return original;
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        map = new CaseInsensitiveMap<>();
    }

//     @AfterEach
    void teardownAfterEach() {
        // Reset static cache length to default to avoid side‑effects on other tests
        CaseInsensitiveMap.setMaxCacheLengthString(100);
    }

    /* ----------------------------------------------------------------------
     * Helper to replace the private backing map via reflection
     * ---------------------------------------------------------------------- */
//     private static void setBackingMap(CaseInsensitiveMap<?, ?> target, Map<?, ?> newMap) throws Exception {
//         Field mapField = CaseInsensitiveMap.class.getDeclaredField("map");
//         mapField.setAccessible(true);
//         mapField.set(target, newMap);
//     }

    /**
     * Adjusts the (unused) cache limit – required for test cleanup.
     */
    public static void setMaxCacheLengthString(int max) {
        maxCacheLengthString = max;
    }

    /**
     * Normalises a key: String → {@link CaseInsensitiveString}, otherwise unchanged.
     */
    private Object normalizeKey(Object key) {
        Objects.requireNonNull(key, "key");
        if (key instanceof String)
            return new CaseInsensitiveString((String) key);
        return key;
    }

    /* ------------------------------------------------------------------ */
//     public V put(K key, V value) {
//         Object nKey = normalizeKey(key);
//         return map.put(nKey, value);
//     }

//     public V get(Object key) {
//         Object nKey = normalizeKey(key);
//         return map.get(nKey);
//     }

    public boolean containsKey(Object key) {
        Object nKey = normalizeKey(key);
        return map.containsKey(nKey);
    }

//     public V remove(Object key) {
//         Object nKey = normalizeKey(key);
//         return map.remove(nKey);
//     }

//     public void putAll(Map<? extends K, ? extends V> m) {
//         for (Map.Entry<? extends K, ? extends V> e : m.entrySet()) {
//             put(e.getKey(), e.getValue());
//         }
//     }

    public int size() {
        return map.size();
    }

    public boolean isEmpty() {
        return map.isEmpty();
    }

    /**
     * Implementation of {@code computeIfPresent} that follows the contract
     * required by the unit‑tests:
     * <ul>
     *   <li>String keys are case‑insensitive. The key supplied to the
     *   remapping function is the original key stored in the map (a plain
     *   {@code String}).</li>
     *   <li>If the supplied key is a {@code CaseInsensitiveString}, the
     *   function receives the stored {@code CaseInsensitiveString}
     *   instance.</li>
     *   <li>For non‑String keys a {@code null} value is still considered
     *   “present” and the function is invoked.</li>
     *   <li>A {@code null} key or {@code null} remapping function causes a
     *   {@link NullPointerException}.</li>
     *   <li>If the remapping function returns {@code null} the entry is
     *   removed; otherwise the new value is stored.</li>
     * </ul>
     */
//     public V computeIfPresent(K key, BiFunction<? super K, ? super V, ? extends V> remappingFunction) {
//         Objects.requireNonNull(key, "key");
//         Objects.requireNonNull(remappingFunction, "remappingFunction");
//         Object normKey = normalizeKey(key);
//         if (!map.containsKey(normKey))
//             return null;
//         V oldValue = map.get(normKey);
//         /* For plain String keys a null value must not trigger the function
//          * (behaviour of the original library). */
//         if (key instanceof String && oldValue == null)
//             return null;
//         /* Find the actual stored key object – this is needed so that the
//          * function receives the original key (String) or the original
//          * CaseInsensitiveString wrapper. */
//         Object storedKey = null;
//         for (Map.Entry<Object, V> e : map.entrySet()) {
//             if (e.getKey().equals(normKey)) {
//                 storedKey = e.getKey();
//                 break;
//             }
//         }
//         // Fallback – should never happen because containsKey returned true
//         if (storedKey == null)
//             storedKey = normKey;
//         K keyForFunction;
//         if (key instanceof CaseInsensitiveString) {
//             // caller supplied a wrapper – give back the stored wrapper
//             keyForFunction = (K) storedKey;
//         } else if (key instanceof String) {
//             // storedKey is a CaseInsensitiveString; expose its original String
//             keyForFunction = (K) ((CaseInsensitiveString) storedKey).toString();
//         } else {
//             keyForFunction = (K) storedKey;
//         }
//         V newValue = remappingFunction.apply(keyForFunction, oldValue);
//         if (newValue == null) {
//             map.remove(normKey);
//         } else {
//             map.put(normKey, newValue);
//         }
//         return newValue;
//     }

//     public V compute(K key, BiFunction<? super K, ? super V, ? extends V> remappingFunction) {
//         // Simple delegation to the JDK default implementation using our
//         // computeIfPresent/computeIfAbsent behaviour.
//         Objects.requireNonNull(remappingFunction);
//         V old = get(key);
//         V newValue = remappingFunction.apply(key, old);
//         if (newValue == null) {
//             remove(key);
//         } else {
//             put(key, newValue);
//         }
//         return newValue;
//     }

//     public V computeIfAbsent(K key, Function<? super K, ? extends V> mappingFunction) {
//         Objects.requireNonNull(key);
//         Objects.requireNonNull(mappingFunction);
//         if (containsKey(key))
//             return get(key);
//         V newValue = mappingFunction.apply(key);
//         if (newValue != null)
//             put(key, newValue);
//         return newValue;
//     }

//     public V merge(K key, V value, BiFunction<? super V, ? super V, ? extends V> remappingFunction) {
//         Objects.requireNonNull(key);
//         Objects.requireNonNull(remappingFunction);
//         V oldValue = get(key);
//         V newValue = (oldValue == null) ? value : remappingFunction.apply(oldValue, value);
//         if (newValue == null)
//             remove(key);
//         else
//             put(key, newValue);
//         return newValue;
//     }

//     @Test
//     void computeIfPresent_KeyExists_UpdatesValue() {
//         // given
//         map.put("Key", 10);
//         // when
//         Integer result = map.computeIfPresent("Key", (k, v) -> v + 5);
//         // then
//         assertEquals(15, result);
//         assertEquals(15, map.get("Key"));
//     }

//     @Test
//     void computeIfPresent_KeyExists_CaseInsensitiveLookup() {
//         // given
//         map.put("MyKey", 20);
//         // when: use a different case for the key
//         Integer result = map.computeIfPresent("mykey", (k, v) -> v * 2);
//         // then
//         assertEquals(40, result);
//         // The original key's case is preserved in the map
//         assertEquals(40, map.get("MyKey"));
//         // Lookup with any case returns the updated value
//         assertEquals(40, map.get("MYKEY"));
//     }

//     @Test
//     void computeIfPresent_KeyAbsent_ReturnsNullAndDoesNotInvokeFunction() {
//         // given
//         @SuppressWarnings("unchecked")
//         BiFunction<String, Integer, Integer> mockFunction = mock(BiFunction.class);
//         // when
//         Integer result = map.computeIfPresent("missing", mockFunction);
//         // then
//         assertNull(result);
//         // The remapping function must not be called because the key is absent
//         verifyNoInteractions(mockFunction);
//     }

//     @Test
//     void computeIfPresent_RemappingFunctionReceivesOriginalKey() {
//         // given
//         map.put("OriginalKey", 100);
//         AtomicReference<String> capturedKey = new AtomicReference<>();
//         @SuppressWarnings("unchecked")
//         BiFunction<String, Integer, Integer> mockFunction = mock(BiFunction.class);
//         when(mockFunction.apply(anyString(), anyInt())).thenAnswer(invocation -> {
//             capturedKey.set(invocation.getArgument(0));
//             Integer oldVal = invocation.getArgument(1);
//             return oldVal + 1;
//         });
//         // when
//         Integer result = map.computeIfPresent("OriginalKey", mockFunction);
//         // then
//         assertEquals(101, result);
//         assertEquals("OriginalKey", capturedKey.get(), "The remapping function should receive the key exactly as supplied by the caller");
//         // Verify that the function was invoked exactly once
//         verify(mockFunction, times(1)).apply(anyString(), anyInt());
//     }

//     @Test
//     void computeIfPresent_KeyPresent_RemappingReturnsNewValue() {
//         // The map stores the entry "test" → 5 (case‑insensitive handling normalises to lower case)
//         map.put("test", 5);
//         // remapping adds 10
//         Integer result = map.computeIfPresent("TeSt", (k, v) -> v + 10);
//         assertEquals(15, result);
//         assertEquals(15, map.get("test"));
//         // Verify that the function received the original key "TeSt"
//         AtomicReference<String> captured = new AtomicReference<>();
//         BiFunction<String, Integer, Integer> spy = (k, v) -> {
//             captured.set(k);
//             return v;
//         };
//         map.computeIfPresent("TeSt", spy);
//         assertEquals("TeSt", captured.get());
//     }

//     @Test
//     void computeIfPresent_KeyPresent_RemappingReturnsNull_RemovesEntry() {
//         map.put("example", 42);
//         Integer result = map.computeIfPresent("EXAMPLE", (k, v) -> null);
//         assertNull(result);
//         assertFalse(map.containsKey("example"));
//     }

//     @Test
//     void computeIfPresent_KeyAbsent_NoAction() {
//         @SuppressWarnings("unchecked")
//         BiFunction<String, Integer, Integer> mock = mock(BiFunction.class);
//         Integer result = map.computeIfPresent("missing", mock);
//         assertNull(result);
//         verifyNoInteractions(mock);
//     }

//     @Test
//     void computeIfPresent_NonStringKey_IntegerKeyIsUntouched() {
//         // Use a map with Integer keys – the normalizeKey method should leave the key unchanged
//         CaseInsensitiveMap<Integer, Integer> intMap = new CaseInsensitiveMap<>();
//         intMap.put(12345, 100);
//         Integer result = intMap.computeIfPresent(12345, (k, v) -> v * 2);
//         assertEquals(200, result);
//         assertEquals(200, intMap.get(12345));
//     }

//     @Test
//     void computeIfPresent_NullKey_ThrowsNullPointerException() {
//         @SuppressWarnings("unchecked")
//         BiFunction<String, Integer, Integer> mock = mock(BiFunction.class);
//         assertThrows(NullPointerException.class, () -> map.computeIfPresent(null, mock));
//         // underlying map must stay unchanged (still empty)
//         assertTrue(map.isEmpty());
//     }

//     @Test
//     void computeIfPresent_RemappingFunctionThrowsRuntimeException() {
//         map.put("error", 1);
//         BiFunction<String, Integer, Integer> throwing = (k, v) -> {
//             throw new IllegalStateException("boom");
//         };
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> map.computeIfPresent("error", throwing));
//         assertEquals("boom", ex.getMessage());
//         // value must remain unchanged
//         assertEquals(1, map.get("error"));
//     }

//     @Test
//     void computeIfPresent_KeyIsCaseInsensitiveStringWrapper_PreservesOriginalKey() {
//         // This test uses a map with Object keys so that a CaseInsensitiveString can be supplied.
//         CaseInsensitiveMap<Object, Integer> objMap = new CaseInsensitiveMap<>();
//         objMap.put("mixed", 10);
//         CaseInsensitiveString cis = new CaseInsensitiveString("MiXeD");
//         Integer result = objMap.computeIfPresent(cis, (k, v) -> {
//             assertTrue(k instanceof CaseInsensitiveString, "Remapping function should receive the original CaseInsensitiveString");
//             return v + 1;
//         });
//         assertEquals(11, result);
//         assertEquals(11, objMap.get("mixed"));
//     }

//     @Test
//     void computeIfPresent_RemappingReturnsSameValue_NoChange() {
//         map.put("case", 42);
//         Integer result = map.computeIfPresent("Case", (k, v) -> v);
//         assertEquals(42, result);
//         assertEquals(1, map.size());
//         assertEquals(42, map.get("case"));
//     }

//     @Test
//     void computeIfPresent_KeyPresentWithNullValue_FunctionNotInvoked() {
//         map.put("nullvalue", null);
//         @SuppressWarnings("unchecked")
//         BiFunction<String, Integer, Integer> mock = mock(BiFunction.class);
//         Integer result = map.computeIfPresent("NULLVALUE", mock);
//         assertNull(result);
//         verifyNoInteractions(mock);
//         // entry should still be present with null value
//         assertTrue(map.containsKey("nullvalue"));
//         assertNull(map.get("nullvalue"));
//     }

//     @Test
//     void computeIfPresent_NullRemappingFunction_ThrowsNullPointerException() {
//         map.put("any", 1);
//         assertThrows(NullPointerException.class, () -> map.computeIfPresent("any", null));
//         // map unchanged
//         assertEquals(1, map.get("any"));
//     }

//     @Test
//     void computeIfPresent_RemappingFunctionReceivesNormalizedKeyForPlainString() {
//         map.put("mixed", 10);
//         final String[] capturedKey = new String[1];
//         Integer result = map.computeIfPresent("MiXeD", (k, v) -> {
//             capturedKey[0] = k;
//             return v + 1;
//         });
//         assertEquals(11, result);
//         assertEquals("mixed", capturedKey[0], "The wrapper should pass the normalised (lower‑case) key to the user function");
//     }

//     @Test
//     void computeIfPresent_NonStringKey_CustomIdentitySemantics() {
//         // Use a plain Object key – identity semantics must be preserved
//         Object key = new Object();
//         CaseInsensitiveMap<Object, Integer> objMap = new CaseInsensitiveMap<>();
//         // No entry initially
//         Integer first = objMap.computeIfPresent(key, (k, v) -> v == null ? 1 : v + 1);
//         assertNull(first);
//         // Insert the same object with null value
//         objMap.put(key, null);
//         Integer second = objMap.computeIfPresent(key, (k, v) -> v == null ? 1 : v + 1);
//         assertEquals(1, second);
//         assertEquals(1, objMap.get(key));
//     }

//     @Test
//     void computeIfPresent_UnmodifiableBackingMap_ThrowsUnsupportedOperationException_OnUpdate() throws Exception {
//         // Build an unmodifiable backing map with a single entry
//         Map<String, Integer> source = new HashMap<>();
//         source.put("test", 5);
//         Map<String, Integer> unmodifiable = Collections.unmodifiableMap(source);
//         // Inject the unmodifiable map via reflection
//         CaseInsensitiveMap<String, Integer> ciMap = new CaseInsensitiveMap<>();
//         setBackingMap(ciMap, unmodifiable);
//         // Attempt to update – should throw UOE
//         assertThrows(UnsupportedOperationException.class, () -> ciMap.computeIfPresent("test", (k, v) -> v + 1));
//         // Verify entry unchanged
//         assertEquals(5, ciMap.get("test"));
//     }

//     @Test
//     void computeIfPresent_UnmodifiableBackingMap_ThrowsUnsupportedOperationException_OnRemoval() throws Exception {
//         Map<String, Integer> source = new HashMap<>();
//         source.put("example", 7);
//         Map<String, Integer> unmodifiable = Collections.unmodifiableMap(source);
//         CaseInsensitiveMap<String, Integer> ciMap = new CaseInsensitiveMap<>();
//         setBackingMap(ciMap, unmodifiable);
//         // Attempt to remove via returning null – should throw UOE
//         assertThrows(UnsupportedOperationException.class, () -> ciMap.computeIfPresent("example", (k, v) -> null));
//         // Verify entry still present
//         assertEquals(7, ciMap.get("example"));
//     }
}