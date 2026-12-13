package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.NavigableSet;
import java.util.TreeSet;
import java.util.Arrays;

/**
 * Tests for {@link SealableNavigableSet#contains(Object)}.
 */
public class SealableNavigableSet_contains_6_SBTest {

    @Test
    public void testContains() {
        // Create a backing NavigableSet with known elements
        NavigableSet<String> backing = new TreeSet<>(Arrays.asList("alpha", "beta", "gamma"));
        // Wrap it with the SealableNavigableSet under test.
        // Use an explicit generic constructor because the diamond operator cannot infer the type.
        SealableNavigableSet<String> sealableSet = new SealableNavigableSet<String>(backing);

        // Positive case – element that is present
        assertTrue("Set should contain 'beta'", sealableSet.contains("beta"));

        // Negative case – element that is not present
        assertFalse("Set should not contain 'delta'", sealableSet.contains("delta"));

        // Edge case – null (TreeSet does not allow null for natural ordering)
        // The contract of Set#contains permits null; the underlying TreeSet will throw NPE.
        // We verify that the SealableNavigableSet forwards the call and behaves the same.
        try {
            sealableSet.contains(null);
            fail("Expected NullPointerException when checking null on a TreeSet‑backed SealableNavigableSet");
        } catch (NullPointerException expected) {
            // expected behaviour
        }

        // Verify that sealing the set does not affect read‑only operations like contains().
        // The SealableNavigableSet implementation does not expose a public seal() method,
        // so this part of the test is omitted. The contains() behaviour is still validated.

        // After (theoretical) sealing, the same containment checks must still succeed/fail as before.
        assertTrue("After sealing, set should still contain 'alpha'", sealableSet.contains("alpha"));
        assertFalse("After sealing, set should still not contain 'omega'", sealableSet.contains("omega"));
    }
}
