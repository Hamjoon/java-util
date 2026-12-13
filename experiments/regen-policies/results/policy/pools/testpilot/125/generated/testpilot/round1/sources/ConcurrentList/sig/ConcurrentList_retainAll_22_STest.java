package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.List;

public class ConcurrentList_retainAll_22_STest {

    @Test
    public void testRetainAll() {
        // Setup a list with duplicate and distinct elements
        ConcurrentList<Integer> list = new ConcurrentList<>();
        list.add(1);
        list.add(2);
        list.add(3);
        list.add(2);

        // 1) retain a subset of the elements
        List<Integer> toRetain = Arrays.asList(2, 3, 4);
        boolean changed = list.retainAll(toRetain);
        assertTrue("retainAll should report a change when elements are removed", changed);
        assertEquals("List should contain only the retained elements in original order",
                Arrays.asList(2, 3, 2), list);

        // 2) retain the exact current contents – no change expected
        boolean changedAgain = list.retainAll(Arrays.asList(2, 3, 2));
        assertFalse("retainAll should report no change when the collection already matches", changedAgain);
        assertEquals("List should remain unchanged after retainAll with identical collection",
                Arrays.asList(2, 3, 2), list);

        // 3) passing null should throw NullPointerException (consistent with java.util.List contract)
        try {
            list.retainAll(null);
            fail("Expected NullPointerException when retainAll is called with null");
        } catch (NullPointerException expected) {
            // expected exception – test passes
        }
    }
}
