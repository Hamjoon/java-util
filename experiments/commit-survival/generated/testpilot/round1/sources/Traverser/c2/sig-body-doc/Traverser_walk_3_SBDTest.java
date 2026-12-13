package com.cedarsoftware.util;

import com.cedarsoftware.util.Traverser;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import java.util.IdentityHashMap;

/**
 * Tests for {@link Traverser#walk(Object, Class[], Traverser.Visitor)}.
 */
public class Traverser_walk_3_SBDTest {

    /** Simple node class to create a cyclic object graph. */
    static class Node {
        String name;
        Node child;
        Node(String name) { this.name = name; }
    }

    /** Container that holds various structures to be traversed. */
    static class Container {
        Object[] array;
        List<Object> list;
        Map<String, Object> map;
        Node node;
    }

    @Test
    public void testWalk() {
        // Build a cyclic graph: root -> child -> root
        Node root = new Node("root");
        Node child = new Node("child");
        root.child = child;
        child.child = root; // cycle

        // Array containing Strings (which we will skip) and a null element
        String[] stringArray = new String[] { "skip1", null, "skip2" };

        // List containing the root node and the above array
        List<Object> list = new ArrayList<>();
        list.add(root);
        list.add(stringArray);

        // Map with a String key (to be skipped) and a Node value, plus another entry with a String value (to be skipped)
        Map<String, Object> map = new HashMap<>();
        map.put("nodeKey", child);
        map.put("stringKey", "skipMe");

        // Container that aggregates everything
        Container container = new Container();
        container.array = new Object[] { stringArray, list };
        container.list = list;
        container.map = map;
        container.node = root;

        // Skip all String instances
        Class<?>[] skip = new Class<?>[] { String.class };

        // Visitor that records every processed object (by identity)
        Set<Object> visited = Collections.newSetFromMap(new IdentityHashMap<>());
        Traverser.Visitor visitor = new Traverser.Visitor() {
            @Override
            public void process(Object o) {
                visited.add(o);
            }
        };

        // Execute traversal
        Traverser traverser = new Traverser();
        traverser.walk(container, skip, visitor);

        // Expected objects that should have been visited (by identity)
        Set<Object> expected = new HashSet<>();
        expected.add(container);
        expected.add(container.array);
        expected.add(container.list);
        expected.add(container.map);
        expected.add(root);
        expected.add(child);
        expected.add(stringArray); // the array object itself is visited, its elements are Strings and thus skipped

        // Verify that all expected objects were visited
        assertEquals("Visited set size mismatch", expected.size(), visited.size());
        for (Object exp : expected) {
            assertTrue("Expected object not visited: " + exp, visited.contains(exp));
        }

        // Verify that no String instances were visited
        for (Object obj : visited) {
            assertFalse("String instance should have been skipped: " + obj, obj instanceof String);
        }

        // Verify that the cyclic reference did not cause an infinite loop (i.e., each node visited only once)
        // The visited set already guarantees uniqueness; we assert the two Node instances appear exactly once.
        long nodeCount = visited.stream().filter(o -> o instanceof Node).count();
        assertEquals("Node instances should be visited exactly once each", 2, nodeCount);
    }
}
