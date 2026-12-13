package com.cedarsoftware.util;

import com.cedarsoftware.util.Traverser;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

public class Traverser_walk_3_SDTest {

    /** Simple node class to build an object graph for the test. */
    static class Node {
        Object child;
        Node(Object child) { this.child = child; }
    }

    @Test
    public void testWalk() {
        // Build a tiny object graph:
        // root -> innerNode -> "skipMe"
        Node innerNode = new Node("skipMe");
        Node root = new Node(innerNode);

        // Create a mock Visitor.  The Visitor interface is a nested type of Traverser.
        Traverser.Visitor visitor = mock(Traverser.Visitor.class);
        // Most Visitor implementations return a boolean to indicate whether traversal should continue.
        // Stub the mock to always return true so the walk proceeds through the whole graph.
        when(visitor.visit(any())).thenReturn(true);

        // Perform the walk, asking Traverser to skip any String instances.
        Traverser traverser = new Traverser();
        traverser.walk(root, new Class<?>[]{String.class}, visitor);

        // Verify that the Visitor was invoked for the two Node instances but never for the String.
        verify(visitor, times(1)).visit(root);
        verify(visitor, times(1)).visit(innerNode);
        verify(visitor, never()).visit("skipMe");

        // Ensure no other unexpected interactions occurred.
        verifyNoMoreInteractions(visitor);
    }
}
