package com.cedarsoftware.util;

import com.cedarsoftware.util.Traverser;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class Traverser_traverse_1_STest {

    @Test
    public void testTraverse() {
        // Build a mixed object graph
        List<Object> root = new ArrayList<>();
        root.add("hello");
        root.add(42);

        Map<String, Object> innerMap = new HashMap<>();
        innerMap.put("key", "value");
        root.add(innerMap);

        // Collect visited objects
        final Set<Object> visited = new HashSet<>();

        Traverser.Visitor visitor = new Traverser.Visitor() {
            @Override
            public boolean visit(Object o) {
                visited.add(o);
                return true; // continue traversal
            }

            @Override
            public boolean visit(Object o, String path) {
                visited.add(o);
                return true; // continue traversal
            }
        };

        // Execute traversal
        Traverser.traverse(root, visitor);

        // Verify that all expected objects were visited
        assertTrue("Root list should be visited", visited.contains(root));
        assertTrue("String element should be visited", visited.contains("hello"));
        assertTrue("Integer element should be visited", visited.contains(42));
        assertTrue("Inner map should be visited", visited.contains(innerMap));
        assertTrue("Map key should be visited", visited.contains("key"));
        assertTrue("Map value should be visited", visited.contains("value"));
    }
}
