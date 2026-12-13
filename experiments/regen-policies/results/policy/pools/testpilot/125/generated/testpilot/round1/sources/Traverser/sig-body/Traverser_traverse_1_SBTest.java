package com.cedarsoftware.util;

import com.cedarsoftware.util.Traverser;
import com.cedarsoftware.util.Traverser.NodeVisit;
import org.junit.Test;
import java.util.*;
import java.util.function.Consumer;

import static org.junit.Assert.*;

public class Traverser_traverse_1_SBTest {

    @Test
    public void testTraverse() {
        /* -------------------------------------------------
         * 1. Verify that a null visitor causes the expected
         *    IllegalArgumentException with the correct message.
         * ------------------------------------------------- */
        try {
            Traverser.traverse("anyRoot", null, Collections.emptySet());
            fail("Expected IllegalArgumentException when visitor is null");
        } catch (IllegalArgumentException e) {
            assertEquals("visitor cannot be null", e.getMessage());
        }

        /* -------------------------------------------------
         * 2. Build a small object graph and traverse it,
         *    checking that the visitor is invoked for the
         *    expected nodes and that classes listed in
         *    classesToSkip are indeed skipped.
         * ------------------------------------------------- */
        // inner map that we will ask the traverser to skip
        Map<String, Object> innerMap = new HashMap<>();
        innerMap.put("innerKey", "innerValue");

        // a list that contains the map and a simple leaf object
        List<Object> rootList = new ArrayList<>();
        rootList.add(innerMap);
        rootList.add("leafString");

        // ask Traverser to skip any Map instances (including innerMap)
        Set<Class<?>> classesToSkip = new HashSet<>();
        classesToSkip.add(Map.class);

        // collect the NodeVisit objects supplied to the visitor
        List<NodeVisit> visited = new ArrayList<>();
        Consumer<NodeVisit> collector = visited::add;

        // perform the traversal
        Traverser.traverse(rootList, collector, classesToSkip);

        // -----------------------------------------------------------------
        // Assertions about the traversal result
        // -----------------------------------------------------------------
        // At least the root list itself must have been visited
        assertFalse("Visitor should have been called at least once", visited.isEmpty());

        // The leaf string must be visited (it is not a Map)
        boolean leafVisited = visited.stream()
                .anyMatch(v -> "leafString".equals(v.getNode()));
        assertTrue("Leaf string should have been visited", leafVisited);

        // The inner map must NOT have been visited because Map.class was skipped
        boolean innerMapVisited = visited.stream()
                .anyMatch(v -> v.getNode() == innerMap);
        assertFalse("Inner map should have been skipped", innerMapVisited);
    }
}
