package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_contains_5_SBTest {

    @Test
    public void testContains() {
        // Create a case‑insensitive set and populate it with a mixed‑case string
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("HeLLoWorld");

        // The same value in different cases must be reported as present
        assertTrue("Set should contain lower‑case version", set.contains("helloworld"));
        assertTrue("Set should contain upper‑case version", set.contains("HELLOWORLD"));
        assertTrue("Set should contain mixed‑case version", set.contains("HeLlOwOrLd"));

        // A different string must not be reported as present
        assertFalse("Set should not contain an unrelated string", set.contains("goodbye"));

        // Null handling: if null is added it should be found, otherwise not
        assertFalse("Set should not contain null before it is added", set.contains(null));
        set.add(null);
        assertTrue("Set should contain null after it is added", set.contains(null));
        set.remove(null);
        assertFalse("Set should not contain null after it is removed", set.contains(null));
    }
}
