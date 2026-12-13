package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class GraphComparator_compare_Test {

    /**
     * ID fetcher that returns the {@code id} field of a {@link Person}.
     */
    private static final GraphComparator.ID PERSON_ID_FETCHER = obj -> ((Person) obj).id;

    /**
     * ID fetcher that extracts the {@code name} field from a {@link Node}.
     */
    private static final GraphComparator.ID NODE_NAME_FETCHER = obj -> ((Node) obj).name;

    /**
     * ID fetcher that always returns {@code null} – forces objects to be treated as non‑ID.
     */
    private static final GraphComparator.ID NULL_ID_FETCHER = obj -> null;

    /**
     * Simple ID fetcher that returns the {@code id} field of a {@link Person}.
     */
    private static final GraphComparator.ID SIMPLE_ID_FETCHER = obj -> ((Person) obj).id;

    /**
     * Simple POJO used for ID‑based comparison tests.
     */
    static class Person {

        final Long id;

        String name;

        Person(Long id, String name) {
            this.id = id;
            this.name = name;
        }
    }

    /**
     * Simple POJO without an ID (used for DeepEquals fallback).
     */
    static class Point {

        int x, y;

        Point(int x, int y) {
            this.x = x;
            this.y = y;
        }
    }

    /**
     * Node that can reference itself – used for cyclic‑graph tests.
     */
    static class Node {

        final String name;

        int value;

        Node next;

        Node(String name) {
            this.name = name;
        }

        Node(String name, int value) {
            this.name = name;
            this.value = value;
        }
    }

    /**
     * Custom collection that is neither a List nor a Set – should trigger RuntimeException.
     */
    static class MyCustomCollection<E> extends AbstractCollection<E> {

        private final Collection<E> delegate;

        MyCustomCollection(Collection<E> delegate) {
            this.delegate = delegate;
        }

        @Override
        public Iterator<E> iterator() {
            return delegate.iterator();
        }

        @Override
        public int size() {
            return delegate.size();
        }
    }

    /**
     * Helper to create a self‑referencing node (cyclic graph).
     */
    private static Node createCyclicNode(String name) {
        Node n = new Node(name);
        // self‑loop
        n.next = n;
        return n;
    }

    /**
     * Helper to create a cyclic node with an extra mutable field.
     */
    private static Node createCyclicNodeWithValue(String name, int value) {
        Node n = new Node(name, value);
        n.next = n;
        return n;
    }

    @Test
    void compareSamePrimitive_returnsEmptyList() {
        List<GraphComparator.Delta> deltas = GraphComparator.compare("same", "same", null);
        assertTrue(deltas.isEmpty(), "No delta should be produced for equal primitives");
    }

    @Test
    void compareDifferentPrimitive_returnsAssignFieldDelta() {
        List<GraphComparator.Delta> deltas = GraphComparator.compare("foo", "bar", null);
        assertEquals(1, deltas.size());
        assertEquals(GraphComparator.Delta.Command.OBJECT_ASSIGN_FIELD, deltas.get(0).getCmd());
    }

    @Test
    void compareNullVsNonNull_returnsAssignFieldDelta() {
        List<GraphComparator.Delta> deltas = GraphComparator.compare(null, "value", null);
        assertEquals(1, deltas.size());
        assertEquals(GraphComparator.Delta.Command.OBJECT_ASSIGN_FIELD, deltas.get(0).getCmd());
    }

    @Test
    void compareIntArraysDetectsElementChange() {
        int[] src = { 1, 2, 3 };
        int[] tgt = { 1, 9, 3 };
        List<GraphComparator.Delta> deltas = GraphComparator.compare(src, tgt, null);
        assertEquals(1, deltas.size());
        assertEquals(GraphComparator.Delta.Command.ARRAY_SET_ELEMENT, deltas.get(0).getCmd());
    }

    @Test
    void compareListsDetectsElementChange() {
        List<Integer> src = new ArrayList<>(Arrays.asList(1, 2, 3));
        List<Integer> tgt = new ArrayList<>(Arrays.asList(1, 9, 3));
        List<GraphComparator.Delta> deltas = GraphComparator.compare(src, tgt, null);
        assertEquals(1, deltas.size());
        assertEquals(GraphComparator.Delta.Command.LIST_SET_ELEMENT, deltas.get(0).getCmd());
    }

    @Test
    void compareSetsDetectsAddAndRemove() {
        Set<String> src = new HashSet<>(Arrays.asList("a", "b"));
        Set<String> tgt = new HashSet<>(Arrays.asList("a", "c"));
        List<GraphComparator.Delta> deltas = GraphComparator.compare(src, tgt, null);
        // Order is not guaranteed – we just need one ADD and one REMOVE.
        assertEquals(2, deltas.size());
        boolean hasAdd = deltas.stream().anyMatch(d -> d.getCmd() == GraphComparator.Delta.Command.SET_ADD);
        boolean hasRemove = deltas.stream().anyMatch(d -> d.getCmd() == GraphComparator.Delta.Command.SET_REMOVE);
        assertTrue(hasAdd, "Expected a SET_ADD delta");
        assertTrue(hasRemove, "Expected a SET_REMOVE delta");
    }

    @Test
    void compareMapsDetectsPut() {
        Map<String, Integer> src = new HashMap<>();
        src.put("k", 1);
        Map<String, Integer> tgt = new HashMap<>();
        tgt.put("k", 2);
        List<GraphComparator.Delta> deltas = GraphComparator.compare(src, tgt, null);
        assertEquals(1, deltas.size());
        assertEquals(GraphComparator.Delta.Command.MAP_PUT, deltas.get(0).getCmd());
    }

    @Test
    void compareIdObjectsWithSameIdButDifferentFields() {
        Person src = new Person(1L, "Alice");
        // same id, different name
        Person tgt = new Person(1L, "Bob");
        List<GraphComparator.Delta> deltas = GraphComparator.compare(src, tgt, PERSON_ID_FETCHER);
        // The name field differs → OBJECT_ASSIGN_FIELD delta expected.
        assertEquals(1, deltas.size());
        assertEquals(GraphComparator.Delta.Command.OBJECT_ASSIGN_FIELD, deltas.get(0).getCmd());
        assertEquals("name", deltas.get(0).getFieldName());
    }

    @Test
    void compareIdObjectsWithDifferentIdsCreatesOrphanAndAssign() {
        // present only in source
        Person src = new Person(1L, "Alice");
        // present only in target
        Person tgt = new Person(2L, "Bob");
        List<GraphComparator.Delta> deltas = GraphComparator.compare(src, tgt, PERSON_ID_FETCHER);
        // Expect an OBJECT_ORPHAN for id 1 and an OBJECT_ASSIGN_FIELD for root change.
        boolean hasOrphan = deltas.stream().anyMatch(d -> d.getCmd() == GraphComparator.Delta.Command.OBJECT_ORPHAN && Objects.equals(d.getId(), 1L));
        boolean hasAssignRoot = deltas.stream().anyMatch(d -> d.getCmd() == GraphComparator.Delta.Command.OBJECT_ASSIGN_FIELD && Objects.equals(d.getId(), 0L));
        assertTrue(hasOrphan, "Expected an OBJECT_ORPHAN delta for the source‑only Person");
        assertTrue(hasAssignRoot, "Expected an OBJECT_ASSIGN_FIELD delta for the root change");
    }

    @Test
    void compareDetectsOrphanedIdObject() {
        // Source contains a Person that does not exist in target.
        Person src = new Person(99L, "Orphan");
        List<GraphComparator.Delta> deltas = GraphComparator.compare(src, null, PERSON_ID_FETCHER);
        boolean hasOrphan = deltas.stream().anyMatch(d -> d.getCmd() == GraphComparator.Delta.Command.OBJECT_ORPHAN && Objects.equals(d.getId(), 99L));
        assertTrue(hasOrphan, "Expected an OBJECT_ORPHAN delta for the Person present only in source");
    }

    @Test
    void compareSameInstance_returnsEmptyList() {
        String source = new String("same");
        List<GraphComparator.Delta> deltas = GraphComparator.compare(source, source, null);
        assertTrue(deltas.isEmpty(), "Same object reference must yield no delta");
    }

    @Test
    void compareClassMismatchNonCollection_returnsFieldTypeChanged() {
        List<GraphComparator.Delta> deltas = GraphComparator.compare("string", Integer.valueOf(10), null);
        assertEquals(1, deltas.size());
        assertEquals(GraphComparator.Delta.Command.OBJECT_FIELD_TYPE_CHANGED, deltas.get(0).getCmd());
    }

    @Test
    void compareLogicalPrimitiveDifference_returnsAssignField() {
        List<GraphComparator.Delta> deltas = GraphComparator.compare(Integer.valueOf(5), Integer.valueOf(6), null);
        assertEquals(1, deltas.size());
        assertEquals(GraphComparator.Delta.Command.OBJECT_ASSIGN_FIELD, deltas.get(0).getCmd());
    }

    @Test
    void compareLogicalPrimitiveEqual_returnsEmpty() {
        List<GraphComparator.Delta> deltas = GraphComparator.compare(Boolean.TRUE, Boolean.TRUE, null);
        assertTrue(deltas.isEmpty(), "Equal logical primitives should produce no delta");
    }

    @Test
    void compareArrayResize_shrink() {
        int[] src = { 1, 2, 3, 4 };
        int[] tgt = { 1, 2, 3 };
        List<GraphComparator.Delta> deltas = GraphComparator.compare(src, tgt, null);
        assertEquals(1, deltas.size());
        assertEquals(GraphComparator.Delta.Command.ARRAY_RESIZE, deltas.get(0).getCmd());
    }

    @Test
    void compareArrayResize_growObjectArray() {
        String[] src = { "a", "b" };
        String[] tgt = { "a", "b", "c" };
        List<GraphComparator.Delta> deltas = GraphComparator.compare(src, tgt, null);
        assertEquals(1, deltas.size());
        assertEquals(GraphComparator.Delta.Command.ARRAY_RESIZE, deltas.get(0).getCmd());
    }

    @Test
    void compareObjectArrayElementDifference() {
        String[] src = { "x", "y", "z" };
        String[] tgt = { "x", "Y", "z" };
        List<GraphComparator.Delta> deltas = GraphComparator.compare(src, tgt, null);
        assertEquals(1, deltas.size());
        assertEquals(GraphComparator.Delta.Command.ARRAY_SET_ELEMENT, deltas.get(0).getCmd());
    }

    @Test
    void compareListsResize_grow() {
        List<Integer> src = Arrays.asList(1, 2);
        List<Integer> tgt = Arrays.asList(1, 2, 3);
        List<GraphComparator.Delta> deltas = GraphComparator.compare(src, tgt, null);
        assertEquals(1, deltas.size());
        assertEquals(GraphComparator.Delta.Command.LIST_RESIZE, deltas.get(0).getCmd());
    }

    @Test
    void compareListsSameElementsNoDelta() {
        List<String> src = Arrays.asList("foo", "bar");
        List<String> tgt = Arrays.asList("foo", "bar");
        List<GraphComparator.Delta> deltas = GraphComparator.compare(src, tgt, null);
        assertTrue(deltas.isEmpty(), "Identical lists should produce no delta");
    }

    @Test
    void compareListsDifferentImplementationsNoDelta() {
        List<Integer> src = new ArrayList<>(Arrays.asList(1, 2, 3));
        List<Integer> tgt = new LinkedList<>(Arrays.asList(1, 2, 3));
        List<GraphComparator.Delta> deltas = GraphComparator.compare(src, tgt, null);
        assertTrue(deltas.isEmpty(), "Different List implementations with same content should produce no delta");
    }

    @Test
    void compareSetsEqualNoDelta() {
        Set<Integer> src = new HashSet<>(Arrays.asList(1, 2));
        Set<Integer> tgt = new HashSet<>(Arrays.asList(2, 1));
        List<GraphComparator.Delta> deltas = GraphComparator.compare(src, tgt, null);
        assertTrue(deltas.isEmpty(), "Identical sets should produce no delta");
    }

    @Test
    void compareSetsDifferentImplementationsNoDelta() {
        Set<String> src = new LinkedHashSet<>(Arrays.asList("a", "b"));
        Set<String> tgt = new HashSet<>(Arrays.asList("b", "a"));
        List<GraphComparator.Delta> deltas = GraphComparator.compare(src, tgt, null);
        assertTrue(deltas.isEmpty(), "Different Set implementations with same content should produce no delta");
    }

    @Test
    void compareMapsDetectsRemove() {
        Map<String, Integer> src = new HashMap<>();
        src.put("x", 1);
        Map<String, Integer> tgt = new HashMap<>();
        List<GraphComparator.Delta> deltas = GraphComparator.compare(src, tgt, null);
        assertEquals(1, deltas.size());
        assertEquals(GraphComparator.Delta.Command.MAP_REMOVE, deltas.get(0).getCmd());
    }

    @Test
    void compareMapsAddAndRemoveSimultaneously() {
        Map<String, Integer> src = new HashMap<>() {

            {
                put("a", 1);
                put("b", 2);
            }
        };
        Map<String, Integer> tgt = new HashMap<>() {

            {
                put("b", 2);
                put("c", 3);
            }
        };
        List<GraphComparator.Delta> deltas = GraphComparator.compare(src, tgt, null);
        assertEquals(2, deltas.size());
        boolean hasPut = deltas.stream().anyMatch(d -> d.getCmd() == GraphComparator.Delta.Command.MAP_PUT);
        boolean hasRemove = deltas.stream().anyMatch(d -> d.getCmd() == GraphComparator.Delta.Command.MAP_REMOVE);
        assertTrue(hasPut, "Expected a MAP_PUT delta");
        assertTrue(hasRemove, "Expected a MAP_REMOVE delta");
    }

    @Test
    void compareMapsSameEntriesNoDelta() {
        Map<String, Integer> src = new HashMap<>() {

            {
                put("x", 1);
                put("y", 2);
            }
        };
        Map<String, Integer> tgt = new HashMap<>() {

            {
                put("y", 2);
                put("x", 1);
            }
        };
        List<GraphComparator.Delta> deltas = GraphComparator.compare(src, tgt, null);
        assertTrue(deltas.isEmpty(), "Identical maps should produce no delta");
    }

    @Test
    void compareCustomCollectionInsideSet_throwsRuntimeException() {
        Set<Object> src = new HashSet<>(Collections.singletonList(new MyCustomCollection<>(Arrays.asList(1, 2))));
        Set<Object> tgt = new HashSet<>(Collections.singletonList(new MyCustomCollection<>(Arrays.asList(1, 2))));
        assertThrows(RuntimeException.class, () -> GraphComparator.compare(src, tgt, null), "Custom collection inside a Set should trigger RuntimeException");
    }

    @Test
    void compareCustomCollectionInsideList_throwsRuntimeException() {
        List<Object> src = Collections.singletonList(new MyCustomCollection<>(Arrays.asList("a", "b")));
        List<Object> tgt = Collections.singletonList(new MyCustomCollection<>(Arrays.asList("a", "b")));
        assertThrows(RuntimeException.class, () -> GraphComparator.compare(src, tgt, null), "Custom collection inside a List should trigger RuntimeException");
    }

    @Test
    void compareCustomCollectionInsideMap_throwsRuntimeException() {
        Map<String, Object> src = new HashMap<>() {

            {
                put("key", new MyCustomCollection<>(Arrays.asList(1, 2, 3)));
            }
        };
        Map<String, Object> tgt = new HashMap<>() {

            {
                put("key", new MyCustomCollection<>(Arrays.asList(1, 2, 3)));
            }
        };
        assertThrows(RuntimeException.class, () -> GraphComparator.compare(src, tgt, null), "Custom collection inside a Map should trigger RuntimeException");
    }

    @Test
    void compareMultipleOrphansDetection() {
        List<Person> src = Arrays.asList(new Person(1L, "Alice"), new Person(2L, "Bob"));
        List<Person> tgt = Collections.singletonList(new Person(1L, "Alice"));
        List<GraphComparator.Delta> deltas = GraphComparator.compare(src, tgt, SIMPLE_ID_FETCHER);
        boolean hasOrphan2 = deltas.stream().anyMatch(d -> d.getCmd() == GraphComparator.Delta.Command.OBJECT_ORPHAN && Objects.equals(d.getId(), 2L));
        assertTrue(hasOrphan2, "Expected an OBJECT_ORPHAN delta for id 2");
    }

    @Test
    void compareIdFetcherReturnsNull_treatedAsNonId() {
        Person src = new Person(1L, "Alice");
        Person tgt = new Person(1L, "Bob");
        List<GraphComparator.Delta> deltas = GraphComparator.compare(src, tgt, NULL_ID_FETCHER);
        // No ID handling, fallback to DeepEquals → root assign delta
        assertEquals(1, deltas.size());
        assertEquals(GraphComparator.Delta.Command.OBJECT_ASSIGN_FIELD, deltas.get(0).getCmd());
    }

    @Test
    void compareNestedNonIdObjectDifferenceViaDeepEquals() {
        Point src = new Point(1, 2);
        Point tgt = new Point(1, 3);
        List<GraphComparator.Delta> deltas = GraphComparator.compare(src, tgt, null);
        assertEquals(1, deltas.size());
        assertEquals(GraphComparator.Delta.Command.OBJECT_ASSIGN_FIELD, deltas.get(0).getCmd());
    }

    @Test
    void compareCyclicGraphsIdentical_noDelta() {
        Node src = createCyclicNode("A");
        Node tgt = createCyclicNode("A");
        List<GraphComparator.Delta> deltas = GraphComparator.compare(src, tgt, NODE_NAME_FETCHER);
        assertTrue(deltas.isEmpty(), "Identical cyclic graphs should produce no delta");
    }

    @Test
    void compareCyclicGraphsDifferentField_detectsAssignField() {
        Node src = createCyclicNodeWithValue("A", 5);
        Node tgt = createCyclicNodeWithValue("A", 6);
        List<GraphComparator.Delta> deltas = GraphComparator.compare(src, tgt, NODE_NAME_FETCHER);
        assertEquals(1, deltas.size());
        assertEquals(GraphComparator.Delta.Command.OBJECT_ASSIGN_FIELD, deltas.get(0).getCmd());
    }

    @Test
    void compareBothNull_returnsEmptyList() {
        List<GraphComparator.Delta> deltas = GraphComparator.compare(null, null, null);
        assertTrue(deltas.isEmpty(), "Both null should yield empty delta list");
    }

    @Test
    void compareCustomCollectionDirectly_throwsRuntimeException() {
        MyCustomCollection<Integer> src = new MyCustomCollection<>(Arrays.asList(1, 2));
        MyCustomCollection<Integer> tgt = new MyCustomCollection<>(Arrays.asList(1, 2));
        assertThrows(RuntimeException.class, () -> GraphComparator.compare(src, tgt, null), "Direct comparison of custom collections should throw RuntimeException");
    }
}
