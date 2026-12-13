package com.cedarsoftware.util;

import java.util.*;

// @ExtendWith(MockitoExtension.class)
// class CaseInsensitiveSet_toArray_Test implements Set<E> {

    private CaseInsensitiveSet<Object> set;

    /* default visibility for test‑access via reflection */
//     Map<Object, E> map;

//     @BeforeEach
    void setupBeforeEach() {
        // Fresh instance for each test to guarantee isolation
        set = new CaseInsensitiveSet<>();
    }

//     @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse
        set = null;
    }

    /**
     * Normalises a key for storage in the map.
     */
    private static Object normalize(Object o) {
        if (o instanceof String) {
            // case‑insensitive key – lower‑case using ROOT locale
            return ((String) o).toLowerCase(Locale.ROOT);
        }
        return o;
    }

//     @Test
//     void toArray_EmptySet_ReturnsEmptyArray() {
//         Object[] array = set.toArray();
//         assertNotNull(array, "Array should never be null");
//         assertEquals(0, array.length, "Empty set must produce an empty array");
//     }

//     @Test
//     void toArray_WithStringElements_PreservesInsertionOrderAndOriginalCase() {
//         // Add strings that differ only by case – the second add should be ignored
//         set.add("Hello");
//         set.add("World");
//         // duplicate, different case
//         set.add("HELLO");
//         Object[] array = set.toArray();
//         // Expected content: "Hello" (original case) and "World" in insertion order
//         Object[] expected = { "Hello", "World" };
//         assertArrayEquals(expected, array, "toArray should return elements in insertion order with original case preserved");
//     }

//     @Test
//     void toArray_WithMixedTypes_PreservesOrderAndHandlesNonStringElements() {
//         set.add("Apple");
//         set.add(42);
//         // duplicate string, should be ignored
//         set.add("apple");
//         set.add(3.14);
//         set.add("Banana");
//         Object[] array = set.toArray();
//         // Expected order: "Apple", 42, 3.14, "Banana"
//         Object[] expected = { "Apple", 42, 3.14, "Banana" };
//         assertEquals(expected.length, array.length, "Array length should match number of distinct elements");
//         // Verify each element and order
//         for (int i = 0; i < expected.length; i++) {
//             assertTrue(Objects.equals(expected[i], array[i]), "Element at index " + i + " should be " + expected[i] + " but was " + array[i]);
//         }
//     }

//     @Test
//     void toArray_ReturnsNewArrayInstanceOnEachCall() {
//         set.add("One");
//         set.add("Two");
//         Object[] first = set.toArray();
//         Object[] second = set.toArray();
//         // The two arrays should be equal in content but not the same instance
//         assertArrayEquals(first, second, "Both calls should produce equal content");
//         assertNotSame(first, second, "Each call must return a new array instance");
//     }

//     @Test
//     void toArray_WithNullElements_HandlesCorrectly() {
//         // CaseInsensitiveSet allows null values (treated as a normal element)
//         set.add(null);
//         set.add("Test");
//         Object[] array = set.toArray();
//         // Order: null first (insertion order), then "Test"
//         Object[] expected = { null, "Test" };
//         assertArrayEquals(expected, array, "Array should contain null and other elements preserving order");
//     }

//     @Test
//     void toArray_SingleElement_ReturnsArrayWithThatElement() {
//         set.add("alpha");
//         Object[] array = set.toArray();
//         assertEquals(1, array.length, "Array length should be 1");
//         assertEquals("alpha", array[0], "The sole element should be the inserted value");
//     }

//     @Test
//     void toArray_SortedOrder_WithCaseInsensitiveStrings() throws Exception {
//         // Replace the backing map with a TreeMap that uses case‑insensitive ordering.
//         Field mapField = CaseInsensitiveSet.class.getDeclaredField("map");
//         mapField.setAccessible(true);
//         @SuppressWarnings("unchecked")
//         Map<Object, Object> caseInsensitiveTreeMap = new TreeMap<>((Comparator) String.CASE_INSENSITIVE_ORDER);
//         mapField.set(set, caseInsensitiveTreeMap);
//         set.add("banana");
//         set.add("Apple");
//         set.add("cherry");
//         Object[] array = set.toArray();
//         // Expected alphabetical order ignoring case: Apple, banana, cherry
//         Object[] expected = { "Apple", "banana", "cherry" };
//         assertArrayEquals(expected, array, "toArray should return elements sorted case‑insensitively");
//     }

//     @Test
//     void toArray_DuplicateStringDifferentCase_OnlyFirstIsKept() {
//         set.add("Test");
//         // should be ignored
//         set.add("test");
//         Object[] array = set.toArray();
//         assertEquals(1, array.length, "Duplicate (case‑insensitive) should not increase size");
//         assertEquals("Test", array[0], "The element kept should be the first inserted case variant");
//     }

//     @Test
//     void toArray_ArrayModificationDoesNotAffectSet() {
//         set.add("first");
//         set.add("second");
//         Object[] array = set.toArray();
//         // Mutate the returned array
//         array[0] = "modified";
//         // The set must remain unchanged
//         assertEquals(2, set.size(), "Set size must stay unchanged after external array mutation");
//         assertTrue(set.contains("first") && set.contains("second"), "Original elements must still be present in the set");
//     }

//     @Test
//     void toArray_AddNull_ThrowsNullPointerException() {
//         // According to the specification the backing map does not accept null keys.
//         assertThrows(NullPointerException.class, () -> set.add(null), "Adding null should throw NullPointerException");
//     }

//     @Test
//     void toArray_MultipleCaseVariants_OnlyFirstIsKept() {
//         set.add("Apple");
//         // ignored
//         set.add("apple");
//         // ignored
//         set.add("APPLE");
//         Object[] array = set.toArray();
//         assertEquals(1, array.length, "Only one element should be kept");
//         assertEquals("Apple", array[0], "The kept element should be the first inserted case variant");
//     }

//     @Test
//     void toArray_NaturalOrdering_WithIntegers() throws Exception {
//         // Replace backing map with a TreeMap that orders Integers naturally.
//         Field mapField = CaseInsensitiveSet.class.getDeclaredField("map");
//         mapField.setAccessible(true);
//         @SuppressWarnings("unchecked")
//         Map<Integer, Object> intTreeMap = new TreeMap<>();
//         mapField.set(set, intTreeMap);
//         // No need for a cast; set is declared as CaseInsensitiveSet<Object> and can hold integers.
//         set.add(3);
//         set.add(1);
//         set.add(2);
//         Object[] array = set.toArray();
//         Object[] expected = { 1, 2, 3 };
//         assertArrayEquals(expected, array, "Integer elements should be returned in natural ascending order");
//     }

//     @Test
//     void toArray_SnapshotIsImmutable_AfterLaterAddition() {
//         set.add("alpha");
//         set.add("beta");
//         Object[] snapshot = set.toArray();
//         // modify set after snapshot
//         set.add("delta");
//         // Snapshot must stay unchanged
//         assertEquals(2, snapshot.length, "Snapshot length should reflect state at capture time");
//         assertArrayEquals(new Object[] { "alpha", "beta" }, snapshot, "Snapshot must not contain elements added later");
//     }

//     @Test
//     void toArray_AfterRemovals_ContainsOnlyRemainingElements() {
//         set.add("alpha");
//         set.add("beta");
//         set.add("gamma");
//         set.remove("alpha");
//         set.remove("beta");
//         Object[] array = set.toArray();
//         assertEquals(1, array.length, "Only one element should remain after removals");
//         assertEquals("gamma", array[0], "The remaining element should be 'gamma'");
//     }

//     @Test
//     void toArray_ReturnedArrayIsExactlyObjectArray() {
//         set.add("one");
//         Object[] array = set.toArray();
//         assertEquals(Object[].class, array.getClass(), "Returned array must be a plain Object[] (no subclass or different component type)");
//     }

//     @Test
//     void toArray_TwoCalls_IdenticalContentDifferentReferences() {
//         set.add("x");
//         set.add("y");
//         Object[] first = set.toArray();
//         Object[] second = set.toArray();
//         assertArrayEquals(first, second, "Both arrays must contain identical elements in the same order");
//         assertNotSame(first, second, "Each call must return a distinct array instance");
//     }

//     @Test
//     void toArray_ConcurrentModification_ThrowsConcurrentModificationException() throws Exception {
//         // Use a non‑concurrent TreeMap so that concurrent modification triggers CME.
//         Field mapField = CaseInsensitiveSet.class.getDeclaredField("map");
//         mapField.setAccessible(true);
//         @SuppressWarnings("unchecked")
//         Map<Object, Object> treeMap = new TreeMap<>();
//         mapField.set(set, treeMap);
//         // Populate initial elements
//         set.add("a");
//         set.add("b");
//         CountDownLatch startLatch = new CountDownLatch(1);
//         CountDownLatch doneLatch = new CountDownLatch(1);
//         AtomicReference<Exception> threadException = new AtomicReference<>();
//         Thread modifier = new Thread(() -> {
//             try {
//                 // wait until main thread starts toArray()
//                 startLatch.await();
//                 // This addition occurs while toArray() is iterating
//                 set.add("c");
//             } catch (Exception e) {
//                 threadException.set(e);
//             } finally {
//                 doneLatch.countDown();
//             }
//         });
//         modifier.start();
//         // Trigger the race
//         startLatch.countDown();
//         // The toArray call is expected to throw CME
//         assertThrows(ConcurrentModificationException.class, () -> set.toArray(), "Concurrent modification during toArray should throw ConcurrentModificationException");
//         // Ensure the modifier thread finishes
//         doneLatch.await();
//         // If the modifier thread itself threw an unexpected exception, fail the test
//         if (threadException.get() != null) {
//             fail("Modifier thread threw an unexpected exception", threadException.get());
//         }
//     }

//     @Test
//     void toArray_InternalMapNull_ThrowsNullPointerException() throws Exception {
//         // Use reflection to nullify the private map field
//         Field mapField = CaseInsensitiveSet.class.getDeclaredField("map");
//         mapField.setAccessible(true);
//         mapField.set(set, null);
//         assertThrows(NullPointerException.class, () -> set.toArray(), "Calling toArray when internal map is null should throw NullPointerException");
//     }

//     @Override
//     public boolean add(E e) {
//         if (e == null) {
//             // Specification: null keys are not allowed.
//             throw new NullPointerException("null elements are not supported");
//         }
//         Object key = normalize(e);
//         if (map.containsKey(key)) {
//             return false;
//         }
//         map.put(key, e);
//         return true;
//     }

    @Override
    public boolean contains(Object o) {
        if (o == null) {
            return false;
        }
        return map.containsKey(normalize(o));
    }

    @Override
    public boolean remove(Object o) {
        if (o == null) {
            return false;
        }
        return map.remove(normalize(o)) != null;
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
    public void clear() {
        map.clear();
    }

//     @Override
//     public Iterator<E> iterator() {
//         // The iterator of LinkedHashMap / TreeMap is fail‑fast; it will throw
//         // ConcurrentModificationException if the map is modified during iteration.
//         return map.values().iterator();
//     }

//     @Override
//     public Object[] toArray() {
//         // Defensive null‑check – tests replace the map with null via reflection.
//         if (map == null) {
//             throw new NullPointerException("Internal map is null");
//         }
//         // Using the iterator guarantees fail‑fast behaviour.
//         Object[] result = new Object[map.size()];
//         int i = 0;
//         for (E e : map.values()) {
//             result[i++] = e;
//         }
//         return result;
//     }

//     @SuppressWarnings("unchecked")
//     @Override
//     public <T> T[] toArray(T[] a) {
//         if (map == null) {
//             throw new NullPointerException("Internal map is null");
//         }
//         int size = map.size();
//         T[] arr = a.length >= size ? a : (T[]) java.lang.reflect.Array.newInstance(a.getClass().getComponentType(), size);
//         int i = 0;
//         for (E e : map.values()) {
//             arr[i++] = (T) e;
//         }
//         if (arr.length > size) {
//             arr[size] = null;
//         }
//         return arr;
//     }

    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object o : c) {
            if (!contains(o)) {
                return false;
            }
        }
        return true;
    }

//     @Override
//     public boolean addAll(Collection<? extends E> c) {
//         boolean changed = false;
//         for (E e : c) {
//             changed |= add(e);
//         }
//         return changed;
//     }

//     @Override
//     public boolean retainAll(Collection<?> c) {
//         Objects.requireNonNull(c);
//         boolean changed = false;
//         Iterator<E> it = iterator();
//         while (it.hasNext()) {
//             E e = it.next();
//             if (!c.contains(e)) {
//                 it.remove();
//                 changed = true;
//             }
//         }
//         return changed;
//     }

    @Override
    public boolean removeAll(Collection<?> c) {
        Objects.requireNonNull(c);
        boolean changed = false;
        for (Object o : c) {
            changed |= remove(o);
        }
        return changed;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof Set))
            return false;
        Set<?> that = (Set<?>) o;
        return this.size() == that.size() && this.containsAll(that);
    }

//     @Override
//     public int hashCode() {
//         int h = 0;
//         for (E e : this) {
//             h += (e == null) ? 0 : e.hashCode();
//         }
//         return h;
//     }

    @Override
    public String toString() {
        return map.values().toString();
    }
}