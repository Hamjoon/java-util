package com.cedarsoftware.util;

import com.cedarsoftware.util.Traverser;
import com.cedarsoftware.util.Traverser.Visitor;
import com.cedarsoftware.util.Traverser.ClassInfo;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class TraverserTest {

    /** Simple visitor that records every object passed to {@code process}. */
    private static class RecordingVisitor implements Visitor {
        final List<Object> visited = new ArrayList<>();

        @Override
        public void process(Object o) {
            visited.add(o);
        }
    }

    /** Helper class with a reference field – used to test cycle detection. */
    private static class Node {
        Node next;
        Node(String name) { /* name not needed */ }
    }

    /** Helper class with primitive and reference fields – used for field‑walk tests. */
    private static class Container {
        int primitive = 42;
        String text = "hello";
    }

    /** Helper classes for skip‑testing (super‑class relationship). */
    private static class Base { }
    private static class Derived extends Base { }

    /* ---------------------------------------------------------------------- */
    /*  PUBLIC METHOD LIST (for reference)                                   */
    /* ---------------------------------------------------------------------- */
    // public static void traverse(Object o, Visitor visitor)
    // public static void traverse(Object o, Class<?>[] skip, Visitor visitor)
    // public void walk(Object root, Class<?>[] skip, Visitor visitor)

    /* ---------------------------------------------------------------------- */
    /*  BASIC FUNCTIONALITY TESTS                                              */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testTraverseSimpleObject() {
        RecordingVisitor visitor = new RecordingVisitor();
        String root = "rootString";

        Traverser.traverse(root, visitor);

        // The root object itself should be visited exactly once.
        assertEquals(1, visitor.visited.size());
        assertSame(root, visitor.visited.get(0));
    }

    @Test
    public void testTraverseNullRoot() {
        RecordingVisitor visitor = new RecordingVisitor();

        Traverser.traverse(null, visitor);

        // Null root must not trigger any visitor calls.
        assertTrue(visitor.visited.isEmpty());
    }

    @Test(expected = NullPointerException.class)
    public void testTraverseNullVisitor() {
        // visitor is null → NPE when Traverser tries to call visitor.process(...)
        Traverser.traverse("anything", null);
    }

    @Test
    public void testTraversePrimitiveArray() {
        RecordingVisitor visitor = new RecordingVisitor();
        int[] primitives = {1, 2, 3};

        Traverser.traverse(primitives, visitor);

        // The array object itself is visited, but its primitive elements are not.
        assertEquals(1, visitor.visited.size());
        assertSame(primitives, visitor.visited.get(0));
    }

    @Test
    public void testTraverseObjectArray() {
        RecordingVisitor visitor = new RecordingVisitor();
        String[] strings = {"a", "b", null, "c"};

        Traverser.traverse(strings, visitor);

        // Expect the array object plus each non‑null element.
        assertEquals(4, visitor.visited.size());
        assertSame(strings, visitor.visited.get(0));
        assertTrue(visitor.visited.containsAll(Arrays.asList("a", "b", "c")));
    }

    @Test
    public void testTraverseCollection() {
        RecordingVisitor visitor = new RecordingVisitor();
        List<Object> list = new ArrayList<>();
        list.add("first");
        list.add(123);               // Integer (non‑primitive) should be visited
        list.add(null);              // null is ignored
        list.add(true);              // Boolean (non‑primitive) should be visited

        Traverser.traverse(list, visitor);

        // Collection itself + 3 non‑null elements.
        assertEquals(4, visitor.visited.size());
        assertSame(list, visitor.visited.get(0));
        assertTrue(visitor.visited.subList(1, 4).containsAll(Arrays.asList("first", 123, true)));
    }

    @Test
    public void testTraverseMap() {
        RecordingVisitor visitor = new RecordingVisitor();
        Map<String, Integer> map = new HashMap<>();
        map.put("one", 1);
        map.put(null, 2);          // key null → ignored
        map.put("three", null);   // value null → ignored

        Traverser.traverse(map, visitor);

        // Map itself + each non‑null key and its non‑null value.
        // Expected visited: map, "one", 1, "three"
        assertEquals(4, visitor.visited.size());
        assertSame(map, visitor.visited.get(0));
        assertTrue(visitor.visited.subList(1, 4).containsAll(Arrays.asList("one", 1, "three")));
    }

    @Test
    public void testWalkWithSkipArray() {
        RecordingVisitor visitor = new RecordingVisitor();
        String[] strings = {"keep", "skipMe"};
        // Skip class java.lang.String → none of the String instances should be processed.
        Traverser.traverse(strings, new Class<?>[]{String.class}, visitor);

        // Only the array object itself should be visited.
        assertEquals(1, visitor.visited.size());
        assertSame(strings, visitor.visited.get(0));
    }

    @Test
    public void testWalkSkipSuperclass() {
        RecordingVisitor visitor = new RecordingVisitor();
        Derived derived = new Derived();

        // Skip Base.class – Derived is assignable to Base, so it should be skipped.
        Traverser.traverse(derived, new Class<?>[]{Base.class}, visitor);

        // No objects should be visited because the root is skipped.
        assertTrue(visitor.visited.isEmpty());
    }

    @Test
    public void testWalkWithFields() {
        RecordingVisitor visitor = new RecordingVisitor();
        Container container = new Container();

        Traverser.traverse(container, visitor);

        // Expected: container, its String field "hello"
        assertEquals(2, visitor.visited.size());
        assertSame(container, visitor.visited.get(0));
        assertTrue(visitor.visited.contains("hello"));
    }

    /* ---------------------------------------------------------------------- */
    /*  EDGE CASES & CYCLE DETECTION                                          */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testCycleDetection() {
        RecordingVisitor visitor = new RecordingVisitor();
        Node node = new Node("self");
        node.next = node; // create a self‑reference cycle

        Traverser.traverse(node, visitor);

        // The node should be visited exactly once; the cycle must not cause infinite loop.
        assertEquals(1, visitor.visited.size());
        assertSame(node, visitor.visited.get(0));
    }

    @Test
    public void testDeepObjectGraphWithMixedTypes() {
        RecordingVisitor visitor = new RecordingVisitor();

        // Build a mixed graph:
        // root -> list -> [container, map]
        // map -> key: node, value: array of strings
        Node node = new Node("n");
        Container container = new Container();
        String[] strArray = {"x", "y"};
        Map<Object, Object> map = new HashMap<>();
        map.put(node, strArray);
        List<Object> list = new ArrayList<>();
        list.add(container);
        list.add(map);
        Object root = list;

        Traverser.traverse(root, visitor);

        // Verify that all reachable non‑primitive objects are visited exactly once.
        Set<Object> expected = new HashSet<>();
        expected.add(root);          // the list itself
        expected.add(container);     // container instance
        expected.add(container.text); // the string field inside Container
        expected.add(map);           // the map
        expected.add(node);          // the node key
        expected.add(strArray);      // the string array
        expected.add(strArray[0]);  // "x"
        expected.add(strArray[1]);  // "y"

        assertEquals(expected.size(), visitor.visited.size());
        assertTrue(visitor.visited.containsAll(expected));
    }
}
