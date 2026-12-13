package com.cedarsoftware.util;

import org.junit.Test;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

/**
 * Comprehensive JUnit‑4 test suite for {@link CompactSet}.
 * Covers normal usage, edge‑cases and exception handling.
 */
public class CompactSetTest {

    // -----------------------------------------------------------------
    // Helper – reflectively obtain the private 'val' field to verify
    // internal representation (Object[] vs Set) during transition tests.
    // -----------------------------------------------------------------
    private static Object getInternalVal(CompactSet<?> set) throws Exception {
        java.lang.reflect.Field f = CompactSet.class.getDeclaredField("val");
        f.setAccessible(true);
        return f.get(set);
    }

    // -----------------------------------------------------------------
    // 1. Constructors & basic size / isEmpty
    // -----------------------------------------------------------------
    @Test
    public void testEmptyConstructorAndSize() {
        CompactSet<String> set = new CompactSet<>();
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
    }

    @Test
    public void testConstructorFromCollection() {
        List<String> src = new ArrayList<>();
        src.add("a"); src.add("b");
        CompactSet<String> set = new CompactSet<>(src);
        assertEquals(2, set.size());
        assertTrue(set.contains("a"));
        assertTrue(set.contains("b"));
    }

    @Test(expected = NullPointerException.class)
    public void testConstructorWithNullCollection() {
        new CompactSet<String>(null);
    }

    // -----------------------------------------------------------------
    // 2. add() – normal, duplicate, null, transition to Set
    // -----------------------------------------------------------------
    @Test
    public void testAddAndContains() {
        CompactSet<String> set = new CompactSet<>();
        assertTrue(set.add("a"));
        assertTrue(set.contains("a"));
        assertFalse(set.add("a")); // duplicate
    }

    @Test
    public void testAddNullElement() {
        CompactSet<String> set = new CompactSet<>();
        assertTrue(set.add(null));
        assertTrue(set.contains(null));
        assertEquals(1, set.size());
    }

    @Test
    public void testTransitionToSet() throws Exception {
        CompactSet<Integer> set = new CompactSet<>();
        // Fill up to compactSize() == 80
        for (int i = 0; i < 80; i++) {
            assertTrue(set.add(i));
        }
        // Still using the internal Object[]
        assertTrue(getInternalVal(set) instanceof Object[]);
        // 81st element forces switch to a Set
        assertTrue(set.add(80));
        assertTrue(getInternalVal(set) instanceof Set);
        assertEquals(81, set.size());
    }

    // -----------------------------------------------------------------
    // 3. remove() – normal, only element, non‑existent, transition back
    // -----------------------------------------------------------------
    @Test
    public void testRemoveOnlyElement() {
        CompactSet<String> set = new CompactSet<>();
        set.add("only");
        assertTrue(set.remove("only"));
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
    }

    @Test
    public void testRemoveNonExisting() {
        CompactSet<String> set = new CompactSet<>();
        set.add("x");
        assertFalse(set.remove("y"));
        assertEquals(1, set.size());
    }

    @Test
    public void testTransitionBackToArray() throws Exception {
        CompactSet<Integer> set = new CompactSet<>();
        // Create a Set‑backed CompactSet (81 elements)
        for (int i = 0; i < 81; i++) {
            set.add(i);
        }
        assertTrue(getInternalVal(set) instanceof Set);
        // Remove one element → size becomes 80 → should switch back to Object[]
        assertTrue(set.remove(0));
        assertTrue(getInternalVal(set) instanceof Object[]);
        assertEquals(80, set.size());
    }

    // -----------------------------------------------------------------
    // 4. iterator() – normal iteration, snapshot semantics, illegal remove
    // -----------------------------------------------------------------
    @Test
    public void testIteratorBasic() {
        CompactSet<String> set = new CompactSet<>();
        set.add("a"); set.add("b");
        Iterator<String> it = set.iterator();
        List<String> collected = new ArrayList<>();
        while (it.hasNext()) {
            collected.add(it.next());
        }
        assertThat(collected, Matchers.containsInAnyOrder("a", "b"));
    }

    @Test
    public void testIteratorRemoveBeforeNext() {
        CompactSet<String> set = new CompactSet<>();
        set.add("a");
        Iterator<String> it = set.iterator();
        it.remove(); // should throw IllegalStateException
    }

    @Test(expected = IllegalStateException.class)
    public void testIteratorRemoveBeforeNextThrows() {
        CompactSet<String> set = new CompactSet<>();
        set.add("a");
        Iterator<String> it = set.iterator();
        it.remove(); // illegal, no next() called yet
    }

    @Test
    public void testIteratorRemoveAfterNext() {
        CompactSet<String> set = new CompactSet<>();
        set.add("a"); set.add("b");
        Iterator<String> it = set.iterator();
        assertEquals("a", it.next());
        it.remove();                     // removes "a"
        assertFalse(set.contains("a"));
        assertEquals(1, set.size());
    }

    @Test
    public void testIteratorSnapshot() {
        CompactSet<String> set = new CompactSet<>();
        set.add("a"); set.add("b");
        Iterator<String> it = set.iterator(); // snapshot of {"a","b"}
        set.add("c");                         // modify after iterator creation
        List<String> collected = new ArrayList<>();
        while (it.hasNext()) {
            collected.add(it.next());
        }
        // Snapshot must NOT contain "c"
        assertThat(collected, Matchers.containsInAnyOrder("a", "b"));
        assertEquals(3, set.size());
    }

    // -----------------------------------------------------------------
    // 5. clear()
    // -----------------------------------------------------------------
    @Test
    public void testClear() {
        CompactSet<Integer> set = new CompactSet<>();
        set.add(1); set.add(2);
        set.clear();
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
        assertFalse(set.contains(1));
    }

    // -----------------------------------------------------------------
    // 6. case‑sensitivity (default is case‑sensitive)
    // -----------------------------------------------------------------
    @Test
    public void testCaseSensitivity() {
        CompactSet<String> set = new CompactSet<>();
        set.add("Hello");
        assertTrue(set.contains("Hello"));
        assertFalse(set.contains("hello"));
    }

    // -----------------------------------------------------------------
    // 7. Illegal compactSize (<2) triggers IllegalStateException in ctor
    // -----------------------------------------------------------------
    @Test(expected = IllegalStateException.class)
    public void testIllegalCompactSize() {
        new CompactSet<String>() {
            @Override
            protected int compactSize() { return 1; }
        };
    }
}
