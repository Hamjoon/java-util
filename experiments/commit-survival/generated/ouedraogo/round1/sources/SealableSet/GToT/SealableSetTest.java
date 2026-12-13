package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Supplier;

/**
 * Comprehensive JUnit‑4 test suite for {@link SealableSet}.
 *
 * <p>The tests are grouped in three logical stages that mirror the
 * collaborative “expert” workflow described in the task:</p>
 *
 * <ol>
 *   <li>Extract and list all public methods.</li>
 *   <li>Provide a basic functional test for each method.</li>
 *   <li>Identify edge‑case / exception scenarios and add dedicated tests.</li>
 * </ol>
 *
 * <p>All tests run against the real implementation – no mocking or
 * subclassing of library classes is performed.</p>
 */
public class SealableSetTest {

    /** Helper that supplies a mutable / sealed flag that can be toggled at runtime. */
    private static class ToggleableSeal implements Supplier<Boolean> {
        private final AtomicBoolean sealed = new AtomicBoolean(false);
        @Override public Boolean get() { return sealed.get(); }
        void setSealed(boolean value) { sealed.set(value); }
    }

    /* ---------------------------------------------------------------------- */
    /*  1.  PUBLIC METHOD LIST (extracted from the source)                     */
    /* ---------------------------------------------------------------------- */
    // Immutable APIs
    // boolean equals(Object o)
    // int hashCode()
    // String toString()
    // int size()
    // boolean isEmpty()
    // boolean contains(Object o)
    // Object[] toArray()
    // <T1> T1[] toArray(T1[] a)
    // boolean containsAll(Collection<?> col)

    // Mutable APIs
    // boolean add(T t)
    // boolean remove(Object o)
    // boolean addAll(Collection<? extends T> col)
    // boolean removeAll(Collection<?> col)
    // boolean retainAll(Collection<?> col)
    // void clear()
    // Iterator<T> iterator()

    // Nested class (public static)
    // SealAwareEntry<K,V> implements Map.Entry<K,V>
    //   K getKey()
    //   V getValue()
    //   V setValue(V value)
    //   boolean equals(Object o)
    //   int hashCode()

    /* ---------------------------------------------------------------------- */
    /*  2.  BASIC FUNCTIONAL TESTS                                              */
    /* ---------------------------------------------------------------------- */

    /** Verify that a newly created set is mutable when the supplier returns false. */
    @Test
    public void testAddAndSizeWhenMutable() {
        ToggleableSeal seal = new ToggleableSeal(); // mutable by default
        SealableSet<String> set = new SealableSet<>(seal);
        assertTrue(set.add("one"));
        assertTrue(set.add("two"));
        assertEquals(2, set.size());
        assertTrue(set.contains("one"));
        assertTrue(set.contains("two"));
    }

    /** Test remove, clear and isEmpty on a mutable set. */
    @Test
    public void testRemoveClearAndIsEmptyWhenMutable() {
        ToggleableSeal seal = new ToggleableSeal();
        SealableSet<Integer> set = new SealableSet<>(seal);
        set.addAll(Arrays.asList(1, 2, 3));
        assertTrue(set.remove(2));
        assertFalse(set.contains(2));
        assertEquals(2, set.size());

        set.clear();
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
    }

    /** Basic iterator functionality (hasNext / next) on an unsealed set. */
    @Test
    public void testIteratorBasic() {
        ToggleableSeal seal = new ToggleableSeal();
        SealableSet<String> set = new SealableSet<>(seal);
        set.addAll(Arrays.asList("a", "b", "c"));
        Iterator<String> it = set.iterator();

        Set<String> seen = new HashSet<>();
        while (it.hasNext()) {
            seen.add(it.next());
        }
        assertThat(seen, containsInAnyOrder("a", "b", "c"));
    }

    /** equals / hashCode / toString delegate to the underlying set. */
    @Test
    public void testEqualsHashCodeToString() {
        ToggleableSeal seal = new ToggleableSeal();
        Set<String> backing = new HashSet<>(Arrays.asList("x", "y"));
        SealableSet<String> sealable = new SealableSet<>(backing, seal);

        // equals
        assertTrue(sealable.equals(backing));
        assertTrue(sealable.equals(new HashSet<>(Arrays.asList("x", "y"))));
        assertFalse(sealable.equals(Collections.singleton("z")));

        // hashCode
        assertEquals(backing.hashCode(), sealable.hashCode());

        // toString – we only check that it contains the elements
        String s = sealable.toString();
        assertTrue(s.contains("x"));
        assertTrue(s.contains("y"));
    }

    /** toArray() and toArray(T[]) behave like the wrapped set. */
    @Test
    public void testToArrayVariants() {
        ToggleableSeal seal = new ToggleableSeal();
        SealableSet<String> set = new SealableSet<>(seal);
        set.addAll(Arrays.asList("alpha", "beta"));

        Object[] arr = set.toArray();
        assertThat(arr, arrayContainingInAnyOrder("alpha", "beta"));

        String[] a = new String[2];
        String[] arr2 = set.toArray(a);
        assertThat(arr2, arrayContainingInAnyOrder("alpha", "beta"));

        // larger target array – the extra slot should be null per spec
        String[] larger = new String[5];
        String[] result = set.toArray(larger);
        assertSame(larger, result);
        assertNull(result[2]); // first unused slot must be null
    }

    /** containsAll works for both empty and non‑empty collections. */
    @Test
    public void testContainsAll() {
        ToggleableSeal seal = new ToggleableSeal();
        SealableSet<Integer> set = new SealableSet<>(seal);
        set.addAll(Arrays.asList(10, 20, 30));

        assertTrue(set.containsAll(Arrays.asList(10, 30)));
        assertFalse(set.containsAll(Arrays.asList(10, 99)));
        assertTrue(set.containsAll(Collections.emptyList()));
    }

    /** addAll, removeAll and retainAll behave like a normal set when mutable. */
    @Test
    public void testBulkOperationsWhenMutable() {
        ToggleableSeal seal = new ToggleableSeal();
        SealableSet<String> set = new SealableSet<>(seal);
        set.addAll(Arrays.asList("a", "b", "c"));

        // addAll with duplicate element
        assertFalse(set.addAll(Arrays.asList("b", "d")));
        assertTrue(set.containsAll(Arrays.asList("a", "b", "c", "d")));

        // removeAll
        assertTrue(set.removeAll(Arrays.asList("a", "x"))); // "x" not present, still true because something was removed
        assertFalse(set.contains("a"));
        assertTrue(set.contains("b"));

        // retainAll
        assertTrue(set.retainAll(Arrays.asList("b", "d")));
        assertTrue(set.contains("b"));
        assertFalse(set.contains("c"));
        assertFalse(set.contains("d"));
    }

    /** iterator.remove works when the set is mutable. */
    @Test
    public void testIteratorRemoveWhenMutable() {
        ToggleableSeal seal = new ToggleableSeal();
        SealableSet<String> set = new SealableSet<>(seal);
        set.addAll(Arrays.asList("x", "y"));
        Iterator<String> it = set.iterator();
        while (it.hasNext()) {
            String v = it.next();
            if ("x".equals(v)) {
                it.remove();
            }
        }
        assertFalse(set.contains("x"));
        assertTrue(set.contains("y"));
        assertEquals(1, set.size());
    }

    /** Verify SealAwareEntry setValue works when unsealed and throws when sealed. */
    @Test
    public void testSealAwareEntrySetValue() {
        // Prepare a Set<Map.Entry<String,Integer>>
        ToggleableSeal seal = new ToggleableSeal();
        Set<Map.Entry<String, Integer>> backing = new HashSet<>();
        Map.Entry<String, Integer> entry = new AbstractMap.SimpleEntry<>("k", 1);
        backing.add(entry);
        SealableSet<Map.Entry<String, Integer>> set = new SealableSet<>(backing, seal);

        // Get the wrapped entry via iterator
        Iterator<Map.Entry<String, Integer>> it = set.iterator();
        assertTrue(it.hasNext());
        Map.Entry<String, Integer> wrapped = it.next();
        assertTrue(wrapped instanceof SealableSet.SealAwareEntry);

        // Unsealed – setValue should succeed
        ((SealableSet.SealAwareEntry<String, Integer>) wrapped).setValue(42);
        assertEquals(Integer.valueOf(42), entry.getValue());

        // Seal the set – subsequent setValue must throw
        seal.setSealed(true);
        try {
            ((SealableSet.SealAwareEntry<String, Integer>) wrapped).setValue(99);
            fail("Expected UnsupportedOperationException when set is sealed");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    /* ---------------------------------------------------------------------- */
    /*  3.  EDGE‑CASE / EXCEPTION TESTS                                        */
    /* ---------------------------------------------------------------------- */

    /** Adding an element while sealed must throw. */
    @Test(expected = UnsupportedOperationException.class)
    public void testAddWhenSealedThrows() {
        ToggleableSeal seal = new ToggleableSeal();
        seal.setSealed(true);
        SealableSet<String> set = new SealableSet<>(seal);
        set.add("shouldFail");
    }

    /** Removing an element while sealed must throw. */
    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveWhenSealedThrows() {
        ToggleableSeal seal = new ToggleableSeal();
        SealableSet<String> set = new SealableSet<>(seal);
        set.add("present");
        seal.setSealed(true);
        set.remove("present");
    }

    /** clear() while sealed must throw. */
    @Test(expected = UnsupportedOperationException.class)
    public void testClearWhenSealedThrows() {
        ToggleableSeal seal = new ToggleableSeal();
        SealableSet<Integer> set = new SealableSet<>(seal);
        set.addAll(Arrays.asList(1, 2, 3));
        seal.setSealed(true);
        set.clear();
    }

    /** iterator.remove() must throw when sealed. */
    @Test
    public void testIteratorRemoveWhenSealedThrows() {
        ToggleableSeal seal = new ToggleableSeal();
        SealableSet<String> set = new SealableSet<>(seal);
        set.addAll(Arrays.asList("a", "b"));
        Iterator<String> it = set.iterator();
        it.next(); // move to first element
        seal.setSealed(true);
        try {
            it.remove();
            fail("Expected UnsupportedOperationException from iterator.remove() when sealed");
        } catch (UnsupportedOperationException expected) {
            // ok
        }
    }

    /** addAll with null collection should throw NullPointerException (delegated to underlying set). */
    @Test(expected = NullPointerException.class)
    public void testAddAllNullCollectionThrows() {
        ToggleableSeal seal = new ToggleableSeal();
        SealableSet<String> set = new SealableSet<>(seal);
        set.addAll(null);
    }

    /** removeAll with empty collection returns false (nothing removed). */
    @Test
    public void testRemoveAllEmptyReturnsFalse() {
        ToggleableSeal seal = new ToggleableSeal();
        SealableSet<String> set = new SealableSet<>(seal);
        set.addAll(Arrays.asList("x"));
        assertFalse(set.removeAll(Collections.emptyList()));
        assertTrue(set.contains("x"));
    }

    /** retainAll with collection that contains no current elements clears the set. */
    @Test
    public void testRetainAllClearsWhenNoOverlap() {
        ToggleableSeal seal = new ToggleableSeal();
        SealableSet<Integer> set = new SealableSet<>(seal);
        set.addAll(Arrays.asList(5, 6, 7));
        assertTrue(set.retainAll(Arrays.asList(1, 2)));
        assertTrue(set.isEmpty());
    }

    /** contains(null) – depending on underlying set implementation (ConcurrentSet allows null). */
    @Test
    public void testContainsNull() {
        ToggleableSeal seal = new ToggleableSeal();
        SealableSet<String> set = new SealableSet<>(seal);
        // ConcurrentSet (used internally) permits null; test both presence and absence
        set.add(null);
        assertTrue(set.contains(null));
        set.remove(null);
        assertFalse(set.contains(null));
    }

    /** Adding duplicate element returns false and does not change size. */
    @Test
    public void testAddDuplicateReturnsFalse() {
        ToggleableSeal seal = new ToggleableSeal();
        SealableSet<String> set = new SealableSet<>(seal);
        assertTrue(set.add("dup"));
        assertFalse(set.add("dup"));
        assertEquals(1, set.size());
    }

    /** toArray with a zero‑length array should allocate a new array of proper size. */
    @Test
    public void testToArrayWithZeroLengthArray() {
        ToggleableSeal seal = new ToggleableSeal();
        SealableSet<String> set = new SealableSet<>(seal);
        set.addAll(Arrays.asList("p", "q"));
        String[] zero = new String[0];
        String[] result = set.toArray(zero);
        assertThat(result, arrayContainingInAnyOrder("p", "q"));
        assertEquals(2, result.length);
    }

    /** equals should return false when compared with a non‑Set object. */
    @Test
    public void testEqualsWithDifferentType() {
        ToggleableSeal seal = new ToggleableSeal();
        SealableSet<String> set = new SealableSet<>(seal);
        set.add("test");
        assertFalse(set.equals("not a set"));
    }

    /** hashCode should be consistent across multiple invocations. */
    @Test
    public void testHashCodeConsistency() {
        ToggleableSeal seal = new ToggleableSeal();
        SealableSet<Integer> set = new SealableSet<>(seal);
        set.addAll(Arrays.asList(1, 2, 3));
        int first = set.hashCode();
        int second = set.hashCode();
        assertEquals(first, second);
    }

    /** iterator.next() on an empty set should throw NoSuchElementException. */
    @Test(expected = NoSuchElementException.class)
    public void testIteratorNextOnEmptyThrows() {
        ToggleableSeal seal = new ToggleableSeal();
        SealableSet<String> set = new SealableSet<>(seal);
        Iterator<String> it = set.iterator();
        it.next(); // no elements
    }

    /** SealAwareEntry.equals and hashCode delegate to the underlying entry. */
    @Test
    public void testSealAwareEntryEqualsAndHashCode() {
        ToggleableSeal seal = new ToggleableSeal();
        Map.Entry<String, Integer> original = new AbstractMap.SimpleEntry<>("key", 10);
        SealableSet.SealAwareEntry<String, Integer> wrapper =
                new SealableSet.SealAwareEntry<>(original, seal);

        // equals with same underlying entry
        assertTrue(wrapper.equals(original));
        // equals with another wrapper around the same entry
        SealableSet.SealAwareEntry<String, Integer> wrapper2 =
                new SealableSet.SealAwareEntry<>(original, seal);
        assertTrue(wrapper.equals(wrapper2));

        // hashCode matches underlying entry
        assertEquals(original.hashCode(), wrapper.hashCode());
    }

    /** Changing the sealed flag after iterator creation must affect subsequent remove() calls. */
    @Test
    public void testDynamicSealEffectOnIteratorRemove() {
        ToggleableSeal seal = new ToggleableSeal();
        SealableSet<String> set = new SealableSet<>(seal);
        set.addAll(Arrays.asList("a", "b"));
        Iterator<String> it = set.iterator();
        it.next(); // point to first element

        // Seal now – remove should fail
        seal.setSealed(true);
        try {
            it.remove();
            fail("Expected UnsupportedOperationException after sealing");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // Unseal – remove should succeed
        seal.setSealed(false);
        it.remove(); // now allowed
        assertFalse(set.contains("a"));
    }
}
