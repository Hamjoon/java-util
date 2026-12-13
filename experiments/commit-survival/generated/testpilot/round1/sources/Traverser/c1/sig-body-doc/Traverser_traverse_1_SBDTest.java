package com.cedarsoftware.util;

// Use this package and copy the imports your test needs.
import com.cedarsoftware.util.Traverser;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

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

    @Test
    public void testTraverse() {
        // Build a cyclic object graph: a -> b -> a
        Node a = new Node("a");
        Node b = new Node("b");
        a.next = b;
        b.next = a;

        // Create a mock Visitor that records each visited object.
        Traverser.Visitor visitor = mock(Traverser.Visitor.class);
        // By default, let the mock return true (continue traversal) for every call.
        when(visitor.visit(any())).thenReturn(true);

        // Execute the traversal.
        Traverser.traverse(a, visitor);

        // Verify that each distinct node was visited exactly once.
        verify(visitor, times(1)).visit(a);
        verify(visitor, times(1)).visit(b);

        // No other objects (e.g., the String names) should be visited because the
        // Traverser only walks object references, not primitive wrappers or strings
        // unless they are explicitly part of the graph. Ensure no extra interactions.
        verifyNoMoreInteractions(visitor);
    }
}
