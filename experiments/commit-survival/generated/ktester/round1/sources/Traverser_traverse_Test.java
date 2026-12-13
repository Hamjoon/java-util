package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.ReflectPermission;
import java.security.Permission;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class Traverser_traverse_Test {

    /**
     * Mocked Visitor that will receive callbacks from {@link Traverser}.
     */
    @Mock
    Traverser.Visitor visitor;

    /**
     * Simple Visitor that records every visited object in order.
     */
    static class CollectingVisitor implements Traverser.Visitor {

        final List<Object> visited = new ArrayList<>();

        @Override
        public void process(Object o) {
            visited.add(o);
        }
    }

    /**
     * Visitor that throws a specific {@link Throwable} when {@code process} is invoked.
     * The constructor receives the class of the throwable to be thrown.
     */
    static class ThrowingVisitor implements Traverser.Visitor {

        private final Throwable toThrow;

        ThrowingVisitor(Class<? extends Throwable> throwableClass) {
            this(throwableClass, null);
        }

        ThrowingVisitor(Class<? extends Throwable> throwableClass, Throwable cause) {
            try {
                if (cause == null) {
                    this.toThrow = throwableClass.getDeclaredConstructor().newInstance();
                } else {
                    this.toThrow = throwableClass.getDeclaredConstructor(String.class).newInstance(cause.getMessage());
                }
            } catch (Exception e) {
                throw new RuntimeException("Unable to instantiate throwable", e);
            }
        }

        @Override
        public void process(Object o) {
            if (toThrow instanceof Error) {
                throw (Error) toThrow;
            } else if (toThrow instanceof RuntimeException) {
                throw (RuntimeException) toThrow;
            } else {
                // Checked exception – wrap in RuntimeException as Traverser is expected to do.
                throw new RuntimeException(toThrow);
            }
        }
    }

    /**
     * Simple POJO used for linked‑list style graphs.
     */
    @SuppressWarnings("unused")
    static class Node {

        int id;

        Node next;

        Node(int id) {
            this.id = id;
        }

        Node(int id, Node next) {
            this.id = id;
            this.next = next;
        }

        @Override
        public String toString() {
            return "Node{id=" + id + '}';
        }
    }

    /**
     * Holds a Map field – used for map‑traversal tests.
     */
    static class MapHolder {

        final Map<String, Integer> map;

        MapHolder(Map<String, Integer> map) {
            this.map = map;
        }
    }

    /**
     * Node that references itself – used to verify cycle detection.
     */
    static class CircularNode {

        final String name;

        CircularNode self;

        CircularNode(String name) {
            this.name = name;
            this.self = this;
        }
    }

    /**
     * Object with a private field – used for the SecurityManager test.
     */
    static class PrivateFieldHolder {

        private final String secret = "top‑secret";
    }

    /**
     * Dummy object that has no special fields – used for exception‑propagation tests.
     */
    static class FaultyObject {
    }

    @BeforeEach
    void setupBeforeEach() {
        // Mockito creates the mock automatically via the @Mock annotation.
        // Reset it to guarantee a clean state for each test.
        reset(visitor);
    }

    static Stream<Arguments> provideArraySkipScenarios() {
        // 1) int[]{1,2,3} with null skip -> three Integer visits
        int[] intArray = new int[] { 1, 2, 3 };
        List<Object> intVisited = Arrays.asList(1, 2, 3);
        // 2) String[]{"a","b"} with skip = {String.class} -> no visits
        String[] strArray = new String[] { "a", "b" };
        List<Object> empty = Collections.emptyList();
        // 3) Object[]{Integer(5), String("x")} with skip = {Integer.class}
        Object[] mixed = new Object[] { 5, "x" };
        List<Object> mixedVisited = Collections.singletonList("x");
        return Stream.of(Arguments.of(intArray, null, intVisited), Arguments.of(strArray, new Class<?>[] { String.class }, empty), Arguments.of(mixed, new Class<?>[] { Integer.class }, mixedVisited));
    }

    /**
     * Verify that a graph containing a cycle is traversed exactly once per distinct
     * object and that the visitor receives a callback for each.
     */
    @Test
    void testTraverseDetectsCyclesAndVisitsEachObjectOnce() {
        // Build a three‑node cyclic graph: 1 → 2 → 3 → 1
        Node n1 = new Node(1);
        Node n2 = new Node(2);
        Node n3 = new Node(3);
        n1.next = n2;
        n2.next = n3;
        // creates the cycle
        n3.next = n1;
        // Act
        Traverser.traverse(n1, visitor);
        // Assert – the visitor should be invoked exactly three times (once per node)
        InOrder inOrder = inOrder(visitor);
        inOrder.verify(visitor).process(n1);
        inOrder.verify(visitor).process(n2);
        inOrder.verify(visitor).process(n3);
        verifyNoMoreInteractions(visitor);
    }

    /**
     * Verify that the {@code skip} overload prevents traversal of fields whose
     * declaring class is listed in the {@code skip} array.
     *
     * In this test we skip {@link Node} itself, therefore only the root object
     * (the argument passed to {@code traverse}) is visited.
     */
    @Test
    void testTraverseWithSkipParameterSkipsDeclaredClass() {
        // Build a simple two‑node graph (no cycle needed for this test)
        Node root = new Node(10);
        root.next = new Node(20);
        // Act – invoke the three‑argument overload directly (the static two‑argument
        // overload delegates to this method with a {@code null} skip array)
        Traverser.traverse(root, new Class<?>[] { Node.class }, visitor);
        // Assert – only the root should have been visited
        verify(visitor, times(1)).process(root);
        verifyNoMoreInteractions(visitor);
    }

    /**
     * Verify that the convenience two‑argument overload delegates to the three‑argument
     * version with a {@code null} skip array. The behaviour should be identical to
     * calling the three‑argument version with {@code null}.
     */
    @Test
    void testTwoArgumentOverloadDelegatesCorrectly() {
        Node root = new Node(100);
        root.next = new Node(200);
        // Act
        // two‑argument version
        Traverser.traverse(root, visitor);
        // Assert – both nodes must be visited because no class is skipped
        InOrder inOrder = inOrder(visitor);
        inOrder.verify(visitor).process(root);
        inOrder.verify(visitor).process(root.next);
        verifyNoMoreInteractions(visitor);
    }

    // -----------------------------------------------------------------
    @Test
    void testTraverseRootNullDoesNotVisitVisitor() {
        CollectingVisitor cv = new CollectingVisitor();
        // root is null – should simply return without throwing
        assertDoesNotThrow(() -> Traverser.traverse(null, cv));
        assertTrue(cv.visited.isEmpty(), "Visitor should not be called for a null root");
    }

    @Test
    void testTraverseNullVisitorThrowsNPE() {
        Node root = new Node(1);
        assertThrows(NullPointerException.class, () -> Traverser.traverse(root, (Traverser.Visitor) null));
    }

    // -----------------------------------------------------------------
    @ParameterizedTest
    @MethodSource("provideArraySkipScenarios")
    void testTraverseArrayWithVariousSkipConfigurations(Object root, Class<?>[] skip, List<Object> expectedVisited) {
        CollectingVisitor cv = new CollectingVisitor();
        Traverser.traverse(root, skip, cv);
        assertEquals(expectedVisited, cv.visited, "Visited elements do not match expected order");
    }

    // -----------------------------------------------------------------
    @Test
    void testTraverseSimpleLinkedListDepthFirstOrder() {
        Node root = new Node(1, new Node(2, null));
        CollectingVisitor cv = new CollectingVisitor();
        Traverser.traverse(root, cv);
        // Expected depth‑first: root then its child
        assertEquals(Arrays.asList(root, root.next), cv.visited);
    }

    @Test
    void testTraverseMapSkippingIntegerValues() {
        Map<String, Integer> map = new HashMap<>();
        map.put("a", 1);
        map.put("b", 2);
        MapHolder holder = new MapHolder(map);
        CollectingVisitor cv = new CollectingVisitor();
        Traverser.traverse(holder, new Class<?>[] { Integer.class }, cv);
        // Expected visits: holder, map, keys ("a","b") – values are skipped
        List<Object> expected = new ArrayList<>();
        expected.add(holder);
        expected.add(map);
        expected.addAll(map.keySet());
        assertEquals(expected, cv.visited);
    }

    @Test
    void testTraverseCircularNodeVisitsRootOnly() {
        CircularNode root = new CircularNode("root");
        CollectingVisitor cv = new CollectingVisitor();
        Traverser.traverse(root, cv);
        // Only the root should be visited once despite the self‑reference.
        assertEquals(Collections.singletonList(root), cv.visited);
    }

    // -----------------------------------------------------------------
    @Test
    void testVisitorRuntimeExceptionIsPropagated() {
        ThrowingVisitor tv = new ThrowingVisitor(RuntimeException.class);
        FaultyObject fo = new FaultyObject();
        RuntimeException ex = assertThrows(RuntimeException.class, () -> Traverser.traverse(fo, tv));
        assertEquals(RuntimeException.class, ex.getClass(), "RuntimeException should be propagated unchanged");
    }

    @Test
    void testVisitorCheckedExceptionIsWrappedInRuntimeException() {
        ThrowingVisitor tv = new ThrowingVisitor(IllegalAccessException.class);
        FaultyObject fo = new FaultyObject();
        RuntimeException ex = assertThrows(RuntimeException.class, () -> Traverser.traverse(fo, tv));
        assertTrue(ex.getCause() instanceof IllegalAccessException, "Checked exception should be wrapped inside RuntimeException");
    }

    // -----------------------------------------------------------------
    @Test
    void testTraverseNonArrayRootWithNullSkipThrowsNPE() {
        Integer root = Integer.valueOf(42);
        CollectingVisitor cv = new CollectingVisitor();
        assertThrows(NullPointerException.class, () -> Traverser.traverse(root, null, cv));
    }

    // -----------------------------------------------------------------
    @Test
    void testTraverseSkipArrayContainingNullThrowsNPE() {
        String[] data = new String[] { "x", "y" };
        Class<?>[] skip = new Class<?>[] { String.class, null };
        CollectingVisitor cv = new CollectingVisitor();
        assertThrows(NullPointerException.class, () -> Traverser.traverse(data, skip, cv));
    }

    // -----------------------------------------------------------------
    @Test
    void testTraverseSkipArrayWithPrimitiveClassThrowsIAE() {
        int[] data = new int[] { 1, 2, 3 };
        Class<?>[] skip = new Class<?>[] { int.class };
        CollectingVisitor cv = new CollectingVisitor();
        assertThrows(IllegalArgumentException.class, () -> Traverser.traverse(data, skip, cv));
    }

    // -----------------------------------------------------------------
    @Test
    void testVisitorThrowsErrorIsNotCaught() {
        ThrowingVisitor tv = new ThrowingVisitor(AssertionError.class, new AssertionError("boom"));
        Object root = new Object();
        AssertionError err = assertThrows(AssertionError.class, () -> Traverser.traverse(root, tv));
        assertEquals("boom", err.getMessage());
    }

    // -----------------------------------------------------------------
    @Test
    void testTraverseWithSecurityManagerDeniesPrivateFieldAccess() {
        // Install a SecurityManager that forbids reflective suppressAccessChecks
        SecurityManager original = System.getSecurityManager();
        System.setSecurityManager(new SecurityManager() {

            @Override
            public void checkPermission(Permission perm) {
                // Allow everything except reflective access suppression
                if (perm instanceof ReflectPermission && "suppressAccessChecks".equals(perm.getName())) {
                    throw new SecurityException("Reflective access denied");
                }
            }
        });
        try {
            PrivateFieldHolder holder = new PrivateFieldHolder();
            CollectingVisitor cv = new CollectingVisitor();
            SecurityException se = assertThrows(SecurityException.class, () -> Traverser.traverse(holder, cv));
            assertEquals("Reflective access denied", se.getMessage());
        } finally {
            // Restore original SecurityManager to avoid side‑effects on other tests
            System.setSecurityManager(original);
        }
    }

    // -----------------------------------------------------------------
    @Test
    void testTraverseRootIsClassObjectThrowsIAE() {
        CollectingVisitor cv = new CollectingVisitor();
        assertThrows(IllegalArgumentException.class, () -> Traverser.traverse(String.class, cv));
    }
}
