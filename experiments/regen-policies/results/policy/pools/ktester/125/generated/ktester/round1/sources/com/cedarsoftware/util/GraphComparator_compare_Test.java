package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static com.cedarsoftware.util.GraphComparator.Delta.Command.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class GraphComparator_compare_Test {

    /**
     * Simple ID‑fetcher used by the tests.
     */
    private GraphComparator.ID idFetcher;

    /**
     * ID fetcher for {@link Person} objects.
     */
    private static GraphComparator.ID personIdFetcher = obj -> {
        if (obj instanceof Person) {
            return ((Person) obj).id;
        }
        return null;
    };

    /**
     * ID fetcher that deliberately returns {@code null} for any object.
     */
    private static GraphComparator.ID nullReturningIdFetcher = obj -> null;

    /**
     * Helper POJO that implements an “ID” contract for GraphComparator.
     */
    private static class Node {

        final Long id;

        String name;

        Node(Long id, String name) {
            this.id = id;
            this.name = name;
        }

        @Override
        public boolean equals(Object o) {
            return (o instanceof Node) && Objects.equals(id, ((Node) o).id);
        }

        @Override
        public int hashCode() {
            return Objects.hashCode(id);
        }
    }

    /**
     * POJO used for ID‑object tests.
     */
    private static class Person {

        Long id;

        String name;

        int age;

        Person(Long id, String name, int age) {
            this.id = id;
            this.name = name;
            this.age = age;
        }
    }

    /**
     * Simple POJO without an ID – used for DeepEquals tests.
     */
    private static class SimplePojo {

        int x;

        int y;

        SimplePojo(int x, int y) {
            this.x = x;
            this.y = y;
        }
    }

    /**
     * Class that can form a cyclic reference.
     */
    private static class CyclicNode {

        CyclicNode next;

        CyclicNode self;

        CyclicNode() {
            this.self = this;
        }

        static CyclicNode createCyclicGraph() {
            CyclicNode a = new CyclicNode();
            CyclicNode b = new CyclicNode();
            a.next = b;
            // creates a 2‑node cycle
            b.next = a;
            return a;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // ID fetcher returns the “id” field for Node instances, otherwise null.
        idFetcher = object -> {
            if (object instanceof Node) {
                return ((Node) object).id;
            }
            return null;
        };
    }

    /**
     * Utility to extract the command enum from a Delta.
     */
    private static GraphComparator.Delta.Command cmd(GraphComparator.Delta d) {
        return d.getCmd();
    }

    @Test
    void compare_nullAndNonNull_producesObjectAssignField() {
        List<GraphComparator.Delta> deltas = GraphComparator.compare(null, "value", idFetcher);
        assertEquals(1, deltas.size());
        assertEquals(OBJECT_ASSIGN_FIELD, cmd(deltas.get(0)));
    }

    @Test
    void compare_logicalPrimitivesDifferent_producesObjectAssignField() {
        List<GraphComparator.Delta> deltas = GraphComparator.compare(42, 43, idFetcher);
        assertEquals(1, deltas.size());
        assertEquals(OBJECT_ASSIGN_FIELD, cmd(deltas.get(0)));
    }

    @Test
    void compare_arraysDetectResizeAndSetElement() {
        int[] src = { 1, 2 };
        int[] tgt = { 1, 3, 4 };
        List<GraphComparator.Delta> deltas = GraphComparator.compare(src, tgt, idFetcher);
        // Expect one resize and two set‑element commands (index 1 changed, index 2 added)
        Set<GraphComparator.Delta.Command> cmds = new HashSet<>();
        for (GraphComparator.Delta d : deltas) {
            cmds.add(d.getCmd());
        }
        assertTrue(cmds.contains(ARRAY_RESIZE), "Missing ARRAY_RESIZE");
        assertTrue(cmds.contains(ARRAY_SET_ELEMENT), "Missing ARRAY_SET_ELEMENT");
        // Verify the number of deltas (resize + two element changes)
        assertEquals(3, deltas.size());
    }

    @Test
    void compare_setsDetectAddAndRemove() {
        Set<Integer> src = new HashSet<>(Arrays.asList(1, 2));
        Set<Integer> tgt = new HashSet<>(Arrays.asList(2, 3));
        List<GraphComparator.Delta> deltas = GraphComparator.compare(src, tgt, idFetcher);
        assertEquals(2, deltas.size());
        Set<GraphComparator.Delta.Command> cmds = new HashSet<>();
        for (GraphComparator.Delta d : deltas) {
            cmds.add(d.getCmd());
        }
        assertTrue(cmds.contains(SET_ADD), "Missing SET_ADD");
        assertTrue(cmds.contains(SET_REMOVE), "Missing SET_REMOVE");
    }

    @Test
    void compare_mapsDetectPutAndRemove() {
        Map<String, Integer> src = new HashMap<>();
        src.put("a", 1);
        Map<String, Integer> tgt = new HashMap<>();
        tgt.put("a", 1);
        tgt.put("b", 2);
        List<GraphComparator.Delta> deltas = GraphComparator.compare(src, tgt, idFetcher);
        assertEquals(1, deltas.size());
        assertEquals(MAP_PUT, cmd(deltas.get(0)));
        assertEquals("b", deltas.get(0).getOptionalKey());
    }

    @Test
    void compare_listsDetectResizeAndSetElement() {
        List<String> src = new ArrayList<>(Arrays.asList("x", "y"));
        List<String> tgt = new ArrayList<>(Arrays.asList("x", "z", "w"));
        List<GraphComparator.Delta> deltas = GraphComparator.compare(src, tgt, idFetcher);
        // Expect a resize and two set‑element changes (index 1 changed, index 2 added)
        Set<GraphComparator.Delta.Command> cmds = new HashSet<>();
        for (GraphComparator.Delta d : deltas) {
            cmds.add(d.getCmd());
        }
        assertTrue(cmds.contains(LIST_RESIZE), "Missing LIST_RESIZE");
        assertTrue(cmds.contains(LIST_SET_ELEMENT), "Missing LIST_SET_ELEMENT");
        assertEquals(3, deltas.size());
    }

    @Test
    void compare_typeChangeProducesObjectFieldTypeChanged() {
        List<Integer> src = new ArrayList<>(Arrays.asList(1, 2));
        Set<Integer> tgt = new HashSet<>(Arrays.asList(1, 2));
        List<GraphComparator.Delta> deltas = GraphComparator.compare(src, tgt, idFetcher);
        assertEquals(1, deltas.size());
        assertEquals(OBJECT_FIELD_TYPE_CHANGED, cmd(deltas.get(0)));
    }

    @Test
    void compare_orphanDetectionProducesObjectOrphan() {
        // source has an extra Node that target does not.
        Node extra = new Node(99L, "orphan");
        Node common = new Node(1L, "common");
        List<Node> src = Arrays.asList(common, extra);
        List<Node> tgt = Collections.singletonList(common);
        List<GraphComparator.Delta> deltas = GraphComparator.compare(src, tgt, idFetcher);
        // There should be an OBJECT_ORPHAN delta for id 99
        boolean foundOrphan = deltas.stream().anyMatch(d -> d.getCmd() == OBJECT_ORPHAN && Objects.equals(d.getId(), 99L));
        assertTrue(foundOrphan, "Expected an OBJECT_ORPHAN delta for the extra node");
    }

    @Test
    void compare_idObjectsWithSameIdAreDeepCompared() {
        Node n1a = new Node(1L, "Alice");
        Node n1b = new Node(1L, "Alice");
        Node n2 = new Node(2L, "Bob");
        // Change a non‑ID field (name) on one of the objects with the same id.
        n1b.name = "Alicia";
        List<Node> src = Arrays.asList(n1a, n2);
        List<Node> tgt = Arrays.asList(n1b, n2);
        List<GraphComparator.Delta> deltas = GraphComparator.compare(src, tgt, idFetcher);
        // The name change should be reported as OBJECT_ASSIGN_FIELD on the field "name".
        GraphComparator.Delta nameDelta = deltas.stream().filter(d -> "name".equals(d.getFieldName())).findFirst().orElse(null);
        assertNotNull(nameDelta, "Expected a delta for the changed 'name' field");
        assertEquals(OBJECT_ASSIGN_FIELD, nameDelta.getCmd());
    }

    @Test
    void compare_identicalLogicalPrimitives_produceNoDelta() {
        List<GraphComparator.Delta> deltas = GraphComparator.compare(5, 5, null);
        assertTrue(deltas.isEmpty(), "Identical integers should yield no deltas");
    }

    @Test
    void compare_identicalStringInstances_produceNoDelta() {
        List<GraphComparator.Delta> deltas = GraphComparator.compare(new String("test"), new String("test"), null);
        assertTrue(deltas.isEmpty(), "Two equal String instances should yield no deltas");
    }

    @Test
    void compare_arraysElementChangeOnly_producesArraySetElement() {
        int[] src = { 1, 2, 3 };
        int[] tgt = { 1, 9, 3 };
        List<GraphComparator.Delta> deltas = GraphComparator.compare(src, tgt, null);
        assertEquals(1, deltas.size(), "Only one element differs, expect a single delta");
        GraphComparator.Delta delta = deltas.get(0);
        assertEquals(ARRAY_SET_ELEMENT, cmd(delta), "Expected ARRAY_SET_ELEMENT command");
        // The optionalKey holds the index for array deltas
        assertEquals(1, delta.getOptionalKey(), "Index 1 should be reported as changed");
    }

    @Test
    void compare_mapsDetectChangedValueAndRemoval() {
        Map<String, Integer> src = new HashMap<>();
        src.put("a", 1);
        src.put("b", 2);
        src.put("c", 3);
        Map<String, Integer> tgt = new HashMap<>();
        tgt.put("a", 1);
        // changed
        tgt.put("b", 20);
        // "c" removed
        List<GraphComparator.Delta> deltas = GraphComparator.compare(src, tgt, null);
        // Expect two deltas: one MAP_PUT for changed "b", one MAP_REMOVE for "c"
        assertEquals(2, deltas.size(), "Expect a put for changed entry and a remove for missing entry");
        boolean putFound = deltas.stream().anyMatch(d -> d.getCmd() == MAP_PUT && "b".equals(d.getOptionalKey()));
        boolean removeFound = deltas.stream().anyMatch(d -> d.getCmd() == MAP_REMOVE && "c".equals(d.getOptionalKey()));
        assertTrue(putFound, "Missing MAP_PUT delta for key 'b'");
        assertTrue(removeFound, "Missing MAP_REMOVE delta for key 'c'");
    }

    @Test
    void compare_idObjectsIdenticalProduceNoDelta() {
        Person p1 = new Person(1L, "Alice", 30);
        Person p2 = new Person(1L, "Alice", 30);
        List<GraphComparator.Delta> deltas = GraphComparator.compare(p1, p2, personIdFetcher);
        assertTrue(deltas.isEmpty(), "Identical ID objects with identical fields should yield no deltas");
    }

    @Test
    void compare_nonIdObjectsDeepEqualsDifferenceProducesAssignField() {
        SimplePojo src = new SimplePojo(1, 2);
        // y differs
        SimplePojo tgt = new SimplePojo(1, 3);
        List<GraphComparator.Delta> deltas = GraphComparator.compare(src, tgt, null);
        assertEquals(1, deltas.size(), "Deep inequality should generate a single OBJECT_ASSIGN_FIELD delta");
        assertEquals(OBJECT_ASSIGN_FIELD, cmd(deltas.get(0)), "Expected OBJECT_ASSIGN_FIELD command");
    }

    @Test
    void compare_cyclicGraphsIdenticalProduceNoDeltaAndTerminate() {
        CyclicNode src = CyclicNode.createCyclicGraph();
        CyclicNode tgt = CyclicNode.createCyclicGraph();
        // Use an ID fetcher that returns null for CyclicNode (they are not ID‑enabled)
        List<GraphComparator.Delta> deltas = GraphComparator.compare(src, tgt, null);
        assertTrue(deltas.isEmpty(), "Identical cyclic graphs should yield no deltas and not loop forever");
    }

    @Test
    void compare_idFetcherReturnsNull_throwsNullPointerException() {
        Person src = new Person(1L, "Alice", 30);
        Person tgt = new Person(1L, "Alice", 31);
        // The fetcher returns null for both objects, leading to srcId.equals(targetId) NPE
        assertThrows(NullPointerException.class, () -> GraphComparator.compare(src, tgt, nullReturningIdFetcher), "When the ID fetcher returns null, a NullPointerException should be thrown");
    }

    @Test
    void compare_nullIdFetcherWithIdObjects_throwsNullPointerException() {
        Person src = new Person(2L, "Bob", 25);
        Person tgt = new Person(2L, "Bob", 25);
        assertThrows(NullPointerException.class, () -> GraphComparator.compare(src, tgt, null), "Passing a null ID fetcher while comparing ID‑enabled objects should NPE");
    }

    @Test
    void compare_customCollectionThrowsRuntimeExceptionWithCorrectMessage() {
        PriorityQueue<Integer> src = new PriorityQueue<>(Arrays.asList(1, 2, 3));
        PriorityQueue<Integer> tgt = new PriorityQueue<>(Arrays.asList(1, 2, 3));
        RuntimeException ex = assertThrows(RuntimeException.class, () -> GraphComparator.compare(src, tgt, null), "PriorityQueue should trigger a RuntimeException");
        assertTrue(ex.getMessage().contains("Detected custom Collection that does not extend List or Set"), "Exception message should contain the expected diagnostic text");
    }
}
