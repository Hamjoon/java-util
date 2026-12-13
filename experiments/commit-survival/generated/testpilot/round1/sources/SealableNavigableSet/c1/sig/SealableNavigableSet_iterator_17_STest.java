package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Iterator;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link SealableNavigableSet#iterator()}.
 */
public class SealableNavigableSet_iterator_17_STest {

    @Test
    public void testIterator() {
        // Create a mutable SealableNavigableSet and populate it with unordered values.
        SealableNavigableSet<Integer> set = new SealableNavigableSet<>();
        set.add(3);
        set.add(1);
        set.add(2);

        // 1. Verify that the iterator returns elements in natural (sorted) order.
        Iterator<Integer> it = set.iterator();
        List<Integer> iterated = new ArrayList<>();
        while (it.hasNext()) {
            iterated.add(it.next());
        }
        assertEquals("Iterator should return elements in sorted order", 
                     List.of(1, 2, 3), iterated);

        // 2. Verify that iterator.remove() works while the set is not sealed.
        it = set.iterator();
        assertTrue("Iterator should have a first element", it.hasNext());
        Integer first = it.next();          // should be 1
        it.remove();                        // remove the element returned by next()
        assertFalse("Set should no longer contain the removed element", set.contains(first));
        assertEquals("Set size should be reduced after remove()", 2, set.size());

        // 3. Seal the set and verify that iterator.remove() now throws
        //    UnsupportedOperationException.
        set.seal(); // make the set immutable

        it = set.iterator();
        assertTrue("Iterator should still have elements after sealing", it.hasNext());
        it.next(); // advance to first element

        try {
            it.remove();
            fail("Expected UnsupportedOperationException when calling remove() on iterator of a sealed set");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }

        // 4. Verify that the iterator still traverses the remaining elements correctly.
        it = set.iterator();
        List<Integer> afterSeal = new ArrayList<>();
        while (it.hasNext()) {
            afterSeal.add(it.next());
        }
        // The set originally contained {1,2,3}; we removed 1 before sealing, so it should now contain {2,3}
        assertEquals("Iterator after sealing should reflect current contents", 
                     List.of(2, 3), afterSeal);
    }
}
