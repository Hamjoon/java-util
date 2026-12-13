package com.cedarsoftware.util;

import org.junit.Test;
import java.util.*;
import java.lang.reflect.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class CompactLinkedSetTest {

    /* ----------------------------------------------------------------------
     * Helper subclass to expose protected factory methods for direct testing.
     * ---------------------------------------------------------------------- */
    private static class ExposedCompactLinkedSet<E> extends CompactLinkedSet<E> {
        ExposedCompactLinkedSet() { super(); }
        ExposedCompactLinkedSet(Collection<E> c) { super(c); }

        /** expose the no‑arg protected factory */
        public Set<E> exposeGetNewSet() {
            return super.getNewSet();
        }

        /** expose the sized protected factory */
        public Set<E> exposeGetNewSet(int size) {
            // CompactSet defines a protected getNewSet(int) – we forward to it.
            try {
                Method m = CompactSet.class.getDeclaredMethod("getNewSet", int.class);
                m.setAccessible(true);
                @SuppressWarnings("unchecked")
                Set<E> result = (Set<E>) m.invoke(this, size);
                return result;
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        /** expose the compactSize() value for test calculations */
        public int exposeCompactSize() {
            try {
                Method m = CompactSet.class.getDeclaredMethod("compactSize");
                m.setAccessible(true);
                return (int) m.invoke(this);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }

    /* ----------------------------------------------------------------------
     * 1. Construction & basic emptiness checks
     * ---------------------------------------------------------------------- */
    @Test
    public void testDefaultConstructorCreatesEmptySet() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        assertTrue("New set must be empty", set.isEmpty());
        assertEquals("Size of new set must be 0", 0, set.size());
    }

    @Test
    public void testCollectionConstructorCopiesElementsAndPreservesOrder() {
        List<String> source = Arrays.asList("alpha", "beta", "gamma", "beta", "delta");
        CompactLinkedSet<String> set = new CompactLinkedSet<>(source);

        // Duplicates must be eliminated – size equals number of distinct elements
        assertEquals("Size must reflect distinct elements only", 4, set.size());

        // Insertion order of distinct elements must be preserved
        List<String> expectedOrder = Arrays.asList("alpha", "beta", "gamma", "delta");
        List<String> actualOrder = new ArrayList<>();
        for (String s : set) {
            actualOrder.add(s);
        }
        assertEquals("Iteration order must follow insertion order", expectedOrder, actualOrder);
    }

    /* ----------------------------------------------------------------------
     * 2. add / contains / iterator behavior
     * ---------------------------------------------------------------------- */
    @Test
    public void testAddAndContainsBasicOperations() {
        CompactLinkedSet<Integer> set = new CompactLinkedSet<>();
        assertTrue("First add should return true", set.add(42));
        assertTrue("Set must contain the added element", set.contains(42));
        assertEquals("Size must be 1 after one addition", 1, set.size());

        // iterator should yield the single element
        Iterator<Integer> it = set.iterator();
        assertTrue("Iterator must have next element", it.hasNext());
        assertEquals("Iterator must return the added element", Integer.valueOf(42), it.next());
        assertFalse("Iterator must be exhausted", it.hasNext());
    }

    @Test
    public void testAddDuplicateDoesNotIncreaseSize() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        assertTrue(set.add("dup"));
        assertFalse("Adding duplicate must return false", set.add("dup"));
        assertEquals("Size must remain 1 after duplicate add", 1, set.size());
    }

    @Test
    public void testAddNullElement() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        assertTrue("Adding null should succeed (if allowed by CompactSet)", set.add(null));
        assertTrue("Set must contain null after addition", set.contains(null));
        assertEquals("Size must be 1 after adding null", 1, set.size());

        // removal of null
        assertTrue("Removing null must succeed", set.remove(null));
        assertFalse("Set must no longer contain null", set.contains(null));
        assertTrue("Set must be empty after removal", set.isEmpty());
    }

    /* ----------------------------------------------------------------------
     * 3. remove / clear
     * ---------------------------------------------------------------------- */
    @Test
    public void testRemoveElement() {
        CompactLinkedSet<String> set = new CompactLinkedSet<>();
        set.add("x");
        set.add("y");
        assertTrue("Remove must return true for existing element", set.remove("x"));
        assertFalse("Set must no longer contain removed element", set.contains("x"));
        assertEquals("Size must reflect removal", 1, set.size());
        assertTrue("Remaining element must still be present", set.contains("y"));
    }

    @Test
    public void testClearEmptiesSet() {
        CompactLinkedSet<Integer> set = new CompactLinkedSet<>();
        set.add(1);
        set.add(2);
        set.add(3);
        assertFalse("Set must not be empty before clear", set.isEmpty());
        set.clear();
        assertTrue("Set must be empty after clear", set.isEmpty());
        assertEquals("Size must be 0 after clear", 0, set.size());
    }

    /* ----------------------------------------------------------------------
     * 4. Protected factory methods – ensure LinkedHashSet is used
     * ---------------------------------------------------------------------- */
    @Test
    public void testGetNewSetReturnsLinkedHashSet() {
        ExposedCompactLinkedSet<String> set = new ExposedCompactLinkedSet<>();
        Set<String> newSet = set.exposeGetNewSet();
        assertThat("Factory must return a LinkedHashSet", newSet, instanceOf(LinkedHashSet.class));
    }

    @Test
    public void testGetNewSetWithSizeParameterReturnsLinkedHashSet() {
        ExposedCompactLinkedSet<String> set = new ExposedCompactLinkedSet<>();
        Set<String> newSet = set.exposeGetNewSet(10);
        assertThat("Factory with size must return a LinkedHashSet", newSet, instanceOf(LinkedHashSet.class));
    }

    /* ----------------------------------------------------------------------
     * 5. Insertion‑order preservation once size exceeds compactSize()
     * ---------------------------------------------------------------------- */
    @Test
    public void testInsertionOrderIsPreservedBeyondCompactSize() {
        ExposedCompactLinkedSet<String> set = new ExposedCompactLinkedSet<>();
        int compactSize = set.exposeCompactSize();

        // Add distinct elements: compactSize + 2 ensures we cross the threshold
        List<String> added = new ArrayList<>();
        for (int i = 0; i < compactSize + 2; i++) {
            String elem = "elem-" + i;
            added.add(elem);
            assertTrue("Add should succeed for distinct element " + elem, set.add(elem));
        }

        // Verify iteration order matches the insertion order
        List<String> iterated = new ArrayList<>();
        for (String s : set) {
            iterated.add(s);
        }
        assertEquals("Iteration order must follow insertion order after crossing compactSize",
                     added, iterated);
    }

    /* ----------------------------------------------------------------------
     * 6. Verify that size and iterator work correctly after many operations
     * ---------------------------------------------------------------------- */
    @Test
    public void testMixedOperationsMaintainConsistency() {
        CompactLinkedSet<Integer> set = new CompactLinkedSet<>();
        // Fill the set
        for (int i = 0; i < 20; i++) {
            assertTrue(set.add(i));
        }
        assertEquals(20, set.size());

        // Remove some elements
        for (int i = 0; i < 5; i++) {
            assertTrue(set.remove(i));
        }
        assertEquals(15, set.size());

        // Re‑add a few previously removed elements
        for (int i = 0; i < 5; i++) {
            assertTrue(set.add(i));
        }
        assertEquals(20, set.size());

        // Verify that all expected elements are present
        for (int i = 0; i < 20; i++) {
            assertTrue("Set must contain element " + i, set.contains(i));
        }

        // Verify order: after removals and re‑adds, the re‑added elements appear at the end
        List<Integer> expectedOrder = new ArrayList<>();
        for (int i = 5; i < 20; i++) {          // original elements that survived removal
            expectedOrder.add(i);
        }
        for (int i = 0; i < 5; i++) {           // re‑added elements appear last
            expectedOrder.add(i);
        }

        List<Integer> actualOrder = new ArrayList<>();
        for (Integer val : set) {
            actualOrder.add(val);
        }
        assertEquals("Iteration order must reflect insertion order after mixed ops",
                     expectedOrder, actualOrder);
    }
}
