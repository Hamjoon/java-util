package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_contains_5_STest {

    @Test
    public void testContains() {
        // Create a case‑insensitive set and add a few elements
        CaseInsensitiveSet set = new CaseInsensitiveSet();
        set.add("Hello");
        set.add("World");
        set.add("TeSt");

        // Positive matches – different capitalisations should be recognised
        assertTrue("Set should contain 'hello' (lowercase)", set.contains("hello"));
        assertTrue("Set should contain 'HELLO' (uppercase)", set.contains("HELLO"));
        assertTrue("Set should contain 'World' (exact case)", set.contains("World"));
        assertTrue("Set should contain 'world' (lowercase)", set.contains("world"));
        assertTrue("Set should contain 'test' (lowercase)", set.contains("test"));
        assertTrue("Set should contain 'TEST' (uppercase)", set.contains("TEST"));

        // Negative matches – strings not added should not be found
        assertFalse("Set should not contain 'goodbye'", set.contains("goodbye"));
        assertFalse("Set should not contain 'hello world'", set.contains("hello world"));

        // Non‑String objects should never be considered contained
        assertFalse("Set should not contain an Integer", set.contains(42));
        assertFalse("Set should not contain a generic Object", set.contains(new Object()));

        // Null handling – the set does not accept null, so contains(null) must be false
        assertFalse("Set should not contain null", set.contains(null));
    }
}
