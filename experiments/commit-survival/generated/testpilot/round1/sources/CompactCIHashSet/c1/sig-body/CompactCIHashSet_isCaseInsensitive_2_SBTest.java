package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactCIHashSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactCIHashSet_isCaseInsensitive_2_SBTest {

    @Test
    public void testIsCaseInsensitive() {
        // Arrange: create an instance of CompactCIHashSet (generic type does not matter for this test)
        CompactCIHashSet<String> set = new CompactCIHashSet<>();

        // Act: invoke the protected method isCaseInsensitive()
        // Since this test class is in the same package, the protected method is directly accessible.
        boolean result = set.isCaseInsensitive();

        // Assert: the method should always return true as per its implementation.
        assertTrue("CompactCIHashSet.isCaseInsensitive() should return true", result);
    }
}
