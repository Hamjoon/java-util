package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class CollectionUtilities_getUnmodifiableCollection_8_STest {

    @Test
    public void testGetUnmodifiableCollection() {
        // 1. Normal mutable collection
        List<Integer> mutable = new ArrayList<>(Arrays.asList(1, 2, 3));
        Collection<Integer> unmod = CollectionUtilities.getUnmodifiableCollection(mutable);

        // The returned collection must not be null and must contain the same elements
        assertNotNull(unmod);
        assertEquals(mutable, unmod);

        // 2. The collection must be unmodifiable – any mutating operation should throw
        try {
            unmod.add(4);
            fail("Expected UnsupportedOperationException when adding to unmodifiable collection");
        } catch (UnsupportedOperationException ignored) { }

        try {
            unmod.remove(1);
            fail("Expected UnsupportedOperationException when removing from unmodifiable collection");
        } catch (UnsupportedOperationException ignored) { }

        // 3. Changes to the original collection must be reflected in the unmodifiable view
        mutable.add(4);
        assertTrue(unmod.contains(4));
        mutable.remove(Integer.valueOf(2));
        assertFalse(unmod.contains(2));

        // 4. Null input should throw NullPointerException (as per current implementation)
        try {
            CollectionUtilities.getUnmodifiableCollection(null);
            fail("Expected NullPointerException for null input");
        } catch (NullPointerException ignored) { }
    }
}
