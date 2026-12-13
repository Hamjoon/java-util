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

    /** Simple POJO used in many tests */
    public static class SimpleNode {
        public String name;
        private int secret;               // private – should be reported as "<inaccessible>"
        public SimpleNode child;

        public SimpleNode(String name, int secret) {
            this.name = name;
            this.secret = secret;
        }
    }

    /** Class that creates a cyclic reference */
    public static class CyclicNode {
        public CyclicNode next;
    }

    @Test(expected = IllegalArgumentException.class)
    public void testTraverseNullVisitorThrows() {
        Traverser.traverse(new Object(), (Consumer<NodeVisit>) null, null);
    }

    @Test
    public void testTraverseRootNullDoesNothing() {
        List<NodeVisit> visits = new ArrayList<>();
        Traverser.traverse(null, visits::add, null);
        assertTrue("No visits should be recorded for a null root", visits.isEmpty());
    }

    @Test
    public void testTraverseSimpleObjectVisitsRootAndFields() {
        SimpleNode root = new SimpleNode("root", 42);
        SimpleNode child = new SimpleNode("child", 7);
        root.child = child;

        List<NodeVisit> visits = new ArrayList<>();
        Traverser.traverse(root, visits::add, null);

        // Expect two visits: root and child (order may be root first)
        assertThat(visits, hasSize(2));

        NodeVisit rootVisit = visits.get(0);
        assertSame(root, rootVisit.getNode());
        assertEquals(SimpleNode.class, rootVisit.getNodeClass());

        Map<Field, Object> rootFields = rootVisit.getFields();
        // The map must contain exactly the declared fields (including the private one)
        assertThat(rootFields.keySet(), hasSize(3));

        // Find the public field 'name' and verify its value
        Field nameField = findFieldByName(rootFields.keySet(), "name");
        assertNotNull(nameField);
        assertEquals("root", rootFields.get(nameField));

        // Private field 'secret' should be reported as inaccessible
        Field secretField = findFieldByName(rootFields.keySet(), "secret");
        assertNotNull(secretField);
        assertEquals("<inaccessible>", rootFields.get(secretField));

        // The 'child' field should reference the child object
        Field childField = findFieldByName(rootFields.keySet(), "child");
        assertNotNull(childField);
        assertSame(child, rootFields.get(childField));

        // Verify child node visit
        NodeVisit childVisit = visits.get(1);
        assertSame(child, childVisit.getNode());
        assertEquals(SimpleNode.class, childVisit.getNodeClass());
    }

    @Test
    public void testTraverseArrayObjectElementsVisited() {
        SimpleNode a = new SimpleNode("A", 1);
        SimpleNode b = new SimpleNode("B", 2);
        SimpleNode[] array = new SimpleNode[]{a, b};

        List<NodeVisit> visits = new ArrayList<>();
        Traverser.traverse(array, visits::add, null);

        // Visits: the array itself + the two elements (order: array, b, a because stack adds first)
        assertThat(visits, hasSize(3));

        // First visit is the array
        NodeVisit arrayVisit = visits.get(0);
        assertSame(array, arrayVisit.getNode());
        assertTrue(arrayVisit.getNodeClass().isArray());

        // The other two visits are the elements (order may vary)
        Set<Object> visitedElements = new HashSet<>(Arrays.asList(visits.get(1).getNode(), visits.get(2).getNode()));
        assertTrue(visitedElements.contains(a));
        assertTrue(visitedElements.contains(b));
    }

    @Test
    public void testTraversePrimitiveArrayDoesNotVisitElements() {
        int[] primitiveArray = new int[]{1, 2, 3};

        List<NodeVisit> visits = new ArrayList<>();
        Traverser.traverse(primitiveArray, visits::add, null);

        // Only the array itself should be visited
        assertThat(visits, hasSize(1));
        NodeVisit arrayVisit = visits.get(0);
        assertSame(primitiveArray, arrayVisit.getNode());
        assertTrue(arrayVisit.getNodeClass().isArray());
    }

    @Test
    public void testTraverseCollectionElementsVisited() {
        SimpleNode a = new SimpleNode("A", 10);
        SimpleNode b = new SimpleNode("B", 20);
        List<SimpleNode> list = new ArrayList<>(Arrays.asList(a, b));

        List<NodeVisit> visits = new ArrayList<>();
        Traverser.traverse(list, visits::add, null);

        // Visits: the collection itself + the two elements
        assertThat(visits, hasSize(3));

        NodeVisit collectionVisit = visits.get(0);
        assertSame(list, collectionVisit.getNode());
        assertTrue(Collection.class.isAssignableFrom(collectionVisit.getNodeClass()));

        Set<Object> visitedElements = new HashSet<>(Arrays.asList(visits.get(1).getNode(), visits.get(2).getNode()));
        assertTrue(visitedElements.contains(a));
        assertTrue(visitedElements.contains(b));
    }

    @Test
    public void testTraverseMapKeyAndValueVisited() {
        SimpleNode key = new SimpleNode("key", 0);
        SimpleNode value = new SimpleNode("value", 0);
        Map<SimpleNode, SimpleNode> map = new HashMap<>();
        map.put(key, value);

        List<NodeVisit> visits = new ArrayList<>();
        Traverser.traverse(map, visits::add, null);

        // Visits: the map itself + key + value
        assertThat(visits, hasSize(3));

        NodeVisit mapVisit = visits.get(0);
        assertSame(map, mapVisit.getNode());
        assertTrue(Map.class.isAssignableFrom(mapVisit.getNodeClass()));

        Set<Object> visitedObjects = new HashSet<>(Arrays.asList(visits.get(1).getNode(), visits.get(2).getNode()));
        assertTrue(visitedObjects.contains(key));
        assertTrue(visitedObjects.contains(value));
    }

    @Test
    public void testTraverseWithClassSkipping() {
        SimpleNode root = new SimpleNode("root", 1);
        root.child = new SimpleNode("child", 2);
        // Also add a String field via a wrapper object
        Wrapper wrapper = new Wrapper(root, "skip me");

        Set<Class<?>> skip = new HashSet<>(Collections.singletonList(String.class));
        List<NodeVisit> visits = new ArrayList<>();
        Traverser.traverse(wrapper, visits::add, skip);

        // Visits should include Wrapper and SimpleNode objects but NOT the String instance
        assertThat(visits, hasSize(3));

        // Verify that none of the visited nodes is a String
        for (NodeVisit v : visits) {
            assertNotEquals(String.class, v.getNodeClass());
        }
    }

    @Test
    public void testTraverseWithClassSkippingUsingSuperclass() {
        // Skip Object.class – this should cause every non‑primitive object to be skipped
        SimpleNode root = new SimpleNode("root", 1);
        Set<Class<?>> skip = new HashSet<>(Collections.singletonList(Object.class));
        List<NodeVisit> visits = new ArrayList<>();
        Traverser.traverse(root, visits::add, skip);

        // The root itself is also an Object, so it should be skipped entirely → no visits
        assertTrue(visits.isEmpty());
    }

    @Test
    public void testTraverseWithCycleDetection() {
        CyclicNode node1 = new CyclicNode();
        CyclicNode node2 = new CyclicNode();
        node1.next = node2;
        node2.next = node1; // cycle

        List<NodeVisit> visits = new ArrayList<>();
        Traverser.traverse(node1, visits::add, null);

        // Expect exactly two visits: node1 and node2, not infinite recursion
        assertThat(visits, hasSize(2));
        Set<Object> visited = new HashSet<>(Arrays.asList(visits.get(0).getNode(), visits.get(1).getNode()));
        assertTrue(visited.contains(node1));
        assertTrue(visited.contains(node2));
    }

    @Test
    public void testDeprecatedVisitorMethodIsForwarded() {
        SimpleNode root = new SimpleNode("root", 0);
        final List<Object> visited = new ArrayList<>();

        Visitor visitor = new Visitor() {
            @Override
            public void process(Object o) {
                visited.add(o);
            }
        };

        Traverser.traverse(root, visitor);

        // The deprecated API should still visit the root (and its child if any)
        assertThat(visited, hasSize(1));
        assertSame(root, visited.get(0));
    }

    @Test
    public void testDeprecatedVisitorWithSkipArrayIsForwarded() {
        SimpleNode root = new SimpleNode("root", 0);
        SimpleNode child = new SimpleNode("child", 0);
        root.child = child;

        final List<Object> visited = new ArrayList<>();

        Visitor visitor = visited::add;
        Traverser.traverse(root, new Class<?>[]{String.class}, visitor);

        // Both root and child should be visited (String class is not present)
        assertThat(visited, hasSize(2));
        assertTrue(visited.contains(root));
        assertTrue(visited.contains(child));
    }

    @Test
    public void testNodeVisitFieldsMapIsUnmodifiable() {
        SimpleNode root = new SimpleNode("root", 0);
        List<NodeVisit> visits = new ArrayList<>();
        Traverser.traverse(root, visits::add, null);
        NodeVisit visit = visits.get(0);
        Map<Field, Object> fieldsMap = visit.getFields();

        try {
            fieldsMap.put(null, null);
            fail("Expected UnsupportedOperationException when modifying fields map");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    /** Helper class used for class‑skipping test */
    public static class Wrapper {
        public SimpleNode node;
        public String text;

        public Wrapper(SimpleNode node, String text) {
            this.node = node;
            this.text = text;
        }
    }

    /** Utility to locate a Field by its name from a collection of Fields */
    private static Field findFieldByName(Collection<Field> fields, String name) {
        for (Field f : fields) {
            if (f.getName().equals(name)) {
                return f;
            }
        }
        return null;
    }
}
