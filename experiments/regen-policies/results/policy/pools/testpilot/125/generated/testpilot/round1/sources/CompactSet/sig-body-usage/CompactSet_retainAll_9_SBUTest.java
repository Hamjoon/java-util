package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class CompactSet_retainAll_9_SBUTest {

    @Test
    public void testRetainAll() {
        // 1. Basic retainAll – keep only one element
        CompactSet<String> set = new CompactSet<>();
        set.addAll(Arrays.asList("one", "two", "three"));
        boolean changed = set.retainAll(Collections.singleton("two"));
        assertTrue("retainAll should report a change when elements are removed", changed);
        assertEquals("Set should contain exactly one element after retainAll", 1, set.size());
        assertTrue("Set should still contain the retained element", set.contains("two"));
        assertFalse("Set should not contain removed element 'one'", set.contains("one"));
        assertFalse("Set should not contain removed element 'three'", set.contains("three"));

        // 2. retainAll with a collection that contains all current elements – no change expected
        CompactSet<String> setAll = new CompactSet<>();
        setAll.addAll(Arrays.asList("a", "b"));
        boolean changedAll = setAll.retainAll(Arrays.asList("a", "b"));
        assertFalse("retainAll should report no change when all elements are retained", changedAll);
        assertEquals("Set size should remain unchanged when all elements are retained", 2, setAll.size());
        assertTrue(setAll.containsAll(Arrays.asList("a", "b")));

        // 3. retainAll with an empty collection – set becomes empty
        CompactSet<String> setEmpty = new CompactSet<>();
        setEmpty.addAll(Arrays.asList("x", "y"));
        boolean changedEmpty = setEmpty.retainAll(Collections.emptyList());
        assertTrue("retainAll should report a change when all elements are removed", changedEmpty);
        assertTrue("Set should be empty after retaining an empty collection", setEmpty.isEmpty());

        // 4. retainAll with null argument – should throw NullPointerException
        CompactSet<String> setNull = new CompactSet<>();
        setNull.addAll(Arrays.asList("p", "q"));
        try {
            setNull.retainAll(null);
            fail("retainAll should throw NullPointerException when passed null");
        } catch (NullPointerException expected) {
            // expected path
        }
    }
}
