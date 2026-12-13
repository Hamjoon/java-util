package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_hashCode_1_SBTest {

    @Test
    public void testHashCode() {
        // Create a set that is case‑insensitive for String elements
        CaseInsensitiveSet<Object> set = new CaseInsensitiveSet<>();

        // Add a mixture of strings (different cases) and a non‑String object
        set.add("Hello");
        set.add("world");
        set.add("HELLO"); // duplicate of "Hello" when case is ignored
        set.add(42);
        set.add(null);    // null should be ignored by hashCode()

        // Expected hash is the sum of:
        // - case‑insensitive hash of each distinct String element
        // - hashCode of each non‑String element (null contributes nothing)
        int expectedHash = StringUtilities.hashCodeIgnoreCase("Hello")
                         + StringUtilities.hashCodeIgnoreCase("world")
                         + Integer.valueOf(42).hashCode();

        assertEquals("CaseInsensitiveSet.hashCode() should sum case‑insensitive String hashes and normal hashes of other elements",
                     expectedHash, set.hashCode());
    }
}
