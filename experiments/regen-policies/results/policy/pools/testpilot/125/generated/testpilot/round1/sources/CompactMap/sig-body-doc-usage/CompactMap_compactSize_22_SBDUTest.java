package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

public class CompactMap_compactSize_22_SBDUTest {

    @Test
    public void testCompactSize() throws Exception {
        // Default CompactMap – should use the library default (70)
        CompactMap<String, Object> defaultMap = CompactMap.<String, Object>builder().build();

        // CompactMap with an explicit compactSize set via the builder
        CompactMap<String, Object> customMap = CompactMap.<String, Object>builder()
                                                          .compactSize(55)
                                                          .build();

        // Access the protected compactSize() method via reflection
        Method compactSizeMethod = CompactMap.class.getDeclaredMethod("compactSize");
        compactSizeMethod.setAccessible(true);

        int defaultSize = (int) compactSizeMethod.invoke(defaultMap);
        int customSize = (int) compactSizeMethod.invoke(customMap);

        // Verify that the default threshold matches the documented default (70)
        assertEquals("Default compactSize should be 70", 70, defaultSize);

        // Verify that the custom threshold is honoured
        assertEquals("Custom compactSize should be the value supplied to the builder", 55, customSize);
    }
}
