package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableSet;
import com.cedarsoftware.util.Sealable;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashSet;
import java.util.Set;

/**
 * Tests the {@link SealableSet#clear()} method.
 * The test verifies that:
 * <ul>
 *   <li>Calling {@code clear()} on an unsealed set empties the set.</li>
 *   <li>Calling {@code clear()} on a sealed set throws an {@link IllegalStateException}.</li>
 * </ul>
 */
public class SealableSet_clear_15_SBTest {

    @Test
    public void testClear() {
        // ----- Scenario 1: clear on an unsealed set -----
        Set<String> backing = new HashSet<>();
        backing.add("alpha");
        backing.add("beta");
        // Explicit type argument to avoid diamond inference issue
        SealableSet<String> sealable = new SealableSet<String>(backing);

        // Ensure the set is initially populated
        assertEquals("Initial size should be 2", 2, sealable.size());

        // Perform clear
        sealable.clear();

        // Verify the set is now empty
        assertTrue("Set should be empty after clear()", sealable.isEmpty());
        assertEquals("Size should be 0 after clear()", 0, sealable.size());

        // ----- Scenario 2: clear on a sealed set -----
        // Re‑populate the set
        sealable.add("gamma");
        sealable.add("delta");
        assertEquals("Re‑populated size should be 2", 2, sealable.size());

        // Seal the set to prohibit further modifications
        ((Sealable) sealable).seal();

        // Attempt to clear and expect an IllegalStateException
        try {
            sealable.clear();
            fail("Expected IllegalStateException when clearing a sealed SealableSet");
        } catch (IllegalStateException expected) {
            // Expected path – optionally verify the message
            assertNotNull("Exception message should not be null", expected.getMessage());
        }
    }
}
