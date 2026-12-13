package com.cedarsoftware.util;

import com.cedarsoftware.util.Traverser;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import java.util.function.Consumer;

/**
 * Tests for {@link Traverser#traverse(Object, Consumer, Set)}.
 */
public class Traverser_traverse_1_STest {

    // Simple object graph used for the test
    static class NodeA {
        NodeB b = new NodeB();
        NodeC c = new NodeC();
    }

    static class NodeB {
        String value = "skip me";
    }

    static class NodeC {
        int x = 42;
    }

    @Test
    public void testTraverse() {
        // Arrange – build a graph and a set of classes that should be skipped
        NodeA root = new NodeA();
        Set<Class<?>> classesToSkip = new HashSet<>();
        classesToSkip.add(NodeB.class);               // we do NOT want NodeB (or its fields) visited

        // Collect the objects that the visitor sees
        List<Object> visited = new ArrayList<>();

        // Traverser.NodeVisit exposes the underlying object via a public field named 'object'.
        // Using that field avoids reliance on a getter that may not exist in all versions.
        Consumer<Traverser.NodeVisit> visitor = nv -> visited.add(nv.object);

        // Act – perform the traversal
        Traverser.traverse(root, visitor, classesToSkip);

        // Assert – root and NodeC must be visited, NodeB must be omitted
        assertTrue("Root object should be visited", visited.contains(root));

        boolean hasNodeC = visited.stream().anyMatch(o -> o instanceof NodeC);
        assertTrue("NodeC instance should be visited", hasNodeC);

        boolean hasNodeB = visited.stream().anyMatch(o -> o instanceof NodeB);
        assertFalse("NodeB instances should be skipped", hasNodeB);

        // Only the two expected objects should have been visited
        assertEquals("Exactly two objects (root and NodeC) should be visited", 2, visited.size());
    }
}
