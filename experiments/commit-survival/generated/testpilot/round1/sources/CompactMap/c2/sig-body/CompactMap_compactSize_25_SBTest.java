package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

public class CompactMap_compactSize_25_SBTest {

    @Test
    public void testCompactSize() throws Exception {
        // Create a fresh CompactMap instance
        CompactMap<String, String> map = new CompactMap<>();

        // Access the protected compactSize() method via reflection
        Method compactSizeMethod = CompactMap.class.getDeclaredMethod("compactSize");
        compactSizeMethod.setAccessible(true);

        // Invoke the method and capture the result
        int size = (int) compactSizeMethod.invoke(map);

        // According to the implementation comment, the default compact size should be 80
        assertEquals("CompactMap should report a default compact size of 80", 80, size);
    }
}
