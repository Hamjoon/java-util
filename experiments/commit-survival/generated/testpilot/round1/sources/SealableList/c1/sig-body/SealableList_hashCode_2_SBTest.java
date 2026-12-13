package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.List;

public class SealableList_hashCode_2_SBTest {

    @Test
    public void testHashCode() {
        // ----- Test with String elements -----
        SealableList<String> list = new SealableList<>();
        list.add("alpha");
        list.add("beta");
        list.add("gamma");

        List<String> expected = new ArrayList<>();
        expected.add("alpha");
        expected.add("beta");
        expected.add("gamma");

        // hashCode should delegate to the underlying list
        assertEquals("Hash code should match underlying list's hash code before sealing",
                expected.hashCode(), list.hashCode());

        // After sealing, the hash code must stay the same
        list.seal();
        assertEquals("Hash code should remain unchanged after sealing",
                expected.hashCode(), list.hashCode());

        // ----- Test that hashCode reflects mutations before sealing -----
        SealableList<Integer> intList = new SealableList<>();
        intList.add(1);
        intList.add(2);

        List<Integer> expectedInt = new ArrayList<>();
        expectedInt.add(1);
        expectedInt.add(2);

        assertEquals("Hash code should match after initial inserts",
                expectedInt.hashCode(), intList.hashCode());

        // Mutate the list and verify hashCode updates accordingly
        intList.add(3);
        expectedInt.add(3);
        assertEquals("Hash code should update after list mutation",
                expectedInt.hashCode(), intList.hashCode());
    }
}
