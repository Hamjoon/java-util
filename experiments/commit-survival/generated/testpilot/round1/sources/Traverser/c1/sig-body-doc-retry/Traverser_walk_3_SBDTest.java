package com.cedarsoftware.util;

import com.cedarsoftware.util.Traverser;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.*;

public class Traverser_walk_3_SBDTest {

    /** Simple POJO used for building an object graph */
    static class TestNode {
        TestNode child;
        String name;                     // should be skipped when String.class is in the skip list
        int[] primitiveArray;            // primitives are never traversed
        TestNode[] nodeArray;            // array of reference types
        List<Object> list;               // collection
        Map<String, Object> map;         // map
        String[] stringArray;            // array of skipped type
    }

    @Test
    public void testWalk() {
        // Build a graph with cycles, collections, maps and arrays
        TestNode root = new TestNode();
        root.name = "root";

        TestNode child = new TestNode();
        child.name = "child";

        // create a cycle
        child.child = root;
        root.child = child;

        // primitive array (should be ignored)
        root.primitiveArray = new int[]{1, 2, 3};

        // array of reference types (should be traversed)
        root.nodeArray = new TestNode[]{child, root};

        // collection containing a node and a String (String should be skipped)
        root.list = new ArrayList<>();
        root.list.add(child);
        root.list.add("listString");

        // map containing a node and a String (String should be skipped)
        root.map = new HashMap<>();
        root.map.put("nodeKey", child);
        root.map.put("stringKey", "mapString");

        // array of Strings (should be skipped)
        root.stringArray = new String[]{"a", "b"};

        // Visitor that records every visited object
        List<Object> visited = new ArrayList<>();
        Traverser.Visitor visitor = visited::add;   // fixed method reference

        // Walk the graph, skipping all String instances
        Traverser traverser = new Traverser();
        traverser.walk(root, new Class<?>[]{String.class}, visitor);

        // ---- Assertions ----------------------------------------------------
        // The visitor must have seen the root node
        assertTrue("Root node should be visited", visited.contains(root));

        // The child node must be visited exactly once (despite the cycle)
        long childCount = visited.stream().filter(o -> o == child).count();
        assertEquals("Child node should be visited exactly once", 1, childCount);

        // The array object itself must be visited
        assertTrue("Node array should be visited", visited.contains(root.nodeArray));

        // The collection and map objects themselves must be visited
        assertTrue("List should be visited", visited.contains(root.list));
        assertTrue("Map should be visited", visited.contains(root.map));

        // No String instances should be present in the visited list
        assertThat("Visited list must not contain any String objects",
                visited, Matchers.not(Matchers.hasItem(Matchers.instanceOf(String.class))));

        // The total number of distinct visited objects should be exactly 5:
        // root, child, nodeArray, list, map
        Set<Object> distinct = new HashSet<>(visited);
        assertEquals("Exactly five distinct objects should be visited", 5, distinct.size());
    }
}
