package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Field;
import java.util.*;
import java.util.function.Consumer;

/**
 * Comprehensive unit tests for {@link Traverser}.
 */
public class TraverserTest {

    /* ----------------------------------------------------------------------
     * Helper POJOs used in the tests
     * ---------------------------------------------------------------------- */

    static class Simple {
        int id;
        String name;
        Simple child;

        Simple(int id, String name) {
            this.id = id;
            this.name = name;
        }
    }

    static class WithArray {
        Simple[] simples;
        WithArray(Simple... simples) {
            this.simples = simples;
        }
    }

    static class WithCollection {
        List<Simple> list = new ArrayList<>();
    }

    static class WithMap {
        Map<Object, Simple> map = new HashMap<>();
    }

    /* ----------------------------------------------------------------------
     * Utility methods for the tests
     * ---------------------------------------------------------------------- */

    /**
     * Traverses the graph and returns the list of {@link Traverser.NodeVisit} objects
     * in the order they were visited.
     */
    private List<Traverser.NodeVisit> traverse(Object root, Set<Class<?>> classesToSkip) {
        List<Traverser.NodeVisit> visits = new ArrayList<>();
        Consumer<Traverser.NodeVisit> consumer = visits::add;
        Traverser.traverse(root, consumer, classesToSkip);
        return visits;
    }

    /**
     * Returns a set containing the actual node objects from a list of visits.
     */
    private Set<Object> nodesFromVisits(List<Traverser.NodeVisit> visits) {
        Set<Object> nodes = new HashSet<>();
        for (Traverser.NodeVisit v : visits) {
            nodes.add(v.getNode());
        }
        return nodes;
    }

    /* ----------------------------------------------------------------------
     * Tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testTraverseVisitsRootAndChildren() {
        Simple root = new Simple(1, "root");
        Simple child = new Simple(2, "child");
        root.child = child;

        List<Traverser.NodeVisit> visits = traverse(root, null);
        Set<Object> visitedNodes = nodesFromVisits(visits);

        // Both root and child must be visited, and no other objects.
        assertThat(visitedNodes, containsInAnyOrder(root, child));
        // Verify that the NodeVisit contains correct class information.
        for (Traverser.NodeVisit v : visits) {
            assertEquals(v.getNode().getClass(), v.getNodeClass());
        }
    }

    @Test
    public void testTraverseHandlesCyclesGracefully() {
        Simple a = new Simple(1, "A");
        Simple b = new Simple(2, "B");
        a.child = b;
        b.child = a; // cycle

        List<Traverser.NodeVisit> visits = traverse(a, null);
        Set<Object> visitedNodes = nodesFromVisits(visits);

        // Both objects should be visited exactly once.
        assertThat(visitedNodes, containsInAnyOrder(a, b));
        // Ensure each NodeVisit appears only once for each object.
        assertEquals(2, visits.size());
    }

    @Test
    public void testTraverseSkipsSpecifiedClassesIncludingSubclasses() {
        Simple root = new Simple(1, "root");
        Simple child = new Simple(2, "child");
        root.child = child;
        // Add a String field that should be skipped.
        root.name = "skipMe";

        Set<Class<?>> skip = new HashSet<>(Arrays.asList(String.class));
        List<Traverser.NodeVisit> visits = traverse(root, skip);
        Set<Object> visitedNodes = nodesFromVisits(visits);

        // String instance must not be visited.
        assertFalse(visitedNodes.contains("skipMe"));
        // Simple objects must still be visited.
        assertThat(visitedNodes, containsInAnyOrder(root, child));
    }

    @Test
    public void testTraverseProcessesArrayElements() {
        Simple s1 = new Simple(1, "one");
        Simple s2 = new Simple(2, "two");
        WithArray root = new WithArray(s1, s2);

        List<Traverser.NodeVisit> visits = traverse(root, null);
        Set<Object> visitedNodes = nodesFromVisits(visits);

        // Root and both array elements must be visited.
        assertThat(visitedNodes, containsInAnyOrder(root, s1, s2));
    }

    @Test
    public void testTraverseProcessesCollectionElements() {
        Simple s1 = new Simple(1, "one");
        Simple s2 = new Simple(2, "two");
        WithCollection root = new WithCollection();
        root.list.add(s1);
        root.list.add(s2);

        List<Traverser.NodeVisit> visits = traverse(root, null);
        Set<Object> visitedNodes = nodesFromVisits(visits);

        // Root and collection elements must be visited.
        assertThat(visitedNodes, containsInAnyOrder(root, s1, s2));
    }

    @Test
    public void testTraverseProcessesMapKeysAndValues() {
        Simple key = new Simple(99, "key");
        Simple value = new Simple(100, "value");
        WithMap root = new WithMap();
        root.map.put(key, value);

        List<Traverser.NodeVisit> visits = traverse(root, null);
        Set<Object> visitedNodes = nodesFromVisits(visits);

        // Root, map key and map value must be visited.
        assertThat(visitedNodes, containsInAnyOrder(root, key, value));
    }

    @Test
    public void testTraverseIgnoresNullRoot() {
        List<Traverser.NodeVisit> visits = new ArrayList<>();
        Traverser.traverse(null, visits::add, null);
        assertTrue(visits.isEmpty());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testTraverseThrowsWhenVisitorIsNull() {
        Traverser.traverse(new Simple(1, "test"), (Consumer<Traverser.NodeVisit>) null, null);
    }

    @Test
    public void testDeprecatedTraverseWithVisitorInterface() {
        Simple root = new Simple(1, "root");
        Simple child = new Simple(2, "child");
        root.child = child;

        final List<Object> visited = new ArrayList<>();
        Traverser.Visitor visitor = visited::add;

        Traverser.traverse(root, visitor); // deprecated method

        // Both objects should have been passed to the Visitor.
        assertThat(visited, containsInAnyOrder(root, child));
    }

    @Test
    public void testDeprecatedTraverseWithSkipArrayAndVisitor() {
        Simple root = new Simple(1, "root");
        Simple child = new Simple(2, "child");
        root.child = child;

        final List<Object> visited = new ArrayList<>();
        Traverser.Visitor visitor = visited::add;

        // Skip Simple.class – nothing should be visited.
        Traverser.traverse(root, new Class<?>[]{Simple.class}, visitor);

        assertTrue(visited.isEmpty());
    }

    @Test
    public void testNodeVisitFieldsAreUnmodifiable() {
        Simple root = new Simple(1, "root");
        List<Traverser.NodeVisit> visits = traverse(root, null);
        Traverser.NodeVisit nodeVisit = visits.get(0);
        Map<Field, Object> fields = nodeVisit.getFields();

        // The map must be unmodifiable – attempting to put a new entry should throw.
        try {
            fields.put(null, null);
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // Also verify that the map contains the expected fields.
        assertThat(fields.keySet(), not(empty()));
        for (Field f : fields.keySet()) {
            // Access should not throw.
            assertNotNull(f.getName());
        }
    }

    @Test
    public void testShouldSkipClassHandlesNullSkipSet() throws Exception {
        // Directly invoke the private method using reflection to ensure it returns false when skip set is null.
        Traverser traverser = new Traverser(v -> {});
        java.lang.reflect.Method m = Traverser.class.getDeclaredMethod("shouldSkipClass", Class.class, Set.class);
        m.setAccessible(true);
        Boolean result = (Boolean) m.invoke(traverser, String.class, null);
        assertFalse(result);
    }

    @Test
    public void testProcessArraySkipsPrimitiveComponents() throws Exception {
        // Create an int[] (primitive array) and ensure Traverser does not attempt to treat its elements as objects.
        int[] primitives = {1, 2, 3};

        // Use reflection to call the private processArray method.
        Traverser traverser = new Traverser(v -> {});
        java.lang.reflect.Method m = Traverser.class.getDeclaredMethod("processArray", Deque.class, Object.class, Set.class);
        m.setAccessible(true);
        Deque<Object> stack = new LinkedList<>();
        m.invoke(traverser, stack, primitives, null);

        // The stack should remain empty because primitive elements are ignored.
        assertTrue(stack.isEmpty());
    }

    @Test
    public void testProcessFieldsIgnoresInaccessibleFieldsGracefully() throws Exception {
        // Create a class with a private final field that is not accessible via reflection (simulated by security manager is not needed;
        // we just ensure that no exception propagates).
        class WithPrivate {
            private final Simple hidden = new Simple(42, "hidden");
        }
        WithPrivate root = new WithPrivate();

        // Use the public API – any exception would cause the test to fail.
        List<Traverser.NodeVisit> visits = traverse(root, null);
        // Verify that the hidden object was visited (it is reachable via field access).
        Simple hidden = root.hidden;
        assertThat(nodesFromVisits(visits), hasItem((Object) hidden));
    }
}
