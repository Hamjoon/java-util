package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactCILinkedSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactCILinkedSet_isCaseInsensitive_2_SBTest {

    /**
     * Subclass that makes the protected {@code isCaseInsensitive()} method visible for testing.
     */
    private static class TestableCompactCILinkedSet extends CompactCILinkedSet {
        boolean isCaseInsensitivePublic() {
            return super.isCaseInsensitive();
        }
    }

    @Test
    public void testIsCaseInsensitive() {
        TestableCompactCILinkedSet set = new TestableCompactCILinkedSet();
        assertTrue("CompactCILinkedSet should report case‑insensitive behavior", set.isCaseInsensitivePublic());
    }
}
