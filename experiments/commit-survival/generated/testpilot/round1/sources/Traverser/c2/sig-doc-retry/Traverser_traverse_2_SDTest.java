package com.cedarsoftware.util;

// Use this package and copy the imports your test needs.
import com.cedarsoftware.util.Traverser;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

import java.util.*;

public class Traverser_traverse_2_SDTest {

    /** Simple POJO used for the traversal test. */
    static class Bean {
        String name;
        List<String> list;
        Bean child;
    }

    @Test
    public void testTraverse() {
        // -----------------------------------------------------------------
        // Build an object graph that contains beans, lists and String values.
        // -----------------------------------------------------------------
        Bean child = new Bean();
        child.name = "child";
        child.list = Collections.emptyList();

        Bean root = new Bean();
        root.name = "root";
        root.list = Arrays.asList("a", "b");
        root.child = child;

        // -----------------------------------------------------------------
        // Define the classes that must be skipped during traversal.
        // In this case we skip all String instances.
        // -----------------------------------------------------------------
        Class<?>[] skip = new Class<?>[]{String.class};

        // -----------------------------------------------------------------
        // Create a mock Visitor so we can verify exactly which objects are
        // visited by Traverser.traverse.
        // -----------------------------------------------------------------
        Traverser.Visitor visitor = mock(Traverser.Visitor.class);

        // -----------------------------------------------------------------
        // Execute the traversal.
        // -----------------------------------------------------------------
        Traverser.traverse(root, skip, visitor);

        // -----------------------------------------------------------------
        // Verify that the non‑skipped objects were visited exactly once.
        // -----------------------------------------------------------------
        verify(visitor, times(1)).visit(Mockito.eq(root));
        verify(visitor, times(1)).visit(Mockito.eq(child));
        verify(visitor, times(1)).visit(Mockito.eq(root.list));
        verify(visitor, times(1)).visit(Mockito.eq(child.list));

        // -----------------------------------------------------------------
        // Verify that no String instances were visited (they are in the skip list).
        // -----------------------------------------------------------------
        verify(visitor, never()).visit(Mockito.eq("root"));
        verify(visitor, never()).visit(Mockito.eq("child"));
        verify(visitor, never()).visit(Mockito.eq("a"));
        verify(visitor, never()).visit(Mockito.eq("b"));

        // -----------------------------------------------------------------
        // The total number of visits should be exactly four (root bean,
        // child bean, root list, child list).
        // -----------------------------------------------------------------
        verify(visitor, times(4)).visit(Mockito.any());
    }
}
