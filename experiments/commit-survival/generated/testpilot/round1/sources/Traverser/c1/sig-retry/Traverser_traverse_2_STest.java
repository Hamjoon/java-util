package com.cedarsoftware.util;

// Use this package and copy the imports your test needs.
import com.cedarsoftware.util.Traverser;
import com.cedarsoftware.util.Traverser.Visitor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.ArgumentCaptor;
import static org.mockito.Mockito.*;

public class Traverser_traverse_2_STest {

    // Simple graph node used for the test
    private static class TestNode {
        TestNode left;
        TestNode right;
        final int value;

        TestNode(int value) {
            this.value = value;
        }
    }

    @Test
    public void testTraverse() {
        // Build a tiny object graph: root -> left, right
        TestNode root = new TestNode(1);
        root.left = new TestNode(2);
        root.right = new TestNode(3);

        // -----------------------------------------------------------------
        // 1) Traversal without any skip classes – visitor should see all 3 nodes
        // -----------------------------------------------------------------
        Visitor visitor = mock(Visitor.class);
        Traverser.traverse(root, new Class<?>[0], visitor);

        // Verify that visit() was called exactly three times (the Visitor interface
        // defines visit(Object, Traverser.Path) – we verify both arguments)
        verify(visitor, times(3)).visit(any(), any());

        // Capture the first argument (the visited object) and assert that each node
        // was visited (order not important)
        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        verify(visitor, times(3)).visit(captor.capture(), any(Traverser.Path.class));
        assertThat(captor.getAllValues(),
                Matchers.containsInAnyOrder(root, root.left, root.right));

        // -----------------------------------------------------------------
        // 2) Traversal with TestNode in the skip list – visitor should see nothing
        // -----------------------------------------------------------------
        reset(visitor); // clear previous interactions
        Traverser.traverse(root, new Class<?>[]{TestNode.class}, visitor);

        // No visit() calls should have been made because TestNode is skipped
        verifyNoInteractions(visitor);
    }
}
