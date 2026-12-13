package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashSet;
import java.util.Set;

/**
 * Tests for {@link CompactSet#equals(Object)}.
 */
public class CompactSet_equals_14_STest {

    @Test
    public void testEquals() {
        // --- basic self‑equality -------------------------------------------------
        CompactSet<Integer> self = new CompactSet<>();
        self.add(1);
        self.add(2);
        self.add(3);
        assertTrue("A set must be equal to itself", self.equals(self));

        // --- equality with another CompactSet having the same elements (different order) ---
        CompactSet<Integer> other = new CompactSet<>();
        other.add(3);
        other.add(2);
        other.add(1);
        assertTrue("CompactSet should be equal to another CompactSet with same elements",
                self.equals(other));
        assertTrue("Equality must be symmetric", other.equals(self));

        // --- equality with a standard java.util.Set implementation (HashSet) ----------
        Set<Integer> hash = new HashSet<>();
        hash.add(1);
        hash.add(2);
        hash.add(3);
        assertTrue("CompactSet should be equal to a HashSet with the same elements",
                self.equals(hash));

        // --- inequality when element collections differ -------------------------------
        CompactSet<Integer> different = new CompactSet<>();
        different.add(1);
        different.add(2);
        assertFalse("CompactSet must not be equal to another set with different elements",
                self.equals(different));

        // --- inequality with null ----------------------------------------------------
        assertFalse("CompactSet must not be equal to null", self.equals(null));

        // --- inequality with an object of a different type ----------------------------
        String notASet = "I am not a set";
        assertFalse("CompactSet must not be equal to an object of a different class",
                self.equals(notASet));

        // --- equality of two empty CompactSets ---------------------------------------
        CompactSet<Integer> empty1 = new CompactSet<>();
        CompactSet<Integer> empty2 = new CompactSet<>();
        assertTrue("Two empty CompactSets must be equal", empty1.equals(empty2));
        assertTrue("Equality must be symmetric for empty sets", empty2.equals(empty1));
    }
}
