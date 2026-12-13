package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_hashCode_2_SUTest {

    @Test
    public void testHashCode() {
        // Empty list hash code should be 1 (as defined by List contract)
        ConcurrentList<String> empty1 = new ConcurrentList<>();
        ConcurrentList<String> empty2 = new ConcurrentList<>();
        assertEquals("Empty lists must have identical hash codes", empty1.hashCode(), empty2.hashCode());
        assertEquals("Empty list hash code should be 1", 1, empty1.hashCode());

        // Lists with identical elements must have identical hash codes
        ConcurrentList<Integer> listA = new ConcurrentList<>();
        listA.add(1);
        listA.add(2);
        listA.add(3);

        ConcurrentList<Integer> listB = new ConcurrentList<>();
        listB.add(1);
        listB.add(2);
        listB.add(3);

        assertEquals("Lists with same elements must have same hash code", listA.hashCode(), listB.hashCode());

        // Changing an element should change the hash code
        ConcurrentList<Integer> listC = new ConcurrentList<>();
        listC.add(1);
        listC.add(2);
        listC.add(4); // different last element

        assertNotEquals("Lists with different elements should have different hash codes", listA.hashCode(), listC.hashCode());

        // Hash code must be consistent across multiple invocations when the list is unchanged
        int firstHash = listA.hashCode();
        int secondHash = listA.hashCode();
        assertEquals("Hash code must be stable across calls when list is unchanged", firstHash, secondHash);

        // Lists containing null elements should still produce a deterministic hash code
        ConcurrentList<String> listWithNull1 = new ConcurrentList<>();
        listWithNull1.add("a");
        listWithNull1.add(null);
        listWithNull1.add("c");

        ConcurrentList<String> listWithNull2 = new ConcurrentList<>();
        listWithNull2.add("a");
        listWithNull2.add(null);
        listWithNull2.add("c");

        assertEquals("Lists with identical null elements must have same hash code", listWithNull1.hashCode(), listWithNull2.hashCode());
    }
}
