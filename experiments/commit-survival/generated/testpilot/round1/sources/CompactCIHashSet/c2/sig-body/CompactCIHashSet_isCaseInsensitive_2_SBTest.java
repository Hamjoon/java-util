package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactCIHashSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

/**
 * Tests the protected {@code isCaseInsensitive()} method of {@link CompactCIHashSet}.
 * The method is accessed via reflection because it is not public.
 */
public class CompactCIHashSet_isCaseInsensitive_2_SBTest {

    @Test
    public void testIsCaseInsensitive() throws Exception {
        // Create a plain instance of the set (no elements needed for this test)
        CompactCIHashSet<String> set = new CompactCIHashSet<>();

        // Obtain the protected method via reflection
        Method isCaseInsensitive = CompactCIHashSet.class.getDeclaredMethod("isCaseInsensitive");
        isCaseInsensitive.setAccessible(true);

        // Invoke the method and capture the result
        boolean result = (Boolean) isCaseInsensitive.invoke(set);

        // Verify that the method reports the set as case‑insensitive
        assertTrue("CompactCIHashSet.isCaseInsensitive() should return true", result);
    }
}
