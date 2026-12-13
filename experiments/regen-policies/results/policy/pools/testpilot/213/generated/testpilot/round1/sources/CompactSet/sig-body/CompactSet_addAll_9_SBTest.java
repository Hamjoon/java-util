package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class CompactSet_addAll_9_SBTest {

    @Test
    public void testAddAll() {
        // Create a CompactSet and populate it with a couple of elements.
        CompactSet<Integer> set = new CompactSet<>();
        set.add(1);
        set.add(2);

        // 1️⃣ Add a collection that contains both existing and new elements.
        List<Integer> mixed = Arrays.asList(2, 3, 4);
        boolean firstResult = set.addAll(mixed);
        assertTrue("addAll should return true when at least one new element is added", firstResult);
        assertEquals("Set size should reflect only the unique elements added", 4, set.size());
        assertTrue("Set should contain all expected elements after first addAll",
                set.containsAll(Arrays.asList(1, 2, 3, 4)));

        // 2️⃣ Add a collection that contains only elements already present.
        List<Integer> duplicatesOnly = Arrays.asList(1, 2, 3);
        boolean secondResult = set.addAll(duplicatesOnly);
        assertFalse("addAll should return false when no new elements are added", secondResult);
        assertEquals("Set size must remain unchanged when only duplicates are added", 4, set.size());

        // 3️⃣ Add an empty collection.
        List<Integer> empty = Collections.emptyList();
        boolean thirdResult = set.addAll(empty);
        assertFalse("addAll should return false for an empty collection", thirdResult);
        assertEquals("Set size must remain unchanged after adding an empty collection", 4, set.size());
    }
}
