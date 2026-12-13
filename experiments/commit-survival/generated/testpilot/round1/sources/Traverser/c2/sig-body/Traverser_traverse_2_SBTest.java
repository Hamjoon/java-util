package com.cedarsoftware.util;

import com.cedarsoftware.util.Traverser;
import com.cedarsoftware.util.Traverser.Visitor;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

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

    @Test
    public void testTraverse() {
        // Build a tiny object graph:
        // root -> child
        // root -> sibling
        Node root = new Node("root");
        root.child = new Node("child");
        root.sibling = new Node("sibling");

        // Create a mock Visitor that always returns true (continue traversal)
        Visitor visitor = mock(Visitor.class);
        when(visitor.visit(any())).thenReturn(true);

        // First traversal – String.class is in the skip list, so the String fields must NOT be visited.
        Traverser.traverse(root, new Class<?>[]{String.class}, visitor);
        // Expect exactly three visits: root, child, sibling
        verify(visitor, times(3)).visit(any());
        // No visit should have been made for the String fields (they are skipped)
        verify(visitor, never()).visit(eq("root"));
        verify(visitor, never()).visit(eq("child"));
        verify(visitor, never()).visit(eq("sibling"));

        // Reset the mock to ensure a clean slate for the second call
        reset(visitor);
        when(visitor.visit(any())).thenReturn(true);

        // Second traversal – this checks that Traverser cleared its internal caches after the first call.
        Traverser.traverse(root, new Class<?>[]{String.class}, visitor);
        // The same three objects must be visited again.
        verify(visitor, times(3)).visit(any());
    }
}
