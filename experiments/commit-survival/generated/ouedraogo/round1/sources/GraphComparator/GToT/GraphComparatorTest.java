package com.cedarsoftware.util;

import com.cedarsoftware.util.GraphComparator.Delta;
import com.cedarsoftware.util.GraphComparator.DeltaError;
import com.cedarsoftware.util.GraphComparator.DeltaProcessor;
import com.cedarsoftware.util.GraphComparator.Delta.Command;
import com.cedarsoftware.util.GraphComparator.ID;
import org.junit.Test;

import java.lang.reflect.Field;
import java.math.BigInteger;
import java.util.*;

import static org.junit.Assert.*;

public class GraphComparatorTest {

    /* -----------------------------------------------------------
     * Helper classes used throughout the test suite
     * ----------------------------------------------------------- */
    /** Simple bean with a variety of fields that GraphComparator can traverse. */
    public static class TestNode {
        public Long id;                         // unique identifier used by ID fetcher
        public int[] numbers;                   // primitive array
        public String[] strings;               // object array
        public List<Integer> list;              // list of primitives
        public Set<String> set;                 // set of primitives
        public Map<String, Integer> map;       // map of primitives
        public TestNode child;                  // nested node (to test deep traversal)

        public TestNode(Long id) {
            this.id = id;
        }
    }

    /** Simple ID fetcher that returns the Long id field of a TestNode. */
    private static final ID NODE_ID_FETCHER = new ID() {
        @Override
        public Object getId(Object objectToId) {
            if (objectToId instanceof TestNode) {
                return ((TestNode) objectToId).id;
            }
            throw new IllegalArgumentException("Unsupported object type for ID fetcher");
        }
    };

    /** Factory method to create a TestNode with fully populated collections. */
    private static TestNode createNode(Long id,
                                        int[] numbers,
                                        String[] strings,
                                        List<Integer> list,
                                        Set<String> set,
                                        Map<String, Integer> map,
                                        TestNode child) {
        TestNode n = new TestNode(id);
        n.numbers = numbers;
        n.strings = strings;
        n.list = list;
        n.set = set;
        n.map = map;
        n.child = child;
        return n;
    }

    /* -----------------------------------------------------------
     * 1. Tests for Delta (equals, hashCode, toString)
     * ----------------------------------------------------------- */
    @Test
    public void testDeltaEqualsAndHashCode() {
        Delta d1 = new Delta(1L, "field", "ptr", "src", "tgt", null);
        Delta d2 = new Delta(2L, "other", "ptr", "src2", "tgt2", null); // same srcPtr -> equal
        Delta d3 = new Delta(3L, "field", "differentPtr", "src", "tgt", null);

        assertEquals(d1, d2);
        assertEquals(d1.hashCode(), d2.hashCode());

        assertNotEquals(d1, d3);
        assertNotEquals(d1.hashCode(), d3.hashCode());
    }

    @Test
    public void testDeltaToStringContainsAllFields() {
        Delta d = new Delta(42L, "myField", "myPtr", "srcVal", "tgtVal", "opt");
        d.setCmd(Command.OBJECT_ASSIGN_FIELD);
        String s = d.toString();
        assertTrue(s.contains("id=42"));
        assertTrue(s.contains("fieldName='myField'"));
        assertTrue(s.contains("srcPtr=myPtr"));
        assertTrue(s.contains("srcValue=srcVal"));
        assertTrue(s.contains("targetValue=tgtVal"));
        assertTrue(s.contains("optionalKey=opt"));
        assertTrue(s.contains("cmd='OBJECT_ASSIGN_FIELD'"));
    }

    /* -----------------------------------------------------------
     * 2. Tests for Delta.Command enum
     * ----------------------------------------------------------- */
    @Test
    public void testCommandFromNameValid() {
        for (Command cmd : Command.values()) {
            Command from = Command.fromName(cmd.getName());
            assertEquals(cmd, from);
        }
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCommandFromNameNull() {
        Command.fromName(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCommandFromNameEmpty() {
        Command.fromName("   ");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCommandFromNameUnknown() {
        Command.fromName("nonexistent");
    }

    /* -----------------------------------------------------------
     * 3. Tests for DeltaError
     * ----------------------------------------------------------- */
    @Test
    public void testDeltaErrorGetErrorAndToString() {
        Delta base = new Delta(5L, "field", "ptr", "src", "tgt", null);
        DeltaError err = new DeltaError("boom!", base);
        assertEquals("boom!", err.getError());
        String s = err.toString();
        assertTrue(s.contains("boom!"));
        assertTrue(s.contains("Delta {"));
    }

    /* -----------------------------------------------------------
     * 4. Basic compare tests (primitives, same reference, nulls)
     * ----------------------------------------------------------- */
    @Test
    public void testComparePrimitiveEquality() {
        List<Delta> deltas = GraphComparator.compare(10, 10, NODE_ID_FETCHER);
        assertTrue(deltas.isEmpty());
    }

    @Test
    public void testComparePrimitiveDifference() {
        List<Delta> deltas = GraphComparator.compare(1, 2, NODE_ID_FETCHER);
        assertEquals(1, deltas.size());
        Delta d = deltas.get(0);
        assertEquals(Command.OBJECT_ASSIGN_FIELD, d.getCmd());
        assertEquals(1, d.getSourceValue());
        assertEquals(2, d.getTargetValue());
    }

    @Test
    public void testCompareSameInstance() {
        String s = "same";
        List<Delta> deltas = GraphComparator.compare(s, s, NODE_ID_FETCHER);
        assertTrue(deltas.isEmpty());
    }

    @Test
    public void testCompareNullVsNonNull() {
        List<Delta> deltas = GraphComparator.compare(null, "foo", NODE_ID_FETCHER);
        assertEquals(1, deltas.size());
        assertEquals(Command.OBJECT_ASSIGN_FIELD, deltas.get(0).getCmd());
    }

    /* -----------------------------------------------------------
     * 5. Array comparison tests
     * ----------------------------------------------------------- */
    @Test
    public void testCompareArrayResize() {
        int[] src = {1, 2};
        int[] tgt = {1, 2, 3};
        List<Delta> deltas = GraphComparator.compare(src, tgt, NODE_ID_FETCHER);
        assertEquals(1, deltas.size());
        Delta d = deltas.get(0);
        assertEquals(Command.ARRAY_RESIZE, d.getCmd());
        assertEquals(3, d.getOptionalKey());
    }

    @Test
    public void testCompareArraySetElement() {
        int[] src = {1, 2, 3};
        int[] tgt = {1, 9, 3};
        List<Delta> deltas = GraphComparator.compare(src, tgt, NODE_ID_FETCHER);
        assertEquals(1, deltas.size());
        Delta d = deltas.get(0);
        assertEquals(Command.ARRAY_SET_ELEMENT, d.getCmd());
        assertEquals(1, d.getOptionalKey()); // index
        assertEquals(2, d.getSourceValue());
        assertEquals(9, d.getTargetValue());
    }

    @Test
    public void testCompareObjectArrayWithIdObjects() {
        TestNode child1 = new TestNode(100L);
        TestNode child2 = new TestNode(101L);
        TestNode src = createNode(1L, null, new String[]{null, child1.id.toString()}, null, null, null, null);
        TestNode tgt = createNode(1L, null, new String[]{null, child2.id.toString()}, null, null, null, null);
        // The strings are not ID objects; we just verify that a SET_ELEMENT delta is generated
        List<Delta> deltas = GraphComparator.compare(src, tgt, NODE_ID_FETCHER);
        // Two deltas: one for array resize (same length) -> none, one for element change
        assertEquals(1, deltas.size());
        assertEquals(Command.ARRAY_SET_ELEMENT, deltas.get(0).getCmd());
    }

    /* -----------------------------------------------------------
     * 6. Set comparison tests
     * ----------------------------------------------------------- */
    @Test
    public void testCompareSetAddAndRemove() {
        Set<String> src = new HashSet<>(Arrays.asList("a", "b"));
        Set<String> tgt = new HashSet<>(Arrays.asList("b", "c"));
        List<Delta> deltas = GraphComparator.compare(src, tgt, NODE_ID_FETCHER);
        // Expect one REMOVE (a) and one ADD (c)
        assertEquals(2, deltas.size());
        boolean hasAdd = false, hasRemove = false;
        for (Delta d : deltas) {
            if (d.getCmd() == Command.SET_ADD) {
                hasAdd = true;
                assertEquals("c", d.getTargetValue());
            } else if (d.getCmd() == Command.SET_REMOVE) {
                hasRemove = true;
                assertEquals("a", d.getSourceValue());
            }
        }
        assertTrue(hasAdd && hasRemove);
    }

    /* -----------------------------------------------------------
     * 7. Map comparison tests
     * ----------------------------------------------------------- */
    @Test
    public void testCompareMapPutAndRemove() {
        Map<String, Integer> src = new HashMap<>();
        src.put("x", 1);
        src.put("y", 2);
        Map<String, Integer> tgt = new HashMap<>();
        tgt.put("y", 2);                // same
        tgt.put("z", 3);                // new
        tgt.put("x", 9);                // changed value

        List<Delta> deltas = GraphComparator.compare(src, tgt, NODE_ID_FETCHER);
        // Expect MAP_REMOVE for "x"? Actually x exists in both but value changed -> MAP_PUT
        // Expect MAP_PUT for x (new value) and for z (new key)
        // Expect no REMOVE because both keys exist (x,y) and target has same y.
        assertEquals(2, deltas.size());
        Set<Command> cmds = new HashSet<>();
        for (Delta d : deltas) {
            cmds.add(d.getCmd());
            if (d.getCmd() == Command.MAP_PUT) {
                assertTrue(d.getOptionalKey().equals("x") || d.getOptionalKey().equals("z"));
            }
        }
        assertTrue(cmds.contains(Command.MAP_PUT));
    }

    /* -----------------------------------------------------------
     * 8. List comparison tests
     * ----------------------------------------------------------- */
    @Test
    public void testCompareListResizeAndSetElement() {
        List<Integer> src = new ArrayList<>(Arrays.asList(1, 2));
        List<Integer> tgt = new ArrayList<>(Arrays.asList(1, 9, 3));
        List<Delta> deltas = GraphComparator.compare(src, tgt, NODE_ID_FETCHER);
        // Expect LIST_RESIZE (to 3) and LIST_SET_ELEMENT for index 1
        assertEquals(2, deltas.size());
        boolean resizeSeen = false, setSeen = false;
        for (Delta d : deltas) {
            if (d.getCmd() == Command.LIST_RESIZE) {
                resizeSeen = true;
                assertEquals(3, d.getOptionalKey());
            } else if (d.getCmd() == Command.LIST_SET_ELEMENT) {
                setSeen = true;
                assertEquals(1, d.getOptionalKey());
                assertEquals(Integer.valueOf(2), d.getSourceValue());
                assertEquals(Integer.valueOf(9), d.getTargetValue());
            }
        }
        assertTrue(resizeSeen && setSeen);
    }

    /* -----------------------------------------------------------
     * 9. Orphan detection test
     * ----------------------------------------------------------- */
    @Test
    public void testOrphanDetection() {
        TestNode srcChild = new TestNode(2L);
        TestNode src = createNode(1L, null, null, null, null, null, srcChild);
        TestNode tgt = createNode(1L, null, null, null, null, null, null); // child missing

        List<Delta> deltas = GraphComparator.compare(src, tgt, NODE_ID_FETCHER);
        // Should contain an OBJECT_ORPHAN delta for id 2
        boolean orphanFound = false;
        for (Delta d : deltas) {
            if (d.getCmd() == Command.OBJECT_ORPHAN && d.getId().equals(2L)) {
                orphanFound = true;
                break;
            }
        }
        assertTrue("Orphan delta not found", orphanFound);
    }

    /* -----------------------------------------------------------
     * 10. getJavaDeltaProcessor sanity test
     * ----------------------------------------------------------- */
    @Test
    public void testGetJavaDeltaProcessorNotNull() {
        DeltaProcessor proc = GraphComparator.getJavaDeltaProcessor();
        assertNotNull(proc);
    }

    /* -----------------------------------------------------------
     * 11. applyDelta success path (array resize & set)
     * ----------------------------------------------------------- */
    @Test
    public void testApplyDeltaArrayResizeAndSet() throws Exception {
        // Source node with numbers = [1,2]
        TestNode src = createNode(1L, new int[]{1, 2}, null, null, null, null, null);
        // Target node with numbers = [1,9,3]
        TestNode tgt = createNode(1L, new int[]{1, 9, 3}, null, null, null, null, null);

        List<Delta> deltas = GraphComparator.compare(src, tgt, NODE_ID_FETCHER);
        // Should contain ARRAY_RESIZE (to 3) and ARRAY_SET_ELEMENT (index 1)
        assertEquals(2, deltas.size());

        // Apply the deltas
        List<DeltaError> errors = GraphComparator.applyDelta(src, deltas,
                NODE_ID_FETCHER, GraphComparator.getJavaDeltaProcessor());

        assertTrue(errors.isEmpty());
        assertArrayEquals(new int[]{1, 9, 3}, src.numbers);
    }

    /* -----------------------------------------------------------
     * 12. applyDelta error handling – missing source object
     * ----------------------------------------------------------- */
    @Test
    public void testApplyDeltaMissingSourceObject() {
        // Create a delta that refers to a non‑existent node id 999
        Delta bogus = new Delta(999L, "numbers", "ptr", null, new int[]{1}, null);
        bogus.setCmd(Command.ARRAY_RESIZE);

        List<DeltaError> errors = GraphComparator.applyDelta(new TestNode(1L),
                Collections.singletonList(bogus), NODE_ID_FETCHER,
                GraphComparator.getJavaDeltaProcessor());

        assertEquals(1, errors.size());
        assertTrue(errors.get(0).getError().contains("source object not found"));
    }

    /* -----------------------------------------------------------
     * 13. applyDelta error handling – unknown field name
     * ----------------------------------------------------------- */
    @Test
    public void testApplyDeltaUnknownField() {
        TestNode src = new TestNode(1L);
        // Delta refers to a field that does NOT exist on TestNode
        Delta badField = new Delta(1L, "nonExistentField", "ptr", null, "value", null);
        badField.setCmd(Command.OBJECT_ASSIGN_FIELD);

        List<DeltaError> errors = GraphComparator.applyDelta(src,
                Collections.singletonList(badField), NODE_ID_FETCHER,
                GraphComparator.getJavaDeltaProcessor());

        assertEquals(1, errors.size());
        assertTrue(errors.get(0).getError().contains("field name missing"));
    }

    /* -----------------------------------------------------------
     * 14. applyDelta failFast behavior
     * ----------------------------------------------------------- */
    @Test
    public void testApplyDeltaFailFastStopsAfterFirstError() {
        TestNode src = new TestNode(1L);
        // First delta: unknown field (error)
        Delta err1 = new Delta(1L, "noField", "ptr1", null, "v1", null);
        err1.setCmd(Command.OBJECT_ASSIGN_FIELD);
        // Second delta: also unknown (would be another error)
        Delta err2 = new Delta(1L, "alsoMissing", "ptr2", null, "v2", null);
        err2.setCmd(Command.OBJECT_ASSIGN_FIELD);

        List<DeltaError> errors = GraphComparator.applyDelta(src,
                Arrays.asList(err1, err2), NODE_ID_FETCHER,
                GraphComparator.getJavaDeltaProcessor(), true); // failFast = true

        // Only the first error should be reported
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).getError().contains("field name missing"));
    }

    /* -----------------------------------------------------------
     * 15. Helper tests for internal static methods via reflection
     * ----------------------------------------------------------- */
    @Test
    public void testHelperGetResizeValueValid() throws Exception {
        // Use reflection to invoke private static method Helper.getResizeValue
        java.lang.reflect.Method m = DeltaProcessor.Helper.class.getDeclaredMethod("getResizeValue", Delta.class);
        m.setAccessible(true);
        Delta d = new Delta(1L, "field", "ptr", null, null, 5);
        d.setCmd(Command.ARRAY_RESIZE);
        Object result = m.invoke(null, d);
        assertEquals(5, result);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testHelperGetResizeValueInvalid() throws Exception {
        java.lang.reflect.Method m = DeltaProcessor.Helper.class.getDeclaredMethod("getResizeValue", Delta.class);
        m.setAccessible(true);
        Delta d = new Delta(1L, "field", "ptr", null, null, -1);
        d.setCmd(Command.ARRAY_RESIZE);
        m.invoke(null, d);
    }

}
