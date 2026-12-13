package com.cedarsoftware.util;

import com.cedarsoftware.util.Traverser;
import com.cedarsoftware.util.Traverser.NodeVisit;
import com.cedarsoftware.util.Traverser.Visitor;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.*;
import java.util.function.Consumer;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class TraverserTest {

    /* ----------------------------------------------------------------------
     * Helper POJOs used in the tests
     * ---------------------------------------------------------------------- */
    static class Simple {
        String name;
        int id;
        Simple child;

        Simple(String name, int id) {
            this.name = name;
            this.id = id;
        }
    }

    static class WithArray {
        Object[] items;

        WithArray(Object[] items) {
            this.items = items;
        }
    }

    static class WithCollection {
        List<Object> list;

        WithCollection(List<Object> list) {
            this.list = list;
        }
    }

    static class WithMap {
        Map<Object, Object> map;

        WithMap(Map<Object, Object> map) {
            this.map = map;
        }
    }

    /* ----------------------------------------------------------------------
     * 1. Validation of arguments – visitor must not be null
     * ---------------------------------------------------------------------- */
    @Test(expected = IllegalArgumentException.class)
    public void testTraverse_nullVisitor_throwsException() {
        Traverser.traverse(new Object(), (Consumer<NodeVisit>) null, null);
    }

    /* ----------------------------------------------------------------------
     * 2. Basic traversal using the modern API – all reachable objects are visited
     * ---------------------------------------------------------------------- */
    @Test
    public void testTraverse_modernApi_visitsAllNodes() {
        // Build a small object graph:
        // root -> childA -> childB
        Simple childB = new Simple("B", 2);
        Simple childA = new Simple("A", 1);
        childA.child = childB;
        Simple root = new Simple("root", 0);
        root.child = childA;

        List<Object> visited = new ArrayList<>();
        Consumer<NodeVisit> collector = nv -> visited.add(nv.getNode());

        Traverser.traverse(root, collector, null);

        // Verify that each node appears exactly once and in depth‑first order
        assertThat(visited, contains(root, childA, childB));
    }

    /* ----------------------------------------------------------------------
     * 3. Traversal with class‑skipping – String instances must be ignored
     * ---------------------------------------------------------------------- */
    @Test
    public void testTraverse_skipStringClass() {
        Simple leaf = new Simple("leaf", 3);
        leaf.name = "shouldBeSkipped"; // String field to be skipped

        WithArray withArray = new WithArray(new Object[]{ leaf, "skipMe", null });
        WithCollection withColl = new WithCollection(Arrays.asList("alsoSkip", leaf, null));
        Map<Object, Object> map = new HashMap<>();
        map.put("keySkip", leaf);
        map.put(leaf, "valueSkip");
        WithMap withMap = new WithMap(map);

        // root aggregates the three containers
        List<Object> rootList = Arrays.asList(withArray, withColl, withMap);
        Object root = rootList; // treat the list itself as the root

        Set<Class<?>> skip = Collections.singleton(String.class);
        List<Object> visited = new ArrayList<>();
        Traverser.traverse(root, nv -> visited.add(nv.getNode()), skip);

        // No String instance should be present in the visited collection
        for (Object o : visited) {
            assertFalse("String instance was visited", o instanceof String);
        }

        // The leaf Simple object must be visited exactly once
        long leafCount = visited.stream().filter(o -> o == leaf).count();
        assertEquals("Leaf should be visited once", 1, leafCount);
    }

    /* ----------------------------------------------------------------------
     * 4. Cycle detection – each object in a cyclic graph is visited only once
     * ---------------------------------------------------------------------- */
    @Test
    public void testTraverse_detectsCycles() {
        Simple a = new Simple("A", 1);
        Simple b = new Simple("B", 2);
        a.child = b;
        b.child = a; // creates a cycle

        List<Object> visited = new ArrayList<>();
        Traverser.traverse(a, nv -> visited.add(nv.getNode()), null);

        // Both objects should be visited exactly once, despite the cycle
        assertThat(visited, containsInAnyOrder(a, b));
        assertEquals("Exactly two nodes should be visited", 2, visited.size());
    }

    /* ----------------------------------------------------------------------
     * 5. Legacy API – Visitor interface should delegate to the modern API
     * ---------------------------------------------------------------------- */
    @Test
    public void testTraverse_deprecatedVisitor_callsProcess() {
        Simple node = new Simple("node", 42);
        Simple child = new Simple("child", 43);
        node.child = child;

        List<Object> visited = new ArrayList<>();
        Visitor legacyVisitor = visited::add; // simple lambda implementation

        Traverser.traverse(node, legacyVisitor);

        // Verify that the same nodes are visited as with the modern API
        assertThat(visited, contains(node, child));
    }

    /* ----------------------------------------------------------------------
     * 6. Verify that NodeVisit provides correct field information
     * ---------------------------------------------------------------------- */
    @Test
    public void testNodeVisit_containsCorrectFieldValues() throws NoSuchFieldException {
        Simple leaf = new Simple("leaf", 9);
        Simple root = new Simple("root", 8);
        root.child = leaf;

        List<NodeVisit> nodeVisits = new ArrayList<>();
        Traverser.traverse(root, nodeVisits::add, null);

        // Find the NodeVisit that corresponds to the root object
        NodeVisit rootVisit = nodeVisits.stream()
                .filter(v -> v.getNode() == root)
                .findFirst()
                .orElseThrow(() -> new AssertionError("Root visit not found"));

        // The fields map must contain entries for 'name', 'id', and 'child'
        Field nameField = Simple.class.getDeclaredField("name");
        Field idField = Simple.class.getDeclaredField("id");
        Field childField = Simple.class.getDeclaredField("child");

        Map<Field, Object> fields = rootVisit.getFields();

        assertThat(fields, hasKey(nameField));
        assertThat(fields, hasKey(idField));
        assertThat(fields, hasKey(childField));

        assertEquals("root", fields.get(nameField));
        assertEquals(8, fields.get(idField));
        assertSame(leaf, fields.get(childField));
    }

    /* ----------------------------------------------------------------------
     * 7. Traversal of arrays, collections and maps – non‑primitive elements are queued
     * ---------------------------------------------------------------------- */
    @Test
    public void testTraverse_processesArrayCollectionAndMapElements() {
        Simple a = new Simple("A", 1);
        Simple b = new Simple("B", 2);
        Simple c = new Simple("C", 3);

        // Array containing primitives and objects
        WithArray withArray = new WithArray(new Object[]{ a, "skipString", null, b });

        // Collection containing objects
        WithCollection withColl = new WithCollection(Arrays.asList(c, "skipAgain", null));

        // Map with object keys and values
        Map<Object, Object> map = new HashMap<>();
        map.put(a, b);
        map.put("keyString", c);
        WithMap withMap = new WithMap(map);

        List<Object> root = Arrays.asList(withArray, withColl, withMap);

        List<Object> visited = new ArrayList<>();
        Traverser.traverse(root, nv -> visited.add(nv.getNode()), null);

        // Expected visited nodes (order not guaranteed for collection/map entries)
        assertThat(visited, hasItems(
                root,
                withArray, a, b,
                withColl, c,
                withMap, a, b, c
        ));

        // Ensure that primitive wrappers and nulls are not added as separate nodes
        // (they are either primitive or already represented by their object)
        long nullCount = visited.stream().filter(Objects::isNull).count();
        assertEquals("Nulls must not be visited as nodes", 0, nullCount);
    }
}
