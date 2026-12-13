package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.List;

public class ConcurrentList_hashCode_2_SBTest {

    @Test
    public void testHashCode() {
        // Create an empty ConcurrentList and verify its hashCode matches an empty ArrayList
        ConcurrentList<String> clist = new ConcurrentList<>();
        List<String> expected = new ArrayList<>();
        assertEquals("Hash code of empty list should match", expected.hashCode(), clist.hashCode());

        // Populate both lists with the same elements
        clist.add("alpha");
        clist.add("beta");
        clist.add("gamma");
        expected.add("alpha");
        expected.add("beta");
        expected.add("gamma");
        assertEquals("Hash code after adding elements should match", expected.hashCode(), clist.hashCode());

        // Remove an element and verify hashCode updates accordingly
        clist.remove("beta");
        expected.remove("beta");
        assertEquals("Hash code after removal should match", expected.hashCode(), clist.hashCode());

        // Ensure hashCode is stable when the list is not modified
        int firstHash = clist.hashCode();
        int secondHash = clist.hashCode();
        assertEquals("Hash code should be consistent across calls when unchanged", firstHash, secondHash);
    }
}
