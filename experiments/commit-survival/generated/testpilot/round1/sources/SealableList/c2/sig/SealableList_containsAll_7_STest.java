package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class SealableList_containsAll_7_STest {

    @Test
    public void testContainsAll() {
        // Prepare a SealableList with known elements
        SealableList<Integer> list = new SealableList<>();
        list.addAll(Arrays.asList(1, 2, 3, 4));

        // 1. Sub‑set collection – should return true
        assertTrue("List should contain all elements of the subset",
                list.containsAll(Arrays.asList(2, 3)));

        // 2. Collection containing an element not present – should return false
        assertFalse("List should not contain element 5",
                list.containsAll(Arrays.asList(2, 5)));

        // 3. Empty collection – per Collection contract, should return true
        assertTrue("List should contain all elements of an empty collection",
                list.containsAll(Collections.emptyList()));

        // 4. Null argument – should throw NullPointerException
        try {
            list.containsAll(null);
            fail("Expected NullPointerException when passing null to containsAll");
        } catch (NullPointerException expected) {
            // expected path
        }

        // 5. After sealing the list – containsAll must still work correctly
        list.seal();
        assertTrue("Sealed list should still report true for a contained subset",
                list.containsAll(Arrays.asList(1, 4)));
    }
}
