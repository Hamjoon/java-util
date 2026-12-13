package com.cedarsoftware.util;

import com.cedarsoftware.util.Traverser;
import com.cedarsoftware.util.Traverser.Visitor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Traverser#traverse(Object, Class[], Visitor)}.
 */
public class Traverser_traverse_2_STest {

    /** Simple POJO used for building an object graph. */
    static class Node {
        String name;
        Node child;
        java.util.List<Node> list;

        Node(String name) {
            this.name = name;
        }
    }

    @Test
    public void testTraverse() {
        // Build an object graph:
        // root -> list[0] = childNode
        // root.child = childNode
        Node root = new Node("root");
        Node child = new Node("child");
        root.child = child;
        root.list = new java.util.ArrayList<>();
        root.list.add(child);

        // Mock a Visitor that always returns true (continue traversal)
        Visitor visitor = Mockito.mock(Visitor.class);
        Mockito.when(visitor.visit(Mockito.any())).thenReturn(true);

        // Skip traversing any java.util.ArrayList instances.
        // This means the list container itself is not visited and its elements are not traversed.
        Class<?>[] skip = new Class<?>[]{java.util.ArrayList.class};

        // Execute traversal
        Traverser.traverse(root, skip, visitor);

        // Verify that the root node was visited
        Mockito.verify(visitor).visit(root);
        // Verify that the child node was visited via the direct field (not via the list)
        Mockito.verify(visitor).visit(child);
        // Verify that the list container itself was NOT visited because it is in the skip list
        Mockito.verify(visitor, Mockito.never()).visit(root.list);
    }
}
