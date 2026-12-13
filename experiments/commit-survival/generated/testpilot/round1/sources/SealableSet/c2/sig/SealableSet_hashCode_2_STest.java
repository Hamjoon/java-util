package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableSet;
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
        SealableSet<String> empty = new SealableSet<>();
        assertEquals("Empty SealableSet should have hashCode 0", 0, empty.hashCode());

        // 2. Populate a SealableSet and compare its hashCode with a regular HashSet having the same elements
        SealableSet<String> sealable = new SealableSet<>();
        sealable.add("alpha");
        sealable.add("beta");
        sealable.add("gamma");

        Set<String> reference = new HashSet<>();
        reference.add("alpha");
        reference.add("beta");
        reference.add("gamma");

        assertEquals("HashCode should match that of a standard Set with identical elements",
                reference.hashCode(), sealable.hashCode());

        // 3. Changing the contents before sealing must change the hashCode
        int hashBefore = sealable.hashCode();
        sealable.add("delta");
        int hashAfter = sealable.hashCode();
        assertNotEquals("HashCode must change after mutating the set", hashBefore, hashAfter);

        // 4. After sealing, the hashCode must remain stable even if a modification is attempted
        sealable.seal();
        int sealedHash = sealable.hashCode();

        // Attempt to modify – SealableSet throws UnsupportedOperationException when sealed
        try {
            sealable.add("epsilon");
        } catch (UnsupportedOperationException ignored) {
            // Expected – the set is sealed
        }

        assertEquals("HashCode must stay the same after the set is sealed", sealedHash, sealable.hashCode());
    }
}
