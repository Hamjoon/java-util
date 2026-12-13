package com.cedarsoftware.util;

import org.junit.Test;
import java.lang.reflect.Field;
import java.util.*;

import static com.cedarsoftware.util.GraphComparator.Delta.Command.*;
import static org.junit.Assert.*;

public class GraphComparatorTest {

    /* -------------------------------------------------
     *  Helper classes used in the tests
     * ------------------------------------------------- */

    /** Simple POJO that will be used as an “ID‑object”. */
    public static class Node {
        public Long id;
        public String name;

        public Node(Long id, String name) {
            this.id = id;
            this.name = name;
        }
    }

    /** Bean that contains fields of every collection/array type – used for applyDelta tests. */
    public static class TestBean {
        public int[] numbers = new int[]{1, 2};
        public List<String> list = new ArrayList<>(Collections.singletonList("a"));
        public Set<Integer> set = new HashSet<>(Collections.singleton(10));
        public Map<String, Integer> map = new HashMap<>();
        public String value = "old";
    }

    /** Simple ID implementation that returns the `id` field of a Node, or the System.identityHashCode for any other object. */
    private static final GraphComparator.ID SIMPLE_ID = new GraphComparator.ID() {
        @Override
        public Object getId(Object objectToId) {
            if (objectToId instanceof Node) {
                return ((Node) objectToId).id;
            }
            // fallback – treat the object itself as its identity
            return System.identityHashCode(objectToId);
        }
    };

    /* -------------------------------------------------
     *  1.  Public methods of GraphComparator
     * ------------------------------------------------- */
    //   List<Delta> compare(Object source, Object target, ID idFetcher)
    //   List<DeltaError> applyDelta(Object source, List<Delta> commands, ID idFetcher,
    //                              DeltaProcessor deltaProcessor, boolean... failFast)
    //   DeltaProcessor getJavaDeltaProcessor()
    //   Command fromName(String name)   (static enum method)

    /* -------------------------------------------------
     *  2.  Basic functionality tests
     * ------------------------------------------------- */

    @Test
    public void testCompare_PrimitiveFieldChange() {
        Node src = new Node(1L, "Alice");
        Node tgt = new Node(1L, "Bob");               // name differs

        List<GraphComparator.Delta> deltas = GraphComparator.compare(src, tgt, SIMPLE_ID);
        assertEquals(1, deltas.size());

        GraphComparator.Delta d = deltas.get(0);
        assertEquals(OBJECT_ASSIGN_FIELD, d.getCmd());
        assertEquals("name", d.getFieldName());
        assertEquals("Alice", d.getSourceValue());
        assertEquals("Bob", d.getTargetValue());
    }

    @Test
    public void testCompare_ArrayResizeAndSetElement() {
        int[] src = new int[]{1, 2};
        int[] tgt = new int[]{1, 2, 3};

        List<GraphComparator.Delta> deltas = GraphComparator.compare(src, tgt, SIMPLE_ID);
        // Expect one resize and one set‑element delta
        assertEquals(2, deltas.size());

        boolean resizeSeen = false, setSeen = false;
        for (GraphComparator.Delta d : deltas) {
            if (d.getCmd() == ARRAY_RESIZE) {
                resizeSeen = true;
                assertEquals(3, d.getOptionalKey());   // new length
            } else if (d.getCmd() == ARRAY_SET_ELEMENT) {
                setSeen = true;
                assertEquals(2, d.getOptionalKey());   // index 2
                assertEquals(3, d.getTargetValue());
            }
        }
        assertTrue(resizeSeen);
        assertTrue(setSeen);
    }

    @Test
    public void testCompare_SetAddRemove() {
        Set<Integer> src = new HashSet<>(Arrays.asList(1, 2));
        Set<Integer> tgt = new HashSet<>(Arrays.asList(2, 3));

        List<GraphComparator.Delta> deltas = GraphComparator.compare(src, tgt, SIMPLE_ID);
        // Should have one REMOVE (1) and one ADD (3)
        assertEquals(2, deltas.size());

        Set<Integer> added = new HashSet<>();
        Set<Integer> removed = new HashSet<>();
        for (GraphComparator.Delta d : deltas) {
            if (d.getCmd() == SET_ADD) {
                added.add((Integer) d.getTargetValue());
            } else if (d.getCmd() == SET_REMOVE) {
                removed.add((Integer) d.getSourceValue());
            }
        }
        assertEquals(Collections.singleton(3), added);
        assertEquals(Collections.singleton(1), removed);
    }

    @Test
    public void testCompare_MapPutAndRemove() {
        Map<String, Integer> src = new HashMap<>();
        src.put("a", 1);
        src.put("c", 5);

        Map<String, Integer> tgt = new HashMap<>();
        tgt.put("a", 2);          // value change
        tgt.put("b", 3);          // new key
        // "c" disappears -> remove

        List<GraphComparator.Delta> deltas = GraphComparator.compare(src, tgt, SIMPLE_ID);
        // Expect: MAP_REMOVE for "c", MAP_PUT for "a" (value change), MAP_PUT for "b"
        assertEquals(3, deltas.size());

        boolean removeC = false, putA = false, putB = false;
        for (GraphComparator.Delta d : deltas) {
            if (d.getCmd() == MAP_REMOVE && "c".equals(d.getOptionalKey())) {
                removeC = true;
            } else if (d.getCmd() == MAP_PUT && "a".equals(d.getOptionalKey())) {
                putA = true;
                assertEquals(2, d.getTargetValue());
            } else if (d.getCmd() == MAP_PUT && "b".equals(d.getOptionalKey())) {
                putB = true;
                assertEquals(3, d.getTargetValue());
            }
        }
        assertTrue(removeC);
        assertTrue(putA);
        assertTrue(putB);
    }

    @Test
    public void testCompare_ListResizeAndSetElement() {
        List<String> src = new ArrayList<>(Collections.singletonList("x"));
        List<String> tgt = new ArrayList<>(Arrays.asList("x", "y"));

        List<GraphComparator.Delta> deltas = GraphComparator.compare(src, tgt, SIMPLE_ID);
        // Expect LIST_RESIZE + LIST_SET_ELEMENT for index 1
        assertEquals(2, deltas.size());

        boolean resize = false, set = false;
        for (GraphComparator.Delta d : deltas) {
            if (d.getCmd() == LIST_RESIZE) {
                resize = true;
                assertEquals(2, d.getOptionalKey());
            } else if (d.getCmd() == LIST_SET_ELEMENT) {
                set = true;
                assertEquals(1, d.getOptionalKey());
                assertEquals("y", d.getTargetValue());
            }
        }
        assertTrue(resize);
        assertTrue(set);
    }

    @Test
    public void testCompare_OrphanDetection() {
        Node src1 = new Node(1L, "A");
        Node src2 = new Node(2L, "B");
        Node tgt1 = new Node(1L, "A"); // only node 1 survives

        List<GraphComparator.Delta> deltas = GraphComparator.compare(src1, tgt1, SIMPLE_ID);
        // No delta for unchanged node 1
        // After comparison we should get an orphan delta for node 2
        boolean orphanFound = false;
        for (GraphComparator.Delta d : deltas) {
            if (d.getCmd() == OBJECT_ORPHAN && d.getId().equals(2L)) {
                orphanFound = true;
                break;
            }
        }
        assertTrue("Orphan delta for node with id 2 should be present", orphanFound);
    }

    /* -------------------------------------------------
     *  3.  Edge‑case tests for Command.fromName()
     * ------------------------------------------------- */

    @Test(expected = IllegalArgumentException.class)
    public void testCommandFromName_Null() {
        GraphComparator.Delta.Command.fromName(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCommandFromName_Empty() {
        GraphComparator.Delta.Command.fromName("   ");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCommandFromName_Unknown() {
        GraphComparator.Delta.Command.fromName("non‑existent");
    }

    @Test
    public void testCommandFromName_ValidLowerCase() {
        GraphComparator.Delta.Command cmd = GraphComparator.Delta.Command.fromName("array.setelement");
        assertEquals(ARRAY_SET_ELEMENT, cmd);
    }

    /* -------------------------------------------------
     *  4.  Tests for applyDelta – error handling & failFast
     * ------------------------------------------------- */

    @Test
    public void testApplyDelta_FieldMissingProducesError() {
        TestBean bean = new TestBean();

        // Build a delta that refers to a non‑existent field "missing"
        GraphComparator.Delta delta = new GraphComparator.Delta(
                SIMPLE_ID.getId(bean),          // id
                "missing",                      // fieldName (does not exist)
                "dummyPtr",                     // srcPtr (irrelevant)
                bean.value,                     // source value
                "newValue",                     // target value
                null);
        delta.setCmd(OBJECT_ASSIGN_FIELD);

        List<GraphComparator.DeltaError> errors = GraphComparator.applyDelta(
                bean,
                Collections.singletonList(delta),
                SIMPLE_ID,
                GraphComparator.getJavaDeltaProcessor());

        assertEquals(1, errors.size());
        GraphComparator.DeltaError err = errors.get(0);
        assertTrue(err.getError().contains("field name missing"));
    }

    @Test
    public void testApplyDelta_ArraySetElement_IndexOutOfBounds() throws NoSuchFieldException {
        TestBean bean = new TestBean(); // numbers = [1,2]

        // Build a delta that tries to set index 5 (out of bounds)
        GraphComparator.Delta delta = new GraphComparator.Delta(
                SIMPLE_ID.getId(bean),
                "numbers",
                "numbers[5]",
                bean.numbers[0],
                99,
                5); // optionalKey = index
        delta.setCmd(ARRAY_SET_ELEMENT);

        List<GraphComparator.DeltaError> errors = GraphComparator.applyDelta(
                bean,
                Collections.singletonList(delta),
                SIMPLE_ID,
                GraphComparator.getJavaDeltaProcessor());

        assertEquals(1, errors.size());
        GraphComparator.DeltaError err = errors.get(0);
        assertTrue(err.getError().contains("index out of bounds"));
    }

    @Test
    public void testApplyDelta_FailFastStopsAfterFirstError() throws NoSuchFieldException {
        TestBean bean = new TestBean();

        // First delta: bad field name (will cause error)
        GraphComparator.Delta badDelta = new GraphComparator.Delta(
                SIMPLE_ID.getId(bean),
                "nonexistent",
                "ptr1",
                null,
                null,
                null);
        badDelta.setCmd(OBJECT_ASSIGN_FIELD);

        // Second delta: valid change (should be ignored because failFast is true)
        GraphComparator.Delta goodDelta = new GraphComparator.Delta(
                SIMPLE_ID.getId(bean),
                "value",
                "value",
                bean.value,
                "new",
                null);
        goodDelta.setCmd(OBJECT_ASSIGN_FIELD);

        List<GraphComparator.DeltaError> errors = GraphComparator.applyDelta(
                bean,
                Arrays.asList(badDelta, goodDelta),
                SIMPLE_ID,
                GraphComparator.getJavaDeltaProcessor(),
                true); // failFast = true

        // Only the first error should be reported
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).getError().contains("field name missing"));
        // Verify that the good delta was NOT applied
        assertEquals("old", bean.value);
    }

    @Test
    public void testApplyDelta_SuccessfulObjectAssignField() {
        TestBean bean = new TestBean();

        GraphComparator.Delta delta = new GraphComparator.Delta(
                SIMPLE_ID.getId(bean),
                "value",
                "value",
                bean.value,
                "updated",
                null);
        delta.setCmd(OBJECT_ASSIGN_FIELD);

        List<GraphComparator.DeltaError> errors = GraphComparator.applyDelta(
                bean,
                Collections.singletonList(delta),
                SIMPLE_ID,
                GraphComparator.getJavaDeltaProcessor());

        assertTrue(errors.isEmpty());
        assertEquals("updated", bean.value);
    }

    /* -------------------------------------------------
     *  5.  Direct tests of Delta equals / hashCode
     * ------------------------------------------------- */

    @Test
    public void testDeltaEqualsAndHashCode() {
        GraphComparator.Delta d1 = new GraphComparator.Delta(1L, "f", "ptr", null, null, null);
        GraphComparator.Delta d2 = new GraphComparator.Delta(2L, "g", "ptr", null, null, null);
        GraphComparator.Delta d3 = new GraphComparator.Delta(3L, "h", "different", null, null, null);

        assertEquals(d1, d2);               // same srcPtr => equal
        assertEquals(d1.hashCode(), d2.hashCode());
        assertNotEquals(d1, d3);
    }
}
