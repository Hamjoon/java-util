package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class SealableList_equals_1_SBTest {

    @Test
    public void testEquals() {
        // Prepare underlying lists
        List<String> listA = new ArrayList<>(Arrays.asList("alpha", "beta"));
        List<String> listB = new ArrayList<>(Arrays.asList("alpha", "beta"));
        List<String> listC = new ArrayList<>(Arrays.asList("gamma", "delta"));

        // Wrap them in SealableList instances
        SealableList<String> sealableA = new SealableList<String>(listA);
        SealableList<String> sealableB = new SealableList<String>(listB);
        SealableList<String> sealableC = new SealableList<String>(listC);

        // 1. Equality with the exact underlying list instance
        assertTrue("SealableList should be equal to its backing list", sealableA.equals(listA));

        // 2. Equality with a different list instance that has the same contents
        assertTrue("SealableList should be equal to another List with same elements", sealableA.equals(listB));

        // 3. Equality with null must be false
        assertFalse("SealableList should not be equal to null", sealableA.equals(null));

        // 4. Equality with an object of unrelated type must be false
        assertFalse("SealableList should not be equal to an unrelated object", sealableA.equals("some string"));

        // 5. Equality with another SealableList (even if underlying lists are equal) must be false
        // because SealableList delegates to list.equals(other) directly.
        assertFalse("SealableList should not be equal to another SealableList", sealableA.equals(sealableB));

        // 6. Equality with a SealableList that wraps a different underlying list must be false
        assertFalse("SealableList should not be equal to a SealableList with different contents", sealableA.equals(sealableC));

        // 7. Changing the underlying list should affect equality results
        listA.add("gamma");
        assertFalse("After mutating the backing list, equality should reflect the change", sealableA.equals(listB));
    }
}
