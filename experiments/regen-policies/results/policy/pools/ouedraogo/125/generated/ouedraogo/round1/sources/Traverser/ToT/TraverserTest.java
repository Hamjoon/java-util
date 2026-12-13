package com.cedarsoftware.util;

import com.cedarsoftware.util.Traverser;
import com.cedarsoftware.util.Traverser.NodeVisit;
import com.cedarsoftware.util.Traverser.Visitor;
import org.junit.Test;
import org.junit.Before;

import java.lang.reflect.Field;
import java.util.*;
import java.util.function.Consumer;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class TraverserTest {

    private List<NodeVisit> nodeVisits;
    private List<Object> visitedObjects;

    @Before
    public void setUp() {
        nodeVisits = new ArrayList<>();
        visitedObjects = new ArrayList<>();
    }

    /* -------------------------------------------------------------
       Helper classes used in the tests
       ------------------------------------------------------------- */
    public static class Simple {
        public int intValue = 7;
        public String text = "hello";
    }

    public static class WithPrivate {
        private final int secret = 42;
        public String name = "private";
    }

    public static class Obj {
        public String name;
        public Obj(String n) { this.name = n; }
    }

    public static class Node {
        public Node next;
    }

    /* -------------------------------------------------------------
       1. Argument validation tests
       ------------------------------------------------------------- */
    @Test(expected = IllegalArgumentException.class)
    public void testTraverseNullVisitorThrows() {
        Traverser.traverse(new Object(), null, null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testDeprecatedTraverseNullVisitorThrows() {
        Traverser.traverse(new Object(), (Visitor) null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testDeprecatedTraverseWithArraySkipNullVisitorThrows() {
        Traverser.traverse(new Object(), new Class<?>[]{String.class}, null);
    }

    /* -------------------------------------------------------------
       2. Simple object traversal with class skipping
       ------------------------------------------------------------- */
    @Test
    public void testSimpleObjectTraversalWithSkip() {
        Simple root = new Simple();
        Set<Class<?>> skip = new HashSet<>(Collections.singletonList(String.class));

        Traverser.traverse(root, nodeVisits::add, skip);

        // Only the root should be visited because the String field is skipped
        assertThat(nodeVisits, hasSize(1));
        NodeVisit visit = nodeVisits.get(0);
        assertSame(root, visit.getNode());
        assertThat(visit.getNodeClass(), is(Simple.class));

        // Verify fields map contains both fields and correct values
        Map<Field, Object> fields = visit.getFields();
        assertThat(fields.keySet(), hasSize(2));
        // Find fields by name
        Field intField = fields.keySet().stream()
                .filter(f -> f.getName().equals("intValue"))
                .findFirst()
                .orElse(null);
        Field textField = fields.keySet().stream()
                .filter(f -> f.getName().equals("text"))
                .findFirst()
                .orElse(null);
        assertNotNull(intField);
        assertNotNull(textField);
        assertEquals(7, fields.get(intField));
        assertEquals("hello", fields.get(textField));
    }

    /* -------------------------------------------------------------
       3. Traversal of an object array (non‑primitive component type)
       ------------------------------------------------------------- */
    @Test
    public void testObjectArrayTraversal() {
        Obj[] array = new Obj[]{ new Obj("first"), new Obj("second") };
        Set<Class<?>> skip = new HashSet<>(Collections.singletonList(String.class));

        Traverser.traverse(array, nodeVisits::add, skip);

        // Expect: array root + two Obj instances = 3 visits
        assertThat(nodeVisits, hasSize(3));

        // Verify that the root visit is for the array itself
        NodeVisit rootVisit = nodeVisits.get(0);
        assertTrue(rootVisit.getNodeClass().isArray());
        assertEquals(2, Array.getLength(rootVisit.getNode()));
        assertTrue(rootVisit.getFields().isEmpty()); // arrays have no declared fields

        // Verify the two Obj visits
        Set<String> visitedNames = new HashSet<>();
        for (int i = 1; i < 3; i++) {
            NodeVisit v = nodeVisits.get(i);
            assertThat(v.getNode(), instanceOf(Obj.class));
            Field nameField = v.getFields().keySet().stream()
                    .filter(f -> f.getName().equals("name"))
                    .findFirst()
                    .orElse(null);
            assertNotNull(nameField);
            visitedNames.add((String) v.getFields().get(nameField));
        }
        assertThat(visitedNames, containsInAnyOrder("first", "second"));
    }

    /* -------------------------------------------------------------
       4. Traversal of a primitive array (elements should NOT be visited)
       ------------------------------------------------------------- */
    @Test
    public void testPrimitiveArrayTraversal() {
        int[] primArray = new int[]{1, 2, 3};

        Traverser.traverse(primArray, nodeVisits::add, null);

        // Only the array itself should be visited
        assertThat(nodeVisits, hasSize(1));
        NodeVisit visit = nodeVisits.get(0);
        assertTrue(visit.getNodeClass().isArray());
        assertEquals(3, Array.getLength(visit.getNode()));
    }

    /* -------------------------------------------------------------
       5. Traversal of a Collection (ArrayList)
       ------------------------------------------------------------- */
    @Test
    public void testCollectionTraversal() {
        Simple simple = new Simple();
        List<Object> list = new ArrayList<>();
        list.add(simple);
        list.add("skip-me"); // will be skipped via class skip

        Set<Class<?>> skip = new HashSet<>(Collections.singletonList(String.class));

        Traverser.traverse(list, nodeVisits::add, skip);

        // Expect: list root + Simple object = 2 visits
        assertThat(nodeVisits, hasSize(2));

        // First visit is the collection itself
        NodeVisit collectionVisit = nodeVisits.get(0);
        assertThat(collectionVisit.getNode(), instanceOf(ArrayList.class));

        // Second visit is the Simple instance
        NodeVisit simpleVisit = nodeVisits.get(1);
        assertSame(simple, simpleVisit.getNode());
    }

    /* -------------------------------------------------------------
       6. Traversal of a Map (HashMap)
       ------------------------------------------------------------- */
    @Test
    public void testMapTraversal() {
        Simple simple = new Simple();
        Map<String, Simple> map = new HashMap<>();
        map.put("key", simple);

        Set<Class<?>> skip = new HashSet<>(Collections.singletonList(String.class));

        Traverser.traverse(map, nodeVisits::add, skip);

        // Expect: map root + Simple object = 2 visits
        assertThat(nodeVisits, hasSize(2));

        NodeVisit mapVisit = nodeVisits.get(0);
        assertThat(mapVisit.getNode(), instanceOf(HashMap.class));

        NodeVisit simpleVisit = nodeVisits.get(1);
        assertSame(simple, simpleVisit.getNode());
    }

    /* -------------------------------------------------------------
       7. Cycle detection – a two‑node cycle should not cause infinite loop
       ------------------------------------------------------------- */
    @Test
    public void testCycleDetection() {
        Node a = new Node();
        Node b = new Node();
        a.next = b;
        b.next = a; // creates a cycle

        Traverser.traverse(a, nodeVisits::add, null);

        // Only two distinct Node instances should be visited
        assertThat(nodeVisits, hasSize(2));
        Set<Object> visited = new HashSet<>();
        for (NodeVisit v : nodeVisits) {
            visited.add(v.getNode());
        }
        assertThat(visited, containsInAnyOrder(a, b));
    }

    /* -------------------------------------------------------------
       8. Skipping via superclass (Number.class) – Integer should be skipped
       ------------------------------------------------------------- */
    @Test
    public void testSuperclassSkipping() {
        Integer root = 123; // Integer extends Number

        Set<Class<?>> skip = new HashSet<>(Collections.singletonList(Number.class));

        Traverser.traverse(root, nodeVisits::add, skip);

        // No visits because Integer is skipped
        assertTrue(nodeVisits.isEmpty());
    }

    /* -------------------------------------------------------------
       9. Deprecated API – ensure it delegates correctly to the new API
       ------------------------------------------------------------- */
    @Test
    public void testDeprecatedTraverseDelegates() {
        Simple root = new Simple();

        Traverser.traverse(root, new Visitor() {
            @Override
            public void process(Object o) {
                visitedObjects.add(o);
            }
        });

        // Deprecated version should visit the root and its fields (String is not skipped)
        // So we expect root + the String object (since String is not in skip set)
        assertThat(visitedObjects, hasSize(2));
        assertThat(visitedObjects, containsInAnyOrder(root, root.text));
    }

    /* -------------------------------------------------------------
       10. NodeVisit fields map is unmodifiable
       ------------------------------------------------------------- */
    @Test
    public void testNodeVisitFieldsUnmodifiable() {
        WithPrivate obj = new WithPrivate();

        Traverser.traverse(obj, nodeVisits::add, null);
        assertThat(nodeVisits, hasSize(1));
        NodeVisit visit = nodeVisits.get(0);
        Map<Field, Object> fields = visit.getFields();

        // Attempt to modify should throw UnsupportedOperationException
        try {
            fields.put(null, null);
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException e) {
            // expected
        }

        // Verify that the private field is present and accessible
        Field secretField = fields.keySet().stream()
                .filter(f -> f.getName().equals("secret"))
                .findFirst()
                .orElse(null);
        assertNotNull(secretField);
        assertEquals(42, fields.get(secretField));
    }

    /* -------------------------------------------------------------
       11. Verify that non‑primitive fields that are null are ignored
       ------------------------------------------------------------- */
    @Test
    public void testNullReferenceFieldsAreIgnored() {
        class Container {
            public Simple nonNull = new Simple();
            public Simple nullRef = null;
        }
        Container root = new Container();

        Traverser.traverse(root, nodeVisits::add, null);

        // Visits: Container, Simple (nonNull). Null reference should not be added.
        assertThat(nodeVisits, hasSize(2));
        Set<Object> visited = new HashSet<>();
        for (NodeVisit v : nodeVisits) {
            visited.add(v.getNode());
        }
        assertTrue(visited.contains(root));
        assertTrue(visited.contains(root.nonNull));
        assertFalse(visited.contains(null));
    }
}
