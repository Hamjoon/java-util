package com.cedarsoftware.util;

import com.cedarsoftware.util.Traverser;
import com.cedarsoftware.util.Traverser.ClassInfo;
import com.cedarsoftware.util.Traverser.Visitor;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.*;

public class TraverserTest {

    /** Simple visitor that records every processed object. */
    private static class RecordingVisitor implements Visitor {
        final List<Object> visited = new ArrayList<>();
        @Override
        public void process(Object o) {
            visited.add(o);
        }
    }

    /** Helper POJO used in many tests. */
    static class Node {
        Node next;
        String name;
        Node(String name) { this.name = name; }
    }

    /** POJO that holds an Object array. */
    static class WithArray {
        Object[] array;
        WithArray(Object[] array) { this.array = array; }
    }

    /** POJO that holds a Collection field. */
    static class WithCollection {
        Collection<Object> coll;
        WithCollection(Collection<Object> coll) { this.coll = coll; }
    }

    /** POJO that holds a Map field. */
    static class WithMap {
        Map<Object, Object> map;
        WithMap(Map<Object, Object> map) { this.map = map; }
    }

    @Test
    public void testTraverseSimpleObjectGraph() {
        Node n1 = new Node("first");
        Node n2 = new Node("second");
        n1.next = n2;

        RecordingVisitor visitor = new RecordingVisitor();
        Traverser.traverse(n1, visitor);

        // Expect root, its "next" field, and both name strings.
        assertThat(visitor.visited, hasSize(4));
        assertThat(visitor.visited, containsInAnyOrder(
                (Object) n1,
                (Object) n2,
                (Object) n1.name,
                (Object) n2.name));
    }

    @Test
    public void testTraverseWithSkipClass() {
        Node n1 = new Node("first");
        Node n2 = new Node("second");
        n1.next = n2;

        RecordingVisitor visitor = new RecordingVisitor();
        // Skip all String objects
        Traverser.traverse(n1, new Class<?>[]{String.class}, visitor);

        // Strings should be omitted, only the two Node instances remain.
        assertThat(visitor.visited, hasSize(2));
        assertThat(visitor.visited, containsInAnyOrder((Object) n1, (Object) n2));
    }

    @Test
    public void testArrayTraversal() {
        Node a = new Node("A");
        Node b = new Node("B");
        WithArray holder = new WithArray(new Object[]{a, b, null});

        RecordingVisitor visitor = new RecordingVisitor();
        Traverser.traverse(holder, visitor);

        // holder, the array object, both nodes and their name strings
        assertThat(visitor.visited, hasSize(6));
        assertThat(visitor.visited, hasItems(
                (Object) holder,
                (Object) holder.array,
                (Object) a,
                (Object) b,
                (Object) a.name,
                (Object) b.name));
    }

    @Test
    public void testPrimitiveArrayIsNotExpanded() {
        int[] ints = {1, 2, 3};
        RecordingVisitor visitor = new RecordingVisitor();
        Traverser.traverse(ints, visitor);

        // Only the root int[] should be visited; primitive elements are not objects.
        assertThat(visitor.visited, hasSize(1));
        assertThat(visitor.visited.get(0), sameInstance((Object) ints));
    }

    @Test
    public void testCollectionTraversal() {
        Node n1 = new Node("one");
        Node n2 = new Node("two");
        List<Object> list = new ArrayList<>();
        list.add(n1);
        list.add(null);
        list.add(n2);
        WithCollection holder = new WithCollection(list);

        RecordingVisitor visitor = new RecordingVisitor();
        Traverser.traverse(holder, visitor);

        // holder, list, both nodes and their name strings
        assertThat(visitor.visited, hasSize(6));
        assertThat(visitor.visited, hasItems(
                (Object) holder,
                (Object) list,
                (Object) n1,
                (Object) n2,
                (Object) n1.name,
                (Object) n2.name));
    }

    @Test
    public void testMapTraversal() {
        Node keyNode = new Node("key");
        String valueString = "value";
        Map<Object, Object> map = new HashMap<>();
        map.put(keyNode, valueString);
        WithMap holder = new WithMap(map);

        RecordingVisitor visitor = new RecordingVisitor();
        Traverser.traverse(holder, visitor);

        // holder, map, keyNode, keyNode.name, valueString
        assertThat(visitor.visited, hasSize(5));
        assertThat(visitor.visited, hasItems(
                (Object) holder,
                (Object) map,
                (Object) keyNode,
                (Object) keyNode.name,
                (Object) valueString));
    }

    @Test
    public void testMapTraversalWithSkipValue() {
        Node keyNode = new Node("key");
        String valueString = "value";
        Map<Object, Object> map = new HashMap<>();
        map.put(keyNode, valueString);
        WithMap holder = new WithMap(map);

        RecordingVisitor visitor = new RecordingVisitor();
        // Skip String class – the map value should not be visited.
        Traverser.traverse(holder, new Class<?>[]{String.class}, visitor);

        // holder, map, keyNode, keyNode.name (no valueString)
        assertThat(visitor.visited, hasSize(4));
        assertThat(visitor.visited, not(hasItem(valueString)));
    }

    @Test
    public void testCycleDetection() {
        Node n1 = new Node("A");
        Node n2 = new Node("B");
        n1.next = n2;
        n2.next = n1; // creates a cycle

        RecordingVisitor visitor = new RecordingVisitor();
        Traverser.traverse(n1, visitor);

        // Each node and each name string should appear exactly once.
        assertThat(visitor.visited, hasSize(4));
        assertThat(visitor.visited, containsInAnyOrder(
                (Object) n1,
                (Object) n2,
                (Object) n1.name,
                (Object) n2.name));
    }

    @Test
    public void testTraverseNullRootDoesNotInvokeVisitor() {
        RecordingVisitor visitor = new RecordingVisitor();
        Traverser.traverse(null, visitor);
        assertTrue(visitor.visited.isEmpty());
    }

    @Test
    public void testSkipRootClassCausesNoProcessing() {
        Node n = new Node("solo");
        RecordingVisitor visitor = new RecordingVisitor();
        // Skip everything that is assignable from Node (i.e., Node itself)
        Traverser.traverse(n, new Class<?>[]{Node.class}, visitor);
        assertTrue(visitor.visited.isEmpty());
    }

    @Test
    public void testClassInfoCacheIsPopulated() throws Exception {
        Traverser traverser = new Traverser();
        // Access private fields via reflection
        java.lang.reflect.Field cacheField = Traverser.class.getDeclaredField("_classCache");
        cacheField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, ClassInfo> cache = (Map<Class<?>, ClassInfo>) cacheField.get(traverser);
        assertTrue(cache.isEmpty());

        // Walk a simple object graph
        Node n = new Node("cached");
        Traverser.Visitor v = o -> {};
        traverser.walk(n, null, v);

        // After walking, cache should contain at least Node.class and String.class entries
        assertTrue(cache.containsKey(Node.class));
        assertTrue(cache.containsKey(String.class));
    }
}
