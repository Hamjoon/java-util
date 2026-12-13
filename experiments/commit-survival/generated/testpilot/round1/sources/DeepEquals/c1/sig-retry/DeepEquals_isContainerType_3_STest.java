package com.cedarsoftware.util;

import com.cedarsoftware.util.DeepEquals;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.*;

public class DeepEquals_isContainerType_3_STest {

    @Test
    public void testIsContainerType() {
        // ----- Positive cases (should be recognised as containers) -----
        // Object array
        String[] strArray = {"a", "b"};
        assertTrue("String[] should be a container type", DeepEquals.isContainerType(strArray));

        // Collection implementations
        List<String> list = Arrays.asList("x", "y");
        assertTrue("List should be a container type", DeepEquals.isContainerType(list));

        Set<Integer> set = new HashSet<>(Arrays.asList(1, 2, 3));
        assertTrue("Set should be a container type", DeepEquals.isContainerType(set));

        // Map implementation
        Map<String, Integer> map = new HashMap<>();
        map.put("one", 1);
        assertTrue("Map should be a container type", DeepEquals.isContainerType(map));

        // Iterable (custom implementation)
        Iterable<Double> iterable = new Iterable<Double>() {
            @Override
            public Iterator<Double> iterator() {
                return Collections.emptyIterator();
            }
        };
        assertTrue("Iterable should be a container type", DeepEquals.isContainerType(iterable));

        // Iterator (stand‑alone)
        Iterator<String> iterator = Collections.singletonList("single").iterator();
        assertTrue("Iterator should be a container type", DeepEquals.isContainerType(iterator));

        // Enumeration (legacy container)
        Vector<Integer> vector = new Vector<>(Arrays.asList(4, 5, 6));
        Enumeration<Integer> enumeration = vector.elements();
        assertTrue("Enumeration should be a container type", DeepEquals.isContainerType(enumeration));

        // ----- Negative cases (should NOT be recognised as containers) -----
        // Primitive arrays are NOT considered container types by DeepEquals
        int[] intArray = {1, 2, 3};
        assertFalse("int[] should NOT be a container type", DeepEquals.isContainerType(intArray));

        assertFalse("null should not be a container type", DeepEquals.isContainerType(null));
        assertFalse("String should not be a container type", DeepEquals.isContainerType("hello"));
        assertFalse("Integer should not be a container type", DeepEquals.isContainerType(42));
        assertFalse("Object should not be a container type", DeepEquals.isContainerType(new Object()));
    }
}
