package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

public class CompactMap_getOrdering_24_SBDTest {

    @Test
    public void testGetOrdering() throws Exception {
        // Create a CompactMap using the default constructor.
        CompactMap<String, String> map = new CompactMap<>();

        // Use reflection to access the protected getOrdering() method.
        Method getOrderingMethod = CompactMap.class.getDeclaredMethod("getOrdering");
        getOrderingMethod.setAccessible(true);

        // Invoke the method and capture the result.
        String ordering = (String) getOrderingMethod.invoke(map);

        // The default ordering for a newly‑created CompactMap should be "unordered".
        assertEquals("unordered", ordering);
    }
}
