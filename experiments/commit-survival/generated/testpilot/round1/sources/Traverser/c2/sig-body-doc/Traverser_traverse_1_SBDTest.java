package com.cedarsoftware.util;

import com.cedarsoftware.util.Traverser;
import com.cedarsoftware.util.Traverser.Visitor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import static org.mockito.ArgumentMatchers.*;

public class Traverser_traverse_1_SBDTest {

    /** Simple POJO used as a graph node for the traversal test. */
    private static class Node {
        String name;
        Node child;

        Node(String name, Node child) {
            this.name = name;
            this.child = child;
        }
    }

    @Test
    public void testTraverse() {
        // Build a tiny object graph: root -> child
        Node child = new Node("child", null);
        Node root = new Node("root", child);

        // Create a mock Visitor.  Return false on the first visit so that traversal stops immediately.
        Visitor visitor = Mockito.mock(Visitor.class);
        Mockito.when(visitor.visit(any(), anyString(), anyInt(), anyBoolean(), anyBoolean()))
               .thenReturn(false);   // stop traversal after the first node

        // Execute the traversal
        Traverser.traverse(root, visitor);

        // Verify that the visitor was invoked exactly once and that the visited object is the root node.
        Mockito.verify(visitor, Mockito.times(1))
               .visit(eq(root), anyString(), anyInt(), anyBoolean(), anyBoolean());

        // No further interactions should have occurred (i.e., the child node was never visited).
        Mockito.verifyNoMoreInteractions(visitor);
    }
}
