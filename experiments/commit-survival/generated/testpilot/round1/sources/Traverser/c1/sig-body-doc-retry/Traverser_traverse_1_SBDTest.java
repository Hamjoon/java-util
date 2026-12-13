package com.cedarsoftware.util;

// Use this package and copy the imports your test needs.
import com.cedarsoftware.util.Traverser;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashSet;
import java.util.Set;

public class Traverser_traverse_1_SBDTest {

    /**
     * Simple node class that can form a cyclic graph.
     */
    private static class Node {
        Node next;
        final String name;
        Node(String name) { this.name = name; }
        @Override public String toString() { return "Node(" + name + ")"; }
    }

    /**
     * A concrete Visitor implementation that records each visited object.
     */
    private static class RecordingVisitor implements Traverser.Visitor {
        final Set<Object> visited = new HashSet<>();

        @Override
        public boolean visit(Object o) {
            visited.add(o);
            // Continue traversal for all objects
            return true;
        }
    }

    @Test
    public void testTraverse() {
        // Build a cyclic object graph: a -> b -> a
        Node a = new Node("a");
        Node b = new Node("b");
        a.next = b;
        b.next = a;

        // Create a visitor that records visited objects.
        RecordingVisitor visitor = new RecordingVisitor();

        // Execute the traversal.
        Traverser.traverse(a, visitor);

        // Verify that each distinct node was visited exactly once.
        assertTrue("Node a should have been visited", visitor.visited.contains(a));
        assertTrue("Node b should have been visited", visitor.visited.contains(b));
        assertEquals("Exactly two distinct objects should have been visited", 2, visitor.visited.size());

        // Ensure that primitive wrappers or strings are not visited.
        assertFalse("String name should not be visited", visitor.visited.contains("a"));
        assertFalse("String name should not be visited", visitor.visited.contains("b"));
    }
}
