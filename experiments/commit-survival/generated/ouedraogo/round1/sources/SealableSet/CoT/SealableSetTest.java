package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Supplier;

/**
 * JUnit‑4 test suite for {@link SealableSet}.
 * <p>
 * The suite is built in four parts:
 * <ol>
 *   <li>List of public methods (including constructors).</li>
 *   <li>Basic functional tests for each public method.</li>
 *   <li>Identification of edge‑cases and exception scenarios.</li>
 *   <li>Targeted tests that verify those edge‑cases.</li>
 * </ol>
 * All tests run against a mutable {@code SealableSet} whose sealed state is driven by an {@link AtomicBoolean}
 * supplied via a {@link Supplier}.  Changing the boolean value flips the set between mutable and immutable
 * (sealed) at runtime, which allows us to test both normal and exceptional behaviour in the same test class.
 * </p>
 */
public class SealableSetTest {

    /* --------------------------------------------------------------------- */
    /* 1. PUBLIC METHOD SIGNATURES                                            */
    /* --------------------------------------------------------------------- */
    // Constructors
    //   SealableSet(Supplier<Boolean> sealedSupplier)
    //   SealableSet(Collection<T> col, Supplier<Boolean> sealedSupplier)
    //   SealableSet(Set<T> set, Supplier<Boolean> sealedSupplier)

    // Immutable APIs (delegated to the wrapped set)
    //   boolean equals(Object o)
    //   int hashCode()
    //   String toString()
    //   int size()
    //   boolean isEmpty()
    //   boolean contains(Object o)
    //   Object[] toArray()
    //   <T1> T1[] toArray(T1[] a)
    //   boolean containsAll(Collection<?> col)

    // Mutable APIs (guarded by sealedSupplier)
    //   boolean add(T t)
    //   boolean remove(Object o)
    //   boolean addAll(Collection<? extends T> col)
    //   boolean removeAll(Collection<?> col)
    //   boolean retainAll(Collection<?> col)
    //   void clear()
    //   Iterator<T> iterator()

    // Inner class SealAwareEntry (exposed as SealableSet.SealAwareEntry)
    //   K getKey()
    //   V getValue()
    //   V setValue(V value)               // throws UnsupportedOperationException when sealed
    //   boolean equals(Object o)
    //   int hashCode()

    /* --------------------------------------------------------------------- */
    /* Helper to create a mutable/unsealed SealableSet instance               */
    /* --------------------------------------------------------------------- */
    private <T> SealableSet<T> newMutableSet() {
        Supplier<Boolean> alwaysUnsealed = () -> false;
        return new SealableSet<>(alwaysUnsealed);
    }

    private <T> SealableSet<T> newSealableSet(AtomicBoolean sealedFlag) {
        Supplier<Boolean> supplier = sealedFlag::get;
        return new SealableSet<>(supplier);
    }

    /* --------------------------------------------------------------------- */
    /* 2. BASIC FUNCTIONAL TESTS                                               */
    /* --------------------------------------------------------------------- */

    @Test
    public void testConstructorEmptySupplier() {
        SealableSet<String> set = new SealableSet<>(() -> false);
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
    }

    @Test
    public void testConstructorWithCollection() {
        List<Integer> list = Arrays.asList(1, 2, 3);
        SealableSet<Integer> set = new SealableSet<>(list, () -> false);
        assertEquals(3, set.size());
        assertTrue(set.containsAll(list));
    }

    @Test
    public void testConstructorWrappingExistingSet() {
        Set<String> backing = new HashSet<>(Arrays.asList("a", "b"));
        SealableSet<String> set = new SealableSet<>(backing, () -> false);
        assertEquals(2, set.size());
        assertTrue(set.contains("a"));
        assertTrue(set.contains("b"));
    }

    @Test
    public void testImmutableApisDelegateCorrectly() {
        SealableSet<String> set = new SealableSet<>(Arrays.asList("x", "y"), () -> false);
        // size / isEmpty / contains
        assertEquals(2, set.size());
        assertFalse(set.isEmpty());
        assertTrue(set.contains("x"));
        assertFalse(set.contains("z"));
        // toArray
        Object[] arr = set.toArray();
        assertThat(Arrays.asList(arr), containsInAnyOrder("x", "y"));
        // toArray(T[])
        String[] arr2 = set.toArray(new String[0]);
        assertThat(Arrays.asList(arr2), containsInAnyOrder("x", "y"));
        // containsAll
        assertTrue(set.containsAll(Arrays.asList("x", "y")));
        // equals / hashCode / toString
        Set<String> other = new HashSet<>(Arrays.asList("x", "y"));
        assertTrue(set.equals(other));
        assertEquals(other.hashCode(), set.hashCode());
        assertEquals(other.toString(), set.toString());
    }

    @Test
    public void testAddRemoveAndClearWhenUnsealed() {
        SealableSet<Integer> set = newMutableSet();
        assertTrue(set.add(10));
        assertTrue(set.contains(10));
        assertTrue(set.remove(Integer.valueOf(10)));
        assertFalse(set.contains(10));
        // addAll / removeAll / retainAll
        assertTrue(set.addAll(Arrays.asList(1, 2, 3)));
        assertEquals(3, set.size());
        assertTrue(set.removeAll(Arrays.asList(2, 4)));
        assertEquals(2, set.size());
        assertTrue(set.retainAll(Collections.singleton(1)));
        assertEquals(1, set.size());
        // clear
        set.clear();
        assertTrue(set.isEmpty());
    }

    @Test
    public void testIteratorBasicFunctionality() {
        SealableSet<String> set = new MutableSetHelper().createSet("a", "b", "c");
        Iterator<String> it = set.iterator();
        Set<String> seen = new HashSet<>();
        while (it.hasNext()) {
            seen.add(it.next());
        }
        assertEquals(new HashSet<>(Arrays.asList("a", "b", "c")), seen);
    }

    @Test
    public void testIteratorRemoveWhenUnsealed() {
        SealableSet<String> set = new MutableSetHelper().createSet("x", "y");
        Iterator<String> it = set.iterator();
        assertTrue(it.hasNext());
        String first = it.next();
        it.remove(); // should succeed
        assertFalse(set.contains(first));
        assertEquals(1, set.size());
    }

    /* --------------------------------------------------------------------- */
    /* 3. EDGE CASES & EXCEPTION SCENARIOS                                   */
    /* --------------------------------------------------------------------- */

    // Edge cases identified:
    //   • Any mutating operation (add, remove, addAll, removeAll, retainAll, clear, iterator.remove)
    //     must throw UnsupportedOperationException when sealedSupplier returns true.
    //   • SealAwareEntry.setValue must also enforce the sealed flag.
    //   • Adding null element (allowed by Set) – still should respect sealing.
    //   • iterator() should wrap Map.Entry elements into SealAwareEntry.
    //   • Operations on empty collections (addAll with empty list, retainAll with empty list, etc.)
    //   • Removing a non‑existent element returns false (no exception).

    @Test(expected = UnsupportedOperationException.class)
    public void testAddWhenSealedThrows() {
        AtomicBoolean sealed = new AtomicBoolean(true);
        SealableSet<String> set = newSealableSet(sealed);
        set.add("illegal");
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveWhenSealedThrows() {
        AtomicBoolean sealed = new AtomicBoolean(true);
        SealableSet<String> set = newSealableSet(sealed);
        set.remove("anything");
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testAddAllWhenSealedThrows() {
        AtomicBoolean sealed = new AtomicBoolean(true);
        SealableSet<Integer> set = newSealableSet(sealed);
        set.addAll(Arrays.asList(1, 2));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveAllWhenSealedThrows() {
        AtomicBoolean sealed = new AtomicBoolean(true);
        SealableSet<Integer> set = newSealableSet(sealed);
        set.removeAll(Collections.singleton(1));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testRetainAllWhenSealedThrows() {
        AtomicBoolean sealed = new AtomicBoolean(true);
        SealableSet<Integer> set = newSealableSet(sealed);
        set.retainAll(Collections.singleton(1));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testClearWhenSealedThrows() {
        AtomicBoolean sealed = new AtomicBoolean(true);
        SealableSet<Integer> set = newSealableSet(sealed);
        set.clear();
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testIteratorRemoveWhenSealedThrows() {
        // start unsealed, add an element, then seal before calling iterator.remove()
        AtomicBoolean sealed = new AtomicBoolean(false);
        SealableSet<String> set = newSealableSet(sealed);
        set.add("temp");
        Iterator<String> it = set.iterator();
        assertTrue(it.hasNext());
        it.next(); // move to element
        sealed.set(true); // seal now
        it.remove(); // should throw
    }

    @Test
    public void testAddNullWhenUnsealedAndSealed() {
        // Unsealed – null should be added successfully
        SealableSet<String> set = newMutableSet();
        assertTrue(set.add(null));
        assertTrue(set.contains(null));

        // Sealed – adding null must throw
        AtomicBoolean sealed = new AtomicBoolean(true);
        SealableSet<String> sealedSet = newSealableSet(sealed);
        try {
            sealedSet.add(null);
            fail("Expected UnsupportedOperationException when adding null to sealed set");
        } catch (UnsupportedOperationException ignored) {
        }
    }

    @Test
    public void testIteratorWrapsMapEntryIntoSealAwareEntry() {
        // Build a Set<Map.Entry<String,Integer>>
        Set<Map.Entry<String, Integer>> entrySet = new HashSet<>();
        entrySet.add(new AbstractMap.SimpleEntry<>("k1", 100));
        entrySet.add(new AbstractMap.SimpleEntry<>("k2", 200));

        AtomicBoolean sealed = new AtomicBoolean(false);
        SealableSet<Map.Entry<String, Integer>> sealable = new SealableSet<>(entrySet, sealed::get);

        Iterator<Map.Entry<String, Integer>> it = sealable.iterator();

        while (it.hasNext()) {
            Map.Entry<String, Integer> e = it.next();
            // The returned entry must be an instance of SealableSet.SealAwareEntry
            assertTrue(e instanceof SealableSet.SealAwareEntry);
            SealableSet.SealAwareEntry<String, Integer> sae = (SealableSet.SealAwareEntry<String, Integer>) e;

            // setValue works when unsealed
            Integer old = sae.getValue();
            sae.setValue(old + 1);
            assertEquals(Integer.valueOf(old + 1), sae.getValue());

            // Seal the set and verify setValue now throws
            sealed.set(true);
            try {
                sae.setValue(0);
                fail("Expected UnsupportedOperationException from setValue on sealed entry");
            } catch (UnsupportedOperationException ignored) {
            }

            // getKey and getValue must still work after sealing
            assertNotNull(sae.getKey());
            assertNotNull(sae.getValue());
        }
    }

    @Test
    public void testRemoveNonexistentElementReturnsFalse() {
        SealableSet<String> set = newMutableSet();
        set.add("present");
        assertFalse(set.remove("absent"));
        // removeAll with a collection that contains only absent elements
        assertFalse(set.removeAll(Collections.singleton("absent")));
        // retainAll with a collection that does not contain any current element
        assertTrue(set.retainAll(Collections.singleton("absent"))); // retains nothing, returns true because set changed
        assertTrue(set.isEmpty());
    }

    @Test
    public void testAddAllEmptyCollectionDoesNotChangeSet() {
        SealableSet<Integer> set = newMutableSet();
        set.addAll(Arrays.asList(1, 2, 3));
        assertEquals(3, set.size());
        assertTrue(set.addAll(Collections.emptyList()));
        assertEquals(3, set.size());
    }

    @Test
    public void testRetainAllEmptyCollectionClearsSet() {
        SealableSet<String> set = newMutableSet();
        set.addAll(Arrays.asList("a", "b"));
        assertEquals(2, set.size());
        assertTrue(set.retainAll(Collections.emptyList()));
        assertTrue(set.isEmpty());
    }

    /* --------------------------------------------------------------------- */
    /* Helper inner class to keep test code tidy                              */
    /* --------------------------------------------------------------------- */
    private static class MutableSetHelper {
        <T> SealableSet<T> createSet(T... elements) {
            SealableSet<T> set = new SealableSet<>(() -> false);
            Collections.addAll(set, elements);
            return set;
        }
    }
}
