package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import java.util.*;
import java.util.function.Supplier;

/**
 * Unit tests for {@link SealableSet}. The tests exercise both the immutable
 * and mutable behaviours, the iterator (including the {@link SealableSet.SealAwareEntry}
 * wrapper) and the sealing logic.
 */
public class SealableSetTest {

    /** Simple mutable Supplier implementation used to toggle the sealed state. */
    private static class MutableSealSupplier implements Supplier<Boolean> {
        private boolean sealed;
        void setSealed(boolean sealed) { this.sealed = sealed; }
        @Override public Boolean get() { return sealed; }
    }

    /** Helper to create a fresh un‑sealed SealableSet. */
    private <T> SealableSet<T> newUnsealedSet(MutableSealSupplier supplier) {
        supplier.setSealed(false);
        return new SealableSet<>(supplier);
    }

    /** Helper to create a sealed SealableSet that already contains the supplied elements. */
    private <T> SealableSet<T> newSealedSet(Collection<T> elements, MutableSealSupplier supplier) {
        supplier.setSealed(true);
        return new SealableSet<>(elements, supplier);
    }

    /* -----------------------------------------------------------------------
     * Immutable API tests – these should work irrespective of the sealed flag.
     * ----------------------------------------------------------------------- */

    @Test
    public void testImmutableOperationsDoNotThrowWhenSealed() {
        MutableSealSupplier supplier = new MutableSealSupplier();
        Set<String> initial = new HashSet<>(Arrays.asList("a", "b", "c"));
        SealableSet<String> set = newSealedSet(initial, supplier);

        // size / isEmpty / contains / toArray / equals / hashCode / toString
        assertEquals(3, set.size());
        assertFalse(set.isEmpty());
        assertTrue(set.contains("b"));
        assertFalse(set.contains("z"));

        Object[] array = set.toArray();
        assertThat(Arrays.asList(array), containsInAnyOrder("a", "b", "c"));

        String[] typed = set.toArray(new String[0]);
        assertThat(Arrays.asList(typed), containsInAnyOrder("a", "b", "c"));

        // equals with a plain HashSet
        assertTrue(set.equals(new HashSet<>(initial)));
        // hashCode should match the underlying set's hashCode
        assertEquals(new HashSet<>(initial).hashCode(), set.hashCode());

        // toString should contain the elements (order not guaranteed)
        String s = set.toString();
        assertThat(s, allOf(containsString("a"), containsString("b"), containsString("c")));
    }

    /* -----------------------------------------------------------------------
     * Mutating operations – when sealed they must throw,
     * when unsealed they must modify the underlying set.
     * ----------------------------------------------------------------------- */

    @Test
    public void testAddWhenUnsealed() {
        MutableSealSupplier supplier = new MutableSealSupplier();
        SealableSet<String> set = newUnsealedSet(supplier);
        assertTrue(set.add("x"));
        assertTrue(set.contains("x"));
        assertEquals(1, set.size());
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testAddWhenSealedThrows() {
        MutableSealSupplier supplier = new MutableSealSupplier();
        SealableSet<String> set = newSealedSet(Collections.emptyList(), supplier);
        set.add("y"); // should throw
    }

    @Test
    public void testRemoveWhenUnsealed() {
        MutableSealSupplier supplier = new MutableSealSupplier();
        SealableSet<String> set = newUnsealedSet(supplier);
        set.add("one");
        assertTrue(set.remove("one"));
        assertFalse(set.contains("one"));
        assertEquals(0, set.size());
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveWhenSealedThrows() {
        MutableSealSupplier supplier = new MutableSealSupplier();
        SealableSet<String> set = newSealedSet(Arrays.asList("a", "b"), supplier);
        set.remove("a"); // should throw
    }

    @Test
    public void testAddAllAndClearWhenUnsealed() {
        MutableSealSupplier supplier = new MutableSealSupplier();
        SealableSet<Integer> set = newUnsealedSet(supplier);
        assertTrue(set.addAll(Arrays.asList(1, 2, 3)));
        assertEquals(3, set.size());

        set.clear();
        assertTrue(set.isEmpty());
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testAddAllWhenSealedThrows() {
        MutableSealSupplier supplier = new MutableSealSupplier();
        SealableSet<Integer> set = newSealedSet(Arrays.asList(1, 2), supplier);
        set.addAll(Arrays.asList(3, 4));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testClearWhenSealedThrows() {
        MutableSealSupplier supplier = new MutableSealSupplier();
        SealableSet<Integer> set = newSealedSet(Arrays.asList(1, 2), supplier);
        set.clear();
    }

    @Test
    public void testRemoveAllAndRetainAllWhenUnsealed() {
        MutableSealSupplier supplier = new MutableSealSupplier();
        SealableSet<String> set = newUnsealedSet(supplier);
        set.addAll(Arrays.asList("a", "b", "c", "d"));

        // removeAll
        assertTrue(set.removeAll(Arrays.asList("a", "c")));
        assertThat(set, containsInAnyOrder("b", "d"));

        // retainAll
        assertTrue(set.retainAll(Collections.singleton("b")));
        assertThat(set, contains("b"));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveAllWhenSealedThrows() {
        MutableSealSupplier supplier = new MutableSealSupplier();
        SealableSet<String> set = newSealedSet(Arrays.asList("x", "y"), supplier);
        set.removeAll(Collections.singleton("x"));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testRetainAllWhenSealedThrows() {
        MutableSealSupplier supplier = new MutableSealSupplier();
        SealableSet<String> set = newSealedSet(Arrays.asList("x", "y"), supplier);
        set.retainAll(Collections.singleton("x"));
    }

    /* -----------------------------------------------------------------------
     * Iterator behaviour – remove() must respect sealed flag,
     * next() must wrap Map.Entry elements in SealAwareEntry.
     * ----------------------------------------------------------------------- */

    @Test
    public void testIteratorRemoveRespectsSeal() {
        MutableSealSupplier supplier = new MutableSealSupplier();
        SealableSet<String> set = newUnsealedSet(supplier);
        set.addAll(Arrays.asList("p", "q", "r"));

        Iterator<String> it = set.iterator();
        assertTrue(it.hasNext());
        String first = it.next();
        assertNotNull(first);
        // remove while unsealed – should succeed
        it.remove();
        assertEquals(2, set.size());
        assertFalse(set.contains(first));

        // Seal the set and attempt another remove
        supplier.setSealed(true);
        it = set.iterator();
        it.next(); // advance to an element
        try {
            it.remove();
            fail("Expected UnsupportedOperationException when removing from a sealed iterator");
        } catch (UnsupportedOperationException e) {
            // expected
        }
    }

    @Test
    public void testIteratorWrapsMapEntryInSealAwareEntry() {
        MutableSealSupplier supplier = new MutableSealSupplier();
        // Prepare a collection of Map.Entry objects
        Map.Entry<String, Integer> e1 = new AbstractMap.SimpleEntry<>("k1", 10);
        Map.Entry<String, Integer> e2 = new AbstractMap.SimpleEntry<>("k2", 20);
        List<Map.Entry<String, Integer>> entries = Arrays.asList(e1, e2);

        // Build a SealableSet that contains these entries
        SealableSet<Map.Entry<String, Integer>> set = newUnsealedSet(supplier);
        set.addAll(entries);

        Iterator<Map.Entry<String, Integer>> it = set.iterator();
        assertTrue(it.hasNext());
        Map.Entry<String, Integer> wrapped = it.next();

        // Verify that the returned entry is a SealAwareEntry instance
        assertTrue(wrapped instanceof SealableSet.SealAwareEntry);
        assertEquals("k1", wrapped.getKey());
        assertEquals(Integer.valueOf(10), wrapped.getValue());

        // setValue should work while unsealed
        Integer old = wrapped.setValue(99);
        assertEquals(Integer.valueOf(10), old);
        assertEquals(Integer.valueOf(99), wrapped.getValue());

        // Seal the set and verify that setValue now throws
        supplier.setSealed(true);
        try {
            wrapped.setValue(100);
            fail("Expected UnsupportedOperationException from sealed SealAwareEntry");
        } catch (UnsupportedOperationException ex) {
            // expected
        }

        // The underlying entry inside the set must reflect the last successful change
        it = set.iterator(); // get a fresh iterator
        Map.Entry<String, Integer> after = it.next();
        assertEquals(Integer.valueOf(99), after.getValue());
    }

    /* -----------------------------------------------------------------------
     * Equality and hashCode delegation – should delegate to the wrapped set.
     * ----------------------------------------------------------------------- */

    @Test
    public void testEqualityAndHashCodeDelegate() {
        MutableSealSupplier supplier = new MutableSealSupplier();
        Set<String> backing = new HashSet<>(Arrays.asList("alpha", "beta"));
        SealableSet<String> sealable = new SealableSet<>(backing, supplier);

        // Equality with another Set having same elements
        Set<String> other = new HashSet<>(Arrays.asList("beta", "alpha"));
        assertTrue(sealable.equals(other));
        assertEquals(other.hashCode(), sealable.hashCode());

        // Equality with itself
        assertTrue(sealable.equals(sealable));

        // Equality with a different type
        assertFalse(sealable.equals("not a set"));
    }

    /* -----------------------------------------------------------------------
     * toArray variants – ensure they return the correct contents.
     * ----------------------------------------------------------------------- */

    @Test
    public void testToArrayVariants() {
        MutableSealSupplier supplier = new MutableSealSupplier();
        SealableSet<Integer> set = newUnsealedSet(supplier);
        set.addAll(Arrays.asList(5, 6, 7));

        Object[] objArray = set.toArray();
        assertThat(Arrays.asList(objArray), containsInAnyOrder(5, 6, 7));

        Integer[] intArray = set.toArray(new Integer[0]);
        assertThat(Arrays.asList(intArray), containsInAnyOrder(5, 6, 7));
    }

    /* -----------------------------------------------------------------------
     * Null handling – verify that null elements can be added when unsealed
     * and that the set behaves correctly.
     * ----------------------------------------------------------------------- */

    @Test
    public void testNullElementBehaviour() {
        MutableSealSupplier supplier = new MutableSealSupplier();
        SealableSet<String> set = newUnsealedSet(supplier);
        assertTrue(set.add(null));
        assertTrue(set.contains(null));
        assertEquals(1, set.size());

        // Removal of null works while unsealed
        assertTrue(set.remove(null));
        assertFalse(set.contains(null));
        assertTrue(set.isEmpty());

        // When sealed, adding null throws
        supplier.setSealed(true);
        try {
            set.add(null);
            fail("Expected UnsupportedOperationException when adding null to a sealed set");
        } catch (UnsupportedOperationException e) {
            // expected
        }
    }
}
