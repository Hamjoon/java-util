package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_contains_5_SBDTest {

    @Test
    public void testContains() {
        // Create a case‑insensitive set and populate it with a few strings
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Hello");
        set.add("World");
        set.add("TeSt");   // mixed case entry

        // Positive checks – different capitalisations should be recognised
        assertTrue("Set should contain 'hello' (different case)", set.contains("hello"));
        assertTrue("Set should contain 'HELLO' (different case)", set.contains("HELLO"));
        assertTrue("Set should contain 'world' (different case)", set.contains("world"));
        assertTrue("Set should contain 'test' (different case)", set.contains("test"));

        // Negative checks – strings not added should not be found
        assertFalse("Set should not contain 'unknown'", set.contains("unknown"));
        assertFalse("Set should not contain empty string", set.contains(""));

        // Null handling – the implementation treats null as absent
        assertFalse("Set should not contain null", set.contains(null));

        // Non‑String objects – should always be false because the set only stores strings
        assertFalse("Set should not contain an Integer", set.contains(123));
        assertFalse("Set should not contain a generic Object", set.contains(new Object()));
    }
}
