package com.cedarsoftware.util;

import com.cedarsoftware.util.Traverser;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class Traverser_traverse_2_SBDTest {

    @Test
    public void testTraverse() {
        // Build a small object graph:
        // root -> List -> [String, Integer]
        // root -> Map -> { "key" -> Integer }
        String str = "skipMe";
        Integer number = 42;

        List<Object> list = new ArrayList<>();
        list.add(str);
        list.add(number);

        Map<String, Object> map = new HashMap<>();
        map.put("key", number);

        // Root object that references both list and map
        Map<String, Object> root = new HashMap<>();
        root.put("list", list);
        root.put("map", map);

        // Visitor that records every visited object (identity based)
        Set<Object> visited = Collections.newSetFromMap(new IdentityHashMap<>());
        Traverser.Visitor visitor = new Traverser.Visitor() {
            @Override
            public void process(Object o) {
                visited.add(o);
            }
        };

        // Skip String class – the string instance should NOT be visited
        Class<?>[] skip = new Class<?>[]{String.class};

        // Execute traversal
        Traverser.traverse(root, skip, visitor);

        // Verify that the root, list, map, and integer were visited
        assertTrue("Root map should be visited", visited.contains(root));
        assertTrue("List should be visited", visited.contains(list));
        assertTrue("Map should be visited", visited.contains(map));
        assertTrue("Integer should be visited", visited.contains(number));

        // Verify that the String instance was NOT visited because it was skipped
        assertFalse("String should be skipped and not visited", visited.contains(str));

        // Verify the total number of distinct visited objects matches expectation
        // Expected distinct objects: root, list, map, integer (4)
        assertEquals("Unexpected number of visited objects", 4, visited.size());
    }
}
