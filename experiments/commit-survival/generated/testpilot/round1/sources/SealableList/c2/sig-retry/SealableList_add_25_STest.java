package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableList;
import com.cedarsoftware.util.Sealable;
import org.junit.Test;
import static org.junit.Assert.*;

public class SealableList_add_25_STest {

    @Test
    public void testAdd() {
        // Create a new SealableList and populate it with two elements.
        SealableList<String> list = new SealableList<String>();
        list.add("first");
        list.add("third");

        // Insert an element at index 1 and verify the list order.
        list.add(1, "second");
        assertEquals("List size should be 3 after insertion", 3, list.size());
        assertEquals("Element at index 0 should be 'first'", "first", list.get(0));
        assertEquals("Element at index 1 should be 'second'", "second", list.get(1));
        assertEquals("Element at index 2 should be 'third'", "third", list.get(2));

        // Seal the list and verify that further modifications are prohibited.
        ((Sealable) list).seal(); // after this call the list becomes immutable

        try {
            list.add(0, "new");
            fail("Expected IllegalStateException when adding to a sealed list");
        } catch (IllegalStateException expected) {
            // Expected exception – the list is sealed.
        }
    }
}
