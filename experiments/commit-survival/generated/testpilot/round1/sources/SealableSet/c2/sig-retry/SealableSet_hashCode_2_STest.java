package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashSet;
import java.util.Set;

/**
 * Tests for {@link SealableSet#hashCode()}.
 */
public class SealableSet_hashCode_2_STest {

    @Test
    public void testHashCode() {
        // 1. Empty set should have hash code 0 (as per Set contract)
        SealableSet<String> empty = new SealableSet<String>();
        assertEquals("Empty SealableSet should have hashCode 0", 0, empty.hashCode());

        // 2. Populate a SealableSet and compare its hashCode with a regular HashSet having the same elements
        SealableSet<String> sealable = new SealableSet<String>();
        sealable.add("alpha");
        sealable.add("beta");
        sealable.add("gamma");

        Set<String> reference = new HashSet<String>();
        reference.add("alpha");
        reference.add("beta");
        reference.add("gamma");

        assertEquals("HashCode should match that of a standard Set with identical elements",
                reference.hashCode(), sealable.hashCode());

        // 3. Changing the contents must change the hashCode
        int hashBefore = sealable.hashCode();
        sealable.add("delta");
        int hashAfter = sealable.hashCode();
        assertNotEquals("HashCode must change after mutating the set", hashBefore, hashAfter);

        // 4. The hashCode should remain stable after no further modifications
        int stableHash = sealable.hashCode();
        // No further modifications are performed; just verify stability
        assertEquals("HashCode must stay the same when the set is not modified", stableHash, sealable.hashCode());
    }
}
