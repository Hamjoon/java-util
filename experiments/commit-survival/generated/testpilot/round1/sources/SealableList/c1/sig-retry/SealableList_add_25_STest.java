package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class SealableList_add_25_STest {

    @Test
    @SuppressWarnings("unchecked")
    public void testAdd() {
        // Create an empty SealableList (raw type, as the implementation is not generic)
        SealableList list = new SealableList();

        // Add elements at specific positions
        list.add(0, "first");   // list: ["first"]
        list.add(1, "third");   // list: ["first", "third"]
        list.add(1, "second");  // list: ["first", "second", "third"]

        // Verify the list size and order of elements
        assertEquals("List should contain three elements", 3, list.size());
        assertEquals("Element at index 0 should be 'first'", "first", list.get(0));
        assertEquals("Element at index 1 should be 'second'", "second", list.get(1));
        assertEquals("Element at index 2 should be 'third'", "third", list.get(2));

        // Verify that adding at an out‑of‑bounds index throws IndexOutOfBoundsException
        try {
            list.add(5, "outOfBounds");
            fail("Expected IndexOutOfBoundsException when adding at index 5");
        } catch (IndexOutOfBoundsException expected) {
            // expected exception
        }

        // If the SealableList supports sealing, verify that it becomes immutable after sealing.
        // This part is defensive: it will only run if a 'seal' method exists.
        try {
            java.lang.reflect.Method sealMethod = list.getClass().getMethod("seal");
            sealMethod.invoke(list); // seal the list

            try {
                list.add(0, "shouldFail");
                fail("Expected IllegalStateException after sealing the list");
            } catch (IllegalStateException expected) {
                // expected exception
            }
        } catch (NoSuchMethodException ignored) {
            // The SealableList implementation does not provide a seal() method; ignore.
        } catch (Exception e) {
            // Any other reflection‑related exception should cause the test to fail.
            fail("Unexpected exception while invoking seal(): " + e);
        }
    }
}
