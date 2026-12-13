package com.cedarsoftware.util;

import com.cedarsoftware.util.Traverser;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Tests for {@link Traverser#traverse(Object, Traverser.Visitor)}.
 */
public class Traverser_traverse_1_SBTest {

    @Test
    public void testTraverse() {
        // Build a small object graph: List -> Map -> String, and the same String also directly in the List
        List<Object> root = new ArrayList<>();
        Map<String, Object> innerMap = new HashMap<>();
        String leaf = "leaf";

        innerMap.put("key", leaf);
        root.add(innerMap);
        root.add(leaf);

        // Create a mock Visitor that always returns true (continue traversal)
        Traverser.Visitor visitor = Mockito.mock(Traverser.Visitor.class);
        // The Visitor interface in this version of Traverser defines a two‑argument method:
        //   boolean visit(Object o, Traverser.Path path)
        // Stub it to always return true regardless of arguments.
        Mockito.when(visitor.visit(Mockito.any(), Mockito.any())).thenReturn(true);

        // Execute the traversal
        Traverser.traverse(root, visitor);

        // Verify that the visitor was invoked for each distinct object in the graph.
        // The exact number of invocations for the leaf string may be 1 or 2 depending on
        // Traverser’s duplicate‑object handling, so we only assert that it was visited at least once.
        Mockito.verify(visitor).visit(Mockito.eq(root), Mockito.any());
        Mockito.verify(visitor).visit(Mockito.eq(innerMap), Mockito.any());
        Mockito.verify(visitor, Mockito.atLeastOnce()).visit(Mockito.eq(leaf), Mockito.any());
    }
}
