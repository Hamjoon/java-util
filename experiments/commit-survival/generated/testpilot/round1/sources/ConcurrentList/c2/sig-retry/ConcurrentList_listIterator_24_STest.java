package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ListIterator;

public class ConcurrentList_listIterator_24_STest {

    @Test
    public void testListIterator() {
        // Prepare a list with known elements
        ConcurrentList<String> list = new ConcurrentList<>();
        list.add("a");
        list.add("b");
        list.add("c");

        // -------------------------------------------------
        // 1. Basic forward iteration from the start (index 0)
        // -------------------------------------------------
        ListIterator<String> it = list.listIterator();
        assertTrue("Iterator should have a next element", it.hasNext());
        assertEquals("First element should be 'a'", "a", it.next());
        assertEquals("Next index after one next() call should be 1", 1, it.nextIndex());

        // Verify backward navigation works after moving forward
        assertTrue("Iterator should have a previous element", it.hasPrevious());
        assertEquals("Previous element should be the one just returned ('a')", "a", it.previous());
        // After moving back to the start, previousIndex should be -1 per ListIterator contract
        assertEquals("Previous index after moving back should be -1", -1, it.previousIndex());

        // -------------------------------------------------
        // 2. Iterator starting at a specific index (2)
        // -------------------------------------------------
        ListIterator<String> it2 = list.listIterator(2);
        assertTrue("Iterator at index 2 should have a next element", it2.hasNext());
        assertEquals("Element at index 2 should be 'c'", "c", it2.next());
        assertFalse("No more elements after the last one", it2.hasNext());

        // Backward navigation from the end
        assertTrue("Iterator should have a previous element after reaching the end", it2.hasPrevious());
        assertEquals("Previous element should be 'c'", "c", it2.previous());
        assertEquals("Previous element now should be 'b'", "b", it2.previous());

        // -------------------------------------------------
        // 3. Remove via iterator and verify list state
        // -------------------------------------------------
        ListIterator<String> it3 = list.listIterator();
        assertEquals("First element to remove is 'a'", "a", it3.next());
        it3.remove(); // remove the element just returned

        // List should now contain only "b" and "c"
        assertEquals("List size should be 2 after removal", 2, list.size());
        assertEquals("First element should now be 'b'", "b", list.get(0));
        assertEquals("Second element should now be 'c'", "c", list.get(1));

        // -------------------------------------------------
        // 4. Illegal index handling
        // -------------------------------------------------
        try {
            list.listIterator(5);
            fail("Expected IndexOutOfBoundsException for index beyond list size");
        } catch (IndexOutOfBoundsException expected) {
            // Expected exception – test passes
        }
    }
}
