package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.Collection;

public class ConcurrentSet_retainAll_15_STest {

    @Test
    public void testRetainAll() {
        // Create a ConcurrentSet with three elements.
        ConcurrentSet<Integer> set = new ConcurrentSet<>();
        set.add(1);
        set.add(2);
        set.add(3);

        // Retain only the elements that are also in the supplied collection.
        Collection<Integer> retainCollection = Arrays.asList(2, 3, 4);
        boolean changed = set.retainAll(retainCollection);

        // The set should have been modified (1 removed) and now contain only 2 and 3.
        assertTrue("retainAll should return true when the set is modified", changed);
        assertEquals("Set should contain exactly two elements after retainAll", 2, set.size());
        assertTrue("Set should contain element 2", set.contains(2));
        assertTrue("Set should contain element 3", set.contains(3));
        assertFalse("Set should no longer contain element 1", set.contains(1));

        // Calling retainAll with a collection that matches the current contents should not modify the set.
        boolean changedAgain = set.retainAll(Arrays.asList(2, 3));
        assertFalse("retainAll should return false when no modification occurs", changedAgain);
        assertEquals("Set size should remain unchanged", 2, set.size());

        // Passing a null collection must throw NullPointerException, matching Set contract.
        try {
            set.retainAll(null);
            fail("Expected NullPointerException when retainAll is called with null");
        } catch (NullPointerException expected) {
            // Expected exception.
        }
    }
}
