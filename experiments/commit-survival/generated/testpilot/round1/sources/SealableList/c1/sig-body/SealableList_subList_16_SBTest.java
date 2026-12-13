package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Supplier;

public class SealableList_subList_16_SBTest {

    @Test
    public void testSubList() {
        // Prepare original mutable list
        List<Integer> original = new ArrayList<>(Arrays.asList(1, 2, 3, 4, 5));

        // Supplier that never reports the list as sealed (allow modifications)
        Supplier<Boolean> notSealed = () -> false;

        // Create a SealableList wrapping the original list
        SealableList<Integer> sealable = new SealableList<>(original, notSealed);

        // Obtain a sub‑list view from index 1 (inclusive) to 4 (exclusive)
        List<Integer> sub = sealable.subList(1, 4);

        // Verify that the returned object is itself a SealableList
        assertThat(sub, Matchers.instanceOf(SealableList.class));

        // Verify the contents of the sub‑list are as expected
        assertEquals(Arrays.asList(2, 3, 4), sub);

        // Mutate the sub‑list and ensure the change is reflected in the original list
        sub.set(0, 20); // change 2 -> 20
        assertEquals(Integer.valueOf(20), original.get(1));
        assertEquals(Arrays.asList(20, 3, 4), sub);

        // Add an element to the sub‑list and verify the original list grows accordingly
        sub.add(6);
        // Expected original list after addition: [1, 20, 3, 4, 6, 5]
        List<Integer> expectedOriginal = Arrays.asList(1, 20, 3, 4, 6, 5);
        assertEquals(expectedOriginal, original);

        // Verify the sub‑list now contains the newly added element
        assertEquals(Arrays.asList(20, 3, 4, 6), sub);
    }
}
