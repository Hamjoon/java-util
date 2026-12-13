package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.List;

public class SealableList_subList_16_STest {

    @Test
    public void testSubList() {
        // Create a SealableList and populate it
        SealableList<Integer> list = new SealableList<>();
        for (int i = 0; i < 5; i++) {
            list.add(i);               // list = [0,1,2,3,4]
        }

        // Obtain a sub‑list view
        List<Integer> sub = list.subList(1, 4); // expected [1,2,3]
        assertEquals("Sub‑list size should be 3", 3, sub.size());
        assertThat("Sub‑list contents", sub, Matchers.contains(1, 2, 3));

        // Mutate through the sub‑list and verify the backing list reflects the change
        sub.set(0, 10);                 // list becomes [0,10,2,3,4]
        assertEquals(Integer.valueOf(10), list.get(1));

        // Remove an element via the sub‑list and verify the backing list updates
        sub.remove(1);                 // removes element '2' -> list = [0,10,3,4]
        assertEquals("Original list size after removal via sub‑list", 4, list.size());
        assertEquals(Integer.valueOf(3), list.get(2));

        // After sealing, any mutating operation on the sub‑list must fail
        list.seal();                    // make the list immutable

        // 1) Attempt to add via sub‑list
        try {
            sub.add(99);
            fail("Expected an exception when adding to a sealed sub‑list");
        } catch (RuntimeException e) {
            // Expected – the concrete type may be IllegalStateException or UnsupportedOperationException
        }

        // 2) Attempt to set via sub‑list
        try {
            sub.set(0, 77);
            fail("Expected an exception when setting on a sealed sub‑list");
        } catch (RuntimeException e) {
            // Expected
        }

        // 3) Attempt to remove via sub‑list
        try {
            sub.remove(0);
            fail("Expected an exception when removing from a sealed sub‑list");
        } catch (RuntimeException e) {
            // Expected
        }

        // Verify that the original list remains unchanged after the failed mutating attempts
        assertThat("Sealed list contents should be unchanged", list, Matchers.contains(0, 10, 3, 4));

        // Out‑of‑bounds subList request must throw IndexOutOfBoundsException
        try {
            list.subList(-1, 2);
            fail("Expected IndexOutOfBoundsException for negative fromIndex");
        } catch (IndexOutOfBoundsException ignored) {
        }

        try {
            list.subList(2, 10);
            fail("Expected IndexOutOfBoundsException for toIndex beyond size");
        } catch (IndexOutOfBoundsException ignored) {
        }

        // fromIndex greater than toIndex should also throw IllegalArgumentException (as per List.subList contract)
        try {
            list.subList(3, 2);
            fail("Expected IllegalArgumentException when fromIndex > toIndex");
        } catch (IllegalArgumentException ignored) {
        }
    }
}
