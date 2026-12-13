package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

public class CompactMap_compactSize_25_STest {

    @Test
    public void testCompactSize() throws Exception {
        // Create a CompactMap and populate it
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);

        // Verify normal size reporting
        assertEquals(3, map.size());

        // Access the protected compactSize() via reflection
        Method compactSizeMethod = CompactMap.class.getDeclaredMethod("compactSize");
        compactSizeMethod.setAccessible(true);

        // compactSize should match the public size()
        int compactSize = (int) compactSizeMethod.invoke(map);
        assertEquals(3, compactSize);

        // Remove an entry and verify sizes shrink accordingly
        map.remove("two");
        assertEquals(2, map.size());

        compactSize = (int) compactSizeMethod.invoke(map);
        assertEquals(2, compactSize);

        // Call the public compact() method (if present) and ensure compactSize stays consistent
        // CompactMap has a public compact() method that reduces internal storage.
        // If the method does not exist, this call is simply ignored.
        try {
            Method compactMethod = CompactMap.class.getMethod("compact");
            compactMethod.invoke(map);
        } catch (NoSuchMethodException ignored) {
            // Some versions may not expose a public compact() method; it's safe to ignore.
        }

        // After compacting, compactSize should still equal the logical size
        compactSize = (int) compactSizeMethod.invoke(map);
        assertEquals(2, compactSize);
    }
}
