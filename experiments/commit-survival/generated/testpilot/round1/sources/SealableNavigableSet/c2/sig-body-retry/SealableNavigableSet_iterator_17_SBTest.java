package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableSet;
import com.cedarsoftware.util.Sealable;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Iterator;
import java.util.TreeSet;
import java.util.List;
import java.util.ArrayList;

public class SealableNavigableSet_iterator_17_SBTest {

    @Test
    public void testIterator() {
        // Create a backing TreeSet and wrap it with SealableNavigableSet
        TreeSet<Integer> backing = new TreeSet<>();
        SealableNavigableSet<Integer> set = new SealableNavigableSet<Integer>(backing);

        // Populate the set
        set.add(1);
        set.add(2);
        set.add(3);
        assertEquals(3, set.size());

        // Verify iterator returns elements in natural order
        Iterator<Integer> it = set.iterator();
        List<Integer> iterated = new ArrayList<>();
        while (it.hasNext()) {
            iterated.add(it.next());
        }
        assertEquals(List.of(1, 2, 3), iterated);

        // Test that remove works before the set is sealed
        it = set.iterator();
        assertTrue(it.hasNext());
        assertEquals(Integer.valueOf(1), it.next());
        it.remove(); // should remove element 1
        assertFalse(set.contains(1));
        assertEquals(2, set.size());

        // Seal the set (the seal method is defined in the Sealable interface)
        ((Sealable) set).seal();

        // Obtain a new iterator after sealing
        it = set.iterator();
        assertTrue(it.hasNext());
        assertEquals(Integer.valueOf(2), it.next());

        // Attempting to remove via iterator should now throw UnsupportedOperationException
        try {
            it.remove();
            fail("Expected UnsupportedOperationException when removing from a sealed set via iterator");
        } catch (UnsupportedOperationException expected) {
            // expected exception
        }

        // Ensure the set content remains unchanged after the failed remove
        assertTrue(set.contains(2));
        assertTrue(set.contains(3));
        assertEquals(2, set.size());
    }
}
