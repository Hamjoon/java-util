package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

/**
 * Tests the protected {@code compactSize()} method of {@link CompactSet}.
 * The test uses reflection to access the method and verifies that the
 * default value (as defined by {@link CompactMap#DEFAULT_COMPACT_SIZE})
 * is returned when no explicit size is configured, and that a custom
 * size supplied via the builder is correctly reflected.
 */
public class CompactSet_compactSize_19_SBUTest {

    @Test
    public void testCompactSize() throws Exception {
        // 1. Default CompactSet – should use the library default (50)
        CompactSet<String> defaultSet = CompactSet.<String>builder().build();

        // 2. CompactSet with an explicit compact size
        int customSize = 30;
        CompactSet<String> customSet = CompactSet.<String>builder()
                .compactSize(customSize)
                .build();

        // Helper to invoke the protected method via reflection
        Method compactSizeMethod = CompactSet.class.getDeclaredMethod("compactSize");
        compactSizeMethod.setAccessible(true);

        int defaultResult = (int) compactSizeMethod.invoke(defaultSet);
        int customResult  = (int) compactSizeMethod.invoke(customSet);

        // Verify the default matches the constant defined in CompactMap
        assertEquals("Default compactSize should match CompactMap.DEFAULT_COMPACT_SIZE",
                CompactMap.DEFAULT_COMPACT_SIZE, defaultResult);

        // Verify the custom size is honoured
        assertEquals("Custom compactSize should be the value supplied to the builder",
                customSize, customResult);
    }
}
