package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import java.util.*;
import java.lang.reflect.Field;

/**
 * Comprehensive JUnit‑4 test suite for {@link Traverser}.
 *
 * The tests cover:
 * <ul>
 *   <li>basic traversal of objects, arrays, collections and maps</li>
 *   <li>cycle detection</li>
 *   <li>skip‑class functionality (both public API and internal {@link Traverser.ClassInfo})</li>
 *   <li>edge cases such as {@code null} roots, empty containers and primitive arrays</li>
 *   <li>internal helper methods indirectly via the public API</li>
 * </ul>
 *
 * No mocking of Traverser internals is performed – the tests construct real objects
 * and use a simple {@link Visitor} implementation that records every visited instance.
 */
public class TraverserTest
{
    /** Simple POJO used throughout the tests. */
    public static class Node
    {
        public String name;               // primitive‑wrapper field (should be visited)
        public Node next;                // reference field (should be traversed)
        public int primitive;            // primitive field (should be ignored)
        public Node(String name) { this.name = name; }
    }

    /** A class that will be used in the “skip” tests. */
    public static class SkipNode extends Node
    {
        public SkipNode(String name) { super(name); }
    }

    /** Visitor that records every processed object in insertion order. */
    private static class RecordingVisitor implements Traverser.Visitor
    {
        final List<Object> visited = new ArrayList<>();

        @Override
        public void process(Object o)
        {
            visited.add(o);
        }
    }

    /**
     * Utility to invoke the private {@code getClassInfo} method via reflection.
     */
    private Traverser.ClassInfo getClassInfo(Traverser traverser, Class<?> clazz, Class<?>[] skip)
            throws Exception
    {
        java.lang.reflect.Method m = Traverser.class.getDeclaredMethod("getClassInfo", Class.class, Class[].class);
        m.setAccessible(true);
        return (Traverser.ClassInfo) m.invoke(traverser, clazz, skip);
    }

    @Test
    public void testTraverseSimpleObject() throws Exception
    {
        Node a = new Node("A");
        Node b = new Node("B");
        a.next = b;

        RecordingVisitor visitor = new RecordingVisitor();
        Traverser.traverse(a, visitor);

        // Both nodes should be visited, order is root first then child.
        assertThat(visitor.visited, containsInAnyOrder(a, b));
        assertEquals(2, visitor.visited.size());
    }

    @Test
    public void testTraverseWithCycle() throws Exception
    {
        Node a = new Node("A");
        Node b = new Node("B");
        a.next = b;
        b.next = a; // create a cycle

        RecordingVisitor visitor = new RecordingVisitor();
        Traverser.traverse(a, visitor);

        // Cycle must not cause an infinite loop – each node appears once.
        assertThat(visitor.visited, containsInAnyOrder(a, b));
        assertEquals(2, visitor.visited.size());
    }

    @Test
    public void testTraverseArrayOfObjectsIncludingNulls() throws Exception
    {
        Node a = new Node("A");
        Node b = new Node("B");
        Node[] array = new Node[] { a, null, b };

        RecordingVisitor visitor = new RecordingVisitor();
        Traverser.traverse(array, visitor);

        // Null element must be ignored.
        assertThat(visitor.visited, containsInAnyOrder(array, a, b));
        assertEquals(3, visitor.visited.size()); // array itself + two nodes
    }

    @Test
    public void testTraversePrimitiveArrayIsIgnored() throws Exception
    {
        int[] ints = new int[] {1, 2, 3};

        RecordingVisitor visitor = new RecordingVisitor();
        Traverser.traverse(ints, visitor);

        // Primitive arrays have no reference elements – only the array object itself.
        assertThat(visitor.visited, contains(ints));
        assertEquals(1, visitor.visited.size());
    }

    @Test
    public void testTraverseCollection() throws Exception
    {
        List<Node> list = new ArrayList<>();
        Node a = new Node("A");
        Node b = new Node("B");
        list.add(a);
        list.add(null); // null element should be ignored
        list.add(b);

        RecordingVisitor visitor = new RecordingVisitor();
        Traverser.traverse(list, visitor);

        // The collection itself, plus the two non‑null nodes.
        assertThat(visitor.visited, containsInAnyOrder(list, a, b));
        assertEquals(3, visitor.visited.size());
    }

    @Test
    public void testTraverseMap() throws Exception
    {
        Map<Node, Node> map = new HashMap<>();
        Node key = new Node("key");
        Node value = new Node("value");
        map.put(key, value);
        map.put(null, new Node("ignoreKey")); // null key ignored
        map.put(new Node("ignoreValue"), null); // null value ignored

        RecordingVisitor visitor = new RecordingVisitor();
        Traverser.traverse(map, visitor);

        // Map object + the two non‑null key/value objects.
        assertThat(visitor.visited, containsInAnyOrder(map, key, value));
        assertEquals(3, visitor.visited.size());
    }

    @Test
    public void testTraverseNullRootDoesNothing() throws Exception
    {
        RecordingVisitor visitor = new RecordingVisitor();
        Traverser.traverse(null, visitor);
        assertTrue(visitor.visited.isEmpty());
    }

    @Test
    public void testTraverseWithSkipClass() throws Exception
    {
        SkipNode skip = new SkipNode("skip");
        Node child = new Node("child");
        skip.next = child; // child should still be visited

        RecordingVisitor visitor = new RecordingVisitor();
        Traverser.traverse(skip, new Class[]{SkipNode.class}, visitor);

        // The SkipNode instance itself must be omitted, but its child must be visited.
        assertThat(visitor.visited, containsInAnyOrder(child));
        // The root object (skip) is not recorded, only the child.
        assertEquals(1, visitor.visited.size());
    }

    @Test
    public void testClassInfoSkipFlagViaPublicAPI() throws Exception
    {
        Traverser traverser = new Traverser();
        Traverser.ClassInfo info = getClassInfo(traverser, SkipNode.class, new Class[]{SkipNode.class});
        // The internal _skip flag should be true for a class that matches the skip list.
        java.lang.reflect.Field skipField = Traverser.ClassInfo.class.getDeclaredField("_skip");
        skipField.setAccessible(true);
        boolean skipFlag = (boolean) skipField.get(info);
        assertTrue("ClassInfo for a skipped class must have _skip == true", skipFlag);
    }

    @Test
    public void testClassInfoFieldsContainOnlyReferenceTypes() throws Exception
    {
        Traverser traverser = new Traverser();
        Traverser.ClassInfo info = getClassInfo(traverser, Node.class, null);
        java.lang.reflect.Field refFieldsField = Traverser.ClassInfo.class.getDeclaredField("_refFields");
        refFieldsField.setAccessible(true);
        Collection<Field> refFields = (Collection<Field>) refFieldsField.get(info);

        // Node has three fields: name (String, reference), next (Node, reference), primitive (int, primitive)
        // Only the two reference fields must be cached.
        Set<String> fieldNames = new HashSet<>();
        for (Field f : refFields) fieldNames.add(f.getName());

        assertThat(fieldNames, containsInAnyOrder("name", "next"));
        assertEquals(2, refFields.size());
    }

    @Test
    public void testWalkFieldsHandlesInaccessibleFieldsGracefully() throws Exception
    {
        // Create a class with a private field that cannot be accessed without setAccessible.
        class PrivateFieldClass
        {
            private Node hidden = new Node("hidden");
        }

        PrivateFieldClass obj = new PrivateFieldClass();
        RecordingVisitor visitor = new RecordingVisitor();

        // The static traverse method will internally invoke walkFields.
        Traverser.traverse(obj, visitor);

        // Both the root object and the hidden Node should be visited.
        assertThat(visitor.visited, hasItem(obj));
        assertThat(visitor.visited, hasItem(obj.hidden));
        assertEquals(2, visitor.visited.size());
    }

    @Test
    public void testMultipleTraversalsDoNotLeakState() throws Exception
    {
        Node a = new Node("A");
        Node b = new Node("B");
        a.next = b;

        RecordingVisitor visitor1 = new RecordingVisitor();
        Traverser.traverse(a, visitor1);
        assertEquals(2, visitor1.visited.size());

        // Second traversal with a different graph – ensure previous state is cleared.
        Node x = new Node("X");
        RecordingVisitor visitor2 = new RecordingVisitor();
        Traverser.traverse(x, visitor2);
        assertEquals(1, visitor2.visited.size());
        assertThat(visitor2.visited, contains(x));
    }
}
