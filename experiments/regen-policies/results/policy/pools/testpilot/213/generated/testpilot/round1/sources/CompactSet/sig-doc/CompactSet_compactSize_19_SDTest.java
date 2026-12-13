package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

/**
 * Tests the protected {@code compactSize()} method of {@link CompactSet}.
 * The test accesses the method via reflection and verifies that it reports
 * the same size as the public {@code size()} method after various mutations.
 */
public class CompactSet_compactSize_19_SDTest {

    @Test
    public void testCompactSize() throws Exception {
        // Create an empty CompactSet and verify compactSize reports 0
        CompactSet<Integer> set = new CompactSet<>();
        Method compactSizeMethod = CompactSet.class.getDeclaredMethod("compactSize");
        compactSizeMethod.setAccessible(true);

        assertEquals("Empty set should have size 0", 0, set.size());
        int compactSize = (int) compactSizeMethod.invoke(set);
        assertEquals("compactSize() should match size() for empty set", 0, compactSize);

        // Add several elements and verify compactSize matches size()
        set.add(10);
        set.add(20);
        set.add(30);
        assertEquals("Set should contain 3 elements", 3, set.size());
        compactSize = (int) compactSizeMethod.invoke(set);
        assertEquals("compactSize() should match size() after additions", 3, compactSize);

        // Remove an element and verify again
        set.remove(20);
        assertEquals("Set should contain 2 elements after removal", 2, set.size());
        compactSize = (int) compactSizeMethod.invoke(set);
        assertEquals("compactSize() should match size() after removal", 2, compactSize);
    }
}
