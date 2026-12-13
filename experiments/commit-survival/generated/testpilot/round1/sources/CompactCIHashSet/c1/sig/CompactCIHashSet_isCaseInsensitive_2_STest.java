package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactCIHashSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

public class CompactCIHashSet_isCaseInsensitive_2_STest {

    @Test
    public void testIsCaseInsensitive() throws Exception {
        // Create an instance of the class under test
        CompactCIHashSet<String> set = new CompactCIHashSet<>();

        // Use reflection to access the protected method
        Method isCaseInsensitiveMethod = CompactCIHashSet.class.getDeclaredMethod("isCaseInsensitive");
        isCaseInsensitiveMethod.setAccessible(true);

        // Invoke the method and capture the result
        boolean result = (Boolean) isCaseInsensitiveMethod.invoke(set);

        // Verify that the method reports the set as case‑insensitive
        assertTrue("CompactCIHashSet should report being case‑insensitive", result);
    }
}
