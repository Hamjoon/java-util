package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_remove_10_SBDUTest {

    @Test
    public void testRemove() {
        // Create a set and add case‑variant strings
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Hello");
        set.add("World");
        set.add("TeSt");

        // Removing with a different case should succeed and affect the original entry
        assertTrue("Removing \"hello\" (different case) should return true", set.remove("hello"));
        assertFalse("Set should no longer contain \"Hello\" after removal", set.contains("Hello"));
        assertFalse("Set should no longer contain \"HELLO\" after removal", set.contains("HELLO"));
        // Other elements must remain untouched
        assertTrue(set.contains("World"));
        assertTrue(set.contains("TeSt"));

        // Removing an element that is not present should return false and not change the set
        int sizeBefore = set.size();
        assertFalse("Removing a non‑existent element should return false", set.remove("nonexistent"));
        assertEquals("Set size must remain unchanged after failed removal", sizeBefore, set.size());

        // Verify case‑insensitive removal works for the remaining string
        assertTrue(set.remove("TEST")); // different case of "TeSt"
        assertFalse(set.contains("TeSt"));
        assertEquals("Only \"World\" should remain", 1, set.size());

        // Test removal of a non‑String object (behaves like a normal set)
        CaseInsensitiveSet<Object> mixedSet = new CaseInsensitiveSet<>();
        Integer number = 42;
        mixedSet.add(number);
        assertTrue("Removing the Integer object should succeed", mixedSet.remove(number));
        assertFalse("Set should no longer contain the Integer after removal", mixedSet.contains(number));
        assertFalse("Removing the same Integer again should return false", mixedSet.remove(number));
    }
}
