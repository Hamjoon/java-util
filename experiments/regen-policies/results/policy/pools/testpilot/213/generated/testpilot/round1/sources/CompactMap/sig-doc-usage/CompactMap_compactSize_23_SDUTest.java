package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class CompactMap_compactSize_23_SDUTest {

    @Test
    public void testCompactSize() throws Exception {
        // ----- default CompactMap (no explicit compactSize) -----
        CompactMap<String, Object> defaultMap = CompactMap.<String, Object>builder().build();

        // Use reflection to access the protected compactSize() method
        Method compactSizeMethod = CompactMap.class.getDeclaredMethod("compactSize");
        compactSizeMethod.setAccessible(true);
        int defaultCompactSize = (int) compactSizeMethod.invoke(defaultMap);

        // The library documentation states the default is 50
        assertEquals("Default compactSize should be 50", 50, defaultCompactSize);

        // ----- CompactMap with a custom compactSize via the builder -----
        int customThreshold = 65;
        CompactMap<String, Object> customMap = CompactMap.<String, Object>builder()
                .compactSize(customThreshold)
                .build();

        int customCompactSize = (int) compactSizeMethod.invoke(customMap);
        assertEquals("Custom compactSize should match the value supplied to the builder",
                customThreshold, customCompactSize);

        // ----- Verify that the compactSize does not change after adding entries -----
        // Fill the map beyond the threshold to force a switch to map storage.
        for (int i = 0; i < customThreshold + 10; i++) {
            customMap.put("key" + i, i);
        }
        int afterInsertCompactSize = (int) compactSizeMethod.invoke(customMap);
        assertEquals("compactSize should remain constant after inserts", customThreshold, afterInsertCompactSize);
    }
}
