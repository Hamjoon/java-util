package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactCILinkedSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactCILinkedSet_isCaseInsensitive_1_SBTest {

    @Test
    public void testIsCaseInsensitive() {
        // Arrange: create an instance of the class under test.
        CompactCILinkedSet set = new CompactCILinkedSet();

        // Act: invoke the protected method (accessible because the test class is in the same package).
        boolean result = set.isCaseInsensitive();

        // Assert: the method should return true as per its implementation.
        assertTrue("CompactCILinkedSet.isCaseInsensitive() should return true", result);
    }
}
