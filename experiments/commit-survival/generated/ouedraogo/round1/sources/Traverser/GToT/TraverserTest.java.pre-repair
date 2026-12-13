package com.cedarsoftware.util;

import org.junit.Test;
import java.util.*;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class TraverserTest {

    /** Simple Visitor that records every object passed to process(). */
    private static class RecordingVisitor implements Traverser.Visitor {
        final List<Object> visited = new ArrayList<>();

        @Override
        public void process(Object o) {
            visited.add(o);
        }

        /** Helper to check that a particular object instance was visited exactly once. */
        void assertVisitedOnce(Object obj) {
            long count = visited.stream().filter(o -> o == obj).count();
            assertEquals("Object should be visited exactly once", 1L, count);
        }

        /** Helper to assert that no objects were visited. */
        void assertNoVisits() {
            assertTrue("No objects should have been visited", visited.isEmpty());
        }
    }

    /* --------------------------------------------------------------------- */
    /* Helper classes used in the tests                                        */
    /* --------------------------------------------------------------------- */

    /** Simple node that can form a cycle. */
    private static class Node {
        Node next;
        String name;

        Node(String name) { this.name = name; }
    }

    /** Class that we may ask Traverser to skip. */
    private static class SkipMe {
        String data = "skip";
    }

    /** Holds an Object[] array (non‑primitive) */
    private static class WithArray {
        Object[] arr;

        WithArray(Object... elements) { this.arr = elements; }
    }

    /** Holds an int[] array (primitive) */
    private static class WithPrimitiveArray {
        int[] ints;

        WithPrimitiveArray(int... values) { this.ints = values; }
    }

    /** Holds a Collection of objects. */
    private static class WithCollection {
        Collection<Object> coll;

        WithCollection(Collection<Object> coll) { this.coll = coll; }
    }

    /** Holds a Map of objects. */
    private static class WithMap {
        Map<String, Object> map;

        WithMap(Map<String, Object> map) { this.map = map; }
    }

    /* --------------------------------------------------------------------- */
    /* 1. Basic traversal of a single non‑null object                           */
    /* --------------------------------------------------------------------- */
    @Test
    public void testTraverseSimpleObject() {
        RecordingVisitor visitor = new RecordingVisitor();
        String root = "root";

        Traverser.traverse(root, visitor);

        assertEquals(1, visitor.visited.size());
        assertSame(root, visitor.visited.get(0));
    }

    /* --------------------------------------------------------------------- */
    /* 2. Traversal with a null root (nothing should be visited)              */
    /* --------------------------------------------------------------------- */
    @Test
    public void testTraverseNullRoot() {
        RecordingVisitor visitor = new RecordingVisitor();

        Traverser.traverse(null, visitor);

        visitor.assertNoVisits();
    }

    /* --------------------------------------------------------------------- */
    /* 3. Traversal with a visitor that is null – should throw NPE            */
    /* --------------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void testTraverseVisitorNull() {
        Traverser.traverse("anything", null);
    }

    /* --------------------------------------------------------------------- */
    /* 4. Traversal of a cyclic object graph (Node a -> b -> a)                */
    /* --------------------------------------------------------------------- */
    @Test
    public void testTraverseWithCycle() {
        Node a = new Node("A");
        Node b = new Node("B");
        a.next = b;
        b.next = a; // create cycle

        RecordingVisitor visitor = new RecordingVisitor();
        Traverser.traverse(a, visitor);

        // Both nodes should be visited exactly once, plus the root (which is a)
        // The root is 'a' itself, so total visited objects = 2 (a and b)
        assertEquals(2, visitor.visited.size());
        visitor.assertVisitedOnce(a);
        visitor.assertVisitedOnce(b);
    }

    /* --------------------------------------------------------------------- */
    /* 5. Traversal with a skip class – objects of that class must be ignored */
    /* --------------------------------------------------------------------- */
    @Test
    public void testTraverseWithSkipClass() {
        SkipMe skipInstance = new SkipMe();
        Node node = new Node("node");
        // embed the skippable object inside a container that will be visited
        WithCollection container = new WithCollection(Arrays.asList(skipInstance, node));

        RecordingVisitor visitor = new RecordingVisitor();
        Traverser.traverse(container, new Class<?>[]{SkipMe.class}, visitor);

        // The container and the node should be visited, but SkipMe should not.
        assertThat(visitor.visited, hasItems(container, node));
        assertThat(visitor.visited, not(hasItem(skipInstance)));
    }

    /* --------------------------------------------------------------------- */
    /* 6. Traversal when the skip array contains Object.class (everything)   */
    /* --------------------------------------------------------------------- */
    @Test
    public void testTraverseSkipAllObjects() {
        Node node = new Node("solo");
        RecordingVisitor visitor = new RecordingVisitor();

        Traverser.traverse(node, new Class<?>[]{Object.class}, visitor);

        // Because Object.class is assignable from every class, nothing should be visited.
        visitor.assertNoVisits();
    }

    /* --------------------------------------------------------------------- */
    /* 7. Traversal of an Object[] array (including null elements)             */
    /* --------------------------------------------------------------------- */
    @Test
    public void testTraverseObjectArray() {
        String s1 = "first";
        String s2 = "second";
        WithArray root = new WithArray(s1, null, s2);

        RecordingVisitor visitor = new RecordingVisitor();
        Traverser.traverse(root, visitor);

        // Expect root and the two non‑null array elements
        assertEquals(3, visitor.visited.size());
        assertThat(visitor.visited, hasItems(root, s1, s2));
        assertThat(visitor.visited, not(hasItem(null)));
    }

    /* --------------------------------------------------------------------- */
    /* 8. Traversal of a primitive array – only the root should be visited   */
    /* --------------------------------------------------------------------- */
    @Test
    public void testTraversePrimitiveArray() {
        WithPrimitiveArray root = new WithPrimitiveArray(1, 2, 3);

        RecordingVisitor visitor = new RecordingVisitor();
        Traverser.traverse(root, visitor);

        // Primitive array elements are not traversed.
        assertEquals(1, visitor.visited.size());
        assertSame(root, visitor.visited.get(0));
    }

    /* --------------------------------------------------------------------- */
    /* 9. Traversal of a Collection containing various objects                 */
    /* --------------------------------------------------------------------- */
    @Test
    public void testTraverseCollection() {
        String s = "elem";
        Node node = new Node("node");
        List<Object> list = new ArrayList<>();
        list.add(s);
        list.add(null);
        list.add(node);
        WithCollection root = new WithCollection(list);

        RecordingVisitor visitor = new RecordingVisitor();
        Traverser.traverse(root, visitor);

        // root, the string, and the node should be visited (null ignored)
        assertEquals(3, visitor.visited.size());
        assertThat(visitor.visited, hasItems(root, s, node));
        assertThat(visitor.visited, not(hasItem(null)));
    }

    /* --------------------------------------------------------------------- */
    /* 10. Traversal of a Map – both keys and values are visited               */
    /* --------------------------------------------------------------------- */
    @Test
    public void testTraverseMap() {
        String key = "key";
        Node value = new Node("value");
        Map<String, Object> map = new HashMap<>();
        map.put(key, value);
        WithMap root = new WithMap(map);

        RecordingVisitor visitor = new RecordingVisitor();
        Traverser.traverse(root, visitor);

        // root, the key and the value should be visited
        assertEquals(3, visitor.visited.size());
        assertThat(visitor.visited, hasItems(root, key, value));
    }

    /* --------------------------------------------------------------------- */
    /* 11. Verify that ClassInfo caching does not affect correctness – we     */
    /*     invoke walk twice on the same graph and expect the same visits.    */
    /* --------------------------------------------------------------------- */
    @Test
    public void testClassInfoCachingDoesNotDuplicateVisits() {
        Node a = new Node("A");
        Node b = new Node("B");
        a.next = b;
        b.next = null;

        RecordingVisitor visitor1 = new RecordingVisitor();
        Traverser.traverse(a, visitor1);
        assertEquals(2, visitor1.visited.size());

        // Second traversal on the same object graph – should still visit each once
        RecordingVisitor visitor2 = new RecordingVisitor();
        Traverser.traverse(a, visitor2);
        assertEquals(2, visitor2.visited.size());
    }

    /* --------------------------------------------------------------------- */
    /* 12. Direct test of the ClassInfo constructor’s skip logic via Traverser */
    /* --------------------------------------------------------------------- */
    @Test
    public void testClassInfoSkipLogicThroughTraverse() {
        // SkipMe is the class we want to skip; we also embed it inside another object
        SkipMe skip = new SkipMe();
        WithCollection container = new WithCollection(Collections.singleton(skip));

        RecordingVisitor visitor = new RecordingVisitor();
        Traverser.traverse(container, new Class<?>[]{SkipMe.class}, visitor);

        // Only the container should be visited; SkipMe must be omitted.
        assertEquals(1, visitor.visited.size());
        assertSame(container, visitor.visited.get(0));
    }
}
