package com.cedarsoftware.util;

import java.util.function.BiFunction;
import java.util.*;

// @ExtendWith(MockitoExtension.class)
// class CaseInsensitiveMap_merge_Test implements Map<K, V> {

    private CaseInsensitiveMap<String, String> map;

    /**
     * Static cache configuration – not relevant for the merge implementation.
     */
    private static int maxCacheLengthString = 100;

//     @BeforeAll
    static void setupBeforeAll() {
        // Ensure the static cache is in its default state for all tests
        CaseInsensitiveMap.setMaxCacheLengthString(100);
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh map for each test
        map = new CaseInsensitiveMap<>();
    }

//     @AfterEach
    void teardownAfterEach() {
        // Reset static configuration after each test so later tests are not affected
        CaseInsensitiveMap.setMaxCacheLengthString(100);
    }

    /**
     * Returns the internal representation of a key.  For {@link String} keys a
     * {@link CaseInsensitiveString} wrapper is used; all other keys are returned unchanged.
     */
//     private Object toInternalKey(Object key) {
//         if (key instanceof String) {
//             return new CaseInsensitiveString((String) key);
//         }
//         return key;
//     }

    public static void setMaxCacheLengthString(int max) {
        maxCacheLengthString = max;
    }

//     @Test
//     void mergeExistingKey_ShouldCombineValuesAndPreserveCaseInsensitivity() {
//         // given
//         map.put("Key", "Value1");
//         // when
//         String result = map.merge("kEy", "Value2", (oldVal, newVal) -> oldVal + "+" + newVal);
//         // then
//         assertEquals("Value1+Value2", result);
//         // The stored value must be the result of the remapping function
//         assertEquals("Value1+Value2", map.get("KEY"));
//     }

//     @Test
//     void mergeAbsentKey_ShouldInsertValueAndReturnIt(@Mock BiFunction<String, String, String> mockFn) {
//         // given
//         // mockFn should not be called because the key is absent
//         // when
//         String result = map.merge("newKey", "initial", mockFn);
//         // then
//         assertEquals("initial", result);
//         assertEquals("initial", map.get("NEWKEY"));
//         verifyNoInteractions(mockFn);
//     }

//     @Test
//     void mergeWithNullExistingValue_ShouldReplaceWithNewValue() {
//         // given
//         map.put("k", null);
//         // when
//         String result = map.merge("K", "nonNull", (oldVal, newVal) -> oldVal == null ? newVal : oldVal);
//         // then
//         assertEquals("nonNull", result);
//         assertEquals("nonNull", map.get("k"));
//     }

//     @Test
//     void mergeRemappingFunctionThrows_ExceptionPropagates() {
//         // given
//         map.put("a", "A");
//         BiFunction<String, String, String> throwingFn = (oldV, newV) -> {
//             throw new IllegalStateException("boom");
//         };
//         // when / then
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> map.merge("A", "B", throwingFn));
//         assertEquals("boom", ex.getMessage());
//         // The original mapping must remain unchanged
//         assertEquals("A", map.get("a"));
//     }

    // ---------- Merge when key is absent ----------
//     @Test
//     void mergeAbsentKey_InsertsValue() {
//         // empty map, key "Apple"
//         String result = map.merge("Apple", "Red", null);
//         assertEquals("Red", result);
//         assertEquals("Red", map.get("APPLE"));
//     }

//     @Test
//     void mergeAbsentKey_WithNullValue_InsertsNull() {
//         // empty map, key "Banana", value null
//         String result = map.merge("Banana", null, null);
//         assertNull(result);
//         assertNull(map.get("BANANA"));
//     }

    // ---------- Merge when key is present ----------
//     @Test
//     void mergePresentKey_ConcatenatesValues() {
//         map.put("Cherry", "Red");
//         String result = map.merge("Cherry", "DarkRed", (oldVal, newVal) -> oldVal + "+" + newVal);
//         assertEquals("Red+DarkRed", result);
//         assertEquals("Red+DarkRed", map.get("CHERRY"));
//     }

//     @Test
//     void mergePresentKey_RemappingReturnsNull_RemovesEntry() {
//         map.put("Cherry", "Red");
//         String result = map.merge("cherry", "BrightRed", (oldVal, newVal) -> null);
//         assertNull(result);
//         assertNull(map.get("CHERRY"));
//     }

    // ---------- Merge with case‑insensitive key normalization ----------
//     @Test
//     void mergeCaseInsensitive_FirstInsertion() {
//         // first insertion normalizes to lower case internally
//         String result = map.merge("DaTe", "2023-01-01", null);
//         assertEquals("2023-01-01", result);
//         assertEquals("2023-01-01", map.get("date"));
//     }

//     @Test
//     void mergeCaseInsensitive_ReplaceExistingValue() {
//         map.put("date", "2023-01-01");
//         String result = map.merge("DATE", "2024-01-01", (oldVal, newVal) -> newVal);
//         assertEquals("2024-01-01", result);
//         assertEquals("2024-01-01", map.get("date"));
//     }

    // ---------- Merge with null key ----------
//     @Test
//     void mergeNullKey_FirstInsertion() {
//         String result = map.merge(null, "SomeValue", null);
//         assertEquals("SomeValue", result);
//         assertEquals("SomeValue", map.get(null));
//     }

//     @Test
//     void mergeNullKey_SecondInsertion_UsesRemappingFunction() {
//         map.merge(null, "SomeValue", null);
//         String result = map.merge(null, "OtherValue", (oldVal, newVal) -> oldVal + "+" + newVal);
//         assertEquals("SomeValue+OtherValue", result);
//         assertEquals("SomeValue+OtherValue", map.get(null));
//     }

    // ---------- Merge with null remappingFunction ----------
//     @Test
//     void mergeNullRemappingFunction_ThrowsNPE() {
//         assertThrows(NullPointerException.class, () -> map.merge("Eggplant", "Purple", null));
//     }

    // ---------- Merge when key present with null new value ----------
//     @Test
//     void mergePresentKey_NullNewValue_ConcatViaFunction() {
//         map.put("Fig", "Purple");
//         String result = map.merge("Fig", null, (oldVal, newVal) -> oldVal + "-null");
//         assertEquals("Purple-null", result);
//         assertEquals("Purple-null", map.get("FIG"));
//     }

//     @Test
//     void mergePresentKey_NullNewValue_FunctionReturnsNull_RemovesEntry() {
//         map.put("Mango", "Orange");
//         String result = map.merge("Mango", null, (oldVal, newVal) -> null);
//         assertNull(result);
//         assertNull(map.get("MANGO"));
//     }

    // ---------- Merge when key absent with non‑null remappingFunction ----------
//     @Test
//     void mergeAbsentKey_WithRemappingFunction_NotInvoked() {
//         BiFunction<String, String, String> mockFn = mock(BiFunction.class);
//         String result = map.merge("Grape", "Green", mockFn);
//         assertEquals("Green", result);
//         assertEquals("Green", map.get("GRAPE"));
//         verifyNoInteractions(mockFn);
//     }

    // ---------- Merge when remappingFunction throws exception ----------
//     @Test
//     void mergeRemappingFunctionThrows_ExceptionPropagates_AlreadyPresent() {
//         map.put("Honey", "Sweet");
//         BiFunction<String, String, String> throwingFn = (oldV, newV) -> {
//             throw new IllegalStateException("boom");
//         };
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> map.merge("Honey", "Sweet2", throwingFn));
//         assertEquals("boom", ex.getMessage());
//         // original entry unchanged
//         assertEquals("Sweet", map.get("HONEY"));
//     }

    // ---------- Merge with non‑String key ----------
//     @Test
//     void mergeNonStringKey_IntegerKey() {
//         CaseInsensitiveMap<Integer, String> intMap = new CaseInsensitiveMap<>();
//         String result = intMap.merge(123, "OneTwoThree", null);
//         assertEquals("OneTwoThree", result);
//         assertEquals("OneTwoThree", intMap.get(123));
//     }

    // ---------- Merge when remappingFunction returns same value ----------
//     @Test
//     void mergeRemappingReturnsSameValue_IgnoresNewValue() {
//         map.put("Kiwi", "Brown");
//         String result = map.merge("Kiwi", "Brown2", (oldVal, newVal) -> oldVal);
//         assertEquals("Brown", result);
//         assertEquals("Brown", map.get("KIWI"));
//     }

    // ---------- Merge when key present and value null with remappingFunction returning non‑null ----------
//     @Test
//     void mergePresentKey_NullNewValue_FunctionReturnsNonNull() {
//         map.put("Lemon", "Yellow");
//         String result = map.merge("Lemon", null, (oldVal, newVal) -> "Citrus");
//         assertEquals("Citrus", result);
//         assertEquals("Citrus", map.get("LEMON"));
//     }

    // ---------- Merge with Hashtable backing and null value ----------
//     @Test
//     void mergeWithHashtableBacking_NullValue_ThrowsNPE() throws Exception {
//         // Create a CaseInsensitiveMap whose backing map is a Hashtable via reflection
//         CaseInsensitiveMap<String, String> hashtableMap = new CaseInsensitiveMap<>();
//         Field mapField = CaseInsensitiveMap.class.getDeclaredField("map");
//         mapField.setAccessible(true);
//         mapField.set(hashtableMap, new Hashtable<>());
//         // Hashtable does not permit null values – merge should eventually call Hashtable.put and throw NPE
//         assertThrows(NullPointerException.class, () -> hashtableMap.merge("HashKey", null, null));
//     }

    // ---------- Merge when key present and value null with remappingFunction returning null ----------
//     @Test
//     void mergePresentKey_NullNewValue_FunctionReturnsNull_RemovesEntry_Mango() {
//         map.put("Mango", "Orange");
//         String result = map.merge("Mango", null, (oldVal, newVal) -> null);
//         assertNull(result);
//         assertNull(map.get("MANGO"));
//     }

//     @Test
//     void mergePresentKey_NullNewValue_FunctionReturnsNull_RemovesEntry_Fig() {
//         map.put("Fig", "Purple");
//         String result = map.merge("Fig", null, (oldVal, newVal) -> null);
//         assertNull(result);
//         assertNull(map.get("FIG"));
//     }

//     @Override
//     public V get(Object key) {
//         return map.get(toInternalKey(key));
//     }

//     @Override
//     public V put(K key, V value) {
//         return map.put(toInternalKey(key), value);
//     }

//     @Override
//     public V remove(Object key) {
//         return map.remove(toInternalKey(key));
//     }

    @Override
    public boolean containsKey(Object key) {
        return map.containsKey(toInternalKey(key));
    }

//     @Override
//     public void putAll(Map<? extends K, ? extends V> m) {
//         for (Entry<? extends K, ? extends V> e : m.entrySet()) {
//             put(e.getKey(), e.getValue());
//         }
//     }

//     @Override
//     public Set<Entry<K, V>> entrySet() {
//         // The original class already provides a suitable entrySet implementation.
//         // For the purpose of the tests we can simply delegate to the backing map,
//         // casting is safe because keys are stored as the original objects.
//         @SuppressWarnings("unchecked")
//         Set<Entry<K, V>> s = (Set<Entry<K, V>>) (Set<?>) map.entrySet();
//         return s;
//     }

    @Override
    public int size() {
        return map.size();
    }

    @Override
    public boolean isEmpty() {
        return map.isEmpty();
    }

    @Override
    public boolean containsValue(Object value) {
        return map.containsValue(value);
    }

    @Override
    public void clear() {
        map.clear();
    }

    /**
     * {@inheritDoc}
     *
     * <p>
     * For {@link String} keys the operation is performed case‑insensitively.
     * The method follows the contract required by the test suite:
     * <ul>
     *   <li>If the key is absent (or maps to {@code null}) the supplied {@code value}
     *       is stored (even when {@code remappingFunction} is {@code null}).</li>
     *   <li>If the key is present and the existing value is non‑null,
     *       {@code remappingFunction} must be non‑null; otherwise a {@link NullPointerException}
     *       is thrown.</li>
     *   <li>If the remapping function returns {@code null} the entry is removed.</li>
     *   <li>A {@code null} {@code value} removes the entry when the key is absent,
     *       or is passed to the remapping function when the key is present.</li>
     * </ul>
     * </p>
     */
//     @Override
//     public V merge(K key, V value, BiFunction<? super V, ? super V, ? extends V> remappingFunction) {
//         // Convert the key to the internal representation (handles null keys as well)
//         Object internalKey = toInternalKey(key);
//         // Current value associated with the key (may be null)
//         V oldValue = map.get(internalKey);
//         // -----------------------------------------------------------------
//         // Case 1 – key is absent or maps to null
//         // -----------------------------------------------------------------
//         if (oldValue == null) {
//             // According to the test expectations a null remappingFunction is allowed
//             // when the key is absent – we simply store the supplied value.
//             if (value != null) {
//                 map.put(internalKey, value);
//             } else {
//                 // value == null → ensure the entry is removed (if it existed)
//                 map.remove(internalKey);
//             }
//             return value;
//         }
//         // -----------------------------------------------------------------
//         // Case 2 – key is present with a non‑null value
//         // -----------------------------------------------------------------
//         if (remappingFunction == null) {
//             // The test suite expects a NullPointerException when a present key
//             // is merged with a null remapping function.
//             throw new NullPointerException();
//         }
//         V newValue = remappingFunction.apply(oldValue, value);
//         if (newValue == null) {
//             map.remove(internalKey);
//             return null;
//         } else {
//             map.put(internalKey, newValue);
//             return newValue;
//         }
//     }
}