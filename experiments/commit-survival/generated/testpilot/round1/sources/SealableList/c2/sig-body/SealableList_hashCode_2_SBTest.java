package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.List;

public class SealableList_hashCode_2_SBTest {

    @Test
    public void testHashCode() {
        // Create a mutable backing list and populate it
        List<String> backing = new ArrayList<>();
        backing.add("alpha");
        backing.add("beta");
        backing.add("gamma");

        // Wrap it with SealableList
        SealableList<String> sealable = new SealableList<>(backing);

        // The hashCode of SealableList should delegate to the backing list's hashCode
        assertEquals("HashCode should match backing list's hashCode before sealing",
                     backing.hashCode(),
                     sealable.hashCode());

        // Modify the backing list and verify that the hashCode reflects the change
        backing.add("delta");
        assertEquals("HashCode should reflect changes in the backing list before sealing",
                     backing.hashCode(),
                     sealable.hashCode());

        // Seal the list – further modifications through the SealableList should be prohibited
        sealable.seal();

        // The hashCode should remain stable after sealing (still matches backing list)
        int hashAfterSeal = sealable.hashCode();
        assertEquals("HashCode after sealing should still match backing list's hashCode",
                     backing.hashCode(),
                     hashAfterSeal);

        // Attempting to modify the sealed list should throw UnsupportedOperationException
        try {
            sealable.add("epsilon");
            fail("Expected UnsupportedOperationException when adding to a sealed list");
        } catch (UnsupportedOperationException expected) {
            // expected exception
        }

        // Ensure the hashCode has not changed after the failed modification attempt
        assertEquals("HashCode should remain unchanged after attempted modification of sealed list",
                     hashAfterSeal,
                     sealable.hashCode());

        // Create another SealableList with the same contents and verify hashCodes are equal
        List<String> anotherBacking = new ArrayList<>(backing);
        SealableList<String> anotherSealable = new SealableList<>(anotherBacking);
        assertEquals("Two SealableLists with identical contents should have equal hashCodes",
                     sealable.hashCode(),
                     anotherSealable.hashCode());
    }
}
