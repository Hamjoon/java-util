package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_compactSize_22_SUTest {

    @Test
    public void testCompactSize() {
        // Arrange – create a CompactMap with a custom compactSize threshold
        final int expectedThreshold = 7;
        CompactMap<String, Object> map = CompactMap.<String, Object>builder()
                .compactSize(expectedThreshold)
                .build();

        // Act – retrieve the compactSize via the protected method (accessible because we are in the same package)
        int actualThreshold = map.compactSize();

        // Assert – the value returned matches the builder configuration
        assertEquals("compactSize should reflect the value supplied to the builder", expectedThreshold, actualThreshold);

        // Add more entries than the threshold to ensure the internal transition does not affect the reported size
        for (int i = 0; i < expectedThreshold + 3; i++) {
            map.put("key" + i, i);
        }

        // The compactSize should remain unchanged after mutations
        assertEquals("compactSize must stay constant after map modifications", expectedThreshold, map.compactSize());
    }
}
