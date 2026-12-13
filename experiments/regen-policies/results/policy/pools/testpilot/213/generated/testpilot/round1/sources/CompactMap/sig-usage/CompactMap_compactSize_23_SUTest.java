package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

/**
 * Tests for the protected {@code compactSize()} method of {@link CompactMap}.
 * The test uses reflection to access the method and verifies that the value
 * configured via the builder is returned correctly.
 */
public class CompactMap_compactSize_23_SUTest {

    @Test
    public void testCompactSize() throws Exception {
        // Arrange: build a CompactMap with a known compactSize value
        int expectedCompactSize = 65;
        CompactMap<String, Object> map = CompactMap.<String, Object>builder()
                .compactSize(expectedCompactSize)
                .build();

        // Act: use reflection to invoke the protected compactSize() method
        Method compactSizeMethod = CompactMap.class.getDeclaredMethod("compactSize");
        compactSizeMethod.setAccessible(true);
        int actualCompactSize = (int) compactSizeMethod.invoke(map);

        // Assert: the returned value matches the one supplied to the builder
        assertEquals("compactSize() should return the value set via the builder",
                expectedCompactSize, actualCompactSize);
    }
}
