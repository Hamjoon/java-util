package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class CompactSet_compactSize_19_SUTest {

    @Test
    public void testCompactSize() throws Exception {
        // Build a CompactSet with a custom compactSize value
        CompactSet<String> set = CompactSet.<String>builder()
                                            .compactSize(10)
                                            .build();

        // The public API does not expose the configured compactSize, so we obtain it
        // via reflection on the private field that stores the value.
        Field compactSizeField = CompactSet.class.getDeclaredField("compactSize");
        compactSizeField.setAccessible(true);
        int actualCompactSize = (int) compactSizeField.get(set);

        // Verify that the compactSize configured via the builder is stored correctly
        assertEquals("The compactSize should match the value supplied to the builder", 10, actualCompactSize);
    }
}
