package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link SealableList#hashCode()}.
 */
public class SealableList_hashCode_2_STest {

    @Test
    public void testHashCode() {
        // Create a SealableList and populate it
        SealableList<String> list = new SealableList<>();
        list.add("alpha");
        list.add("beta");
        list.add("gamma");

        // Compute hash code
        int hashBeforeSeal = list.hashCode();

        // A regular ArrayList with the same elements must have the same hash code
        List<String> arrayList = new ArrayList<>(Arrays.asList("alpha", "beta", "gamma"));
        assertEquals("Hash code should match that of a standard List with identical contents",
                arrayList.hashCode(), hashBeforeSeal);

        // A second SealableList with the same elements should produce the same hash code
        SealableList<String> listCopy = new SealableList<>();
        listCopy.addAll(Arrays.asList("alpha", "beta", "gamma"));
        assertEquals("Two SealableLists with identical contents must have equal hash codes",
                hashBeforeSeal, listCopy.hashCode());

        // Modify the original list (still mutable) and verify that the hash code changes
        list.add("delta");
        int hashAfterModification = list.hashCode();
        assertNotEquals("Hash code must change after the list content changes",
                hashBeforeSeal, hashAfterModification);

        // Seal the list and verify that the hash code remains stable after sealing
        list.seal();
        int hashAfterSeal = list.hashCode();
        assertEquals("Hash code must remain the same after sealing (no further modifications allowed)",
                hashAfterModification, hashAfterSeal);
    }
}
