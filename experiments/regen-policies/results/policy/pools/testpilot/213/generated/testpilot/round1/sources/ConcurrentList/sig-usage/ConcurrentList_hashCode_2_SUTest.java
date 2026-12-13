package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_hashCode_2_SUTest {

    @Test
    public void testHashCode() {
        // Create two lists with identical contents
        ConcurrentList<Integer> listA = new ConcurrentList<>();
        ConcurrentList<Integer> listB = new ConcurrentList<>();

        listA.add(10);
        listA.add(20);
        listA.add(30);

        listB.add(10);
        listB.add(20);
        listB.add(30);

        // Hash codes must be equal for equal contents
        assertEquals("Hash codes should match for lists with identical elements", listA.hashCode(), listB.hashCode());

        // Changing the content of one list must change its hash code
        int originalHash = listA.hashCode();
        listA.add(40);
        assertNotEquals("Hash code should change after mutating the list", originalHash, listA.hashCode());

        // Two empty lists should have the same hash code
        ConcurrentList<String> empty1 = new ConcurrentList<>();
        ConcurrentList<String> empty2 = new ConcurrentList<>();
        assertEquals("Empty lists must have identical hash codes", empty1.hashCode(), empty2.hashCode());

        // Verify that hash code is consistent across multiple calls without modification
        int hash1 = listB.hashCode();
        int hash2 = listB.hashCode();
        assertEquals("Hash code must be stable when the list is not modified", hash1, hash2);
    }
}
