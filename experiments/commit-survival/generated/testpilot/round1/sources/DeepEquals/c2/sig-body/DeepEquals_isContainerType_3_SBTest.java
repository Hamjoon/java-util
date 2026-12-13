package com.cedarsoftware.util;

import com.cedarsoftware.util.DeepEquals;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import org.mockito.Mockito;

public class DeepEquals_isContainerType_3_SBTest {

    @Test
    public void testIsContainerType() {
        // null is not a container
        assertFalse(DeepEquals.isContainerType(null));

        // Standard Collection implementations
        List<String> list = new ArrayList<>();
        assertTrue(DeepEquals.isContainerType(list));

        Set<Integer> set = new HashSet<>();
        assertTrue(DeepEquals.isContainerType(set));

        // Standard Map implementation
        Map<String, Integer> map = new HashMap<>();
        assertTrue(DeepEquals.isContainerType(map));

        // Arrays are NOT Collections nor Maps
        int[] intArray = {1, 2, 3};
        assertFalse(DeepEquals.isContainerType(intArray));

        // Simple non‑container objects
        assertFalse(DeepEquals.isContainerType("hello"));
        assertFalse(DeepEquals.isContainerType(new Object()));

        // Mockito mocks that implement the container interfaces
        Collection<String> mockCollection = Mockito.mock(Collection.class);
        assertTrue(DeepEquals.isContainerType(mockCollection));

        Map<String, String> mockMap = Mockito.mock(Map.class);
        assertTrue(DeepEquals.isContainerType(mockMap));
    }
}
