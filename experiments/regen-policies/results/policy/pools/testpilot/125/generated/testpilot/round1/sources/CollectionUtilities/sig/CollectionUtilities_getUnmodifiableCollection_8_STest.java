package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class CollectionUtilities_getUnmodifiableCollection_8_STest {

    @Test
    public void testGetUnmodifiableCollection() {
        // Prepare a mutable collection
        List<Integer> mutable = new ArrayList<>(Arrays.asList(1, 2, 3));

        // Obtain an unmodifiable view via the utility method
        Collection<Integer> unmodifiable = CollectionUtilities.getUnmodifiableCollection(mutable);

        // The returned collection should not be null and should contain the same elements
        assertNotNull(unmodifiable);
        assertEquals(mutable.size(), unmodifiable.size());
        assertTrue(unmodifiable.containsAll(mutable));

        // The unmodifiable collection must reflect changes made to the original collection
        mutable.add(4);
        assertEquals(4, unmodifiable.size());
        assertTrue(unmodifiable.contains(4));

        // Attempts to modify the unmodifiable collection should throw UnsupportedOperationException
        try {
            unmodifiable.add(5);
            fail("Expected UnsupportedOperationException when adding to unmodifiable collection");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        try {
            unmodifiable.remove(1);
            fail("Expected UnsupportedOperationException when removing from unmodifiable collection");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // Verify that clear also throws
        try {
            unmodifiable.clear();
            fail("Expected UnsupportedOperationException when clearing unmodifiable collection");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // Verify that iterator's remove also throws
        Iterator<Integer> it = unmodifiable.iterator();
        assertTrue(it.hasNext());
        it.next();
        try {
            it.remove();
            fail("Expected UnsupportedOperationException when calling remove() on iterator of unmodifiable collection");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }
}
