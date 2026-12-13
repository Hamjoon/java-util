package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;
import java.lang.reflect.Field;

public class CompactMap_compactSize_23_SBTest {

    @Test
    public void testCompactSize() throws Exception {
        // Create a CompactMap instance (raw type is sufficient for this test)
        CompactMap map = new CompactMap();

        // Access the protected method compactSize() via reflection
        Method compactSizeMethod = CompactMap.class.getDeclaredMethod("compactSize");
        compactSizeMethod.setAccessible(true);
        int actualSize = (int) compactSizeMethod.invoke(map);

        // Retrieve the expected default value from the protected static field DEFAULT_COMPACT_SIZE
        Field defaultSizeField = CompactMap.class.getDeclaredField("DEFAULT_COMPACT_SIZE");
        defaultSizeField.setAccessible(true);
        int expectedSize = (int) defaultSizeField.get(null);

        // Verify that compactSize() returns the default compact size
        assertEquals("compactSize() should return the default compact size", expectedSize, actualSize);
    }
}
