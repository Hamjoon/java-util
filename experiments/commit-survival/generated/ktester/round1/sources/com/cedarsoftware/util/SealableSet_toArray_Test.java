import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.AbstractSet;
import java.util.ArrayList;
import java.util.Collections;
import java.util.ConcurrentModificationException;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;
import java.util.Arrays;

@ExtendWith(MockitoExtension.class)
class SealableSet_toArray_Test {

//     private SealableSet<Integer> set;

    private volatile boolean sealed;

    private Supplier<Boolean> sealedSupplier;

    class Mutable {

        int value;

        Mutable(int v) {
            this.value = v;
        }
    }

    class Custom {
    }

//     class Mutable {

        int value;

        Mutable(int v) {
            this.value = v;
        }
    }

//     class Custom {
    }

//     class Mutable {

        int value;

        Mutable(int v) {
            this.value = v;
        }
    }

//     class Custom {
    }

    /**
     * Dummy class for heterogeneous‑type tests.
     */
    @BeforeEach
    void setupBeforeEach() {
        sealed = false;
        sealedSupplier = () -> sealed;
//         set = new SealableSet<>(sealedSupplier);
        // Populate with a known collection (order is not guaranteed)
        set.add(10);
        set.add(20);
        set.add(null);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required
        set = null;
    }

    @Test
    void testToArrayContainsAllElements() {
        Object[] array = set.toArray();
        // Expect three elements (10, 20, null) in any order
        Assertions.assertEquals(3, array.length, "Array length should match set size");
        boolean found10 = false;
        boolean found20 = false;
        boolean foundNull = false;
        for (Object o : array) {
            if (o == null) {
                foundNull = true;
            } else if (o.equals(10)) {
                found10 = true;
            } else if (o.equals(20)) {
                found20 = true;
            }
        }
        Assertions.assertTrue(found10, "Array should contain 10");
        Assertions.assertTrue(found20, "Array should contain 20");
        Assertions.assertTrue(foundNull, "Array should contain null");
    }

    @Test
    void testToArrayReturnsNewArrayInstance() {
        Object[] first = set.toArray();
        Object[] second = set.toArray();
        // Two calls must return distinct array objects
        Assertions.assertNotSame(first, second, "Each call to toArray() should return a new array instance");
        // Mutating the returned array must not affect the set
        first[0] = 9999;
        Assertions.assertFalse(set.contains(9999), "Modifying the returned array must not modify the underlying set");
    }

    @Test
    void testToArrayWhenSealed() {
        // make the set read‑only
        sealed = true;
        // toArray is a read‑only operation, it should still succeed
        Object[] array = set.toArray();
        Assertions.assertEquals(3, array.length, "Sealed set should still return its elements via toArray()");
        // Verify the content is the same as in the non‑sealed case
        Assertions.assertTrue(Arrays.asList(array).containsAll(Arrays.asList(10, 20, null)), "Sealed set's toArray() must contain the original elements");
    }

//     @Test
//     void testToArrayOnEmptySet() {
//         SealableSet<String> empty = new SealableSet<>(() -> false);
//         Object[] array = empty.toArray();
//         Assertions.assertNotNull(array, "toArray() must never return null");
//         Assertions.assertEquals(0, array.length, "Empty set should produce an empty array");
//     }

    /**
     * Group: SetWithNullElement
     */
//     @Test
//     void testToArrayWithNullAndStringElement() {
//         SealableSet<Object> s = new SealableSet<>(() -> false);
//         s.add("test");
//         s.add(null);
//         Object[] array = s.toArray();
//         Assertions.assertEquals(2, array.length, "Array length must be 2");
//         Assertions.assertTrue(Arrays.asList(array).containsAll(Arrays.asList("test", null)), "Array must contain both the string and the null element");
//     }

    /**
     * Group: ArrayIndependenceFromSet (already partly covered, but we assert size unchanged)
     */
    @Test
    void testArrayIndependenceFromSetAfterModification() {
        Object[] snapshot = set.toArray();
        // modify the underlying set
        set.add(999);
        set.remove(10);
        // snapshot must stay the same
        Assertions.assertEquals(3, snapshot.length, "Snapshot array length must stay unchanged");
        Assertions.assertTrue(Arrays.asList(snapshot).containsAll(Arrays.asList(10, 20, null)), "Snapshot must still contain the original elements");
    }

    /**
     * Group: ArrayLengthMatchesSize – parameterized for several sizes
     */
//     @ParameterizedTest(name = "toArray length matches set size = {0}")
//     @ValueSource(ints = { 1, 5, 10 })
//     void testArrayLengthMatchesSize(int size) throws Exception {
//         SealableSet<Integer> ss = new SealableSet<>(() -> false);
//         for (int i = 0; i < size; i++) {
//             ss.add(i);
//         }
//         Object[] arr = ss.toArray();
//         Assertions.assertEquals(size, arr.length, "Array length should equal the number of distinct elements in the set");
//         // verify that each element is present
//         for (int i = 0; i < size; i++) {
//             Assertions.assertTrue(Arrays.asList(arr).contains(i), "Array must contain element " + i);
//         }
//     }

    /**
     * Group: ArrayElementsReferenceEquality
     */
//     @Test
//     void testArrayElementsReferenceEquality() {
//         class Mutable {
// 
//             int value;
// 
//             Mutable(int v) {
//                 this.value = v;
//             }
//         }
//         Mutable a = new Mutable(1);
//         Mutable b = new Mutable(2);
//         SealableSet<Mutable> ss = new SealableSet<>(() -> false);
//         ss.add(a);
//         ss.add(b);
//         Object[] arr = ss.toArray();
//         // Because Set does not guarantee ordering, we just check that each original reference appears.
//         List<Object> list = Arrays.asList(arr);
//         Assertions.assertTrue(list.contains(a) && list.contains(b), "Returned array must hold the exact same object references as stored in the set");
//         // Verify reference equality explicitly
//         for (Object o : arr) {
//             Assertions.assertTrue((o == a) || (o == b), "Array element should be the same reference as the original object");
//         }
//     }

    /**
     * Group: ArrayUnchangedAfterSetModification
     */
    @Test
    void testArraySnapshotRemainsUnchangedAfterSetModification() {
        Object[] snapshot = set.toArray();
        // modify the set after snapshot
        set.add(999);
        set.remove(10);
        // snapshot must stay unchanged
        Assertions.assertEquals(3, snapshot.length, "Snapshot array length must stay unchanged");
        Assertions.assertTrue(Arrays.asList(snapshot).containsAll(Arrays.asList(10, 20, null)), "Snapshot must still contain the original elements");
    }

    /**
     * Group: HeterogeneousSet
     */
//     @Test
//     void testToArrayHeterogeneousElements() {
//         class Custom {
//         }
//         Custom custom = new Custom();
//         SealableSet<Object> ss = new SealableSet<>(() -> false);
//         ss.add(42);
//         ss.add("hello");
//         ss.add(custom);
//         ss.add(null);
//         Object[] arr = ss.toArray();
//         Assertions.assertEquals(4, arr.length, "Array length must be 4 for heterogeneous set");
//         List<Object> list = Arrays.asList(arr);
//         Assertions.assertTrue(list.containsAll(Arrays.asList(42, "hello", custom, null)), "Array must contain all heterogeneous elements including null");
//     }

    /**
     * Group: LargeSet
     */
//     @Test
//     void testToArrayLargeSet() {
//         final int LARGE = 1000;
//         SealableSet<Integer> ss = new SealableSet<>(() -> false);
//         for (int i = 0; i < LARGE; i++) {
//             ss.add(i);
//         }
//         Object[] arr = ss.toArray();
//         Assertions.assertEquals(LARGE, arr.length, "Array length must match the large set size");
//         // Spot‑check a few values
//         Assertions.assertTrue(Arrays.asList(arr).containsAll(Arrays.asList(0, 123, 999)), "Array must contain representative elements from the large set");
//     }

    /**
     * Group: UnderlyingSetThrowsUnsupportedOperationException
     */
//     @Test
//     void testToArrayPropagatesUnsupportedOperationException() throws Exception {
//         // Create a Set that throws on toArray()
//         Set<Integer> throwingSet = new AbstractSet<Integer>() {
// 
//             @Override
//             public Iterator<Integer> iterator() {
//                 return Collections.emptyIterator();
//             }
// 
//             @Override
//             public int size() {
//                 return 0;
//             }
// 
//             @Override
//             public Object[] toArray() {
//                 throw new UnsupportedOperationException("toArray not supported");
//             }
//         };
//         // Inject via reflection
//         Field f = SealableSet.class.getDeclaredField("set");
//         f.setAccessible(true);
//         f.set(set, throwingSet);
//         Assertions.assertThrows(UnsupportedOperationException.class, set::toArray, "SealableSet.toArray() should propagate UnsupportedOperationException from underlying set");
//     }

    /**
     * Group: UnderlyingSetIsNull
     */
//     @Test
//     void testToArrayWhenUnderlyingSetIsNull() throws Exception {
//         // Force the private field to null
//         Field f = SealableSet.class.getDeclaredField("set");
//         f.setAccessible(true);
//         f.set(set, null);
//         Assertions.assertThrows(NullPointerException.class, set::toArray, "Calling toArray() when the internal set is null must throw NullPointerException");
//     }

    /**
     * Group: UnderlyingSetConcurrentModificationException
     */
//     @Test
//     void testToArrayPropagatesConcurrentModificationException() throws Exception {
//         // Custom Set that throws CME during toArray()
//         Set<Integer> cmeSet = new AbstractSet<Integer>() {
// 
//             @Override
//             public Iterator<Integer> iterator() {
//                 return Collections.emptyIterator();
//             }
// 
//             @Override
//             public int size() {
//                 return 0;
//             }
// 
//             @Override
//             public Object[] toArray() {
//                 throw new ConcurrentModificationException("simulated CME");
//             }
//         };
//         // Inject via reflection
//         Field f = SealableSet.class.getDeclaredField("set");
//         f.setAccessible(true);
//         f.set(set, cmeSet);
//         Assertions.assertThrows(ConcurrentModificationException.class, set::toArray, "SealableSet.toArray() should let ConcurrentModificationException bubble up");
//     }
}