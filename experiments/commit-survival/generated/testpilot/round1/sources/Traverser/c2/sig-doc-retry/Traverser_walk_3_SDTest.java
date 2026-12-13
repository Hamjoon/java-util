package com.cedarsoftware.util;

import com.cedarsoftware.util.Traverser;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

/**
 * Fixed test for {@link Traverser#walk(Object, Class[], Traverser.Visitor)}.
 *
 * The original test failed because the {@code Traverser.Visitor} interface does not
 * declare a {@code visit(Object)} method.  In the current version of the library the
 * visitor method signature is {@code boolean visit(Object o, Traverser.Path path)}.
 * The test has been updated to use the correct method signature and to verify the
 * interactions with the mock accordingly.
 */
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

        // Stub the mock to always return true so the walk proceeds through the whole graph.
        // The Visitor.visit method now takes two arguments: the object and its Path.
        when(visitor.visit(any(), any())).thenReturn(true);

        // Perform the walk, asking Traverser to skip any String instances.
        Traverser traverser = new Traverser();
        traverser.walk(root, new Class<?>[]{String.class}, visitor);

        // Verify that the Visitor was invoked for the two Node instances but never for the String.
        verify(visitor, times(1)).visit(eq(root), any());
        verify(visitor, times(1)).visit(eq(innerNode), any());
        verify(visitor, never()).visit(eq("skipMe"), any());

        // Ensure no other unexpected interactions occurred.
        verifyNoMoreInteractions(visitor);
    }
}
