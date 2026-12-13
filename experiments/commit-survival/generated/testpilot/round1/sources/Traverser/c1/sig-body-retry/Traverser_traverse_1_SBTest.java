package com.cedarsoftware.util;

import com.cedarsoftware.util.Traverser;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link Traverser#traverse(Object, Traverser.Visitor)}.
 */
public class Traverser_traverse_1_SBTest {

    // Simple POJO used to build an object graph for traversal.
    private static class Node {
        String name;
        Node child;
    }

    @Test
    public void testTraverse() {
        // Build a tiny object graph: root -> child
        Node child = new Node();
        child.name = "child";

        Node root = new Node();
        root.name = "root";
        root.child = child;

        // Mock a Visitor that always returns true (continue traversal)
        Traverser.Visitor visitor = Mockito.mock(Traverser.Visitor.class);
        // The Visitor interface in Traverser expects a method `boolean visit(Object, Traverser.Path)`
        Mockito.when(visitor.visit(Mockito.any(), Mockito.any(Traverser.Path.class))).thenReturn(true);

        // Execute the traversal
        Traverser.traverse(root, visitor);

        // Verify that the visitor was invoked for the root node and its child.
        Mockito.verify(visitor).visit(root, Mockito.any(Traverser.Path.class));
        Mockito.verify(visitor).visit(child, Mockito.any(Traverser.Path.class));

        // At a minimum the visitor should have been called twice (root and child).
        // Additional calls (e.g., for the String fields) are allowed, so we only assert a lower bound.
        Mockito.verify(visitor, Mockito.atLeast(2)).visit(Mockito.any(), Mockito.any(Traverser.Path.class));
    }
}
