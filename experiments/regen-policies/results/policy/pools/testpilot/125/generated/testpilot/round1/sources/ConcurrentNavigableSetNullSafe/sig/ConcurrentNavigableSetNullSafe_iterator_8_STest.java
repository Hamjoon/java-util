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
 *       treated as the smallest element.</li>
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

        // Verify the iterator yields the elements in sorted order: null, "a", "b".
        assertTrue("Iterator should have a first element", it.hasNext());
        assertNull("First element should be null", it.next());

        assertTrue("Iterator should have a second element", it.hasNext());
        assertEquals("Second element should be \"a\"", "a", it.next());

        assertTrue("Iterator should have a third element", it.hasNext());
        assertEquals("Third element should be \"b\"", "b", it.next());

        assertFalse("Iterator should be exhausted", it.hasNext());

        // Verify that remove() works for a null element.
        Iterator<String> remover = set.iterator();
        assertTrue(remover.hasNext());
        assertNull(remover.next()); // points to the null element
        remover.remove();           // remove the null element

        // After removal, the set must no longer contain null but still contain "a" and "b".
        assertFalse("Set should no longer contain null", set.contains(null));
        assertTrue("Set should still contain \"a\"", set.contains("a"));
        assertTrue("Set should still contain \"b\"", set.contains("b"));
        assertEquals("Set size should be 2 after removal", 2, set.size());
    }
}
