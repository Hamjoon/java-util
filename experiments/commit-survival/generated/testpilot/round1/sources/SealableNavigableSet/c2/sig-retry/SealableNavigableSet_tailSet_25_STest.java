package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableSet;
import org.junit.Test;

import java.util.Comparator;
import java.util.NavigableSet;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

/**
 * Tests for {@link SealableNavigableSet#tailSet(Object, boolean)}.
 */
public class SealableNavigableSet_tailSet_25_STest {

    @Test
    public void testTailSet() {
        // Create a SealableNavigableSet and populate it.
        // The constructor requires a Comparator; we use the natural order comparator.
        SealableNavigableSet<Integer> set = new SealableNavigableSet<>(Comparator.naturalOrder());

        for (int i = 1; i <= 5; i++) {
            set.add(i);               // set = [1,2,3,4,5]
        }

        // ---- inclusive = true -------------------------------------------------
        NavigableSet<Integer> tailInc = set.tailSet(3, true);
        // Expected view: [3,4,5]
        assertThat(tailInc, contains(3, 4, 5));
        assertFalse(tailInc.contains(2));
        assertFalse(tailInc.contains(1));

        // Modifying the view should affect the original set
        tailInc.add(6);               // now set = [1,2,3,4,5,6]
        assertTrue(set.contains(6));
        assertTrue(tailInc.contains(6));

        // Removing through the view should affect the original set
        tailInc.remove(3);           // now set = [1,2,4,5,6]
        assertFalse(set.contains(3));
        assertFalse(tailInc.contains(3));

        // ---- inclusive = false ------------------------------------------------
        // Re‑add 3 for the next part of the test
        set.add(3);                  // set = [1,2,3,4,5,6]
        NavigableSet<Integer> tailExc = set.tailSet(3, false);
        // Expected view: [4,5,6]
        assertThat(tailExc, contains(4, 5, 6));
        assertFalse(tailExc.contains(3));
        assertFalse(tailExc.contains(2));

        // Adding through the exclusive view should also affect the original set
        tailExc.add(7);
        assertTrue(set.contains(7));
        assertTrue(tailExc.contains(7));

        // ---- sealing behaviour ------------------------------------------------
        set.seal();                 // make the whole set (and its views) immutable

        // Any mutating operation on the original set should now fail
        try {
            set.add(8);
            fail("Expected IllegalStateException when adding to a sealed set");
        } catch (IllegalStateException ignored) { }

        // Mutating through an existing view should also fail
        try {
            tailInc.add(9);
            fail("Expected IllegalStateException when adding to a view of a sealed set");
        } catch (IllegalStateException ignored) { }

        try {
            tailExc.remove(4);
            fail("Expected IllegalStateException when removing from a view of a sealed set");
        } catch (IllegalStateException ignored) { }

        // The views must still reflect the current (sealed) contents
        assertThat(set, contains(1, 2, 3, 4, 5, 6, 7));
        assertThat(tailInc, contains(4, 5, 6, 7));
        assertThat(tailExc, contains(4, 5, 6, 7));
    }
}
