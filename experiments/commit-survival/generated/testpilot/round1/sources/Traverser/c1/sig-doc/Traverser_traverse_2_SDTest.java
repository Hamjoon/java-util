package com.cedarsoftware.util;

import com.cedarsoftware.util.Traverser;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.ArgumentCaptor;
import static org.mockito.Mockito.*;

public class Traverser_traverse_2_SDTest {

    /** Simple node class used for building an object graph */
    private static class Node {
        String name;
        Node left;
        Node right;

        Node(String name) {
            this.name = name;
        }

        Node(String name, Node left, Node right) {
            this.name = name;
            this.left = left;
            this.right = right;
        }
    }

    @Test
    public void testTraverse() {
        // Build a small object graph:
        //        root
        //       /    \
        //   leaf1   leaf2
        Node leaf1 = new Node("leaf1");
        Node leaf2 = new Node("leaf2");
        Node root  = new Node("root", leaf1, leaf2);

        // Create a mock Visitor.  The Visitor interface is a static inner type of Traverser.
        Traverser.Visitor visitor = mock(Traverser.Visitor.class);
        // Assume the Visitor returns true to continue traversal (the exact contract is not important for this test).
        when(visitor.visit(any())).thenReturn(true);

        // Traverse the graph, skipping all String instances.
        Traverser.traverse(root, new Class<?>[]{String.class}, visitor);

        // Capture the arguments passed to the visitor.
        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        verify(visitor, times(3)).visit(captor.capture());

        // Verify that exactly the three Node instances were visited.
        assertThat(captor.getAllValues(), containsInAnyOrder(root, leaf1, leaf2));

        // Ensure no other interactions (e.g., visiting the String fields) occurred.
        verifyNoMoreInteractions(visitor);
    }
}
