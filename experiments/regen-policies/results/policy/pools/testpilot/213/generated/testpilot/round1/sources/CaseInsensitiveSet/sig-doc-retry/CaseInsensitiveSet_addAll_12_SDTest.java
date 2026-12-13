package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;

public class CaseInsensitiveSet_addAll_12_SDTest {

    @Test
    public void testAddAll() {
        // 1. Normal addition – should change the set and be case‑insensitive
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        Collection<String> first = Arrays.asList("Hello", "world");
        boolean changed = set.addAll(first);
        assertTrue("addAll should return true when the set is modified", changed);
        assertEquals("Set should contain two distinct elements", 2, set.size());

        // Verify case‑insensitive containment
        assertTrue("Set must contain \"hello\" irrespective of case", set.contains("hello"));
        assertTrue("Set must contain \"WORLD\" irrespective of case", set.contains("WORLD"));

        // 2. Adding the same collection again – no change expected
        boolean changedAgain = set.addAll(first);
        assertFalse("addAll should return false when nothing is added", changedAgain);
        assertEquals("Set size must stay the same after adding duplicates", 2, set.size());

        // 3. Adding a collection with different case variants – still no change
        Collection<String> caseVariants = Arrays.asList("HELLO", "World");
        boolean changedCase = set.addAll(caseVariants);
        assertFalse("addAll should treat case‑variant strings as duplicates", changedCase);
        assertEquals("Set size must remain unchanged after case‑variant duplicates", 2, set.size());

        // 4. Null collection argument – expect NullPointerException
        try {
            set.addAll(null);
            fail("addAll(null) should throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected
        }

        // 5. Collection containing a null element – expect NullPointerException
        Collection<String> containsNull = Arrays.asList("new", null);
        try {
            set.addAll(containsNull);
            fail("addAll(collectionWithNull) should throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected
        }

        // 6. Verify that after successful additions the set still behaves case‑insensitively
        Collection<String> more = Collections.singletonList("NeW");
        boolean addedMore = set.addAll(more);
        assertTrue("addAll should return true when a genuinely new element is added", addedMore);
        assertEquals("Set should now contain three distinct elements", 3, set.size());
        assertTrue("Set must contain the newly added element irrespective of case", set.contains("new"));
    }
}
