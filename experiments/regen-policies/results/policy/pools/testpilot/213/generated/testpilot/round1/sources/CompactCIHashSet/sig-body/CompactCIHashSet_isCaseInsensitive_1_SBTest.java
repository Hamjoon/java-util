package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactCIHashSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

public class CompactCIHashSet_isCaseInsensitive_1_SBTest {

    @Test
    public void testIsCaseInsensitive() throws Exception {
        // Create a CompactCIHashSet instance (generic type does not matter for this test)
        CompactCIHashSet<String> set = new CompactCIHashSet<>();

        // Access the protected isCaseInsensitive() method via reflection
        Method isCaseInsensitiveMethod = CompactCIHashSet.class.getDeclaredMethod("isCaseInsensitive");
        isCaseInsensitiveMethod.setAccessible(true);

        // Invoke the method and verify it returns true
        boolean result = (Boolean) isCaseInsensitiveMethod.invoke(set);
        assertTrue("CompactCIHashSet.isCaseInsensitive() should return true", result);
    }
}
