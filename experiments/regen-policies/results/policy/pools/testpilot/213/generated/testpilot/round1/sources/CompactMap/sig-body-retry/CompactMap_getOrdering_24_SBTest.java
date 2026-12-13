package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

public class CompactMap_getOrdering_24_SBTest {

    @Test
    public void testGetOrdering() throws Exception {
        // Create an instance of CompactMap (raw type is fine for this test)
        CompactMap<Object, Object> map = new CompactMap<>();

        // Use reflection to access the protected getOrdering() method
        Method getOrderingMethod = CompactMap.class.getDeclaredMethod("getOrdering");
        getOrderingMethod.setAccessible(true);

        // Invoke the method on the map instance
        String ordering = (String) getOrderingMethod.invoke(map);

        // The default ordering for a newly created CompactMap should be "unordered"
        assertEquals("unordered", ordering);
    }
}
