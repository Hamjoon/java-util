package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.NoSuchElementException;

/**
 * Tests for {@link SealableNavigableSet#pollFirst()}.
 */
public class SealableNavigableSet_pollFirst_32_STest {

    @Test
    public void testPollFirst() {
        // Create a mutable SealableNavigableSet and populate it
        SealableNavigableSet<Integer> set = new SealableNavigableSet<>();
        assertTrue(set.add(5));
        assertTrue(set.add(1));
        assertTrue(set.add(3));

        // Verify the natural ordering is respected
        assertEquals(Integer.valueOf(1), set.first());

        // pollFirst should return the smallest element and remove it
        Integer first = set.pollFirst();
        assertEquals(Integer.valueOf(1), first);
        assertFalse(set.contains(1));
        assertEquals(2, set.size());

        // The new first element should now be 3
        assertEquals(Integer.valueOf(3), set.first());

        // Seal the set – further mutating operations must fail
        set.seal();

        // After sealing, pollFirst must throw an IllegalStateException
        try {
            set.pollFirst();
            fail("Expected IllegalStateException when calling pollFirst on a sealed set");
        } catch (IllegalStateException expected) {
            // expected path
        }

        // The set should remain unchanged after the failed pollFirst
        assertEquals(2, set.size());
        assertTrue(set.contains(3));
        assertTrue(set.contains(5));
    }
}
