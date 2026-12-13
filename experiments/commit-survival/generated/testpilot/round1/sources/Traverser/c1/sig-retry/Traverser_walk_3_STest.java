package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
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

        // Use a concrete Visitor implementation that records every visited object.
        RecordingVisitor visitor = new RecordingVisitor();

        // Traverser.walk is an instance method, so create a Traverser first.
        Traverser traverser = new Traverser();
        traverser.walk(root, new Class<?>[]{String.class}, visitor);

        // The root map and the list should have been visited.
        assertTrue("Root map should be visited", visitor.visited.contains(root));
        assertTrue("List should be visited", visitor.visited.contains(list));

        // The String value that we asked to skip must NOT be visited.
        assertFalse("Skipped string must not be visited",
                visitor.visited.contains("this should be skipped"));

        // No other objects should have been visited.
        assertEquals("Exactly two objects should have been visited", 2, visitor.visited.size());
    }

    /**
     * Simple Visitor implementation that records each visited object.
     * The Traverser in the current library version defines the Visitor
     * interface with the method {@code boolean visit(Object o, Traverser.Path path)}.
     */
    private static class RecordingVisitor implements Traverser.Visitor {
        final List<Object> visited = new ArrayList<>();

        @Override
        public boolean visit(Object o, Traverser.Path path) {
            visited.add(o);
            // Returning true tells Traverser to continue walking the graph.
            return true;
        }
    }
}
