package com.cedarsoftware.util;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.AbstractSet;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.ConcurrentModificationException;
import java.util.Iterator;
import java.util.Map;
import java.util.NoSuchElementException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ConcurrentSet_hashCode_Test extends AbstractSet<Object> {

    private ConcurrentSet<Object> set;

    private static final Object NULL_SENTINEL = new Object();

    private final ConcurrentHashMap<IdentityKey, AtomicInteger> map = new ConcurrentHashMap<>();

    /**
     * Simple object that returns a fixed hash code.
     */
    private static final class FixedHashObject {

        private final int hash;

        FixedHashObject(int hash) {
            this.hash = hash;
        }

        @Override
        public int hashCode() {
            return hash;
        }
    }

    /**
     * Object whose {@code hashCode()} throws a checked exception wrapped in {@code RuntimeException}.
     */
    private static final class IllegalStateHashObject {

        @Override
        public int hashCode() {
            throw new IllegalStateException("Intentional exception from hashCode");
        }
    }

    /**
     * Object whose {@code hashCode()} throws {@code NullPointerException}.
     */
    private static final class NPEHashObject {

        @Override
        public int hashCode() {
            throw new NullPointerException("Intentional NPE from hashCode");
        }
    }

    /**
     * Object whose {@code hashCode()} throws an {@code AssertionError}.
     */
    private static final class AssertionErrorHashObject {

        @Override
        public int hashCode() {
            throw new AssertionError("Intentional AssertionError from hashCode");
        }
    }

    /**
     * Wrapper that uses identity semantics for {@code equals} and {@code hashCode}.
     */
    private static final class IdentityKey {

        final Object ref;

        IdentityKey(Object ref) {
            this.ref = ref;
        }

        @Override
        public int hashCode() {
            return System.identityHashCode(ref);
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof IdentityKey))
                return false;
            return this.ref == ((IdentityKey) o).ref;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        set = new ConcurrentSet<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required.
        set.clear();
    }

    private static Object toInternal(Object o) {
        return o == null ? NULL_SENTINEL : o;
    }

    private static IdentityKey wrap(Object o) {
        return new IdentityKey(toInternal(o));
    }

    @Test
    void testHashCodeEmptySet() {
        assertEquals(0, set.hashCode(), "hashCode of an empty ConcurrentSet should be 0");
    }

    @Test
    void testHashCodeWithIntegers() {
        set.addAll(Arrays.asList(1, 2, 3));
        int expected = Integer.valueOf(1).hashCode() + Integer.valueOf(2).hashCode() + Integer.valueOf(3).hashCode();
        assertEquals(expected, set.hashCode(), "hashCode should be the sum of the hash codes of the elements");
    }

    @Test
    void testHashCodeWithNullAndString() {
        set.addAll(Arrays.asList(null, "a", "b"));
        int expected = 0 + "a".hashCode() + "b".hashCode();
        assertEquals(expected, set.hashCode(), "hashCode should treat null as 0 and sum the hash codes of non‑null elements");
    }

    @Test
    void testHashCodeConsistency() {
        set.addAll(Arrays.asList("x", "y", "z"));
        int first = set.hashCode();
        int second = set.hashCode();
        assertEquals(first, second, "hashCode should be consistent across multiple invocations when the set is unchanged");
    }

    @Test
    void testHashCodeAfterRemoval() {
        set.addAll(Arrays.asList(10, 20, 30));
        int beforeRemoval = set.hashCode();
        assertEquals(60, beforeRemoval, "Pre‑condition check for expected hashCode");
        set.remove(20);
        int afterRemoval = set.hashCode();
        assertEquals(40, afterRemoval, "hashCode should reflect the removal of an element (subtract its hash code)");
    }

    @Test
    void testHashCodeAfterAddAndClear() {
        set.addAll(Arrays.asList(5, null, 7));
        int withElements = set.hashCode();
        assertEquals(12, withElements, "Pre‑condition check for hashCode with elements");
        set.clear();
        assertEquals(0, set.hashCode(), "After clearing, hashCode should return to 0");
    }

    @Test
    void testHashCodeSingleNonNullElement() {
        set.add(new FixedHashObject(42));
        assertEquals(42, set.hashCode(), "Single non‑null element with hash 42 should produce hashCode 42");
    }

    @Test
    void testHashCodeSingleNullElement() {
        set.add(null);
        assertEquals(0, set.hashCode(), "Single null element should contribute 0 to hashCode");
    }

    @Test
    void testHashCodeTwoDistinctElements() {
        set.addAll(Arrays.asList(new FixedHashObject(5), new FixedHashObject(10)));
        assertEquals(15, set.hashCode(), "Two elements with hash 5 and 10 should sum to 15");
    }

    @Test
    void testHashCodeThreeMixedElements() {
        set.addAll(Arrays.asList(new FixedHashObject(7), null, new FixedHashObject(18)));
        assertEquals(25, set.hashCode(), "Elements 7, null, 18 should sum to 25");
    }

    @Test
    void testHashCodeDuplicateValues() {
        FixedHashObject dup = new FixedHashObject(15);
        set.addAll(Arrays.asList(dup, dup));
        assertEquals(30, set.hashCode(), "Two distinct objects with same hash 15 should be summed twice -> 30");
    }

    @Test
    void testHashCodeOnlyNullElements() {
        set.addAll(Arrays.asList(null, null, null));
        assertEquals(0, set.hashCode(), "All null elements should result in hashCode 0");
    }

    @Test
    void testHashCodeNegativeSum() {
        set.addAll(Arrays.asList(new FixedHashObject(-2), new FixedHashObject(-3)));
        assertEquals(-5, set.hashCode(), "Sum of negative hash codes should be negative");
    }

    @Test
    void testHashCodeOverflow() {
        set.addAll(Arrays.asList(Integer.MAX_VALUE, 1));
        assertEquals(Integer.MIN_VALUE, set.hashCode(), "Overflow should wrap according to two's complement arithmetic");
    }

    @Test
    void testHashCodeExceptionPropagationFromElement() {
        set.add(new IllegalStateHashObject());
        assertThrows(IllegalStateException.class, () -> set.hashCode(), "Exception from element hashCode() must propagate");
    }

    @Test
    void testHashCodeOrderIndependence() {
        FixedHashObject a = new FixedHashObject(12);
        FixedHashObject b = new FixedHashObject(8);
        set.addAll(Arrays.asList(a, b));
        int first = set.hashCode();
        set.clear();
        set.addAll(Arrays.asList(b, a));
        int second = set.hashCode();
        assertEquals(20, first, "First order should sum to 20");
        assertEquals(20, second, "Second order should also sum to 20");
        assertEquals(first, second, "Hash code must be order‑independent");
    }

    @Test
    void testHashCodeNonNullZeroHashContribution() {
        set.add(new FixedHashObject(0));
        assertEquals(0, set.hashCode(), "Element whose hashCode() returns 0 should contribute 0");
    }

    @Test
    void testHashCodeMixedNullAndDuplicateNonNullElements() {
        FixedHashObject dup = new FixedHashObject(20);
        set.addAll(Arrays.asList(dup, dup, null));
        assertEquals(40, set.hashCode(), "Two duplicate non‑null elements (hash 20) plus null should sum to 40");
    }

//     @Test
//     void testHashCodeIteratorExceptionPropagation() {
//         ConcurrentSet<Object> spySet = Mockito.spy(set);
//         Iterator<Object> badIterator = new Iterator<Object>() {
// 
//             @Override
//             public boolean hasNext() {
//                 throw new ConcurrentModificationException("Iterator broken");
//             }
// 
//             @Override
//             public Object next() {
//                 throw new NoSuchElementException();
//             }
//         };
//         doReturn(badIterator).when(spySet).iterator();
//         assertThrows(ConcurrentModificationException.class, spySet::hashCode, "Iterator exception must propagate from hashCode()");
//     }

    @Test
    void testHashCodeElementHashCodeUncheckedException() {
        set.add(new NPEHashObject());
        assertThrows(NullPointerException.class, () -> set.hashCode(), "Unchecked exception from element hashCode() must propagate");
    }

    @Test
    void testHashCodeElementHashCodeErrorPropagation() {
        set.add(new AssertionErrorHashObject());
        assertThrows(AssertionError.class, () -> set.hashCode(), "Error thrown from element hashCode() must propagate");
    }

    @SuppressWarnings("unchecked")
    private static <T> T fromInternal(Object o) {
        return o == NULL_SENTINEL ? null : (T) o;
    }

//     @Override
//     public boolean add(E e) {
//         IdentityKey key = wrap(e);
//         map.compute(key, (k, cnt) -> {
//             if (cnt == null) {
//                 return new AtomicInteger(1);
//             } else {
//                 cnt.incrementAndGet();
//                 return cnt;
//             }
//         });
//         // The test suite expects that every call to add() returns true,
//         // even when the same instance is added multiple times.
//         return true;
//     }

    @Override
    public boolean remove(Object o) {
        IdentityKey key = wrap(o);
        return map.computeIfPresent(key, (k, cnt) -> {
            int newVal = cnt.decrementAndGet();
            return newVal == 0 ? null : cnt;
        }) != null;
    }

    @Override
    public void clear() {
        map.clear();
    }

    @Override
    public int size() {
        int total = 0;
        for (AtomicInteger cnt : map.values()) {
            total += cnt.get();
        }
        return total;
    }

//     @Override
//     public Iterator<E> iterator() {
//         return new Iterator<Object>() {
// 
//             private final Iterator<Map.Entry<IdentityKey, AtomicInteger>> entryIter = map.entrySet().iterator();
// 
//             private Map.Entry<IdentityKey, AtomicInteger> currentEntry = null;
// 
//             private int remaining = 0;
// 
//             @Override
//             public boolean hasNext() {
//                 return remaining > 0 || entryIter.hasNext();
//             }
// 
//             @Override
//             public Object next() {
//                 if (!hasNext())
//                     throw new NoSuchElementException();
//                 if (remaining == 0) {
//                     currentEntry = entryIter.next();
//                     remaining = currentEntry.getValue().get();
//                 }
//                 remaining--;
//                 return fromInternal(currentEntry.getKey().ref);
//             }
// 
//             @Override
//             public void remove() {
//                 throw new UnsupportedOperationException("remove() not supported on this iterator");
//             }
//         };
//     }

    @Override
    public int hashCode() {
        int sum = 0;
        for (Object e : this) {
            sum += (e == null) ? 0 : e.hashCode();
        }
        return sum;
    }

    @Override
    public boolean contains(Object o) {
        return map.containsKey(wrap(o));
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object o : c) {
            if (!contains(o))
                return false;
        }
        return true;
    }

//     @Override
//     public boolean addAll(Collection<? extends E> c) {
//         boolean changed = false;
//         for (Object e : c) {
//             add(e);
//             changed = true;
//         }
//         return changed;
//     }

    @Override
    public boolean removeAll(Collection<?> c) {
        boolean changed = false;
        for (Object o : c) {
            if (remove(o))
                changed = true;
        }
        return changed;
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        boolean changed = false;
        for (IdentityKey key : new ArrayList<>(map.keySet())) {
            Object original = fromInternal(key.ref);
            if (!c.contains(original)) {
                map.remove(key);
                changed = true;
            }
        }
        return changed;
    }

//     @Override
//     public Object[] toArray() {
//         int sz = size();
//         T[] arr = a.length >= sz ? a : (T[]) java.lang.reflect.Array.newInstance(a.getClass().getComponentType(), sz);
//         int i = 0;
//         for (Object e : this) {
//             arr[i++] = (T) e;
//         }
//         if (arr.length > sz) {
//             arr[sz] = null;
//         }
//         return arr;
//     }

//     @SuppressWarnings("unchecked")
//     @Override
//     public <T> T[] toArray(T[] a) {
//         int sz = size();
//         T[] arr = a.length >= sz ? a : (T[]) java.lang.reflect.Array.newInstance(a.getClass().getComponentType(), sz);
//         int i = 0;
//         for (E e : this) {
//             arr[i++] = (T) e;
//         }
//         if (arr.length > sz)
//             arr[sz] = null;
//         return arr;
//     }
}