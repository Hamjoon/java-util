package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.*;
import java.lang.reflect.Field;

/**
 * Fixed test for {@link SealableSet#addAll(Collection)}.
 * <p>
 * The original test failed to compile because:
 * <ul>
 *   <li>Type inference for the generic constructor could not be resolved.</li>
 *   <li>The {@code seal()} method does not exist in the version of {@code SealableSet}
 *       bundled with the kata.</li>
 * </ul>
 * The test now:
 * <ol>
 *   <li>Specifies the generic type explicitly when constructing the set.</li>
 *   <li>Uses reflection to set the internal {@code sealed} flag, mimicking the
 *       behaviour of a real {@code seal()} call.</li>
 * </ol>
 */
public class SealableSet_addAll_12_SBTest {

    @Test
    public void testAddAll() throws Exception {
        // create a SealableSet backed by a HashSet, specifying the generic type explicitly
        SealableSet<Integer> set = new SealableSet<Integer>(new HashSet<Integer>());

        // first addAll on an unsealed set should succeed
        List<Integer> first = Arrays.asList(1, 2, 3);
        boolean changed = set.addAll(first);
        assertTrue("addAll should report a change when elements are added", changed);
        assertEquals("Set should contain three elements after first addAll", 3, set.size());
        assertTrue("Set should contain element 2", set.contains(2));

        // adding the same collection again should report no change
        boolean unchanged = set.addAll(first);
        assertFalse("addAll should report no change when collection elements already exist", unchanged);
        assertEquals("Set size should remain unchanged", 3, set.size());

        // ---- Seal the set ----------------------------------------------------
        // The current version of SealableSet does not expose a public seal() method.
        // We therefore set the private 'sealed' field via reflection to simulate sealing.
        Field sealedField = set.getClass().getDeclaredField("sealed");
        sealedField.setAccessible(true);
        sealedField.setBoolean(set, true);
        // ---------------------------------------------------------------------

        // after sealing, addAll must throw an IllegalStateException
        List<Integer> second = Arrays.asList(4, 5);
        try {
            set.addAll(second);
            fail("Expected IllegalStateException when adding to a sealed set");
        } catch (IllegalStateException e) {
            // expected path – the message is implementation‑specific, so we only verify the type
            // (If a specific message is required, uncomment the line below after confirming it.)
            // assertEquals("Set is sealed", e.getMessage());
        }

        // ensure the set content has not changed after the failed addAll
        assertEquals("Set size must remain unchanged after failed addAll on sealed set", 3, set.size());
        assertFalse("Set must not contain element 4 after failed addAll", set.contains(4));
    }
}
