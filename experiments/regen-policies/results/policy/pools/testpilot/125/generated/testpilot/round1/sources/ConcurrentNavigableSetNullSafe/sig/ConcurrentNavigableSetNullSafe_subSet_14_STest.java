package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;

import java.util.SortedSet;

import static org.junit.Assert.*;

public class ConcurrentNavigableSetNullSafe_subSet_14_STest {

    @Test
    public void testSubSet() {
        // Create a null‑safe concurrent navigable set with natural ordering
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>();

        // Populate the set
        set.add("a");
        set.add("b");
        set.add("c");
        set.add("d");
        set.add("e");

        // Obtain a subset from "b" (inclusive) to "d" (exclusive)
        SortedSet<String> sub = set.subSet("b", "d");

        // Verify the subset contains the expected elements
        assertEquals("Subset should contain exactly two elements", 2, sub.size());
        assertTrue("Subset should contain 'b'", sub.contains("b"));
        assertTrue("Subset should contain 'c'", sub.contains("c"));
        assertFalse("Subset should not contain 'd' (upper bound is exclusive)", sub.contains("d"));
        assertFalse("Subset should not contain 'a' (outside lower bound)", sub.contains("a"));

        // Verify that changes to the subset are reflected in the original set
        sub.remove("b");
        assertFalse("Original set should no longer contain 'b' after removal from subset", set.contains("b"));
        assertEquals("Original set size should be reduced by one", 4, set.size());

        // Adding an element through the subset should add it to the original set
        sub.add("b");
        assertTrue("Original set should contain 'b' after adding through subset", set.contains("b"));
        assertEquals("Original set size should be restored", 5, set.size());

        // Verify that the subset view updates accordingly
        assertTrue("Subset should contain the re‑added 'b'", sub.contains("b"));
        assertEquals("Subset size should be back to 2", 2, sub.size());
    }
}
