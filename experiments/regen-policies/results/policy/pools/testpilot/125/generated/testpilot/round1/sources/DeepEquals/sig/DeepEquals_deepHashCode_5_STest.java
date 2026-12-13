package com.cedarsoftware.util;

import com.cedarsoftware.util.DeepEquals;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.*;

public class DeepEquals_deepHashCode_5_STest {

    @Test
    public void testDeepHashCode() {
        // null should produce 0
        assertEquals(0, DeepEquals.deepHashCode(null));

        // simple immutable objects
        assertEquals(Integer.valueOf(5).hashCode(), DeepEquals.deepHashCode(5));
        assertEquals("test".hashCode(), DeepEquals.deepHashCode("test"));

        // identical primitive arrays
        int[] arr1 = {1, 2, 3};
        int[] arr2 = {1, 2, 3};
        assertEquals(DeepEquals.deepHashCode(arr1), DeepEquals.deepHashCode(arr2));

        // complex nested structure: List -> Map -> Array
        Map<String, Object> map1 = new HashMap<>();
        map1.put("numbers", arr1);
        map1.put("value", "abc");

        Map<String, Object> map2 = new HashMap<>();
        map2.put("numbers", arr2);
        map2.put("value", "abc");

        List<Object> list1 = Arrays.asList(map1, "extra");
        List<Object> list2 = Arrays.asList(map2, "extra");

        // deep hash codes of equivalent structures must be equal
        assertEquals(DeepEquals.deepHashCode(list1), DeepEquals.deepHashCode(list2));

        // modify one element – hash codes should now differ
        map2.put("value", "different");
        assertNotEquals(DeepEquals.deepHashCode(list1), DeepEquals.deepHashCode(list2));
    }
}
