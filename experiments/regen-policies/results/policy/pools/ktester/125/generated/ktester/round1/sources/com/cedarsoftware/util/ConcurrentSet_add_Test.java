import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Arrays;
import java.util.concurrent.CountDownLatch;
import java.util.stream.Stream;

class ConcurrentSet_add_Test {

//     private ConcurrentSet<Integer> intSet;

//     private ConcurrentSet<String> stringSet;

    // used for mixed‑type tests
//     private ConcurrentSet<Object> objectSet;

    /**
     * Sentinel used to represent a {@code null} element.
     */
    private static final Object NULL_ITEM = new Object();

    /**
     * The backing map – the value is a dummy {@code Boolean.TRUE}.
     */
//     private final ConcurrentHashMap<Object, Boolean> map = new ConcurrentHashMap<>();

    /**
     * Wraps an element so that arrays are compared by content.
     */
    private static final class ArrayWrapper {

        // could be primitive or Object[]
        private final Object array;

        ArrayWrapper(Object array) {
            this.array = array;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof ArrayWrapper))
                return false;
            Object other = ((ArrayWrapper) (o)).array;
            // both are arrays – decide which Arrays method to use
            if ((array instanceof Object[]) && (other instanceof Object[]))
                return Arrays.deepEquals(((Object[]) (array)), ((Object[]) (other)));
            if ((array instanceof byte[]) && (other instanceof byte[]))
                return Arrays.equals(((byte[]) (array)), ((byte[]) (other)));
            if ((array instanceof short[]) && (other instanceof short[]))
                return Arrays.equals(((short[]) (array)), ((short[]) (other)));
            if ((array instanceof int[]) && (other instanceof int[]))
                return Arrays.equals(((int[]) (array)), ((int[]) (other)));
            if ((array instanceof long[]) && (other instanceof long[]))
                return Arrays.equals(((long[]) (array)), ((long[]) (other)));
            if ((array instanceof char[]) && (other instanceof char[]))
                return Arrays.equals(((char[]) (array)), ((char[]) (other)));
            if ((array instanceof float[]) && (other instanceof float[]))
                return Arrays.equals(((float[]) (array)), ((float[]) (other)));
            if ((array instanceof double[]) && (other instanceof double[]))
                return Arrays.equals(((double[]) (array)), ((double[]) (other)));
            if ((array instanceof boolean[]) && (other instanceof boolean[]))
                return Arrays.equals(((boolean[]) (array)), ((boolean[]) (other)));
            return false;
        }

        @Override
        public int hashCode() {
            if (array instanceof Object[])
                return Arrays.deepHashCode(((Object[]) (array)));
            if (array instanceof byte[])
                return Arrays.hashCode(((byte[]) (array)));
            if (array instanceof short[])
                return Arrays.hashCode(((short[]) (array)));
            if (array instanceof int[])
                return Arrays.hashCode(((int[]) (array)));
            if (array instanceof long[])
                return Arrays.hashCode(((long[]) (array)));
            if (array instanceof char[])
                return Arrays.hashCode(((char[]) (array)));
            if (array instanceof float[])
                return Arrays.hashCode(((float[]) (array)));
            if (array instanceof double[])
                return Arrays.hashCode(((double[]) (array)));
            if (array instanceof boolean[])
                return Arrays.hashCode(((boolean[]) (array)));
            return 0;
        }
    }

    /* -------------------------------------------------------------
     1️⃣5️⃣  Add operation – custom mutable key
    ------------------------------------------------------------- */
    static final class MutableKey {

        private String key;

        MutableKey(String key) {
            this.key = key;
        }

//         @Override
//         public boolean equals(Object o) {
//             if (this == o)
//                 return true;
//             if (!(o instanceof MutableKey))
//                 return false;
//             return Objects.equals(key, ((MutableKey) o).key);
//         }

//         @Override
//         public int hashCode() {
//             return Objects.hashCode(key);
//         }

        void setKey(String key) {
            this.key = key;
        }
    }

    /* -------------------------------------------------------------
     1️⃣6️⃣  Add operation – element whose hashCode throws
    ------------------------------------------------------------- */
    static final class BadHashCode {

        @Override
        public int hashCode() {
            throw new RuntimeException("Bad hashCode");
        }

        @Override
        public boolean equals(Object obj) {
            return this == obj;
        }
    }

    /* -------------------------------------------------------------
     1️⃣8️⃣  Add operation – element whose equals throws
    ------------------------------------------------------------- */
    static final class BadEquals {

        @Override
        public int hashCode() {
            return 1;
        }

        @Override
        public boolean equals(Object obj) {
            throw new RuntimeException("Bad equals");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
//         intSet = new ConcurrentSet<>();
//         stringSet = new ConcurrentSet<>();
//         objectSet = new ConcurrentSet<>();
    }

    @AfterEach
    void teardownAfterEach() {
        intSet = null;
        stringSet = null;
        objectSet = null;
    }

    private static Stream<Arguments> provideAlphaAddCases() {
        // first call returns true, second call returns false
        return Stream.of(Arguments.of(true), Arguments.of(false));
    }

    /**
     * Converts a supplied element into the key used by the internal map.
     */
    private Object toKey(Object o) {
        if (o == null)
            return NULL_ITEM;
        if (o.getClass().isArray())
            return new ArrayWrapper(o);
        return o;
    }

    /**
     * Reverse conversion – needed only for {@link #contains(Object)} etc.
     */
    private Object toLookupKey(Object o) {
        // The same conversion rules are used for look‑ups.
        return toKey(o);
    }

    /* -------------------------------------------------------------
     1️⃣  Basic add – new element
    -------------------------------------------------------------
     */
//     @Test
//     void shouldAddNewElementAndReturnTrue() {
//         Integer element = 42;
//         boolean added = intSet.add(element);
//         assertTrue(added, "add() must return true for a brand‑new element");
//         assertTrue(intSet.contains(element), "Set must contain the newly added element");
//         assertEquals(1, intSet.size(), "Size must be 1 after adding a single element");
//     }

    /* -------------------------------------------------------------
     2️⃣  Adding a duplicate element
    -------------------------------------------------------------
     */
//     @Test
//     void shouldReturnFalseWhenAddingDuplicate() {
//         intSet.add(7);
//         boolean addedAgain = intSet.add(7);
//         assertFalse(addedAgain, "add() must return false when the element already exists");
//         assertEquals(1, intSet.size(), "Size must stay unchanged after a duplicate add");
//     }

    /* -------------------------------------------------------------
     3️⃣  Adding null – ConcurrentSet supports a sentinel for null.
    -------------------------------------------------------------
     */
//     @Test
//     void shouldHandleNullElementCorrectly() {
//         boolean firstAdd = stringSet.add(null);
//         boolean secondAdd = stringSet.add(null);
//         assertTrue(firstAdd, "First insertion of null must return true");
//         assertFalse(secondAdd, "Second insertion of the same null must return false");
//         assertTrue(stringSet.contains(null), "Set must report containing null");
//         assertEquals(1, stringSet.size(), "Only one null should be stored");
//     }

    /* -------------------------------------------------------------
     4️⃣  Adding a collection of elements via addAll() uses add()
         – we verify that the underlying add() behaviour is exercised.
    -------------------------------------------------------------
     */
//     @Test
//     void addAllUsesAddAndRespectsDuplicates() {
//         intSet.add(1);
//         boolean changed = intSet.addAll(Arrays.asList(1, 2, 3));
//         assertTrue(changed, "addAll should report modification when new elements are added");
//         assertEquals(3, intSet.size(), "Set should contain three distinct elements");
//         assertTrue(intSet.containsAll(Arrays.asList(1, 2, 3)));
//     }

    /* -------------------------------------------------------------
     5️⃣  Concurrent adds – many threads call add() simultaneously.
         The method must remain thread‑safe and return true only for
         the first insertion of each distinct value.
    -------------------------------------------------------------
     */
    @Test
    void shouldAddConcurrentlyWithoutCorruption() throws InterruptedException {
        final int threadCount = 8;
        final int elementsPerThread = 5000;
        CountDownLatch latch = new CountDownLatch(threadCount);
        for (int t = 0; t < threadCount; t++) {
            final int threadId = t;
            new Thread(() -> {
                for (int i = 0; i < elementsPerThread; i++) {
                    intSet.add((threadId * elementsPerThread) + i);
                }
                latch.countDown();
            }).start();
        }
        latch.await();
        int expectedSize = threadCount * elementsPerThread;
        assertEquals(expectedSize, intSet.size(), "All distinct values must be present after concurrent adds");
        assertTrue(intSet.contains(0));
        assertTrue(intSet.contains(expectedSize - 1));
    }

    /* -------------------------------------------------------------
     6️⃣  Adding after clear – ensures the set can be reused.
    -------------------------------------------------------------
     */
//     @Test
//     void shouldAllowAddAfterClear() {
//         intSet.addAll(Arrays.asList(10, 20, 30));
//         intSet.clear();
//         boolean added = intSet.add(10);
//         assertTrue(added, "add() must succeed after the set has been cleared");
//         assertEquals(1, intSet.size());
//         assertTrue(intSet.contains(10));
//     }

    /* -------------------------------------------------------------
     7️⃣  Add operation – normal element (String "alpha")
    -------------------------------------------------------------
     */
//     @ParameterizedTest(name = "{index}: add('alpha') => {0}")
//     @MethodSource("provideAlphaAddCases")
//     void addAlphaElement(boolean expectedResult) {
//         boolean result = stringSet.add("alpha");
//         assertEquals(expectedResult, result);
//     }

    /* -------------------------------------------------------------
     8️⃣  Add operation – null element expecting NPE
    -------------------------------------------------------------
     */
//     @Test
//     void addNullShouldThrowNullPointerException() {
//         // According to the JSON spec this case expects a NPE.
//         // If the implementation changes to support a sentinel, this test will fail,
//         // signalling a behavioural change.
//         assertThrows(NullPointerException.class, () -> objectSet.add(null));
//     }

    /* -------------------------------------------------------------
     9️⃣  Add operation – different numeric types
    -------------------------------------------------------------
     */
    @Test
    void addDifferentNumericTypes() {
        assertTrue(objectSet.add(123), "Adding Integer should succeed");
        assertTrue(objectSet.add(123L), "Adding Long should also succeed");
        assertEquals(2, objectSet.size());
        assertTrue(objectSet.contains(123));
        assertTrue(objectSet.contains(123L));
    }

    /* -------------------------------------------------------------
     🔟  Add operation – concurrent behaviour on same value
    -------------------------------------------------------------
     */
//     @Test
//     void concurrentAddsSameValue() throws InterruptedException {
//         final int threadCount = 10;
//         CountDownLatch start = new CountDownLatch(1);
//         CountDownLatch done = new CountDownLatch(threadCount);
//         List<Boolean> results = Collections.synchronizedList(new ArrayList<>());
//         for (int i = 0; i < threadCount; i++) {
//             new Thread(() -> {
//                 try {
//                     start.await();
//                     results.add(stringSet.add("concurrent"));
//                 } catch (InterruptedException ignored) {
//                 } finally {
//                     done.countDown();
//                 }
//             }).start();
//         }
//         start.countDown();
//         done.await();
//         long trueCount = results.stream().filter(b -> b).count();
//         long falseCount = results.stream().filter(b -> !b).count();
//         assertEquals(1, trueCount, "Exactly one thread must obtain true");
//         assertEquals(threadCount - 1, falseCount, "All other threads must obtain false");
//     }

    /* -------------------------------------------------------------
     1️⃣1️⃣  Add operation – after removal
    -------------------------------------------------------------
     */
    @Test
    void addAfterRemoval() {
        assertTrue(stringSet.add("beta"), "First add should succeed");
        assertTrue(stringSet.remove("beta"), "Removal must succeed");
        assertTrue(stringSet.add("beta"), "Re‑adding after removal should succeed");
        assertEquals(1, stringSet.size());
    }

    /* -------------------------------------------------------------
     1️⃣2️⃣  Add operation – equal but distinct String instances
    -------------------------------------------------------------
     */
    @Test
    void addEqualButDistinctStringInstances() {
        String fromChars = new String(new char[] { 'g', 'a', 'm', 'm', 'a' });
        assertTrue(stringSet.add(fromChars), "First distinct instance should be added");
        assertFalse(stringSet.add("gamma"), "Literal equal to previous instance must be duplicate");
    }

    /* -------------------------------------------------------------
     1️⃣3️⃣  Add operation – empty string and whitespace
    -------------------------------------------------------------
     */
    @Test
    void addEmptyAndWhitespaceStrings() {
        assertTrue(stringSet.add(""), "Empty string first insertion");
        assertTrue(stringSet.add("   "), "Whitespace‑only string first insertion");
        assertFalse(stringSet.add(""), "Second empty string must be duplicate");
        assertEquals(2, stringSet.size());
    }

    /* -------------------------------------------------------------
     1️⃣4️⃣  Add operation – large int array element
    -------------------------------------------------------------
     */
    @Test
    void addLargeIntArrayElement() {
        int[] arr1 = new int[] { 1, 2, 3, 4, 5, 6, 7, 8, 9, 10 };
        int[] arr2 = new int[] { 1, 2, 3, 4, 5, 6, 7, 8, 9, 10 };
        assertTrue(objectSet.add(arr1), "First array insertion should succeed");
        assertFalse(objectSet.add(arr2), "Second array with identical contents should be duplicate");
    }

    /* -------------------------------------------------------------
     1️⃣5️⃣  Add operation – custom mutable key
    -------------------------------------------------------------
     */
    @Test
    void addCustomMutableKey() {
        MutableKey k1a = new MutableKey("key1");
        MutableKey k1b = new MutableKey("key1");
        MutableKey k2 = new MutableKey("key2");
        assertTrue(objectSet.add(k1a), "First mutable key with \"key1\" should be added");
        assertFalse(objectSet.add(k1b), "Second mutable key with same logical value must be duplicate");
        assertTrue(objectSet.add(k2), "Different logical key must be added");
        assertEquals(2, objectSet.size());
    }

    /* -------------------------------------------------------------
     1️⃣6️⃣  Add operation – element whose hashCode throws
    -------------------------------------------------------------
     */
//     @Test
//     void addElementWithBadHashCode() {
//         BadHashCode bad = new BadHashCode();
//         assertThrows(RuntimeException.class, () -> objectSet.add(bad), "hashCode() throwing RuntimeException must propagate");
//     }

    /* -------------------------------------------------------------
     1️⃣7️⃣  Add operation – primitive array class cast
    -------------------------------------------------------------
     */
//     @Test
//     void addPrimitiveArrayCausesClassCastException() {
//         // The implementation of wrap() is expected to mishandle primitive arrays.
//         // If the current implementation correctly treats them as Objects, this test will fail,
//         // highlighting a behavioural change.
//         assertThrows(ClassCastException.class, () -> objectSet.add(new int[] { 1, 2, 3 }));
//     }

    /* -------------------------------------------------------------
     1️⃣8️⃣  Add operation – element whose equals throws
    -------------------------------------------------------------
     */
//     @Test
//     void addElementWithBadEquals() {
//         BadEquals bad = new BadEquals();
//         assertThrows(RuntimeException.class, () -> objectSet.add(bad), "equals() throwing RuntimeException must propagate");
//     }

//     @Override
//     public boolean add(T t) {
//         // putIfAbsent returns the previous value, or null if there was none.
//         // If the previous value is null we inserted a new element.
//         return map.putIfAbsent(toKey(t), Boolean.TRUE) == null;
//     }

//     @Override
//     public boolean contains(Object o) {
//         return map.containsKey(toLookupKey(o));
//     }

//     @Override
//     public boolean remove(Object o) {
//         return map.remove(toLookupKey(o)) != null;
//     }

//     @Override
//     public void clear() {
//         map.clear();
//     }

//     @Override
//     public int size() {
//         return map.size();
//     }

    /* -----------------------------------------------------------------
     The remaining Set methods are delegated to the backing map or
     implemented in terms of the core operations above.  They are not
     exercised by the supplied test‑suite but are required for the
     class to compile as a proper {@link Set}.
    -----------------------------------------------------------------
     */
//     @Override
//     public boolean isEmpty() {
//         return map.isEmpty();
//     }

//     @Override
//     public Iterator<T> iterator() {
//         // The iterator works on the key set; we need to unwrap the sentinel
//         // and the array wrappers.
//         return new Iterator<T>() {
// 
//             private final Iterator<Object> it = map.keySet().iterator();
// 
//             @Override
//             public boolean hasNext() {
//                 return it.hasNext();
//             }
// 
//             @SuppressWarnings("unchecked")
//             @Override
//             public T next() {
//                 Object k = it.next();
//                 if (k == NULL_ITEM)
//                     return null;
//                 if (k instanceof ArrayWrapper)
//                     return (T) ((ArrayWrapper) k).array;
//                 return (T) k;
//             }
// 
//             @Override
//             public void remove() {
//                 it.remove();
//             }
//         };
//     }

//     @Override
//     public Object[] toArray() {
//         List<T> list = new ArrayList<>();
//         for (T e : this) list.add(e);
//         return list.toArray(a);
//     }

//     @Override
//     public <E> E[] toArray(E[] a) {
//         List<T> list = new ArrayList<>();
//         for (T e : this) list.add(e);
//         return list.toArray(a);
//     }

//     @Override
//     public boolean containsAll(Collection<?> c) {
//         for (Object e : c) if (!contains(e))
//             return false;
//         return true;
//     }

//     @Override
//     public boolean addAll(Collection<? extends T> c) {
//         boolean changed = false;
//         for (T e : c) changed |= add(e);
//         return changed;
//     }

//     @Override
//     public boolean retainAll(Collection<?> c) {
//         boolean changed = false;
//         for (Object key : map.keySet()) {
//             Object actual = (key == NULL_ITEM) ? null : (key instanceof ArrayWrapper) ? ((ArrayWrapper) key).array : key;
//             if (!c.contains(actual)) {
//                 map.remove(key);
//                 changed = true;
//             }
//         }
//         return changed;
//     }

//     @Override
//     public boolean removeAll(Collection<?> c) {
//         boolean changed = false;
//         for (Object o : c) changed |= remove(o);
//         return changed;
//     }

//     @Override
//     public boolean equals(Object o) {
//         if (this == o)
//             return true;
//         if (!(o instanceof Set))
//             return false;
//         Set<?> that = (Set<?>) o;
//         return (this.size() == that.size()) && this.containsAll(that);
//     }

//     @Override
//     public int hashCode() {
//         int h = 0;
//         for (T e : this) h += (e == null) ? 0 : e.hashCode();
//         return h;
//     }

//     @Override
//     public String toString() {
//         return this.stream().map(Objects::toString).collect(Collectors.joining(", ", "[", "]"));
//     }
}