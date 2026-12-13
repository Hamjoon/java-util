package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ConcurrentList_listIterator_25_SBTest {

    @Test(expected = UnsupportedOperationException.class)
    public void testListIterator() {
        // Create a ConcurrentList instance and populate it with a couple of elements.
        ConcurrentList<Integer> list = new ConcurrentList<>();
        list.add(10);
        list.add(20);

        // The method is documented to throw UnsupportedOperationException.
        // Verify that invoking listIterator with a valid index indeed throws the exception.
        list.listIterator(1);
    }
}
