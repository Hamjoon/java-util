package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.HashSet;
import java.util.Set;

/**
 * Tests for {@link SealableSet#remove(Object)}.
 */
public class SealableSet_remove_11_SBTest {

    @Test
    public void testRemove() {
        // ----- arrange -----
        // Create a spy backing set so we can verify that its remove method is invoked.
        Set<Integer> backing = Mockito.spy(new HashSet<Integer>());
        SealableSet<Integer> sealable = new SealableSet<>(backing);

        // Populate the set.
        assertTrue(sealable.add(1));
        assertTrue(sealable.add(2));
        assertTrue(sealable.containsAll(java.util.Arrays.asList(1, 2)));

        // ----- act & assert (unsealed) -----
        // Removing an existing element should return true and actually remove it.
        boolean removed = sealable.remove(1);
        assertTrue("remove should return true for an existing element", removed);
        assertFalse("set should no longer contain the removed element", sealable.contains(1));
        // Verify that the backing set's remove method was called exactly once with the correct argument.
        Mockito.verify(backing, Mockito.times(1)).remove(1);

        // Removing a non‑existing element should return false and not affect the set.
        boolean notRemoved = sealable.remove(99);
        assertFalse("remove should return false when the element is not present", notRemoved);
        // No additional interaction with the backing set for the non‑existing element.
        Mockito.verify(backing, Mockito.times(1)).remove(99);

        // ----- act & assert (sealed) -----
        // Seal the set and verify that further removal attempts throw an exception.
        sealable.seal(); // assumes SealableSet has a public seal() method

        try {
            sealable.remove(2);
            fail("Expected IllegalStateException when removing from a sealed set");
        } catch (IllegalStateException expected) {
            // expected path
        }

        // Ensure the backing set was not modified after the sealed removal attempt.
        assertTrue("The element should still be present after a failed removal on a sealed set",
                sealable.contains(2));
        // No additional remove call on the backing set after sealing.
        Mockito.verify(backing, Mockito.times(1)).remove(2);
    }
}
