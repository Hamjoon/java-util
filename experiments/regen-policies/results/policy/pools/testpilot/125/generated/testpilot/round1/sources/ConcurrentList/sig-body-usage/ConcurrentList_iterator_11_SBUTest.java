package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class ConcurrentList_iterator_11_SBUTest {

    @Test
    public void testIterator() {
        // Create a ConcurrentList and populate it
        ConcurrentList<String> list = new ConcurrentList<>();
        list.addAll(Arrays.asList("A", "B", "C"));

        // Obtain an iterator – this should be a snapshot of the current state
        Iterator<String> iterator = list.iterator();

        // Mutate the list after the iterator has been created
        list.add("D");          // add a new element
        list.remove("A");      // remove an existing element

        // Collect the elements returned by the iterator
        List<String> iteratedElements = new ArrayList<>();
        while (iterator.hasNext()) {
            iteratedElements.add(iterator.next());
        }

        // The iterator must reflect the snapshot taken before the mutations
        assertEquals(Arrays.asList("A", "B", "C"), iteratedElements);

        // The underlying list must reflect the mutations
        assertEquals(Arrays.asList("B", "C", "D"), list);
    }
}
