package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

public class CompactSet_compactSize_19_SUTest {

    @Test
    public void testCompactSize() throws Exception {
        // Build a CompactSet with a custom compactSize value
        CompactSet<String> set = CompactSet.<String>builder()
                                            .compactSize(10)
                                            .build();

        // Access the protected compactSize() method via reflection
        Method compactSizeMethod = CompactSet.class.getDeclaredMethod("compactSize");
        compactSizeMethod.setAccessible(true);
        int actualCompactSize = (int) compactSizeMethod.invoke(set);

        // Verify that the compactSize configured via the builder is returned
        assertEquals("The compactSize should match the value supplied to the builder", 10, actualCompactSize);
    }
}
