package com.cedarsoftware.util;

import com.cedarsoftware.util.Traverser;
import com.cedarsoftware.util.Traverser.NodeVisit;
import com.cedarsoftware.util.Traverser.Visitor;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import org.hamcrest.MatcherAssert;
import java.util.*;
import java.util.function.Consumer;

/**
 * Comprehensive JUnit‑4 test suite for {@link Traverser}.
 *
 * The tests cover:
 * <ul>
 *   <li>Argument validation (null visitors, null roots).</li>
 *   <li>Legacy API delegation.</li>
 *   <li>Correct traversal of objects, arrays, collections and maps.</li>
 *   <li>Class‑skip functionality.</li>
 *   <li>Cycle detection to avoid infinite loops.</li>
 * </ul>
 */
public class TraverserTest {

    /* --------------------------------------------------------------------- *
     *  Helper model classes used to build object graphs for the tests.
     * --------------------------------------------------------------------- */

    /** Simple POJO with primitive and reference fields. */
    static class SimpleNode {
        int id;
        String name;
        SimpleNode child;

        SimpleNode(int id, String name) {
            this.id = id;
            this.name = name;
        }
    }

    /** Holds an array of objects. */
    static class WithArray {
        Object[] elements;

        WithArray(Object... elements) {
            this.elements = elements;
        }
    }

    /** Holds a collection of objects. */
    static class WithCollection {
        Collection<Object> items;

        WithCollection(Collection<Object> items) {
            this.items = items;
        }
    }

    /** Holds a map of objects. */
    static class WithMap {
        Map<Object, Object> map;

        WithMap(Map<Object, Object> map) {
            this.map = map;
        }
    }

    /** Node used to create a cyclic reference. */
    static class CycleNode {
        CycleNode next;
    }

    /* --------------------------------------------------------------------- *
     *  Tests for argument validation.
     * --------------------------------------------------------------------- */

    @Test(expected = IllegalArgumentException.class)
    public void testTraverseModern_NullVisitor_Throws() {
        Traverser.traverse(new Object(), null, null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testTraverseLegacy_NullVisitor_Throws() {
        Traverser.traverse(new Object(), (Visitor) null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testTraverseLegacyWithSkip_NullVisitor_Throws() {
        Traverser.traverse(new Object(), new Class<?>[]{String.class}, null);
    }

    @Test
    public void testTraverse_NullRoot_NoVisit() {
        List<Object> visited = new ArrayList<>();
        Traverser.traverse(null, visit -> visited.add(visit.getNode()), null);
        assertTrue("No nodes should be visited when root is null", visited.isEmpty());
    }

    /* --------------------------------------------------------------------- *
     *  Basic object graph traversal (modern API).
     * --------------------------------------------------------------------- */

    @Test
    public void testTraverseSimpleObject_GraphVisited() {
        SimpleNode leaf = new SimpleNode(2, "leaf");
        SimpleNode root = new SimpleNode(1, "root");
        root.child = leaf;

        List<Object> visited = new ArrayList<>();
        Traverser.traverse(root, visit -> visited.add(visit.getNode()), null);

        // Expect root, leaf, and the String field values ("root", "leaf")
        MatcherAssert.assertThat(visited, containsInAnyOrder(
                root,
                leaf,
                "root",
                "leaf"
        ));
    }

    @Test
    public void testTraverseWithClassSkip_SkipsSpecifiedTypes() {
        SimpleNode leaf = new SimpleNode(2, "leaf");
        SimpleNode root = new SimpleNode(1, "root");
        root.child = leaf;

        Set<Class<?>> skip = Collections.singleton(String.class);
        List<Object> visited = new ArrayList<>();
        Traverser.traverse(root, visit -> visited.add(visit.getNode()), skip);

        // String values should be omitted because String.class is in the skip set.
        MatcherAssert.assertThat(visited, containsInAnyOrder(root, leaf));
        assertFalse("String values must be skipped", visited.contains("root"));
        assertFalse("String values must be skipped", visited.contains("leaf"));
    }

    /* --------------------------------------------------------------------- *
     *  Traversal of arrays, collections and maps.
     * --------------------------------------------------------------------- */

    @Test
    public void testTraverseArrayElements_AreVisited() {
        SimpleNode n1 = new SimpleNode(1, "n1");
        SimpleNode n2 = new SimpleNode(2, "n2");
        WithArray holder = new WithArray(n1, n2, "stringElement");

        List<Object> visited = new ArrayList<>();
        Traverser.traverse(holder, visit -> visited.add(visit.getNode()), null);

        MatcherAssert.assertThat(visited, containsInAnyOrder(
                holder,
                n1,
                n2,
                "stringElement",
                "n1",
                "n2"
        ));
    }

    @Test
    public void testTraverseCollectionElements_AreVisited() {
        SimpleNode n1 = new SimpleNode(1, "c1");
        SimpleNode n2 = new SimpleNode(2, "c2");
        WithCollection holder = new WithCollection(Arrays.asList(n1, n2, "extra"));

        List<Object> visited = new ArrayList<>();
        Traverser.traverse(holder, visit -> visited.add(visit.getNode()), null);

        MatcherAssert.assertThat(visited, containsInAnyOrder(
                holder,
                n1,
                n2,
                "extra",
                "c1",
                "c2"
        ));
    }

    @Test
    public void testTraverseMapKeysAndValues_AreVisited() {
        SimpleNode keyNode = new SimpleNode(10, "keyNode");
        SimpleNode valueNode = new SimpleNode(20, "valueNode");
        Map<Object, Object> map = new HashMap<>();
        map.put(keyNode, "keyString");
        map.put("valueString", valueNode);
        WithMap holder = new WithMap(map);

        List<Object> visited = new ArrayList<>();
        Traverser.traverse(holder, visit -> visited.add(visit.getNode()), null);

        MatcherAssert.assertThat(visited, containsInAnyOrder(
                holder,
                keyNode,
                valueNode,
                "keyString",
                "valueString",
                "keyNode",
                "valueNode"
        ));
    }

    /* --------------------------------------------------------------------- *
     *  Cycle detection – each object should be visited only once.
     * --------------------------------------------------------------------- */

    @Test
    public void testTraverseCyclicGraph_VisitsEachNodeOnce() {
        CycleNode a = new CycleNode();
        CycleNode b = new CycleNode();
        a.next = b;
        b.next = a; // creates a cycle

        List<Object> visited = new ArrayList<>();
        Traverser.traverse(a, visit -> visited.add(visit.getNode()), null);

        // Both a and b must appear exactly once; no infinite loop.
        MatcherAssert.assertThat(visited, containsInAnyOrder(a, b));
        assertEquals("Exactly two distinct nodes should be visited", 2, visited.size());
    }

    /* --------------------------------------------------------------------- *
     *  Legacy API (deprecated) – delegating to the modern implementation.
     * --------------------------------------------------------------------- */

    @Test
    public void testLegacyTraverse_DelegatesToModernImplementation() {
        SimpleNode leaf = new SimpleNode(5, "leaf");
        SimpleNode root = new SimpleNode(4, "root");
        root.child = leaf;

        List<Object> visited = new ArrayList<>();
        Visitor legacyVisitor = visited::add; // process(Object)

        Traverser.traverse(root, legacyVisitor);

        // The legacy API should produce the same visitation set as the modern one.
        MatcherAssert.assertThat(visited, containsInAnyOrder(
                root,
                leaf,
                "root",
                "leaf"
        ));
    }

    @Test
    public void testLegacyTraverseWithSkip_DelegatesCorrectly() {
        SimpleNode leaf = new SimpleNode(5, "leaf");
        SimpleNode root = new SimpleNode(4, "root");
        root.child = leaf;

        List<Object> visited = new ArrayList<>();
        Visitor legacyVisitor = visited::add;

        Traverser.traverse(root, new Class<?>[]{String.class}, legacyVisitor);

        // String fields are skipped.
        MatcherAssert.assertThat(visited, containsInAnyOrder(root, leaf));
        assertFalse("String fields must be skipped", visited.contains("root"));
        assertFalse("String fields must be skipped", visited.contains("leaf"));
    }

    /* --------------------------------------------------------------------- *
     *  Primitive array handling – should not push primitive elements onto the stack.
     * --------------------------------------------------------------------- */

    @Test
    public void testTraversePrimitiveArray_NoExtraVisits() {
        int[] primitives = {1, 2, 3};
        WithArray holder = new WithArray(primitives); // array element is a primitive array

        List<Object> visited = new ArrayList<>();
        Traverser.traverse(holder, visit -> visited.add(visit.getNode()), null);

        // Only the holder and the primitive array object should be visited.
        MatcherAssert.assertThat(visited, containsInAnyOrder(holder, primitives));
        assertEquals("Only two nodes expected (holder + primitive array)", 2, visited.size());
    }
}
