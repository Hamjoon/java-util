package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Method;

/**
 * Tests for the protected {@code compactSize()} method of {@link CompactMap}.
 */
public class CompactMap_compactSize_22_SDUTest {

    @Test
    public void testCompactSize() throws Exception {
        // 1. Verify that a custom compact size set via the builder is honoured.
        CompactMap<String, Object> customMap = CompactMap.<String, Object>builder()
                .compactSize(13)
                .build();

        Method compactSizeMethod = CompactMap.class.getDeclaredMethod("compactSize");
        compactSizeMethod.setAccessible(true);
        int customSize = (int) compactSizeMethod.invoke(customMap);
        assertEquals("Custom compact size should be 13", 13, customSize);

        // 2. Verify that the default compact size is used when none is supplied.
        CompactMap<String, Object> defaultMap = CompactMap.<String, Object>builder()
                .build();

        int defaultSize = (int) compactSizeMethod.invoke(defaultMap);
        // The Javadoc states the default is 70.
        assertEquals("Default compact size should be 70", 70, defaultSize);
    }
}
