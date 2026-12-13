package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.NavigableSet;
import java.util.concurrent.ConcurrentSkipListSet;

public class ConcurrentNavigableSetNullSafe_tailSet_13_SBTest {

    @Test
    public void testTailSet() {
        // Create a backing ConcurrentSkipListSet (which is naturally sorted)
        ConcurrentSkipListSet<Integer> backing = new ConcurrentSkipListSet<>();
        // Populate it with a few values
        backing.add(1);
        backing.add(2);
        backing.add(3);
        // Wrap it with the null‑safe wrapper (no custom comparator needed)
        ConcurrentNavigableSetNullSafe<Integer> set =
                new ConcurrentNavigableSetNullSafe<>(backing, null);

        // ---- inclusive = true -------------------------------------------------
        NavigableSet<Integer> tailInclusive = set.tailSet(2, true);
        // The tail set should contain the from‑element (2) and everything greater
        assertTrue("Inclusive tail should contain 2", tailInclusive.contains(2));
        assertTrue("Inclusive tail should contain 3", tailInclusive.contains(3));
        assertFalse("Inclusive tail should not contain 1", tailInclusive.contains(1));

        // Adding through the tail set must affect the original set
        tailInclusive.add(4);
        assertTrue("Original set should now contain 4", set.contains(4));
        assertTrue("Tail set should now contain 4", tailInclusive.contains(4));

        // ---- inclusive = false ------------------------------------------------
        NavigableSet<Integer> tailExclusive = set.tailSet(2, false);
        // The from‑element (2) must be excluded
        assertFalse("Exclusive tail should not contain 2", tailExclusive.contains(2));
        // Elements greater than 2 must be present
        assertTrue("Exclusive tail should contain 3", tailExclusive.contains(3));
        assertTrue("Exclusive tail should contain 4", tailExclusive.contains(4));
        // Elements less than 2 must be absent
        assertFalse("Exclusive tail should not contain 1", tailExclusive.contains(1));

        // Verify that modifications via the exclusive tail also reflect back
        tailExclusive.remove(3);
        assertFalse("Original set should no longer contain 3 after removal via tail", set.contains(3));
        assertFalse("Exclusive tail should no longer contain 3 after removal", tailExclusive.contains(3));
    }
}
