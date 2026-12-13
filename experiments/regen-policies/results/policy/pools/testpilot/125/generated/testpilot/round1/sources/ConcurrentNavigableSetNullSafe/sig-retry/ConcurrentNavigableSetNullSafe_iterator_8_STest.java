package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Iterator;

/**
 * Tests the {@code iterator()} method of {@link ConcurrentNavigableSetNullSafe}.
 * The test verifies that:
 * <ul>
 *   <li>The iterator returns all elements that were added, including {@code null}.</li>
 *   <li>The elements are returned in the natural sorted order, with {@code null}
 *       treated as the greatest element (i.e., it appears last).</li>
 *   <li>The iterator supports {@code remove()} correctly.</li>
 * </ul>
 */
public class ConcurrentNavigableSetNullSafe_iterator_8_STest {

    @Test
    public void testIterator() {
        // Create a null‑safe concurrent navigable set and add elements in unsorted order,
        // including a null element.
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>();
        set.add("b");
        set.add(null);
        set.add("a");

        // Obtain the iterator.
        Iterator<String> it = set.iterator();

        // Verify the iterator yields the elements in sorted order: "a", "b", null.
        assertTrue("Iterator should have a first element", it.hasNext());
        assertEquals("First element should be \"a\"", "a", it.next());

        assertTrue("Iterator should have a second element", it.hasNext());
        assertEquals("Second element should be \"b\"", "b", it.next());

        assertTrue("Iterator should have a third element (null)", it.hasNext());
        assertNull("Third element should be null", it.next());

        assertFalse("Iterator should be exhausted", it.hasNext());

        // Verify that remove() works for the null element.
        Iterator<String> remover = set.iterator();
        // Advance to the null element (which is the last one in this ordering).
        while (remover.hasNext()) {
            String val = remover.next();
            if (val == null) {
                remover.remove(); // remove the null element
                break;
            }
        }

        // After removal, the set must no longer contain null but still contain "a" and "b".
        assertFalse("Set should no longer contain null", set.contains(null));
        assertTrue("Set should still contain \"a\"", set.contains("a"));
        assertTrue("Set should still contain \"b\"", set.contains("b"));
        assertEquals("Set size should be 2 after removal", 2, set.size());
    }
}
