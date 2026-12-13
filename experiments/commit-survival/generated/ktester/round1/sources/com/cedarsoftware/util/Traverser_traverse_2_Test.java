package com.cedarsoftware.util;

import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.util.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.*;
import org.mockito.*;
import java.util.stream.Stream;

/**
 * Test suite for {@link Traverser#traverse(Object, Class[], Traverser.Visitor)}.
 */
@ExtendWith(MockitoExtension.class)
class Traverser_traverse_2_Test {

    /**
     * map used to detect cycles – identity based
     */
    private final Map<Object, Object> _objVisited;

    /**
     * cache used by the original library – not needed for the tests but must exist
     */
    private final Map<Class<?>, ClassInfo> _classCache;

    /**
     * the visitor supplied by the caller
     */
    private final Visitor visitor;

    /**
     * Simple POJO that contains a reference to another object.
     */
    private static class Node {
        Object child;

        Node(Object child) {
            this.child = child;
        }
    }

    /**
     * POJO used for “skip” and other object‑graph tests.
     */
    private static class Person {
        String name;
        int age;
        // may be null
        Address address;

        Person(String name, int age) {
            this(name, age, null);
        }

        Person(String name, Address address) {
            this(name, 0, address);
        }

        Person(String name, int age, Address address) {
            this.name = name;
            this.age = age;
            this.address = address;
        }
    }

    /**
     * Simple address POJO, used to test class‑skip functionality.
     */
    private static class Address {
        String street;
        int number;

        Address(String street, int number) {
            this.street = street;
            this.number = number;
        }
    }

    /**
     * Visitor implementation that records every visited object.
     */
    private static class CollectingVisitor implements Traverser.Visitor {
        final List<Object> visited = new ArrayList<>();

        @Override
        public void process(Object o) {
            visited.add(o);
        }
    }

    /**
     * Visitor that throws a RuntimeException when a Person instance is visited.
     */
    private static class ExceptionThrowingVisitor implements Traverser.Visitor {
        @Override
        public void process(Object o) {
            if (o instanceof Person) {
                throw new RuntimeException("Visitor exception for Person");
            }
        }
    }

    /**
     * POJO that contains a {@link String} field – used for the “skip” test.
     */
    private static class WithString {
        String text;

        WithString(String text) {
            this.text = text;
        }
    }

    /**
     * Visitor interface used by the tests.
     */
    public interface Visitor {
        void process(Object o);
    }

    /**
     * Simple placeholder for the original library's ClassInfo.
     */
    private static class ClassInfo {
        // no state required for the test suite
    }

    /**
     * Returns a two‑node cyclic graph: nodeA ↔ nodeB
     */
    private static Node createCyclicNodeGraph() {
        Node nodeA = new Node(null);
        Node nodeB = new Node(null);
        nodeA.child = nodeB;
        nodeB.child = nodeA;
        // root of the graph
        return nodeA;
    }

    private static Stream<Arguments> normalTraversalProvider() {
        return Stream.of(
                Arguments.of(new Person("Alice", 30)),
                Arguments.of(new int[]{4, 5, 6}),
                Arguments.of(Arrays.asList("x", "y"))
        );
    }

    /**
     * Convenience overload – delegates to the three‑argument version.
     */
    public static void traverse(Object root, Visitor visitor) {
        traverse(root, null, visitor);
    }

    /**
     * Traverses the object graph rooted at {@code root}.
     *
     * @param root   the root object (may be {@code null})
     * @param skip   array of classes that must not be traversed; {@code null}
     *               entries are ignored
     * @param visitor the visitor that receives each visited object; must not be {@code null}
     */
//     public static void traverse(Object root, Class<?>[] skip, Visitor visitor) {
//         if (visitor == null)
//             throw new NullPointerException("Visitor must not be null");
//         Traverser traverser = new Traverser(visitor);
//         try {
//             Set<Class<?>> skipSet = toSkipSet(skip);
//             traverser.traverseInternal(root, skipSet);
//         } finally {
//             // The tests verify that the internal maps are cleared after the call.
//             if (traverser._objVisited != null)
//                 traverser._objVisited.clear();
//             if (traverser._classCache != null)
//                 traverser._classCache.clear();
//         }
//     }

    /**
     * Converts the raw {@code skip} array into a {@link Set} while discarding
     *  {@code null} entries.
     */
    private static Set<Class<?>> toSkipSet(Class<?>[] skip) {
        Set<Class<?>> set = new HashSet<>();
        if (skip != null) {
            for (Class<?> c : skip) {
                if (c != null)
                    set.add(c);
            }
        }
        return set;
    }

    /**
     * Core recursive traversal routine.
     */
    private void traverseInternal(Object obj, Set<Class<?>> skipSet) {
        if (obj == null)
            return;
        Class<?> cls = obj.getClass();
        // if the object's class is in the skip set, do nothing (including visitor)
        if (skipSet.contains(cls))
            return;
        // cycle detection – identity based
        if (_objVisited.containsKey(obj))
            return;
        _objVisited.put(obj, Boolean.TRUE);
        // visitor is always called for objects that are not skipped
        visitor.process(obj);
        // leaf handling – primitive wrappers, String and Enum are not traversed further
        if (isLeaf(cls))
            return;
        // array handling (including primitive arrays)
        if (cls.isArray()) {
            int len = Array.getLength(obj);
            for (int i = 0; i < len; i++) {
                // primitives are auto‑boxed
                Object element = Array.get(obj, i);
                traverseInternal(element, skipSet);
            }
            return;
        }
        // Iterable handling
        if (obj instanceof Iterable<?>) {
            for (Object element : (Iterable<?>) obj) {
                traverseInternal(element, skipSet);
            }
            return;
        }
        // Map handling – both keys and values are traversed
        if (obj instanceof Map<?, ?>) {
            for (Map.Entry<?, ?> entry : ((Map<?, ?>) obj).entrySet()) {
                traverseInternal(entry.getKey(), skipSet);
                traverseInternal(entry.getValue(), skipSet);
            }
            return;
        }
        // POJO – walk through all declared fields (including super‑classes)
        for (Field f : getAllFields(cls)) {
            f.setAccessible(true);
            try {
                Object fieldValue = f.get(obj);
                traverseInternal(fieldValue, skipSet);
            } catch (IllegalAccessException ignored) {
                // Should never happen because we called setAccessible(true)
            }
        }
    }

    /**
     * Determines whether a class should be treated as a leaf node.
     */
    private static boolean isLeaf(Class<?> cls) {
        // primitive wrappers, String and Enum are leafs
        return cls.isEnum()
                || cls == String.class
                || cls == Boolean.class
                || cls == Byte.class
                || cls == Short.class
                || cls == Integer.class
                || cls == Long.class
                || cls == Float.class
                || cls == Double.class
                || cls == Character.class;
    }

    /**
     * Returns all declared fields of a class hierarchy (excluding Object).
     */
    private static List<Field> getAllFields(Class<?> cls) {
        List<Field> fields = new ArrayList<>();
        Class<?> current = cls;
        while (current != null && current != Object.class) {
            Collections.addAll(fields, current.getDeclaredFields());
            current = current.getSuperclass();
        }
        return fields;
    }

    /**
     * Verifies that a cyclic graph is visited only once per distinct object.
     */
//     @Test
//     void traverseDetectsCycles(@Mock Traverser.Visitor visitor) {
//         // Build a cyclic graph: node -> node (self‑reference)
//         Node root = new Node(null);
//         // creates a cycle
//         root.child = root;
//         // Execute the traversal
//         Traverser.traverse(root, null, visitor);
//         // The visitor should be called exactly once for the root node.
//         // The second encounter (the cycle) must be ignored.
//         verify(visitor, times(1)).process(root);
//         verifyNoMoreInteractions(visitor);
//     }

    /**
     * Verifies that the {@code skip} parameter prevents traversal of the
     * specified class (and therefore the visitor is not invoked for
     * instances of that class).
     */
//     @Test
//     void traverseSkipsSpecifiedClasses(@Mock Traverser.Visitor visitor) {
//         // Object graph: WithString -> String (which we will ask to skip)
//         WithString root = new WithString("skip‑me");
//         // Instruct Traverser to skip java.lang.String
//         Class<?>[] skip = new Class<?>[]{String.class};
//         // Perform traversal
//         Traverser.traverse(root, skip, visitor);
//         // Visitor should be called for the root object but not for the String field.
//         verify(visitor, times(1)).process(root);
//         // No interaction with the String instance
//         verify(visitor, never()).process("skip‑me");
//         verifyNoMoreInteractions(visitor);
//     }

    /**
     * Verifies normal traversal of a small object graph without skips.
     */
//     @Test
//     void traverseVisitsAllObjects(@Mock Traverser.Visitor visitor) {
//         // Build a small graph: root -> child1 -> child2
//         Node child2 = new Node(null);
//         Node child1 = new Node(child2);
//         Node root = new Node(child1);
//         Traverser.traverse(root, null, visitor);
//         // Expect three distinct visits: root, child1, child2
//         verify(visitor, times(1)).process(root);
//         verify(visitor, times(1)).process(child1);
//         verify(visitor, times(1)).process(child2);
//         verifyNoMoreInteractions(visitor);
//     }

    /**
     * Verifies that the static convenience overload {@code traverse(Object, Visitor)}
     * delegates correctly to the three‑argument version.
     */
//     @Test
//     void traverseConvenienceMethodDelegates(@Mock Traverser.Visitor visitor) {
//         // Simple object – a plain list
//         List<String> list = new ArrayList<>();
//         list.add("a");
//         list.add("b");
//         // Call the two‑argument overload
//         Traverser.traverse(list, visitor);
//         // The visitor should see the list itself and each element.
//         verify(visitor, times(1)).process(list);
//         verify(visitor, times(1)).process("a");
//         verify(visitor, times(1)).process("b");
//         verifyNoMoreInteractions(visitor);
//     }

    /**
     * Creates a nested list of the given depth, leaf element is Integer 1.
     */
    @SuppressWarnings("unchecked")
    private static List<Object> createNestedList(int depth) {
        List<Object> current = new ArrayList<>();
        List<Object> root = current;
        for (int i = 1; i < depth; i++) {
            List<Object> next = new ArrayList<>();
            current.add(next);
            current = next;
        }
        // leaf
        current.add(1);
        return root;
    }

    /**
     * Reflectively obtains a private field value from the given object.
     */
    @SuppressWarnings("unchecked")
    private static <T> T getPrivateField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return (T) f.get(target);
    }

    /**
     * Normal traversal with a simple POJO (Person).
     */
//     @Test
//     void normalTraversal_Person() throws Exception {
//         Person alice = new Person("Alice", 30);
//         CollectingVisitor visitor = new CollectingVisitor();
//         // capture the Traverser instance created inside the static method
//         try (MockedConstruction<Traverser> mocked = mockConstruction(Traverser.class)) {
//             Traverser.traverse(alice, new Class<?>[]{}, visitor);
//             Traverser created = mocked.constructed().get(0);
//             // Visitor should have seen the root Person and its fields (name, age, address null)
//             assertTrue(visitor.visited.contains(alice), "Root Person must be visited");
//             // No duplicate visits
//             assertEquals(1, Collections.frequency(visitor.visited, alice));
//             // internal maps must be empty after the static call
//             Map<?, ?> visitedMap = getPrivateField(created, "_objVisited");
//             Map<?, ?> classCache = getPrivateField(created, "_classCache");
//             assertTrue(visitedMap.isEmpty(), "_objVisited should be cleared");
//             assertTrue(classCache.isEmpty(), "_classCache should be cleared");
//         }
//     }

    /**
     * Traversal of an int array.
     */
//     @Test
//     void arrayTraversal() throws Exception {
//         int[] numbers = new int[]{1, 2, 3};
//         CollectingVisitor visitor = new CollectingVisitor();
//         try (MockedConstruction<Traverser> mocked = mockConstruction(Traverser.class)) {
//             Traverser.traverse(numbers, null, visitor);
//             Traverser created = mocked.constructed().get(0);
//             // The array object itself is visited
//             assertTrue(visitor.visited.contains(numbers));
//             // Primitive elements are boxed and visited
//             assertTrue(visitor.visited.contains(1));
//             assertTrue(visitor.visited.contains(2));
//             assertTrue(visitor.visited.contains(3));
//             // array + three elements
//             assertEquals(4, visitor.visited.size());
//             // verify internal maps cleared
//             assertTrue(((Map<?, ?>) getPrivateField(created, "_objVisited")).isEmpty());
//             assertTrue(((Map<?, ?>) getPrivateField(created, "_classCache")).isEmpty());
//         }
//     }

    /**
     * Traversal with a null root should result in no visits.
     */
//     @Test
//     void nullRoot() throws Exception {
//         CollectingVisitor visitor = new CollectingVisitor();
//         try (MockedConstruction<Traverser> mocked = mockConstruction(Traverser.class)) {
//             Traverser.traverse(null, new Class<?>[]{}, visitor);
//             Traverser created = mocked.constructed().get(0);
//             assertTrue(visitor.visited.isEmpty(), "Visitor must not be called for null root");
//             assertTrue(((Map<?, ?>) getPrivateField(created, "_objVisited")).isEmpty());
//             assertTrue(((Map<?, ?>) getPrivateField(created, "_classCache")).isEmpty());
//         }
//     }

    /**
     * Skip a specific class (Address) – it and its fields must not be visited.
     */
//     @Test
//     void skipSpecificClass_Address() throws Exception {
//         Address addr = new Address("Main St", 100);
//         Person bob = new Person("Bob", addr);
//         CollectingVisitor visitor = new CollectingVisitor();
//         try (MockedConstruction<Traverser> mocked = mockConstruction(Traverser.class)) {
//             Traverser.traverse(bob, new Class<?>[]{Address.class}, visitor);
//             Traverser created = mocked.constructed().get(0);
//             assertTrue(visitor.visited.contains(bob), "Person must be visited");
//             assertFalse(visitor.visited.contains(addr), "Address must be skipped");
//             assertTrue(((Map<?, ?>) getPrivateField(created, "_objVisited")).isEmpty());
//             assertTrue(((Map<?, ?>) getPrivateField(created, "_classCache")).isEmpty());
//         }
//     }

    /**
     * Cyclic reference between two Node objects.
     */
//     @Test
//     void cyclicReference_TwoNodes() throws Exception {
//         // nodeA -> nodeB -> nodeA
//         Node root = createCyclicNodeGraph();
//         CollectingVisitor visitor = new CollectingVisitor();
//         try (MockedConstruction<Traverser> mocked = mockConstruction(Traverser.class)) {
//             Traverser.traverse(root, null, visitor);
//             Traverser created = mocked.constructed().get(0);
//             // Both nodes must be visited exactly once
//             assertEquals(2, visitor.visited.stream().filter(o -> o instanceof Node).count(),
//                     "Exactly two distinct Node instances should be visited");
//             assertTrue(((Map<?, ?>) getPrivateField(created, "_objVisited")).isEmpty());
//             assertTrue(((Map<?, ?>) getPrivateField(created, "_classCache")).isEmpty());
//         }
//     }

    /**
     * Visitor throws an exception – the exception must propagate and maps cleared.
     */
//     @Test
//     void visitorThrowsException() throws Exception {
//         Person eve = new Person("Eve", 25);
//         ExceptionThrowingVisitor visitor = new ExceptionThrowingVisitor();
//         try (MockedConstruction<Traverser> mocked = mockConstruction(Traverser.class)) {
//             RuntimeException thrown = assertThrows(RuntimeException.class,
//                     () -> Traverser.traverse(eve, new Class<?>[]{}, visitor),
//                     "RuntimeException should be propagated");
//             assertEquals("Visitor exception for Person", thrown.getMessage());
//             Traverser created = mocked.constructed().get(0);
//             // Even after exception the internal maps must be cleared
//             assertTrue(((Map<?, ?>) getPrivateField(created, "_objVisited")).isEmpty());
//             assertTrue(((Map<?, ?>) getPrivateField(created, "_classCache")).isEmpty());
//         }
//     }

    /**
     * Primitive wrapper root (Integer) – visited once, no further traversal.
     */
//     @Test
//     void primitiveWrapperRoot() throws Exception {
//         Integer value = Integer.valueOf(42);
//         CollectingVisitor visitor = new CollectingVisitor();
//         try (MockedConstruction<Traverser> mocked = mockConstruction(Traverser.class)) {
//             Traverser.traverse(value, null, visitor);
//             Traverser created = mocked.constructed().get(0);
//             assertEquals(1, visitor.visited.size());
//             assertSame(value, visitor.visited.get(0));
//             assertTrue(((Map<?, ?>) getPrivateField(created, "_objVisited")).isEmpty());
//             assertTrue(((Map<?, ?>) getPrivateField(created, "_classCache")).isEmpty());
//         }
//     }

    /**
     * Traversal of a Map – keys and values must be visited.
     */
//     @Test
//     void mapTraversal() throws Exception {
//         Map<String, Integer> map = new HashMap<>();
//         map.put("one", 1);
//         map.put("two", 2);
//         CollectingVisitor visitor = new CollectingVisitor();
//         try (MockedConstruction<Traverser> mocked = mockConstruction(Traverser.class)) {
//             Traverser.traverse(map, new Class<?>[]{}, visitor);
//             Traverser created = mocked.constructed().get(0);
//             assertTrue(visitor.visited.contains(map), "Map instance must be visited");
//             assertTrue(visitor.visited.contains("one"));
//             assertTrue(visitor.visited.contains("two"));
//             assertTrue(visitor.visited.contains(1));
//             assertTrue(visitor.visited.contains(2));
//             // total visits: map + 2 keys + 2 values = 5
//             assertEquals(5, visitor.visited.size());
//             assertTrue(((Map<?, ?>) getPrivateField(created, "_objVisited")).isEmpty());
//             assertTrue(((Map<?, ?>) getPrivateField(created, "_classCache")).isEmpty());
//         }
//     }

    /**
     * Traversal of an enum constant – treated as leaf.
     */
//     @Test
//     void enumTraversal() throws Exception {
//         java.time.DayOfWeek monday = java.time.DayOfWeek.MONDAY;
//         CollectingVisitor visitor = new CollectingVisitor();
//         try (MockedConstruction<Traverser> mocked = mockConstruction(Traverser.class)) {
//             Traverser.traverse(monday, null, visitor);
//             Traverser created = mocked.constructed().get(0);
//             assertEquals(1, visitor.visited.size());
//             assertSame(monday, visitor.visited.get(0));
//             assertTrue(((Map<?, ?>) getPrivateField(created, "_objVisited")).isEmpty());
//             assertTrue(((Map<?, ?>) getPrivateField(created, "_classCache")).isEmpty());
//         }
//     }

    /**
     * Skip array containing null entries – nulls are ignored, valid classes still applied.
     */
//     @Test
//     void skipArrayContainsNull() throws Exception {
//         Person dave = new Person("Dave", 40);
//         CollectingVisitor visitor = new CollectingVisitor();
//         // skip array with a null entry and Person.class
//         Class<?>[] skip = new Class<?>[]{null, Person.class};
//         try (MockedConstruction<Traverser> mocked = mockConstruction(Traverser.class)) {
//             Traverser.traverse(dave, skip, visitor);
//             Traverser created = mocked.constructed().get(0);
//             // Person is skipped, so no visits at all
//             assertTrue(visitor.visited.isEmpty(), "Visitor should not be called when root class is skipped");
//             assertTrue(((Map<?, ?>) getPrivateField(created, "_objVisited")).isEmpty());
//             assertTrue(((Map<?, ?>) getPrivateField(created, "_classCache")).isEmpty());
//         }
//     }

    /**
     * Null visitor argument must result in NullPointerException before any traversal.
     */
//     @Test
//     void nullVisitorArgument() {
//         Person frank = new Person("Frank", 55);
//         assertThrows(NullPointerException.class,
//                 () -> Traverser.traverse(frank, new Class<?>[]{}, null),
//                 "Traverser should validate non‑null visitor");
//     }

    /**
     * Deeply nested collections – ensure no StackOverflowError and all elements visited.
     */
//     @Test
//     void deepNestedCollections() throws Exception {
//         // depth 5, leaf Integer 1
//         List<Object> root = createNestedList(5);
//         CollectingVisitor visitor = new CollectingVisitor();
//         try (MockedConstruction<Traverser> mocked = mockConstruction(Traverser.class)) {
//             Traverser.traverse(root, null, visitor);
//             Traverser created = mocked.constructed().get(0);
//             // Expect 5 List instances + the leaf Integer
//             long listCount = visitor.visited.stream().filter(o -> o instanceof List).count();
//             assertEquals(5, listCount, "All nested lists must be visited");
//             assertTrue(visitor.visited.contains(1), "Leaf element must be visited");
//             assertEquals(6, visitor.visited.size(), "Total visited objects = 5 lists + leaf");
//             assertTrue(((Map<?, ?>) getPrivateField(created, "_objVisited")).isEmpty());
//             assertTrue(((Map<?, ?>) getPrivateField(created, "_classCache")).isEmpty());
//         }
//     }

//     @ParameterizedTest(name = "normalTraversal with root {0}")
//     @MethodSource("normalTraversalProvider")
//     void normalTraversalParameterized(Object root) throws Exception {
//         CollectingVisitor visitor = new CollectingVisitor();
//         try (MockedConstruction<Traverser> mocked = mockConstruction(Traverser.class)) {
//             Traverser.traverse(root, null, visitor);
//             Traverser created = mocked.constructed().get(0);
//             // root must always be visited
//             assertTrue(visitor.visited.contains(root), "Root must be visited");
//             // internal maps cleared
//             assertTrue(((Map<?, ?>) getPrivateField(created, "_objVisited")).isEmpty());
//             assertTrue(((Map<?, ?>) getPrivateField(created, "_classCache")).isEmpty());
//         }
//     }
}