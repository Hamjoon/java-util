package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactCILinkedMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactCILinkedMap_isCaseInsensitive_2_SBTest {

    @Test
    public void testIsCaseInsensitive() {
        // Arrange: create an instance of CompactCILinkedMap
        CompactCILinkedMap<String, String> map = new CompactCILinkedMap<>();

        // Act: invoke the protected method (accessible because the test is in the same package)
        boolean caseInsensitive = map.isCaseInsensitive();

        // Assert: the method should return true as per its implementation
        assertTrue("CompactCILinkedMap.isCaseInsensitive() should return true", caseInsensitive);
    }
}
