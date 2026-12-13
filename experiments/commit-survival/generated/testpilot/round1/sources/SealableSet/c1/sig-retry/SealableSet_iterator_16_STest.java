package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableHashSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Tests for {@link SealableSet#iterator()}.
 */
public class SealableSet_iterator_16_STest {

    @Test
    public void testIterator() {
        // Create a SealableSet and populate it
        SealableHashSet<Integer> set = new SealableHashSet<>();
        set.add(1);
        set.add(2);
        set.add(3);

        // 1. Verify that the iterator traverses all elements (order not guaranteed)
        Iterator<Integer> it = set.iterator();
        List<Integer> iterated = new ArrayList<>();
        while (it.hasNext()) {
            iterated.add(it.next());
        }
        assertThat(iterated, Matchers.containsInAnyOrder(1, 2, 3));

        // 2. Verify that iterator.remove() works before the set is sealed
        Iterator<Integer> itRemove = set.iterator();
        assertTrue(itRemove.hasNext());
        Integer first = itRemove.next(); // could be any of the three
        itRemove.remove(); // remove the element returned by next()
        assertEquals(2, set.size());
        assertFalse(set.contains(first));

        // 3. Verify that after sealing the set, iterator.remove() throws
        set.seal();
        Iterator<Integer> itSealed = set.iterator();
        assertTrue(itSealed.hasNext());
        itSealed.next(); // advance to a valid element
        try {
            itSealed.remove();
            fail("Expected UnsupportedOperationException when removing from a sealed set");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }
    }
}
