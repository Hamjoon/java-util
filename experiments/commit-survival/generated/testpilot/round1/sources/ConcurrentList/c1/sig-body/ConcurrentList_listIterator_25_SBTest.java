package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;

public class ConcurrentList_listIterator_25_SBTest {

    @Test(expected = UnsupportedOperationException.class)
    public void testListIterator() {
        // Create a ConcurrentList and add a couple of elements so that the index is valid.
        ConcurrentList<Integer> list = new ConcurrentList<>();
        list.add(1);
        list.add(2);

        // The method is documented to throw UnsupportedOperationException.
        // Verify that the exception is indeed thrown for a valid index.
        list.listIterator(0);
    }
}
