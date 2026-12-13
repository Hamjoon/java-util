package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;

import static org.junit.Assert.*;

public class CaseInsensitiveSet_addAll_12_SDUTest {

    @Test
    public void testAddAll() {
        // 1. Basic case‑insensitive addition
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        List<String> firstBatch = Arrays.asList("Hello", "world", "HELLO", "World");
        boolean changed = set.addAll(firstBatch);
        assertTrue("addAll should report a change when new elements are added", changed);
        assertEquals("Set should contain only two distinct case‑insensitive values", 2, set.size());
        assertTrue("Set should contain 'hello' (case‑insensitive)", set.contains("hello"));
        assertTrue("Set should contain 'WORLD' (case‑insensitive)", set.contains("WORLD"));

        // 2. Adding the same collection again must not change the set
        boolean changedAgain = set.addAll(firstBatch);
        assertFalse("addAll should report no change when all elements already exist", changedAgain);
        assertEquals("Set size must remain unchanged after adding duplicates", 2, set.size());

        // 3. Null collection argument must throw NPE
        try {
            set.addAll((Collection<String>) null);
            fail("addAll(null) should throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected
        }

        // 4. Collection containing a null element must also throw NPE
        List<String> withNull = Arrays.asList("foo", null);
        try {
            set.addAll(withNull);
            fail("addAll(collectionWithNull) should throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected
        }
    }
}
