package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.function.Consumer;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import java.util.stream.Collectors;

@ExtendWith(MockitoExtension.class)
class Traverser_traverse_Test {

    /**
     * Holds the objects that were visited by the mock consumer.
     */
    private Set<Object> visitedObjects;

    /**
     * Mocked consumer that receives {@link NodeVisit} instances.
     */
    @Mock
//     Consumer<NodeVisit> mockConsumer;

    /**
     * Simple graph node used for the cyclic‑reference tests.
     */
    static class Node {

        String name;

        /**
         * The child can be any object (Node, Date, etc.) so that the tests can
         * assign different types without compilation errors.
         */
        Object child;

        Node(String name) {
            this.name = name;
        }
    }

    /**
     * Helper classes for the “Complex Object Traversal” test.
     */
    static class Person {

        String name;

        Address address;

        Person(String name, Address address) {
            this.name = name;
            this.address = address;
        }
    }

    static class Address {

        String street;

        int number;

        Address(String street, int number) {
            this.street = street;
            this.number = number;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        visitedObjects = new HashSet<>();
        // Capture each NodeVisit passed to the consumer and store the underlying node.
        doAnswer(invocation -> {
            Traverser.NodeVisit visit = invocation.getArgument(0);
            visitedObjects.add(visit.getNode());
            return null;
        }).when(mockConsumer).accept(any(Traverser.NodeVisit.class));
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the mock to avoid cross‑test interference.
        reset(mockConsumer);
        visitedObjects.clear();
    }

    @Test
    void traverse_NullConsumer_throwsIllegalArgumentException() {
        Node root = new Node("root");
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> Traverser.traverse(root, null, Collections.emptySet()));
        assertEquals("visitor cannot be null", ex.getMessage());
    }

    @Test
    void traverse_VisitsAllNodesIncludingRoot_andHandlesCycles() {
        // Build a small cyclic graph:
        // root -> child -> grandChild -> root (cycle)
        Node root = new Node("root");
        Node child = new Node("child");
        Node grandChild = new Node("grandChild");
        root.child = child;
        child.child = grandChild;
        // creates a cycle
        grandChild.child = root;
        Traverser.traverse(root, mockConsumer, Collections.emptySet());
        // Verify that each distinct node was visited exactly once.
        assertEquals(3, visitedObjects.size(), "All three distinct nodes should be visited");
        assertTrue(visitedObjects.contains(root), "Root node should be visited");
        assertTrue(visitedObjects.contains(child), "Child node should be visited");
        assertTrue(visitedObjects.contains(grandChild), "Grand‑child node should be visited");
        // Verify that the consumer was called three times (once per distinct node).
        verify(mockConsumer, times(3)).accept(any(Traverser.NodeVisit.class));
    }

    @Test
    void traverse_SkipsClassesSpecifiedInClassesToSkip() {
        // Re‑use the same cyclic graph but also include a java.util.Date instance.
        Node root = new Node("root");
        Node child = new Node("child");
        root.child = child;
        // a node of a class we will skip
        child.child = new Date();
        // Skip java.util.Date
        Set<Class<?>> classesToSkip = new HashSet<>();
        classesToSkip.add(Date.class);
        Traverser.traverse(root, mockConsumer, classesToSkip);
        // The Date instance must not appear in the visited set.
        assertEquals(2, visitedObjects.size(), "Only the two Node instances should be visited");
        assertTrue(visitedObjects.contains(root));
        assertTrue(visitedObjects.contains(child));
        // Verify consumer was invoked only for the two Node objects.
        verify(mockConsumer, times(2)).accept(any(Traverser.NodeVisit.class));
    }

    @Test
    void traverse_RootIsInteger_visitedOnce() {
        Integer root = 42;
        Traverser.traverse(root, mockConsumer, Collections.emptySet());
        assertEquals(1, visitedObjects.size());
        assertTrue(visitedObjects.contains(root));
        verify(mockConsumer, times(1)).accept(any(Traverser.NodeVisit.class));
    }

    @Test
    void traverse_RootIsNull_visitorNeverCalled() {
        Traverser.traverse(null, mockConsumer, Collections.emptySet());
        assertTrue(visitedObjects.isEmpty(), "No nodes should be visited when root is null");
        verify(mockConsumer, never()).accept(any(Traverser.NodeVisit.class));
    }

    @Test
    void traverse_ArrayWithSkip_SkipsElements() {
        int[] array = new int[] { 1, 2, 3 };
        Set<Class<?>> skip = new HashSet<>(Arrays.asList(int[].class));
        Traverser.traverse(array, mockConsumer, skip);
        // Only the array object itself should be visited.
        assertEquals(1, visitedObjects.size());
        assertTrue(visitedObjects.contains(array));
        verify(mockConsumer, times(1)).accept(any(Traverser.NodeVisit.class));
    }

    @Test
    void traverse_PrimitiveArrayWithoutSkip_VisitsArrayAndElements() {
        int[] array = new int[] { 4, 5, 6 };
        Traverser.traverse(array, mockConsumer, Collections.emptySet());
        // The array itself plus each boxed element.
        assertEquals(4, visitedObjects.size());
        assertTrue(visitedObjects.contains(array));
        assertTrue(visitedObjects.contains(4));
        assertTrue(visitedObjects.contains(5));
        assertTrue(visitedObjects.contains(6));
        verify(mockConsumer, times(4)).accept(any(Traverser.NodeVisit.class));
    }

    @Test
    void traverse_CollectionTraversal_VisitsAllElements() {
        List<String> list = Arrays.asList("a", "b", "c");
        Traverser.traverse(list, mockConsumer, Collections.emptySet());
        assertEquals(3, visitedObjects.size());
        assertTrue(visitedObjects.containsAll(list));
        verify(mockConsumer, times(3)).accept(any(Traverser.NodeVisit.class));
    }

    @Test
    void traverse_MapTraversal_VisitsKeysAndValues() {
        Map<String, Integer> map = new HashMap<>();
        map.put("x", 1);
        map.put("y", 2);
        Traverser.traverse(map, mockConsumer, Collections.emptySet());
        // Expect both keys and values to be visited.
        assertEquals(4, visitedObjects.size());
        assertTrue(visitedObjects.containsAll(Arrays.asList("x", "y", 1, 2)));
        verify(mockConsumer, times(4)).accept(any(Traverser.NodeVisit.class));
    }

    @Test
    void traverse_SkipListClass_VisitsOnlyListInstance() {
        List<Integer> list = Arrays.asList(10, 20, 30);
        Set<Class<?>> skip = new HashSet<>(Arrays.asList(List.class));
        Traverser.traverse(list, mockConsumer, skip);
        assertEquals(1, visitedObjects.size());
        assertTrue(visitedObjects.contains(list));
        verify(mockConsumer, times(1)).accept(any(Traverser.NodeVisit.class));
    }

    @Test
    void traverse_NullClassesToSkip_TreatedAsEmptySet() {
        String root = "test";
        Traverser.traverse(root, mockConsumer, null);
        assertEquals(1, visitedObjects.size());
        assertTrue(visitedObjects.contains(root));
        verify(mockConsumer, times(1)).accept(any(Traverser.NodeVisit.class));
    }

    @Test
    void traverse_CyclicReference_DetectsAndStops() {
        // root -> child -> root (cycle)
        Node child = new Node("child");
        Node root = new Node("root");
        root.child = child;
        // cycle
        child.child = root;
        Traverser.traverse(root, mockConsumer, Collections.emptySet());
        assertEquals(2, visitedObjects.size());
        assertTrue(visitedObjects.contains(root));
        assertTrue(visitedObjects.contains(child));
        verify(mockConsumer, times(2)).accept(any(Traverser.NodeVisit.class));
    }

    @Test
    void traverse_ComplexObject_VisitsNestedObjects() {
        Person alice = new Person("Alice", new Address("Main St", 100));
        Traverser.traverse(alice, mockConsumer, Collections.emptySet());
        // Expect Person and Address instances.
        assertEquals(2, visitedObjects.size());
        assertTrue(visitedObjects.contains(alice));
        // Find the Address instance among visited objects.
        Object address = visitedObjects.stream().filter(o -> o instanceof Address).findFirst().orElse(null);
        assertNotNull(address);
        verify(mockConsumer, times(2)).accept(any(Traverser.NodeVisit.class));
    }

    @Test
    void traverse_VisitorThrowsException_PropagatesRuntimeException() {
        Consumer<Traverser.NodeVisit> throwingConsumer = node -> {
            throw new RuntimeException("fail");
        };
        RuntimeException ex = assertThrows(RuntimeException.class, () -> Traverser.traverse("boom", throwingConsumer, Collections.emptySet()));
        assertEquals("fail", ex.getMessage());
    }
}