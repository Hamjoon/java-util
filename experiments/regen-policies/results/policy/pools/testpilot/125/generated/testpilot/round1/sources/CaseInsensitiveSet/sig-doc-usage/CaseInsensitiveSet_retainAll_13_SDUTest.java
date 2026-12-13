package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;

public class CaseInsensitiveSet_retainAll_13_SDUTest {

    @Test
    public void testRetainAll() {
        // Prepare a case‑insensitive set with mixed‑case strings
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.addAll(Arrays.asList("One", "Two", "Three"));

        // 1️⃣ Retain only elements that appear (case‑insensitively) in the supplied collection.
        //    The collection contains "two" (different case) and a value not present in the set.
        Collection<String> retain = Arrays.asList("two", "FOUR");
        boolean changed = set.retainAll(retain);

        // The set should have changed (removed "One" and "Three")
        assertTrue("retainAll should report a change", changed);
        // Only "Two" (case‑insensitively) must remain
        assertEquals("Set should contain exactly one element after retainAll", 1, set.size());
        assertTrue("Set must still contain \"Two\" (case‑insensitive)", set.contains("Two"));
        assertTrue("Set must contain \"two\" (case‑insensitive lookup)", set.contains("two"));
        assertFalse("Set must not contain \"One\"", set.contains("One"));
        assertFalse("Set must not contain \"Three\"", set.contains("Three"));
        // "FOUR" was not originally present, so it must not be added by retainAll
        assertFalse("retainAll must not add new elements", set.contains("FOUR"));

        // 2️⃣ Calling retainAll with a collection that matches the current contents should return false
        boolean unchanged = set.retainAll(Collections.singleton("tWo"));
        assertFalse("retainAll should report no change when the set already matches the collection", unchanged);
        assertEquals("Set size must stay unchanged", 1, set.size());

        // 3️⃣ Passing a null collection must throw NullPointerException
        try {
            set.retainAll(null);
            fail("retainAll(null) should throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
