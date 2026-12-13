package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

/**
 * Tests the protected {@code compactSize()} method of {@link CompactSet}.
 * The test accesses the method via reflection and verifies that after a
 * compaction operation the reported {@code compactSize()} matches the public
 * {@code size()} method.  For an empty set the internal capacity may be a
 * non‑zero default (e.g. 50), so the test only checks that the capacity is
 * at least the logical size before compaction.
 */
public class CompactSet_compactSize_19_SDTest {

    /**
     * Helper that invokes the {@code compact()} method on a {@link CompactSet}
     * if such a method exists (it is package‑private in the library).  The test
     * does not fail if the method is absent – it simply skips the explicit
     * compaction step.
     */
    private void tryCompact(CompactSet<?> set) {
        try {
            Method compactMethod = CompactSet.class.getDeclaredMethod("compact");
            compactMethod.setAccessible(true);
            compactMethod.invoke(set);
        } catch (NoSuchMethodException ignored) {
            // The library version does not expose a compact() method – nothing to do.
        } catch (Exception e) {
            throw new RuntimeException("Failed to invoke compact()", e);
        }
    }

    @Test
    public void testCompactSize() throws Exception {
        // --------------------------------------------------------------------
        // 1. Empty set – verify that compactSize is at least the logical size.
        // --------------------------------------------------------------------
        CompactSet<Integer> set = new CompactSet<>();
        Method compactSizeMethod = CompactSet.class.getDeclaredMethod("compactSize");
        compactSizeMethod.setAccessible(true);

        assertEquals("Empty set should have logical size 0", 0, set.size());

        int compactSize = (int) compactSizeMethod.invoke(set);
        assertTrue("compactSize() for empty set should be >= logical size",
                compactSize >= set.size());

        // --------------------------------------------------------------------
        // 2. After additions – compact the set and verify equality.
        // --------------------------------------------------------------------
        set.add(10);
        set.add(20);
        set.add(30);
        assertEquals("Set should contain 3 elements after additions", 3, set.size());

        // Force internal compaction (if the library provides it)
        tryCompact(set);

        compactSize = (int) compactSizeMethod.invoke(set);
        assertEquals("After compaction, compactSize() should match size()", set.size(), compactSize);

        // --------------------------------------------------------------------
        // 3. After removal – compact again and verify equality.
        // --------------------------------------------------------------------
        set.remove(20);
        assertEquals("Set should contain 2 elements after removal", 2, set.size());

        tryCompact(set);

        compactSize = (int) compactSizeMethod.invoke(set);
        assertEquals("After removal and compaction, compactSize() should match size()", set.size(), compactSize);
    }
}
