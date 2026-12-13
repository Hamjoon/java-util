package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Arrays;
import java.util.List;
import java.util.ArrayList;

public class ConcurrentList_iterator_11_SBUTest {

    @Test
    public void testIterator() {
        // Arrange: create a list with three elements
        ConcurrentList<String> list = new ConcurrentList<>();
        list.addAll(Arrays.asList("A", "B", "C"));

        // Act: obtain an iterator snapshot, then mutate the original list
        Iterator<String> snapshotIt = list.iterator();
        list.add("D");          // mutation after iterator creation
        list.remove("A");       // another mutation

        // Collect elements produced by the iterator
        List<String> iterated = new ArrayList<>();
        while (snapshotIt.hasNext()) {
            iterated.add(snapshotIt.next());
        }

        // Assert: iterator reflects the state at the moment of creation (snapshot)
        assertEquals("Iterator should return the original three elements", 
                     Arrays.asList("A", "B", "C"), iterated);

        // The original list now contains the mutated state
        assertEquals("Original list should reflect mutations", 
                     Arrays.asList("B", "C", "D"), list);

        // Verify iterator behavior after exhaustion
        assertFalse("hasNext() must be false after all elements are consumed", snapshotIt.hasNext());
        try {
            snapshotIt.next();
            fail("Calling next() on exhausted iterator should throw NoSuchElementException");
        } catch (NoSuchElementException expected) {
            // expected path
        }
    }
}
