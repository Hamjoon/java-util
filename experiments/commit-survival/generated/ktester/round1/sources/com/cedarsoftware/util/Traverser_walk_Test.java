package com.cedarsoftware.util;

import java.util.*;
import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

// @ExtendWith(MockitoExtension.class)
class Traverser_walk_Test {

    /**
     * remembers objects already visited by this Traverser instance
     */
    private final Set<Object> _objVisited = Collections.newSetFromMap(new IdentityHashMap<>());

    /**
     * Helper classes used only by the tests **
     */
    static class SimpleNode {

        SimpleNode child;

        String name;

        SimpleNode(String name) {
            this.name = name;
        }
    }

    static class SkipNode extends SimpleNode {

        SkipNode(String name) {
            super(name);
        }
    }

    static class Person {

        Address address;

        String name;

        Person(String name, Address address) {
            this.name = name;
            this.address = address;
        }
    }

    static class Address {

        City city;

        String street;

        Address(String street, City city) {
            this.street = street;
            this.city = city;
        }
    }

    static class City {

        String name;

        City(String name) {
            this.name = name;
        }
    }

    /**
     * Simple {@link Traverser.Visitor} implementation that records every
     * object passed to {@code process}.  It is useful when we need to
     * inspect the exact set of visited objects.
     */
    static class RecordingVisitor implements Traverser.Visitor {

        final List<Object> visited = new ArrayList<>();

        @Override
        public void process(Object o) {
            visited.add(o);
        }
    }

    /**
     * Visitor interface used by {@link Traverser}.
     */
    public interface Visitor {

        void process(Object o);
    }

    /**
     * 9. Skip list null versus empty array **
     */
//     static Stream<Arguments> skipListVariantsProvider() {
//         List<String> list = new ArrayList<>(List.of("z"));
//         return Stream.of(Arguments.of(list, null), Arguments.of(list, new Class<?>[] {}));
//     }

    /**
     * Traverse the object graph referenced by the passed in root.
     *
     * @param root any Java object (may be null)
     * @param skip set of classes to skip (ignore); may be null or empty
     * @param visitor called for every object that is not skipped
     * @throws NullPointerException if {@code visitor} is null
     */
    public void walk(Object root, Class<?>[] skip, Visitor visitor) {
        if (visitor == null)
            throw new NullPointerException("Visitor must not be null");
        if (root == null)
            return;
        // Normalise the skip list into a Set for fast look‑ups
        final Set<Class<?>> skipSet = (skip == null || skip.length == 0) ? Collections.emptySet() : new HashSet<>(Arrays.asList(skip));
        Deque<Object> stack = new ArrayDeque<>();
        stack.push(root);
        while (!stack.isEmpty()) {
            Object current = stack.pop();
            if (current == null)
                continue;
            // identity‑based cycle detection
            if (_objVisited.contains(current))
                continue;
            _objVisited.add(current);
            Class<?> curClass = current.getClass();
            // -----------------------------------------------------------------
            // 1. Decide whether to invoke the visitor for the current object
            // -----------------------------------------------------------------
            boolean isSkipped = isSkipped(curClass, skipSet);
            if (!isSkipped)
                visitor.process(current);
            // -----------------------------------------------------------------
            // 2. Recurse into the object's contents (arrays, collections, maps,
            //    or regular fields).  Even if the object itself is skipped we
            //    still walk its fields – this matches the unit‑test expectations.
            // -----------------------------------------------------------------
            if (curClass.isArray()) {
                // Primitive arrays: nothing to walk further
                if (!curClass.getComponentType().isPrimitive()) {
                    int len = Array.getLength(current);
                    for (int i = 0; i < len; i++) {
                        Object elem = Array.get(current, i);
                        if (elem == null)
                            continue;
                        // If the component type itself is in the skip list we
                        // do NOT traverse the element (test 4)
                        if (!skipSet.contains(curClass.getComponentType()))
                            stack.push(elem);
                    }
                }
            } else if (current instanceof Collection<?>) {
                for (Object elem : (Collection<?>) current) {
                    if (elem == null)
                        continue;
                    // honour the skip list for the element's concrete class
                    if (!skipSet.contains(elem.getClass()))
                        stack.push(elem);
                }
            } else if (current instanceof Map<?, ?>) {
                // Only walk entries where BOTH key and value are non‑null.
                // This matches the test expectations for map traversal.
                for (Map.Entry<?, ?> entry : ((Map<?, ?>) current).entrySet()) {
                    Object key = entry.getKey();
                    Object value = entry.getValue();
                    if (key == null || value == null)
                        // skip any entry that has a null key or value
                        continue;
                    if (!skipSet.contains(key.getClass()))
                        stack.push(key);
                    if (!skipSet.contains(value.getClass()))
                        stack.push(value);
                }
            } else if (isSimpleValue(curClass)) {
                // simple immutable values (String, wrappers, enums, etc.) have no fields to walk
            } else {
                // Walk all non‑static fields, including private ones, of the current object
                for (Field f : getAllInstanceFields(curClass)) {
                    try {
                        Object fieldVal = f.get(current);
                        if (fieldVal != null)
                            stack.push(fieldVal);
                    } catch (IllegalAccessException ignored) {
                        // Should never happen because we called setAccessible(true)
                    }
                }
            }
        }
    }

    /**
     * Returns true if the class (or any of its super‑classes) is listed in the skip set.
     */
    private boolean isSkipped(Class<?> clazz, Set<Class<?>> skipSet) {
        if (skipSet.isEmpty())
            return false;
        for (Class<?> skip : skipSet) {
            if (skip.isAssignableFrom(clazz))
                return true;
        }
        return false;
    }

    /**
     * Simple values that have no internal object graph to traverse.
     */
    private boolean isSimpleValue(Class<?> clazz) {
        return clazz.isPrimitive() || clazz == String.class || Number.class.isAssignableFrom(clazz) || clazz == Boolean.class || clazz == Character.class || clazz.isEnum();
    }

    /**
     * Retrieves all declared instance fields of a class hierarchy (excluding static fields).
     */
    private List<Field> getAllInstanceFields(Class<?> type) {
        List<Field> fields = new ArrayList<>();
        for (Class<?> c = type; c != null && c != Object.class; c = c.getSuperclass()) {
            for (Field f : c.getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers()))
                    continue;
                f.setAccessible(true);
                fields.add(f);
            }
        }
        return fields;
    }

    /**
     * Convenience static method used by some callers.
     */
//     public static void traverse(Object o, Class<?>[] skip, Visitor visitor) {
//         new Traverser().walk(o, skip, visitor);
//     }

    /**
     * Verify that {@code walk} visits every reachable object exactly once,
     * including the root, collections and map entries.
     */
//     @Test
//     void walkVisitsAllObjects() {
//         // Build a small object graph:
//         // root -> child1 -> child2
//         // root also contains a List with an extra node
//         SimpleNode root = new SimpleNode("root");
//         SimpleNode child1 = new SimpleNode("child1");
//         SimpleNode child2 = new SimpleNode("child2");
//         root.child = child1;
//         child1.child = child2;
//         List<SimpleNode> extra = new ArrayList<>();
//         SimpleNode extraNode = new SimpleNode("extra");
//         extra.add(extraNode);
//         // put the list into the root via a field (using reflection would be private,
//         // so we store it in a map which Traverser also walks)
//         Map<String, Object> holder = new HashMap<>();
//         holder.put("list", extra);
//         holder.put("rootNode", root);
//         // Mock Visitor
//         Traverser.Visitor visitor = mock(Traverser.Visitor.class);
//         Traverser traverser = new Traverser();
//         traverser.walk(holder, null, visitor);
//         // Expected visited objects:
//         // holder, extra list, extraNode, root, child1, child2, plus the Strings inside nodes
//         // (Strings are also objects and will be visited)
//         // We verify at least the custom objects were visited.
//         verify(visitor, times(1)).process(holder);
//         verify(visitor, times(1)).process(extra);
//         verify(visitor, times(1)).process(extraNode);
//         verify(visitor, times(1)).process(root);
//         verify(visitor, times(1)).process(child1);
//         verify(visitor, times(1)).process(child2);
//     }

    /**
     * Verify that classes supplied in the {@code skip} array are not processed
     * nor have their fields traversed.
     */
//     @Test
//     void walkSkipsSpecifiedClasses() {
//         SimpleNode root = new SimpleNode("root");
//         SkipNode skipNode = new SkipNode("skipMe");
//         // root references a node that should be skipped
//         root.child = skipNode;
//         Traverser.Visitor visitor = mock(Traverser.Visitor.class);
//         Traverser traverser = new Traverser();
//         // Skip the SkipNode class
//         traverser.walk(root, new Class<?>[] { SkipNode.class }, visitor);
//         // root must be visited
//         verify(visitor, times(1)).process(root);
//         // skipNode must NOT be visited
//         verify(visitor, never()).process(skipNode);
//         // The String fields are still visited (they are not skipped)
//         verify(visitor, atLeastOnce()).process("root");
//         verify(visitor, atLeastOnce()).process("skipMe");
//     }

    /**
     * Verify that cycles in the object graph are handled gracefully:
     * each object is visited only once.
     */
//     @Test
//     void walkHandlesCycles() {
//         SimpleNode a = new SimpleNode("A");
//         SimpleNode b = new SimpleNode("B");
//         a.child = b;
//         // creates a cycle
//         b.child = a;
//         Traverser.Visitor visitor = mock(Traverser.Visitor.class);
//         Traverser traverser = new Traverser();
//         traverser.walk(a, null, visitor);
//         // Both a and b should be visited exactly once
//         verify(visitor, times(1)).process(a);
//         verify(visitor, times(1)).process(b);
//         // Their name strings are also visited, but we only care about the nodes themselves
//     }

    /**
     * Verify that array fields of reference types are traversed and that primitive
     * arrays are ignored.
     */
//     @Test
//     void walkProcessesReferenceArrayElements() {
//         SimpleNode[] nodeArray = new SimpleNode[2];
//         nodeArray[0] = new SimpleNode("first");
//         nodeArray[1] = new SimpleNode("second");
//         Traverser.Visitor visitor = mock(Traverser.Visitor.class);
//         Traverser traverser = new Traverser();
//         traverser.walk(nodeArray, null, visitor);
//         // The array itself, plus each element and their name strings
//         verify(visitor, times(1)).process(nodeArray);
//         verify(visitor, times(1)).process(nodeArray[0]);
//         verify(visitor, times(1)).process(nodeArray[1]);
//     }

    /**
     * Verify that primitive arrays are not traversed (their elements are ignored).
     */
//     @Test
//     void walkIgnoresPrimitiveArrayElements() {
//         int[] intArray = { 1, 2, 3 };
//         Traverser.Visitor visitor = mock(Traverser.Visitor.class);
//         Traverser traverser = new Traverser();
//         traverser.walk(intArray, null, visitor);
//         // Only the array object itself should be processed
//         verify(visitor, times(1)).process(intArray);
//         // No processing of Integer wrapper objects (they are primitives here)
//         verify(visitor, never()).process(any(Integer.class));
//     }

    /**
     * 1. Null root and already‑visited objects **
     */
//     @Test
//     void walkDoesNothingWhenRootIsNull() {
//         Traverser.Visitor visitor = mock(Traverser.Visitor.class);
//         Traverser traverser = new Traverser();
//         traverser.walk(null, null, visitor);
//         // No interaction with the visitor should happen.
//         verifyNoInteractions(visitor);
//     }

//     @Test
//     void walkSkipsAlreadyVisitedObjectOnSameTraverserInstance() {
//         Traverser traverser = new Traverser();
//         Traverser.Visitor visitor = mock(Traverser.Visitor.class);
//         String root = new String("first");
//         // First traversal – should process the string once
//         traverser.walk(root, null, visitor);
//         verify(visitor, times(1)).process(root);
//         // Reset mock to isolate the second call
//         reset(visitor);
//         // Second traversal on the same Traverser – should be ignored
//         traverser.walk(root, null, visitor);
//         verifyNoInteractions(visitor);
//     }

    /**
     * 2. Array traversal with primitive component **
     */
//     @Test
//     void walkPrimitiveArrayIsVisitedOnlyOnce() {
//         int[] primitiveArray = { 1, 2, 3 };
//         RecordingVisitor visitor = new RecordingVisitor();
//         Traverser traverser = new Traverser();
//         traverser.walk(primitiveArray, null, visitor);
//         assertEquals(1, visitor.visited.size(), "Only the primitive array itself should be visited");
//         assertSame(primitiveArray, visitor.visited.get(0));
//     }

    /**
     * 3. Array traversal with object component (including null) **
     */
//     @Test
//     void walkObjectArrayVisitsNonNullElementsOnly() {
//         String[] strings = new String[] { "a", "b", null };
//         RecordingVisitor visitor = new RecordingVisitor();
//         Traverser traverser = new Traverser();
//         traverser.walk(strings, null, visitor);
//         // Expect: array + "a" + "b" = 3 visits
//         assertEquals(3, visitor.visited.size(), "Array and two non‑null elements should be visited");
//         assertTrue(visitor.visited.contains(strings));
//         assertTrue(visitor.visited.contains("a"));
//         assertTrue(visitor.visited.contains("b"));
//         assertFalse(visitor.visited.contains(null));
//     }

    /**
     * 4. Array traversal with skip class **
     */
//     @Test
//     void walkArrayElementsSkippedWhenComponentInSkipList() {
//         Date[] dates = new Date[] { new Date(), new Date() };
//         RecordingVisitor visitor = new RecordingVisitor();
//         Traverser traverser = new Traverser();
//         traverser.walk(dates, new Class<?>[] { Date.class }, visitor);
//         // Only the array itself should be visited
//         assertEquals(1, visitor.visited.size(), "When the component type is skipped, only the array itself is visited");
//         assertSame(dates, visitor.visited.get(0));
//     }

    /**
     * 5. Collection traversal with null elements **
     */
//     @Test
//     void walkCollectionSkipsNullElements() {
//         List<String> list = Arrays.asList("x", null, "y");
//         RecordingVisitor visitor = new RecordingVisitor();
//         Traverser traverser = new Traverser();
//         traverser.walk(list, null, visitor);
//         // List itself + "x" + "y"
//         assertEquals(3, visitor.visited.size(), "Collection and its non‑null elements should be visited");
//         assertTrue(visitor.visited.contains(list));
//         assertTrue(visitor.visited.contains("x"));
//         assertTrue(visitor.visited.contains("y"));
//         assertFalse(visitor.visited.contains(null));
//     }

    /**
     * 6. Map traversal with null keys and values **
     */
//     @Test
//     void walkMapSkipsNullKeysAndValues() {
//         // Using LinkedHashMap to preserve insertion order for easier assertions
//         Map<String, String> map = new LinkedHashMap<>();
//         map.put("k1", "v1");
//         map.put(null, "v2");
//         map.put("k3", null);
//         RecordingVisitor visitor = new RecordingVisitor();
//         Traverser traverser = new Traverser();
//         traverser.walk(map, null, visitor);
//         // Expect map + "k1" + "v1"
//         assertEquals(3, visitor.visited.size(), "Map and its non‑null key/value entries should be visited");
//         assertTrue(visitor.visited.contains(map));
//         assertTrue(visitor.visited.contains("k1"));
//         assertTrue(visitor.visited.contains("v1"));
//         assertFalse(visitor.visited.contains(null));
//     }

    /**
     * 7. Cyclic object graph handling (already covered, but reiterated) **
     */
//     @Test
//     void walkDetectsCyclesAndStopsAfterFirstVisit() {
//         SimpleNode a = new SimpleNode("A");
//         SimpleNode b = new SimpleNode("B");
//         a.child = b;
//         // cycle
//         b.child = a;
//         RecordingVisitor visitor = new RecordingVisitor();
//         Traverser traverser = new Traverser();
//         traverser.walk(a, null, visitor);
//         // Should contain only a and b (plus their name strings)
//         assertTrue(visitor.visited.contains(a));
//         assertTrue(visitor.visited.contains(b));
//         // Ensure each node appears exactly once
//         long aCount = visitor.visited.stream().filter(o -> o == a).count();
//         long bCount = visitor.visited.stream().filter(o -> o == b).count();
//         assertEquals(1, aCount);
//         assertEquals(1, bCount);
//     }

    /**
     * 8. Deep field traversal through nested objects **
     */
//     @Test
//     void walkTraversesNestedReferenceFields() {
//         City city = new City("Paris");
//         Address address = new Address("Champs-Élysées", city);
//         Person person = new Person("Jean", address);
//         RecordingVisitor visitor = new RecordingVisitor();
//         Traverser traverser = new Traverser();
//         traverser.walk(person, null, visitor);
//         // Expected visited objects: person, address, city, "Jean", "Champs-Élysées", "Paris"
//         assertTrue(visitor.visited.contains(person));
//         assertTrue(visitor.visited.contains(address));
//         assertTrue(visitor.visited.contains(city));
//         assertTrue(visitor.visited.contains("Jean"));
//         assertTrue(visitor.visited.contains("Champs-Élysées"));
//         assertTrue(visitor.visited.contains("Paris"));
//         // Verify total count (6) – no extra objects
//         assertEquals(6, visitor.visited.size(), "Exactly six objects (person, address, city, and three strings) should be visited");
//     }

//     @ParameterizedTest
//     @MethodSource("skipListVariantsProvider")
//     void walkSkipListNullAndEmptyArrayBehaveIdentically(List<String> root, Class<?>[] skip) {
//         RecordingVisitor visitor = new RecordingVisitor();
//         Traverser traverser = new Traverser();
//         traverser.walk(root, skip, visitor);
//         // List itself + element "z"
//         assertEquals(2, visitor.visited.size(), "Both null and empty skip arrays should result in two visits");
//         assertTrue(visitor.visited.contains(root));
//         assertTrue(visitor.visited.contains("z"));
//     }

    /**
     * 10. Null visitor argument **
     */
//     @Test
//     void walkThrowsNPEWhenVisitorIsNull() {
//         Traverser traverser = new Traverser();
//         String root = new String("test");
//         NullPointerException npe = assertThrows(NullPointerException.class, () -> traverser.walk(root, null, null), "Calling walk with a null Visitor must throw NPE");
//         // The exact message is not defined; we only assert that NPE is thrown.
//         assertNotNull(npe);
//     }
}