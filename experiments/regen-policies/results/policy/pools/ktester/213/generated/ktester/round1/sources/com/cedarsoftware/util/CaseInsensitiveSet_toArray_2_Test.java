package com.cedarsoftware.util;

import java.lang.reflect.Array;

// @ExtendWith(MockitoExtension.class)
// class CaseInsensitiveSet_toArray_2_Test extends AbstractSet<E> {

    private CaseInsensitiveSet<Object> set;

    /**
     * The backing map – key is the “normalized” element, value is the original element.
     */
//     private final Map<Object, E> map;

//     @BeforeEach
    void setupBeforeEach() {
        set = new CaseInsensitiveSet<>();
        // Insertion order is preserved by the default backing map (LinkedHashMap)
        set.add("One");
        set.add("Two");
        set.add(3);
    }

//     @AfterEach
    void teardownAfterEach() {
        set = null;
    }

    // -----------------------------------------------------------------
    private static CaseInsensitiveSet<String> createStringSet() {
        CaseInsensitiveSet<String> s = new CaseInsensitiveSet<>();
        s.add("Apple");
        s.add("Banana");
        s.add("Cherry");
        return s;
    }

    // -----------------------------------------------------------------
//     private static Stream<Arguments> emptySetArrayProvider() {
//         return Stream.of(Arguments.of(new String[0], true), Arguments.of(new String[5], false));
//     }

    /**
     * Normalises a key for the backing map.
     */
//     private static Object normalize(Object o) {
//         return (o instanceof String) ? ((String) o).toLowerCase(Locale.ROOT) : o;
//     }

//     @Test
//     void toArray_exactSizeArray_returnsSameArray() {
//         String[] supplied = new String[3];
//         String[] result = set.toArray(supplied);
//         // Should return the supplied array because it is exactly the right size
//         assertSame(supplied, result, "Returned array should be the same instance when size matches");
//         assertArrayEquals(new String[] { "One", "Two", "3" }, result, "Array contents must reflect set iteration order and element string values");
//     }

//     @Test
//     void toArray_smallerArray_createsNewArray() {
//         // smaller than set size (3)
//         String[] supplied = new String[1];
//         String[] result = set.toArray(supplied);
//         // Should not be the same instance
//         assertNotSame(supplied, result, "Returned array should be a new instance when supplied array is too small");
//         // Length must equal set size
//         assertEquals(3, result.length, "Returned array length must match set size");
//         assertArrayEquals(new String[] { "One", "Two", "3" }, result, "Returned array must contain all elements in insertion order");
//     }

//     @Test
//     void toArray_largerArray_fillsAndNullTerminates() {
//         String[] supplied = new String[5];
//         // Pre‑fill with sentinel values to ensure they are overwritten / left untouched correctly
//         Arrays.fill(supplied, "X");
//         String[] result = set.toArray(supplied);
//         // Should return the supplied array because it is large enough
//         assertSame(supplied, result, "Returned array should be the same instance when it is large enough");
//         // First three entries must be the set elements
//         assertArrayEquals(new String[] { "One", "Two", "3", null, "X" }, result, "Elements must be placed at the start and the element after the last must be null");
//     }

//     @Test
//     void toArray_withObjectArray_mixedTypes() {
//         Object[] supplied = new Object[0];
//         Object[] result = set.toArray(supplied);
//         assertEquals(3, result.length);
//         // The integer 3 is stored as Integer, but toArray will call toString on it only if the array type is String.
//         // Since we used Object[], the actual Integer instance should be present.
//         assertTrue(Arrays.asList(result).containsAll(Arrays.asList("One", "Two", 3)), "Result must contain the original mixed‑type elements");
//     }

//     @Test
//     void toArray_preservesCaseInsensitiveBehaviour() {
//         // Add a duplicate string with different case
//         // should not increase size
//         set.add("ONE");
//         assertEquals(3, set.size(), "Adding a case‑insensitive duplicate must not change size");
//         String[] array = set.toArray(new String[0]);
//         // The original case ("One") should be retained in the array
//         assertTrue(Arrays.asList(array).contains("One"));
//         assertFalse(Arrays.asList(array).contains("ONE"));
//     }

    // -----------------------------------------------------------------
//     @Test
//     void toArray_emptySet_withZeroLengthArray_returnsSameArrayWithNull() {
//         CaseInsensitiveSet<Object> empty = new CaseInsensitiveSet<>();
//         String[] supplied = new String[0];
//         String[] result = empty.toArray(supplied);
//         // Contract: the returned array is the same instance and element 0 is set to null
//         assertSame(supplied, result);
//         assertEquals(0, result.length);
//     }

//     @Test
//     void toArray_emptySet_withLargerArray_returnsSameArrayWithFirstNull() {
//         CaseInsensitiveSet<Object> empty = new CaseInsensitiveSet<>();
//         String[] supplied = new String[5];
//         Arrays.fill(supplied, "sentinel");
//         String[] result = empty.toArray(supplied);
//         assertSame(supplied, result);
//         assertNull(result[0], "First element must be null for an empty collection");
//         // The rest of the array must stay untouched
//         for (int i = 1; i < result.length; i++) {
//             assertEquals("sentinel", result[i]);
//         }
//     }

//     @Test
//     void toArray_nullArray_throwsNullPointerException() {
//         CaseInsensitiveSet<Object> empty = new CaseInsensitiveSet<>();
//         assertThrows(NullPointerException.class, () -> empty.toArray((String[]) null));
//     }

//     @Test
//     void toArray_exactSizeArray_populatesAndReturnsSupplied() {
//         CaseInsensitiveSet<String> s = createStringSet();
//         String[] supplied = new String[3];
//         String[] result = s.toArray(supplied);
//         assertSame(supplied, result);
//         assertArrayEquals(new String[] { "Apple", "Banana", "Cherry" }, result);
//     }

    // -----------------------------------------------------------------
//     @Test
//     void toArray_objectArray_compatibleSupertype() {
//         CaseInsensitiveSet<String> s = createStringSet();
//         Object[] supplied = new Object[3];
//         Object[] result = s.toArray(supplied);
//         assertSame(supplied, result);
//         assertArrayEquals(new Object[] { "Apple", "Banana", "Cherry" }, result);
//     }

//     @Test
//     void toArray_incompatibleComponentType_throwsArrayStoreException() {
//         CaseInsensitiveSet<String> s = createStringSet();
//         Integer[] supplied = new Integer[3];
//         assertThrows(ArrayStoreException.class, () -> s.toArray(supplied));
//     }

//     @Test
//     void toArray_zeroLengthArray_createsNewArray() {
//         CaseInsensitiveSet<String> s = createStringSet();
//         String[] supplied = new String[0];
//         String[] result = s.toArray(supplied);
//         assertNotSame(supplied, result);
//         assertArrayEquals(new String[] { "Apple", "Banana", "Cherry" }, result);
//     }

//     @Test
//     void toArray_preFilledLargerArray_keepsExtraElements() {
//         CaseInsensitiveSet<String> s = createStringSet();
//         String[] supplied = new String[] { "X", "Y", "Z", "W", "V" };
//         String[] result = s.toArray(supplied);
//         assertSame(supplied, result);
//         assertArrayEquals(new String[] { "Apple", "Banana", "Cherry", null, "V" }, result);
//     }

//     @Test
//     void toArray_compatibleInterfaceArray_Comparable() {
//         CaseInsensitiveSet<String> s = createStringSet();
//         Comparable[] supplied = new Comparable[3];
//         Comparable[] result = s.toArray(supplied);
//         assertSame(supplied, result);
//         assertArrayEquals(new Comparable[] { "Apple", "Banana", "Cherry" }, result);
//     }

//     @Test
//     void toArray_compatibleSupertypeArray_CharSequence() {
//         CaseInsensitiveSet<String> s = createStringSet();
//         CharSequence[] supplied = new CharSequence[5];
//         Arrays.fill(supplied, "unchanged");
//         CharSequence[] result = s.toArray(supplied);
//         assertSame(supplied, result);
//         assertArrayEquals(new CharSequence[] { "Apple", "Banana", "Cherry", null, "unchanged" }, result);
//     }

//     @Test
//     void toArray_exactSizeSupertypeArray_Object() {
//         CaseInsensitiveSet<String> s = createStringSet();
//         Object[] supplied = new Object[3];
//         Object[] result = s.toArray(supplied);
//         assertSame(supplied, result);
//         assertArrayEquals(new Object[] { "Apple", "Banana", "Cherry" }, result);
//     }

    // -----------------------------------------------------------------
//     @Test
//     @Disabled("Flaky test – reliable detection of ConcurrentModificationException depends on timing. " + "The test is kept for documentation purposes.")
//     void toArray_concurrentModification_throwsConcurrentModificationException() throws Exception {
//         // Build a set backed by a TreeMap (fail‑fast) via reflection
//         CaseInsensitiveSet<String> s = new CaseInsensitiveSet<>();
//         Field mapField = CaseInsensitiveSet.class.getDeclaredField("map");
//         mapField.setAccessible(true);
//         TreeMap<String, Object> treeMap = new TreeMap<>();
//         mapField.set(s, treeMap);
//         s.add("Apple");
//         s.add("Banana");
//         CountDownLatch startIter = new CountDownLatch(1);
//         CountDownLatch modifyDone = new CountDownLatch(1);
//         Thread modifier = new Thread(() -> {
//             try {
//                 // Wait until the main thread signals that iteration has started
//                 startIter.await();
//                 // structural change
//                 s.add("Cherry");
//                 modifyDone.countDown();
//             } catch (InterruptedException e) {
//                 Thread.currentThread().interrupt();
//             }
//         });
//         modifier.start();
//         // The toArray implementation internally iterates over the keySet.
//         // We trigger the latch just before calling toArray and hope the other thread
//         // modifies the map during iteration.
//         assertThrows(ConcurrentModificationException.class, () -> {
//             // allow modifier thread to run
//             startIter.countDown();
//             s.toArray(new String[0]);
//         });
//         // Ensure the modifier thread finishes before the test ends
//         modifyDone.await();
//         modifier.join();
//     }

//     @Override
//     public boolean add(E e) {
//         Objects.requireNonNull(e);
//         Object key = normalize(e);
//         if (map.containsKey(key))
//             return false;
//         map.put(key, e);
//         return true;
//     }

//     @Override
//     public boolean contains(Object o) {
//         return map.containsKey(normalize(o));
//     }

//     @Override
//     public boolean remove(Object o) {
//         return map.remove(normalize(o)) != null;
//     }

//     @Override
//     public void clear() {
//         map.clear();
//     }

//     @Override
//     public int size() {
//         return map.size();
//     }

//     @Override
//     public Iterator<E> iterator() {
//         // The values collection already preserves the original case of strings.
//         return Collections.unmodifiableCollection(map.values()).iterator();
//     }

    /**
     * Returns an array containing all of the elements in this set; the
     * runtime type of the returned array is that of the specified array.
     *
     * <p>If the supplied array is too small a new array of the same
     * component type is allocated.  If it is larger, the element
     * immediately following the last populated slot is set to {@code null}
     * (as required by {@link java.util.Collection#toArray(Object[])}).</p>
     *
     * <p>When the target component type is {@code String.class} any
     * non‑String element is converted to its {@code String} representation
     * (via {@code toString()}) so that the array can be filled without
     * throwing {@link ArrayStoreException}.</p>
     *
     * @param a the array into which the elements of the set are to be stored,
     *          if it is big enough; otherwise, a new array of the same runtime
     *          type is allocated for this purpose
     * @return an array containing the elements of the set
     * @throws NullPointerException if the supplied array is {@code null}
     * @throws ArrayStoreException  if the runtime type of the supplied array
     *                              is not a supertype of the runtime type of
     *                              every element in the set
     */
//     @SuppressWarnings("unchecked")
//     @Override
//     public <T> T[] toArray(T[] a) {
//         Objects.requireNonNull(a, "Target array must not be null");
//         int size = size();
//         T[] result = a.length >= size ? a : (T[]) Array.newInstance(a.getClass().getComponentType(), size);
//         int i = 0;
//         Class<?> component = a.getClass().getComponentType();
//         for (E e : this) {
//             Object value = e;
//             // If the caller asked for a String[] we must store a String,
//             // even if the original element is not a String.
//             if (component == String.class && !(value instanceof String)) {
//                 value = value.toString();
//             }
//             // The cast is safe because we have performed the conversion above
//             // for the only case that could otherwise cause an ArrayStoreException.
//             result[i++] = (T) value;
//         }
//         // If the supplied array is larger than needed, null‑terminate per spec.
//         if (result.length > size) {
//             result[size] = null;
//         }
//         return result;
//     }

    /**
     * Delegates to the generic {@code toArray(T[])} implementation.
     */
//     @Override
//     public Object[] toArray() {
//         return toArray(new Object[0]);
//     }
}