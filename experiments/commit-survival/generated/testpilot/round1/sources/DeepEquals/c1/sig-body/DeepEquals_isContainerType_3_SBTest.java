package com.cedarsoftware.util;

import com.cedarsoftware.util.DeepEquals;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.*;

public class DeepEquals_isContainerType_3_SBTest {

    @Test
    public void testIsContainerType() {
        // Positive cases – Collection implementations
        List<String> list = new ArrayList<>();
        assertTrue("ArrayList should be recognized as a container", DeepEquals.isContainerType(list));

        Set<Integer> set = new HashSet<>();
        assertTrue("HashSet should be recognized as a container", DeepEquals.isContainerType(set));

        // Positive case – Map implementation
        Map<String, Integer> map = new HashMap<>();
        assertTrue("HashMap should be recognized as a container", DeepEquals.isContainerType(map));

        // Positive case – subclass of Collection
        class MyList extends ArrayList<String> {}
        MyList myList = new MyList();
        assertTrue("Subclass of Collection should be recognized as a container", DeepEquals.isContainerType(myList));

        // Positive case – subclass of Map
        class MyMap extends HashMap<String, String> {}
        MyMap myMap = new MyMap();
        assertTrue("Subclass of Map should be recognized as a container", DeepEquals.isContainerType(myMap));

        // Negative cases – not a Collection or Map
        String str = "hello";
        assertFalse("String should NOT be recognized as a container", DeepEquals.isContainerType(str));

        int[] intArray = new int[]{1, 2, 3};
        assertFalse("Array should NOT be recognized as a container", DeepEquals.isContainerType(intArray));

        Object obj = new Object();
        assertFalse("Plain Object should NOT be recognized as a container", DeepEquals.isContainerType(obj));

        // Negative case – null
        assertFalse("null should NOT be recognized as a container", DeepEquals.isContainerType(null));
    }
}
