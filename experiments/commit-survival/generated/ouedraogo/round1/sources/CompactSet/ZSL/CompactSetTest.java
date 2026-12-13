package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Field;
import java.util.*;

public class CompactSetTest {

    /**
     * Helper to read the private {@code val} field from a CompactSet instance.
     */
    private static Object getInternalVal(CompactSet<?> set) throws Exception {
        Field f = CompactSet.class.getDeclaredField("val");
        f.setAccessible(true);
        return f.get(set);
    }

    /*** Basic empty set behavior ***/
    @Test
    public void testEmptySet() {
        CompactSet<String> set = new CompactSet<>();
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
        assertFalse(set.contains("anything"));
    }

    /*** Adding a single element ***/
    @Test
    public void testAddSingleElement() {
        CompactSet<Integer> set = new CompactSet<>();
        assertTrue(set.add(42));
        assertFalse(set.isEmpty());
        assertEquals(1, set.size());
        assertTrue(set.contains(42));

        Iterator<Integer> it = set.iterator();
        assertTrue(it.hasNext());
        assertEquals(Integer.valueOf(42), it.next());
        assertFalse(it.hasNext());
    }

    /*** Adding duplicate elements ***/
    @Test
    public void testAddDuplicateElement() {
        CompactSet<String> set = new CompactSet<>();
        assertTrue(set.add("foo"));
        assertFalse(set.add("foo")); // duplicate
        assertEquals(1, set.size());
    }

    /*** Adding and removing null values ***/
    @Test
    public void testNullElement() {
        CompactSet<Object> set = new CompactSet<>();
        assertTrue(set.add(null));
        assertTrue(set.contains(null));
        assertEquals(1, set.size());

        assertTrue(set.remove(null));
        assertFalse(set.contains(null));
        assertEquals(0, set.size());
    }

    /*** Iterator remove before next should fail ***/
    @Test(expected = IllegalStateException.class)
    public void testIteratorRemoveBeforeNext() {
        CompactSet<Integer> set = new CompactSet<>();
        set.add(1);
        Iterator<Integer> it = set.iterator();
        it.remove(); // should throw
    }

    /*** Iterator remove after next works ***/
    @Test
    public void testIteratorRemoveAfterNext() {
        CompactSet<String> set = new CompactSet<>();
        set.add("a");
        set.add("b");
        Iterator<String> it = set.iterator();

        assertTrue(it.hasNext());
        String first = it.next();
        it.remove(); // remove first element

        assertEquals(1, set.size());
        assertFalse(set.contains(first));
    }

    /*** Clear operation ***/
    @Test
    public void testClear() {
        CompactSet<Integer> set = new CompactSet<>();
        set.add(1);
        set.add(2);
        set.clear();
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
        assertFalse(set.contains(1));
    }

    /*** Constructor that receives a collection ***/
    @Test
    public void testCollectionConstructor() {
        List<String> list = Arrays.asList("x", "y", "x", "z");
        CompactSet<String> set = new CompactSet<>(list);
        assertEquals(3, set.size());
        assertTrue(set.containsAll(Arrays.asList("x", "y", "z")));
    }

    /*** Transition from array to Set when size exceeds compactSize ***/
    @Test
    public void testArrayToSetTransition() throws Exception {
        // Override compactSize to a small number to trigger transition quickly
        CompactSet<Integer> set = new SmallCompactSet<>();

        // Fill up to compactSize (3) – should stay as Object[]
        assertTrue(set.add(1));
        assertTrue(set.add(2));
        assertTrue(set.add(3));
        assertEquals(3, set.size());

        Object internal = getInternalVal(set);
        assertTrue("Should be an Object[] before threshold", internal instanceof Object[]);

        // Adding one more element forces transition to a Set
        assertTrue(set.add(4));
        assertEquals(4, set.size());

        internal = getInternalVal(set);
        assertTrue("Should be a Set after crossing threshold", internal instanceof Set);
        assertTrue(((Set<?>) internal).containsAll(Arrays.asList(1,2,3,4)));
    }

    /*** Transition back from Set to array when size drops to compactSize ***/
    @Test
    public void testSetToArrayTransitionBack() throws Exception {
        CompactSet<Integer> set = new SmallCompactSet<>();

        // Grow beyond threshold
        for (int i = 1; i <= 4; i++) {
            set.add(i);
        }
        assertEquals(4, set.size());
        assertTrue(getInternalVal(set) instanceof Set);

        // Remove one element – size becomes equal to compactSize (3)
        assertTrue(set.remove(4));
        assertEquals(3, set.size());

        // After removal the internal representation should switch back to Object[]
        Object internal = getInternalVal(set);
        assertTrue("Should have switched back to Object[]", internal instanceof Object[]);
    }

    /*** Verify removal from internal array works correctly ***/
    @Test
    public void testRemoveFromArray() {
        CompactSet<String> set = new CompactSet<>();
        set.add("a");
        set.add("b");
        set.add("c");

        assertTrue(set.remove("b"));
        assertEquals(2, set.size());
        assertFalse(set.contains("b"));
        assertTrue(set.containsAll(Arrays.asList("a","c")));
    }

    /*** Case‑insensitive behavior ***/
    @Test
    public void testCaseInsensitive() {
        CompactSet<String> set = new CaseInsensitiveSet();

        assertTrue(set.add("Hello"));
        // contains should be case‑insensitive
        assertTrue(set.contains("hello"));
        assertTrue(set.contains("HeLLo"));

        // Adding a duplicate with different case must be rejected
        assertFalse(set.add("HELLO"));
        assertEquals(1, set.size());
    }

    /*** getNewSet fallback when the Set implementation lacks an (int) constructor ***/
    @Test
    public void testGetNewSetFallbackUsesTreeSet() throws Exception {
        CompactSet<String> set = new TreeSetCompact<>();

        // compactSize is 2, so adding three elements forces transition to a TreeSet
        assertTrue(set.add("b"));
        assertTrue(set.add("a"));
        assertTrue(set.add("c")); // triggers transition

        Object internal = getInternalVal(set);
        assertTrue("Should be a TreeSet after transition", internal instanceof TreeSet);
        // TreeSet orders elements – verify ordering via iterator
        Iterator<String> it = set.iterator();
        assertEquals("a", it.next());
        assertEquals("b", it.next());
        assertEquals("c", it.next());
    }

    /*** Internal helper subclasses to manipulate compactSize and behavior ***/

    // CompactSet with a tiny compactSize to force internal transitions quickly
    private static class SmallCompactSet<E> extends CompactSet<E> {
        @Override
        protected int compactSize() {
            return 3;
        }
    }

    // Case‑insensitive variant
    private static class CaseInsensitiveSet extends CompactSet<String> {
        @Override
        protected boolean isCaseInsensitive() {
            return true;
        }

        @Override
        protected int compactSize() {
            return 5;
        }
    }

    // Variant that uses TreeSet (which lacks an (int) constructor) to test reflection fallback
    private static class TreeSetCompact<E> extends CompactSet<E> {
        @Override
        protected Set<E> getNewSet() {
            return new TreeSet<>();
        }

        @Override
        protected int compactSize() {
            return 2;
        }
    }
}
