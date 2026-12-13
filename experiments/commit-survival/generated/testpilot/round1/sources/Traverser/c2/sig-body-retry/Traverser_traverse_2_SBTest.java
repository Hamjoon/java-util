package com.cedarsoftware.util;

import com.cedarsoftware.util.Traverser;
import com.cedarsoftware.util.Traverser.Visitor;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class Traverser_traverse_2_SBTest {

    // Simple POJO used for the traversal test
    public static class Node {
        public String name;
        public Node child;
        public Node sibling;

        public Node(String name) {
            this.name = name;
        }
    }

    /**
     * Simple Visitor implementation that records every object it visits.
     */
    private static class RecordingVisitor implements Visitor {
        final List<Object> visited = new ArrayList<>();

        @Override
        public boolean visit(Object o) {
            visited.add(o);
            // Continue traversal
            return true;
        }
    }

    @Test
    public void testTraverse() {
        // Build a tiny object graph:
        // root -> child
        // root -> sibling
        Node root = new Node("root");
        root.child = new Node("child");
        root.sibling = new Node("sibling");

        // First traversal – String.class is in the skip list, so the String fields must NOT be visited.
        RecordingVisitor visitor1 = new RecordingVisitor();
        Traverser.traverse(root, new Class<?>[]{String.class}, visitor1);

        // Expect exactly three visits: root, child, sibling
        assertEquals("Exactly three objects should be visited", 3, visitor1.visited.size());
        assertTrue("Root node should be visited", visitor1.visited.contains(root));
        assertTrue("Child node should be visited", visitor1.visited.contains(root.child));
        assertTrue("Sibling node should be visited", visitor1.visited.contains(root.sibling));

        // Ensure no String values were visited
        for (Object visited : visitor1.visited) {
            assertFalse("Visited object should not be a String", visited instanceof String);
        }

        // Second traversal – this checks that Traverser cleared its internal caches after the first call.
        RecordingVisitor visitor2 = new RecordingVisitor();
        Traverser.traverse(root, new Class<?>[]{String.class}, visitor2);

        // The same three objects must be visited again.
        assertEquals("Exactly three objects should be visited on the second traversal", 3, visitor2.visited.size());
        assertTrue("Root node should be visited again", visitor2.visited.contains(root));
        assertTrue("Child node should be visited again", visitor2.visited.contains(root.child));
        assertTrue("Sibling node should be visited again", visitor2.visited.contains(root.sibling));
    }
}
