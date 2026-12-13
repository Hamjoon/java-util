package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactSet_hashCode_15_SUTest {

    @Test
    public void testHashCode() {
        // Empty CompactSet should have hash code 0 (consistent with java.util.Set contract)
        CompactSet<String> emptySet = new CompactSet<>();
        assertEquals("Empty set hashCode should be 0", 0, emptySet.hashCode());

        // Two sets with the same elements (different insertion order) must have identical hash codes
        CompactSet<String> setA = new CompactSet<>();
        setA.add("alpha");
        setA.add("beta");
        setA.add("gamma");

        CompactSet<String> setB = new CompactSet<>();
        setB.add("gamma");
        setB.add("alpha");
        setB.add("beta");

        assertEquals("Sets with identical contents must have equal hashCodes", setA.hashCode(), setB.hashCode());

        // Hash code must be stable across multiple invocations when the set is unchanged
        int firstHash = setA.hashCode();
        int secondHash = setA.hashCode();
        assertEquals("Hash code should be stable across calls", firstHash, secondHash);

        // Changing the set should change its hash code
        setA.add("delta");
        int changedHash = setA.hashCode();
        assertNotEquals("Hash code should change after modifying the set", firstHash, changedHash);

        // Removing an element should revert the hash code to the original value
        setA.remove("delta");
        int revertedHash = setA.hashCode();
        assertEquals("Hash code after removal should match original hash code", firstHash, revertedHash);
    }
}
