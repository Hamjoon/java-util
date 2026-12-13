package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SealableList_remove_26_STest {

    @Test
    public void testRemove() {
        // Arrange: create a mutable SealableList and populate it
        SealableList list = new SealableList();
        list.add("alpha");
        list.add("beta");
        list.add("gamma");

        // Act: remove the element at index 1
        Object removed = list.remove(1);

        // Assert: verify the correct element was returned and the list state is as expected
        assertEquals("beta", removed);
        assertEquals(2, list.size());
        assertEquals("alpha", list.get(0));
        assertEquals("gamma", list.get(1));
    }
}
