package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for the protected {@code compactSize()} method of {@link CompactMap}.
 * The test class resides in the same package, therefore it can invoke the
 * protected method directly.
 */
public class CompactMap_compactSize_23_SBUTest {

    @Test
    public void testCompactSize() {
        // 1. Verify the default compact size when the builder does not set it.
        CompactMap<String, Object> defaultMap = CompactMap.<String, Object>builder().build();

        // The default value is defined by the constant DEFAULT_COMPACT_SIZE in CompactMap.
        // Access it directly (it is public) or via reflection if it were not.
        int expectedDefault = CompactMap.DEFAULT_COMPACT_SIZE;
        assertEquals("Default compactSize should match the constant", expectedDefault, defaultMap.compactSize());

        // 2. Verify that a custom compact size supplied via the builder is honoured.
        int customSize = 123;
        CompactMap<String, Object> customMap = CompactMap.<String, Object>builder()
                                                          .compactSize(customSize)
                                                          .build();

        assertEquals("compactSize should reflect the value supplied to the builder", customSize, customMap.compactSize());

        // 3. Additional sanity check – the size should be a positive integer.
        assertThat("compactSize should be positive", customMap.compactSize(), Matchers.greaterThan(0));
    }
}
