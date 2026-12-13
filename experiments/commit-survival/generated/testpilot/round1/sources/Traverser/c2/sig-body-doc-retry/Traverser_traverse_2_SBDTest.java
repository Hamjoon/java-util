package com.cedarsoftware.util;

import com.cedarsoftware.util.Traverser;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Fixed test for {@link Traverser#traverse(Object, Class[], Traverser.Visitor)}.
 * The original test failed because {@link Traverser.Visitor} does not declare a
 * single‑argument {@code visit(Object)} method – it declares a two‑argument
 * method {@code visit(Object, Traverser.Path)}.  The test now captures the
 * first argument (the visited object) while ignoring the second argument.
 */
public class Traverser_traverse_2_SBDTest {

    /** Simple POJO used for the traversal test. */
    private static class Node {
        String name;
        Node left;
        Node right;

        Node(String name, Node left, Node right) {
            this.name = name;
            this.left = left;
            this.right = right;
        }
    }

    @Test
    public void testTraverse() {
        // Build a tiny object graph: root -> left, right (each with a String name)
        Node left  = new Node("left",  null, null);
        Node right = new Node("right", null, null);
        Node root  = new Node("root", left, right);

        // Create a mock Visitor that will be called for each visited object
        Traverser.Visitor visitor = mock(Traverser.Visitor.class);

        // Skip String.class so the Visitor should NOT be invoked for the name fields
        Class<?>[] skip = new Class<?>[]{String.class};

        // Execute the static traversal method
        Traverser.traverse(root, skip, visitor);

        // Capture the first argument (the visited object) passed to the Visitor
        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        // Visitor.visit(Object, Traverser.Path) – we ignore the Path argument with any()
        verify(visitor, times(3)).visit(captor.capture(), any());

        // Verify that exactly the three Node instances were visited
        assertTrue("Root node should be visited", captor.getAllValues().contains(root));
        assertTrue("Left node should be visited", captor.getAllValues().contains(left));
        assertTrue("Right node should be visited", captor.getAllValues().contains(right));

        // Ensure no String objects were visited (they are in the skip list)
        for (Object visited : captor.getAllValues()) {
            assertFalse("String objects must be skipped", visited instanceof String);
        }
    }
}
