package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class SealableList_subList_16_STest {

    @Test
    public void testSubList() {
        // --------------------------------------------------------------------
        // 1. Build a SealableList with known contents
        // --------------------------------------------------------------------
        SealableList<Integer> list = new SealableList<>();
        for (int i = 0; i < 5; i++) {
            list.add(i);               // list = [0,1,2,3,4]
        }

        // --------------------------------------------------------------------
        // 2. Obtain a sub‑list and verify its size and element order
        // --------------------------------------------------------------------
        java.util.List<Integer> sub = list.subList(1, 4); // expected [1,2,3]
        assertEquals("Sub‑list should contain three elements", 3, sub.size());
        assertThat("Sub‑list elements must match expected order", sub,
                Matchers.contains(1, 2, 3));

        // --------------------------------------------------------------------
        // 3. Mutate the sub‑list and confirm the changes are reflected in the
        //    original SealableList (standard List view semantics)
        // --------------------------------------------------------------------
        sub.set(0, 10);                 // list becomes [0,10,2,3,4]
        assertEquals(Integer.valueOf(10), list.get(1));

        sub.add(20);                    // inserts at the end of the sub‑list
        // sub now = [10,2,3,20]; list becomes [0,10,2,3,20,4]
        assertEquals("Sub‑list size after addition", 4, sub.size());
        assertEquals("Original list size after sub‑list addition", 6, list.size());
        assertEquals(Integer.valueOf(20), list.get(4));

        // --------------------------------------------------------------------
        // 4. Verify that illegal index arguments throw IndexOutOfBoundsException
        // --------------------------------------------------------------------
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

        // --------------------------------------------------------------------
        // 5. (Optional) If SealableList supports sealing, ensure the sub‑list
        //    becomes immutable after sealing the parent list.
        // --------------------------------------------------------------------
        // The SealableList API provides a `seal()` method that makes the list
        // read‑only.  When the parent list is sealed, any view returned by
        // subList() must also reject mutating operations.
        SealableList<Integer> sealable = new SealableList<>();
        sealable.addAll(java.util.Arrays.asList(1, 2, 3, 4, 5));
        java.util.List<Integer> subSealed = sealable.subList(0, 3);
        sealable.seal(); // make the list immutable

        try {
            subSealed.add(99);
            fail("Expected UnsupportedOperationException after sealing the list");
        } catch (UnsupportedOperationException ignored) {
        }
    }
}
