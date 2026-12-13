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

    /** Simple POJO used in many tests. */
    static class SimpleNode {
        private int id;
        private String name;
        private SimpleNode ref;
        private int[] primitiveArray;
        private Object[] objectArray;
        private Collection<Object> collection;
        private Map<String, Object> map;

        SimpleNode() { }
    }

    /** Helper to collect NodeVisit objects. */
    private static class Collector implements Consumer<NodeVisit> {
        final List<NodeVisit> visits = new ArrayList<>();
        @Override public void accept(NodeVisit visit) { visits.add(visit); }
    }

    @Test
    public void testTraverseSimpleGraph() {
        // Build a graph with various reference types
        SimpleNode child = new SimpleNode();
        child.name = "child";

        SimpleNode root = new SimpleNode();
        root.name = "root";
        root.ref = child;
        root.primitiveArray = new int[]{1, 2, 3};
        root.objectArray = new Object[]{"objArrayElem"};
        root.collection = new ArrayList<>();
        root.collection.add("colItem");
        root.map = new HashMap<>();
        root.map.put("mapKey", "mapValue");

        Collector collector = new Collector();

        Traverser.traverse(root, collector, null);

        // Extract visited nodes for easier assertions
        List<Object> visitedNodes = new ArrayList<>();
        for (NodeVisit v : collector.visits) {
            visitedNodes.add(v.getNode());
        }

        // Expected nodes (order is not guaranteed, so we use containsInAnyOrder)
        assertThat(visitedNodes, containsInAnyOrder(
                root,
                child,
                root.collection,
                root.map,
                "colItem",
                "mapKey",
                "mapValue",
                "objArrayElem"
        ));

        // Verify that primitive values are not visited as separate nodes
        assertFalse(visitedNodes.contains(1));
        assertFalse(visitedNodes.contains(2));
        assertFalse(visitedNodes.contains(3));

        // Verify that NodeVisit for the root contains the expected fields and values
        NodeVisit rootVisit = collector.visits.stream()
                .filter(v -> v.getNode() == root)
                .findFirst()
                .orElseThrow(() -> new AssertionError("Root visit missing"));

        Map<Field, Object> rootFields = rootVisit.getFields();
        // The map should contain at least the declared fields of SimpleNode
        Set<String> fieldNames = new HashSet<>();
        for (Field f : rootFields.keySet()) {
            fieldNames.add(f.getName());
        }
        assertThat(fieldNames, containsInAnyOrder(
                "id", "name", "ref", "primitiveArray", "objectArray", "collection", "map"
        ));

        // Verify a couple of field values
        assertEquals("root", rootFields.entrySet().stream()
                .filter(e -> e.getKey().getName().equals("name"))
                .map(Map.Entry::getValue)
                .findFirst()
                .orElse(null));

        assertEquals(child, rootFields.entrySet().stream()
                .filter(e -> e.getKey().getName().equals("ref"))
                .map(Map.Entry::getValue)
                .findFirst()
                .orElse(null));
    }

    @Test
    public void testSkipClasses() {
        SimpleNode child = new SimpleNode();
        child.name = "child";

        SimpleNode root = new SimpleNode();
        root.name = "root";
        root.ref = child;
        root.collection = new ArrayList<>();
        root.collection.add("skipMe");
        root.map = new HashMap<>();
        root.map.put("key", "skipValue");

        Set<Class<?>> skip = new HashSet<>(Arrays.asList(String.class));

        Collector collector = new Collector();
        Traverser.traverse(root, collector, skip);

        List<Object> visited = new ArrayList<>();
        for (NodeVisit v : collector.visits) {
            visited.add(v.getNode());
        }

        // Strings must not appear in visited nodes
        for (Object o : visited) {
            assertFalse("String instance should have been skipped", o instanceof String);
        }

        // Expected non‑String nodes
        assertThat(visited, containsInAnyOrder(
                root,
                child,
                root.collection,
                root.map
        ));
    }

    @Test
    public void testArrayTraversalNonPrimitive() {
        SimpleNode arrayNode = new SimpleNode();
        arrayNode.objectArray = new Object[]{"stringInArray", new SimpleNode()};

        Collector collector = new Collector();
        Traverser.traverse(arrayNode, collector, null);

        List<Object> visited = new ArrayList<>();
        for (NodeVisit v : collector.visits) {
            visited.add(v.getNode());
        }

        // The string element should be visited, the SimpleNode inside the array as well
        assertThat(visited, hasItems(arrayNode, "stringInArray"));
        // The inner SimpleNode should also be present
        SimpleNode inner = (SimpleNode) visited.stream()
                .filter(o -> o instanceof SimpleNode && o != arrayNode)
                .findFirst()
                .orElse(null);
        assertNotNull(inner);
    }

    @Test
    public void testCollectionTraversal() {
        SimpleNode child = new SimpleNode();
        child.name = "child";

        List<Object> list = new ArrayList<>();
        list.add("skipString");
        list.add(child);

        Collector collector = new Collector();
        Traverser.traverse(list, collector, Collections.singleton(String.class));

        List<Object> visited = new ArrayList<>();
        for (NodeVisit v : collector.visits) {
            visited.add(v.getNode());
        }

        // The collection itself and the child node should be visited; the string is skipped
        assertThat(visited, containsInAnyOrder(list, child));
        assertFalse(visited.contains("skipString"));
    }

    @Test
    public void testMapTraversal() {
        SimpleNode child = new SimpleNode();
        child.name = "child";

        Map<String, Object> map = new HashMap<>();
        map.put("skipKey", "skipValue");
        map.put("objKey", child);

        Collector collector = new Collector();
        Traverser.traverse(map, collector, Collections.singleton(String.class));

        List<Object> visited = new ArrayList<>();
        for (NodeVisit v : collector.visits) {
            visited.add(v.getNode());
        }

        // Map itself and the child node must be visited; no String instances
        assertThat(visited, containsInAnyOrder(map, child));
        for (Object o : visited) {
            assertFalse(o instanceof String);
        }
    }

    @Test
    public void testCycleDetection() {
        SimpleNode a = new SimpleNode();
        SimpleNode b = new SimpleNode();
        a.ref = b;
        b.ref = a; // creates a cycle

        Collector collector = new Collector();
        Traverser.traverse(a, collector, null);

        List<Object> visited = new ArrayList<>();
        for (NodeVisit v : collector.visits) {
            visited.add(v.getNode());
        }

        // Both nodes should be visited exactly once
        assertEquals(2, visited.size());
        assertThat(visited, containsInAnyOrder(a, b));
    }

    @Test
    public void testNullRootDoesNotInvokeVisitor() {
        Collector collector = new Collector();
        Traverser.traverse(null, collector, null);
        assertTrue("Visitor should not be called for null root", collector.visits.isEmpty());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testNullVisitorThrowsException() {
        Traverser.traverse(new SimpleNode(), (Consumer<NodeVisit>) null, null);
    }

    @Test
    public void testDeprecatedVisitorInterface() {
        SimpleNode root = new SimpleNode();
        root.name = "root";

        List<Object> visited = new ArrayList<>();
        Visitor legacyVisitor = visited::add;

        Traverser.traverse(root, legacyVisitor);

        // The root should be the only visited node (no other references)
        assertEquals(1, visited.size());
        assertSame(root, visited.get(0));
    }

    @Test
    public void testDeprecatedVisitorWithSkipArray() {
        SimpleNode root = new SimpleNode();
        root.name = "root";
        root.collection = new ArrayList<>();
        root.collection.add("skipMe");
        root.collection.add(new SimpleNode());

        List<Object> visited = new ArrayList<>();
        Visitor legacyVisitor = visited::add;

        Traverser.traverse(root, new Class<?>[]{String.class}, legacyVisitor);

        // The String instance should be skipped; collection and inner SimpleNode should be visited
        assertThat(visited, hasItems(root, root.collection));
        // Ensure no String instances are present
        for (Object o : visited) {
            assertFalse(o instanceof String);
        }
    }
}
