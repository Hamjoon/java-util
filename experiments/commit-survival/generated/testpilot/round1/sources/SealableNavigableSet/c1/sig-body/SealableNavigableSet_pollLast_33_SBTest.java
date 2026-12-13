package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.TreeSet;
import java.util.NavigableSet;
import java.util.Arrays;

/**
 * Tests for {@link SealableNavigableSet#pollLast()}.
 */
public class SealableNavigableSet_pollLast_33_SBTest {

    @Test
    public void testPollLast() {
        // ----- set up an unsealed SealableNavigableSet with known elements -----
        NavigableSet<Integer> backing = new TreeSet<>(Arrays.asList(1, 2, 3));
        SealableNavigableSet<Integer> set = new SealableNavigableSet<>(backing);

        // pollLast should return the highest element and remove it from the set
        Integer last = set.pollLast();
        assertEquals(Integer.valueOf(3), last);
        assertFalse("Element 3 should have been removed", set.contains(3));
        assertEquals(2, set.size());

        // ----- seal the set and verify that pollLast now fails -----
        set.seal();

        try {
            set.pollLast();
            fail("Expected an IllegalStateException when calling pollLast on a sealed set");
        } catch (IllegalStateException e) {
            // expected – the set is sealed
            assertThat(e.getMessage(), org.hamcrest.Matchers.containsString("sealed"));
        }
    }
}
