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

        // 4. Collection containing a null element should be accepted (null is a valid element)
        List<String> withNull = Arrays.asList("foo", null);
        boolean changedWithNull = set.addAll(withNull);
        assertTrue("addAll should report a change when new elements (including null) are added", changedWithNull);
        assertEquals("Set size must reflect the addition of 'foo' and null", 4, set.size());
        assertTrue("Set should contain 'foo' (case‑insensitive)", set.contains("foo"));
        assertTrue("Set should contain null", set.contains(null));

        // 5. Adding the same collection with null again must not change the set
        boolean changedAgainWithNull = set.addAll(withNull);
        assertFalse("addAll should report no change when all elements (including null) already exist", changedAgainWithNull);
        assertEquals("Set size must remain unchanged after adding duplicates with null", 4, set.size());
    }
}
