package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_subList_26_STest {

    @Test
    public void testSubListUnsupported() {
        // Prepare a list with known contents
        ConcurrentList<Integer> list = new ConcurrentList<>();
        for (int i = 0; i < 10; i++) {
            list.add(i);
        }

        // subList is not implemented – expect UnsupportedOperationException
        try {
            list.subList(2, 5);
            fail("Expected UnsupportedOperationException for subList(2,5)");
        } catch (UnsupportedOperationException ignored) { }

        // empty subList also not supported
        try {
            list.subList(0, 0);
            fail("Expected UnsupportedOperationException for subList(0,0)");
        } catch (UnsupportedOperationException ignored) { }

        // boundary checks – still result in UnsupportedOperationException
        try {
            list.subList(-1, 5);
            fail("Expected UnsupportedOperationException for subList(-1,5)");
        } catch (UnsupportedOperationException ignored) { }

        try {
            list.subList(5, 15);
            fail("Expected UnsupportedOperationException for subList(5,15)");
        } catch (UnsupportedOperationException ignored) { }

        try {
            list.subList(5, 3);
            fail("Expected UnsupportedOperationException for subList(5,3)");
        } catch (UnsupportedOperationException ignored) { }
    }
}
