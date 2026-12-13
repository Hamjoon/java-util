package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Iterator;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link ConcurrentList#iterator()}.
 */
public class ConcurrentList_iterator_11_STest {

    @Test
    public void testIterator() {
        // Create a ConcurrentList and populate it
        ConcurrentList<Integer> list = new ConcurrentList<>();
        list.add(1);
        list.add(2);
        list.add(3);

        // Obtain an iterator snapshot
        Iterator<Integer> iterator = list.iterator();

        // Modify the list after the iterator has been created
        list.add(4);
        list.remove(Integer.valueOf(2));

        // Collect elements returned by the iterator
        List<Integer> iterated = new ArrayList<>();
        while (iterator.hasNext()) {
            iterated.add(iterator.next());
        }

        // The iterator should reflect the state of the list at the moment of its creation:
        // it must contain 1,2,3 and must NOT contain the newly added 4 nor the removed 2.
        assertEquals("Iterator should have three elements", 3, iterated.size());
        assertEquals(Integer.valueOf(1), iterated.get(0));
        assertEquals(Integer.valueOf(2), iterated.get(1));
        assertEquals(Integer.valueOf(3), iterated.get(2));

        // Verify that the underlying list now reflects the modifications
        assertEquals("List should now contain 1,3,4", List.of(1, 3, 4), list);

        // The iterator's remove operation *is* supported for ConcurrentList.
        // Verify that it removes the element returned by next() from the underlying list.
        Iterator<Integer> it2 = list.iterator();
        assertTrue("Iterator should have next element", it2.hasNext());
        Integer first = it2.next();   // should be 1
        it2.remove();                 // remove the element 1 from the list

        // After removal, the list should no longer contain the element that was removed.
        assertEquals("List should now contain 3,4 after iterator.remove()", List.of(3, 4), list);
    }
}
