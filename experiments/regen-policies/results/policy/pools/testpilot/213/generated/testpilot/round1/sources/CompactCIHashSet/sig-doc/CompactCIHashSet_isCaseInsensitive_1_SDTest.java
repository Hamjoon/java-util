package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactCIHashSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactCIHashSet_isCaseInsensitive_1_SDTest {

    @Test
    public void testIsCaseInsensitive() throws Exception {
        // Create a regular instance of the set
        CompactCIHashSet<String> set = new CompactCIHashSet<>();

        // The method is protected, so we access it via reflection
        java.lang.reflect.Method method = CompactCIHashSet.class.getDeclaredMethod("isCaseInsensitive");
        method.setAccessible(true);
        boolean caseInsensitive = (boolean) method.invoke(set);

        // Verify that the set reports itself as case‑insensitive
        assertTrue("CompactCIHashSet should report case‑insensitive behavior", caseInsensitive);
    }
}
