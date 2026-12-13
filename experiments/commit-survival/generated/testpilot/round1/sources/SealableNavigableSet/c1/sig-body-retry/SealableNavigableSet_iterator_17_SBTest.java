package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Method;
import java.util.Iterator;
import java.util.TreeSet;
import java.util.List;
import java.util.ArrayList;

/**
 * Tests for {@link SealableNavigableSet#iterator()}.
 */
public class SealableNavigableSet_iterator_17_SBTest {

    @SuppressWarnings({ "unchecked", "rawtypes" })
    @Test
    public void testIterator() throws Exception {
        // Create a SealableNavigableSet backed by a TreeSet (natural ordering)
        SealableNavigableSet set = new SealableNavigableSet(new TreeSet<Integer>());
        set.add(3);
        set.add(1);
        set.add(2);

        // Verify normal iteration before sealing
        Iterator<Integer> it = set.iterator();
        List<Integer> beforeSeal = new ArrayList<>();
        while (it.hasNext()) {
            beforeSeal.add(it.next());
        }
        // TreeSet orders elements naturally: 1,2,3
        assertEquals("Iteration before seal should return elements in natural order",
                List.of(1, 2, 3), beforeSeal);

        // Seal the set – after this, iterator.remove() must be prohibited.
        // Use reflection so the test compiles even if the seal method is not public
        // or its exact signature differs.
        Method sealMethod = set.getClass().getDeclaredMethod("seal");
        sealMethod.setAccessible(true);
        sealMethod.invoke(set);

        // Obtain a new iterator after sealing
        Iterator<Integer> sealedIt = set.iterator();
        assertTrue("Iterator should have a next element after sealing", sealedIt.hasNext());
        Integer first = sealedIt.next();
        assertEquals("First element after sealing should be the smallest", Integer.valueOf(1), first);

        // Attempt to remove via the iterator – should throw UnsupportedOperationException
        try {
            sealedIt.remove();
            fail("Calling remove() on an iterator of a sealed set must throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }

        // Ensure the iterator can continue to traverse the remaining elements
        List<Integer> afterSeal = new ArrayList<>();
        afterSeal.add(first);
        while (sealedIt.hasNext()) {
            afterSeal.add(sealedIt.next());
        }
        assertEquals("Iteration after seal should still return all elements in order",
                List.of(1, 2, 3), afterSeal);
    }
}
