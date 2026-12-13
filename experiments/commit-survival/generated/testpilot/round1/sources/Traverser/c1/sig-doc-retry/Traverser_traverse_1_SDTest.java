package com.cedarsoftware.util;

import com.cedarsoftware.util.Traverser;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class Traverser_traverse_1_SDTest {

    // Simple POJO used for graph traversal
    static class Node {
        String name;
        Node child;
        Node(String name) { this.name = name; }
    }

    @Test
    public void testTraverse() {
        // Build an object graph:
        //   rootList -> ["hello", 42, nodeA]
        //   nodeA -> child = nodeB
        //   nodeB -> child = null
        Node nodeB = new Node("B");
        Node nodeA = new Node("A");
        nodeA.child = nodeB;

        List<Object> rootList = new ArrayList<>();
        rootList.add("hello");
        rootList.add(42);
        rootList.add(nodeA);

        // Capture every object visited by Traverser
        Set<Object> visited = Collections.newSetFromMap(new IdentityHashMap<>());

        Traverser.Visitor visitor = new Traverser.Visitor() {
            @Override
            public boolean process(Object o) {
                visited.add(o);
                // continue traversal
                return true;
            }
        };

        // Execute traversal
        Traverser.traverse(rootList, visitor);

        // Verify that the traversal visited all expected objects
        assertTrue("Root list should be visited", visited.contains(rootList));
        assertTrue("String element should be visited", visited.contains("hello"));
        assertTrue("Integer element should be visited", visited.contains(42));
        assertTrue("Node A should be visited", visited.contains(nodeA));
        assertTrue("Node B should be visited", visited.contains(nodeB));

        // Verify that no unexpected objects were visited (size should be exactly 5)
        assertEquals("Exactly five distinct objects should be visited", 5, visited.size());
    }
}
