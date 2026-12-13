package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactCILinkedMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactCILinkedMap_useCopyIterator_3_SBTest {

    @Test
    public void testUseCopyIterator() {
        // Create an instance of the map
        CompactCILinkedMap<String, Integer> map = new CompactCILinkedMap<>();

        // The protected method useCopyIterator() should be accessible because this test
        // class resides in the same package as CompactCILinkedMap.
        boolean copyIteratorEnabled = map.useCopyIterator();

        // By default the implementation returns false, verify that behavior.
        assertFalse("CompactCILinkedMap.useCopyIterator() should return false by default", copyIteratorEnabled);
    }
}
