package com.cedarsoftware.util;

import com.cedarsoftware.util.Traverser;
import com.cedarsoftware.util.Traverser.Visitor;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Tests for {@link Traverser#traverse(Object, Visitor)}.
 */
public class Traverser_traverse_1_SDTest {

    /** Simple node class to create a cyclic object graph. */
    private static class Node {
        int value;
        Node next;
        Node(int value) { this.value = value; }
    }

    @Test
    public void testTraverse() {
        // Build a cyclic graph: a -> b -> a
        Node a = new Node(1);
        Node b = new Node(2);
        a.next = b;
        b.next = a;

        // Mock the Visitor
        Visitor visitor = mock(Visitor.class);

        // Execute traversal
        Traverser.traverse(a, visitor);

        // Capture the objects passed to the visitor.
        // The Visitor interface in the current library version defines
        // a method with two parameters (the visited object and a context
        // object).  We capture the first argument and ignore the second.
        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        verify(visitor, times(2)).visit(captor.capture(), any());

        // Verify that exactly the two distinct Node instances were visited
        assertTrue("Visitor should have been called for node a", captor.getAllValues().contains(a));
        assertTrue("Visitor should have been called for node b", captor.getAllValues().contains(b));
        assertEquals("Visitor should be called exactly twice", 2, captor.getAllValues().size());
    }
}
