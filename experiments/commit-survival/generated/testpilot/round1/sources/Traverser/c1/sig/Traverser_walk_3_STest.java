package com.cedarsoftware.util;

import com.cedarsoftware.util.Traverser;
import com.cedarsoftware.util.Traverser.Visitor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.*;

public class Traverser_walk_3_STest {

    @Test
    public void testWalk() {
        // Build a simple object graph:
        // root (Map) -> contains a List and a String (which we will skip)
        Map<String, Object> root = new HashMap<>();
        List<String> list = new ArrayList<>();
        list.add("item1");
        list.add("item2");
        root.put("list", list);
        root.put("skipString", "this should be skipped");

        // Create a mock Visitor that always returns true (continue walking)
        Visitor visitor = Mockito.mock(Visitor.class);
        Mockito.when(visitor.visit(Mockito.any())).thenReturn(true);

        // Walk the graph, skipping all String instances
        Traverser.walk(root, new Class<?>[]{String.class}, visitor);

        // Verify that the visitor was invoked for the root map and the list,
        // but never for the String value that we asked to skip.
        Mockito.verify(visitor, Mockito.times(1)).visit(root);
        Mockito.verify(visitor, Mockito.times(1)).visit(list);
        Mockito.verify(visitor, Mockito.never()).visit("this should be skipped");
    }
}
