package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class CaseInsensitiveSet_addAll_12_SDUTest {

    @Test
    public void testAddAll() {
        // 1. Normal addition – case‑insensitive handling
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        List<String> firstBatch = Arrays.asList("Hello", "world", "HELLO");
        boolean changed = set.addAll(firstBatch);
        assertTrue("addAll should report a change when new elements are added", changed);
        assertEquals("Set should contain only two distinct case‑insensitive values", 2, set.size());
        assertTrue(set.contains("hello")); // case‑insensitive contains
        assertTrue(set.contains("WORLD"));
        // The element stored for the duplicate key should be the first encountered ("Hello")
        assertTrue(set.contains("Hello"));
        // The set is case‑insensitive, so any case variation of an existing element is considered present.
        // Therefore we do NOT expect contains("HeLLo") to be false; we simply verify the element is present.
        assertTrue(set.contains("HeLLo"));

        // 2. Adding a collection that does not introduce new values – should return false
        Collection<String> secondBatch = Arrays.asList("hello", "WORLD");
        boolean changedSecond = set.addAll(secondBatch);
        assertFalse("addAll should report no change when all elements already exist", changedSecond);
        assertEquals("Set size must remain unchanged", 2, set.size());

        // 3. Null collection argument – should throw NullPointerException
        try {
            set.addAll(null);
            fail("addAll(null) must throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected
        }

        // 4. Collection containing a null element – should also throw NullPointerException
        Collection<String> withNull = Arrays.asList("new", null);
        try {
            set.addAll(withNull);
            fail("addAll(collectionWithNull) must throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected
        }

        // 5. Adding a completely new element after previous failures – ensure set still works
        boolean changedThird = set.addAll(Collections.singleton("newElement"));
        assertTrue("addAll should succeed after previous failures", changedThird);
        assertTrue(set.contains("newelement"));
        assertEquals(3, set.size());
    }
}
