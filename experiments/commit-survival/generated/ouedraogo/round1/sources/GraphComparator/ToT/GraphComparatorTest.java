package com.cedarsoftware.util;

import org.junit.Test;
import java.lang.reflect.Field;
import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class GraphComparatorTest {

    /** Simple bean used for ID‑based graph comparison. */
    public static class SimpleNode {
        public Integer id;                     // ID field used by the ID fetcher
        public String name;                    // primitive‑like field
        public int[] intArray;                 // primitive array
        public SimpleNode[] objArray;           // object array
        public List<SimpleNode> list = new ArrayList<>();
        public Set<SimpleNode> set = new HashSet<>();
        public Map<String, SimpleNode> map = new HashMap<>();

        public SimpleNode(Integer id) { this.id = id; }
        public SimpleNode(Integer id, String name) { this.id = id; this.name = name; }
    }

    /** ID implementation that returns the {@code id} field of a {@link SimpleNode}. */
    private static final GraphComparator.ID ID_FETCHER = o -> ((SimpleNode) o).id;

    /* ---------------------------------------------------------------------- */
    /*  Tests for the public API (compare, applyDelta, getJavaDeltaProcessor)  */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testComparePrimitiveFieldChange() {
        SimpleNode src = new SimpleNode(1, "A");
        SimpleNode tgt = new SimpleNode(1, "B");   // name differs

        List<GraphComparator.Delta> deltas = GraphComparator.compare(src, tgt, ID_FETCHER);
        assertThat(deltas, hasSize(1));

        GraphComparator.Delta d = deltas.get(0);
        assertEquals(GraphComparator.Delta.Command.OBJECT_ASSIGN_FIELD, d.getCmd());
        assertEquals("name", d.getFieldName());
        assertEquals("A", d.getSourceValue());
        assertEquals("B", d.getTargetValue());
    }

    @Test
    public void testCompareArrayResizeAndSetElement() {
        SimpleNode src = new SimpleNode(1);
        src.intArray = new int[]{1, 2};

        SimpleNode tgt = new SimpleNode(1);
        tgt.intArray = new int[]{1, 2, 3};

        List<GraphComparator.Delta> deltas = GraphComparator.compare(src, tgt, ID_FETCHER);
        // Expect one resize and one set‑element delta
        assertThat(deltas, hasSize(2));

        GraphComparator.Delta resize = deltas.stream()
                .filter(d -> d.getCmd() == GraphComparator.Delta.Command.ARRAY_RESIZE)
                .findFirst().orElse(null);
        GraphComparator.Delta set = deltas.stream()
                .filter(d -> d.getCmd() == GraphComparator.Delta.Command.ARRAY_SET_ELEMENT)
                .findFirst().orElse(null);

        assertNotNull(resize);
        assertEquals(3, resize.getOptionalKey());

        assertNotNull(set);
        assertEquals(2, set.getOptionalKey());          // index where new value appears
        assertEquals(null, set.getSourceValue());      // source had no element at index 2
        assertEquals(3, set.getTargetValue());
    }

    @Test
    public void testCompareSetAddAndRemove() {
        SimpleNode n1 = new SimpleNode(1);
        SimpleNode n2 = new SimpleNode(2);
        SimpleNode n3 = new SimpleNode(3);

        SimpleNode src = new SimpleNode(10);
        src.set.add(n1);
        src.set.add(n2);

        SimpleNode tgt = new SimpleNode(10);
        tgt.set.add(n2);
        tgt.set.add(n3);

        List<GraphComparator.Delta> deltas = GraphComparator.compare(src, tgt, ID_FETCHER);
        // One remove (n1) and one add (n3)
        assertThat(deltas, hasSize(2));

        GraphComparator.Delta remove = deltas.stream()
                .filter(d -> d.getCmd() == GraphComparator.Delta.Command.SET_REMOVE)
                .findFirst().orElse(null);
        GraphComparator.Delta add = deltas.stream()
                .filter(d -> d.getCmd() == GraphComparator.Delta.Command.SET_ADD)
                .findFirst().orElse(null);

        assertNotNull(remove);
        assertEquals(n1, remove.getSourceValue());

        assertNotNull(add);
        assertEquals(n3, add.getTargetValue());
    }

    @Test
    public void testCompareMapPutAndRemove() {
        SimpleNode n1 = new SimpleNode(1);
        SimpleNode n2 = new SimpleNode(2);
        SimpleNode n3 = new SimpleNode(3);

        SimpleNode src = new SimpleNode(100);
        src.map.put("a", n1);
        src.map.put("b", n2);

        SimpleNode tgt = new SimpleNode(100);
        tgt.map.put("b", n2);               // unchanged
        tgt.map.put("c", n3);               // new entry

        List<GraphComparator.Delta> deltas = GraphComparator.compare(src, tgt, ID_FETCHER);
        // One remove (key "a") and one put (key "c")
        assertThat(deltas, hasSize(2));

        GraphComparator.Delta remove = deltas.stream()
                .filter(d -> d.getCmd() == GraphComparator.Delta.Command.MAP_REMOVE)
                .findFirst().orElse(null);
        GraphComparator.Delta put = deltas.stream()
                .filter(d -> d.getCmd() == GraphComparator.Delta.Command.MAP_PUT)
                .findFirst().orElse(null);

        assertNotNull(remove);
        assertEquals("a", remove.getOptionalKey());

        assertNotNull(put);
        assertEquals("c", put.getOptionalKey());
        assertEquals(n3, put.getTargetValue());
    }

    @Test
    public void testCompareListResizeAndSetElement() {
        SimpleNode src = new SimpleNode(1);
        src.list.add(new SimpleNode(10));
        src.list.add(new SimpleNode(20));

        SimpleNode tgt = new SimpleNode(1);
        tgt.list.add(new SimpleNode(10));          // unchanged
        tgt.list.add(new SimpleNode(30));          // changed element
        tgt.list.add(new SimpleNode(40));          // new element

        List<GraphComparator.Delta> deltas = GraphComparator.compare(src, tgt, ID_FETCHER);
        // Expect a resize delta and two set‑element deltas (index 1 change, index 2 new)
        assertThat(deltas, hasSize(3));

        GraphComparator.Delta resize = deltas.stream()
                .filter(d -> d.getCmd() == GraphComparator.Delta.Command.LIST_RESIZE)
                .findFirst().orElse(null);
        assertNotNull(resize);
        assertEquals(3, resize.getOptionalKey());

        GraphComparator.Delta set1 = deltas.stream()
                .filter(d -> d.getCmd() == GraphComparator.Delta.Command.LIST_SET_ELEMENT && (int) d.getOptionalKey() == 1)
                .findFirst().orElse(null);
        GraphComparator.Delta set2 = deltas.stream()
                .filter(d -> d.getCmd() == GraphComparator.Delta.Command.LIST_SET_ELEMENT && (int) d.getOptionalKey() == 2)
                .findFirst().orElse(null);

        assertNotNull(set1);
        assertEquals(20, ((SimpleNode) set1.getSourceValue()).id.intValue());
        assertEquals(30, ((SimpleNode) set1.getTargetValue()).id.intValue());

        assertNotNull(set2);
        assertNull(set2.getSourceValue());
        assertEquals(40, ((SimpleNode) set2.getTargetValue()).id.intValue());
    }

    @Test
    public void testOrphanDetection() {
        SimpleNode src = new SimpleNode(1);
        SimpleNode orphan = new SimpleNode(2);
        src.set.add(orphan);               // source contains two nodes

        SimpleNode tgt = new SimpleNode(1); // target only contains the root node

        List<GraphComparator.Delta> deltas = GraphComparator.compare(src, tgt, ID_FETCHER);
        // There should be a delta for the orphaned node (id = 2)
        boolean hasOrphan = deltas.stream()
                .anyMatch(d -> d.getCmd() == GraphComparator.Delta.Command.OBJECT_ORPHAN && d.getId().equals(2));
        assertTrue(hasOrphan);
    }

    @Test
    public void testApplyDeltaSuccess() {
        // Build a source object with a mutable list
        SimpleNode src = new SimpleNode(1);
        src.list.add(new SimpleNode(10));
        src.list.add(new SimpleNode(20));

        // Build deltas that will (1) resize to 3, (2) set element at index 2
        GraphComparator.Delta resize = new GraphComparator.Delta(1L, "list", "list", null, null, 3);
        resize.setCmd(GraphComparator.Delta.Command.LIST_RESIZE);

        SimpleNode newNode = new SimpleNode(30);
        GraphComparator.Delta set = new GraphComparator.Delta(1L, "list", "list{2}", null, newNode, 2);
        set.setCmd(GraphComparator.Delta.Command.LIST_SET_ELEMENT);

        List<GraphComparator.Delta> commands = Arrays.asList(resize, set);

        List<GraphComparator.DeltaError> errors = GraphComparator.applyDelta(src, commands, ID_FETCHER,
                GraphComparator.getJavaDeltaProcessor());

        assertTrue(errors.isEmpty());
        assertEquals(3, src.list.size());
        assertEquals(30, src.list.get(2).id.intValue());
    }

    @Test
    public void testApplyDeltaMissingObjectProducesError() {
        SimpleNode src = new SimpleNode(1);
        // Delta refers to a non‑existent object id = 99
        GraphComparator.Delta bogus = new GraphComparator.Delta(99L, "name", "name", null, "X", null);
        bogus.setCmd(GraphComparator.Delta.Command.OBJECT_ASSIGN_FIELD);

        List<GraphComparator.DeltaError> errors = GraphComparator.applyDelta(src,
                Collections.singletonList(bogus), ID_FETCHER, GraphComparator.getJavaDeltaProcessor());

        assertThat(errors, hasSize(1));
        GraphComparator.DeltaError err = errors.get(0);
        assertThat(err.getError(), containsString("source object not found"));
        assertEquals(bogus, err.getSourceValue()); // the original delta is stored inside the error
    }

    @Test
    public void testCommandFromNameValidAndInvalid() {
        assertEquals(GraphComparator.Delta.Command.ARRAY_SET_ELEMENT,
                GraphComparator.Delta.Command.fromName("array.setelement"));
        assertEquals(GraphComparator.Delta.Command.MAP_REMOVE,
                GraphComparator.Delta.Command.fromName("MAP.REMOVE"));

        try {
            GraphComparator.Delta.Command.fromName("non.existent");
            fail("Expected IllegalArgumentException for unknown command");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("Unknown Command enum"));
        }

        try {
            GraphComparator.Delta.Command.fromName(null);
            fail("Expected IllegalArgumentException for null name");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("Name is required"));
        }
    }

    @Test
    public void testDeltaEqualsAndHashCode() {
        GraphComparator.Delta d1 = new GraphComparator.Delta(1L, "field", "ptr", null, null, null);
        GraphComparator.Delta d2 = new GraphComparator.Delta(2L, "other", "ptr", null, null, null);
        GraphComparator.Delta d3 = new GraphComparator.Delta(3L, "field", "different", null, null, null);

        assertTrue(d1.equals(d2));               // same srcPtr -> equal
        assertEquals(d1.hashCode(), d2.hashCode());

        assertFalse(d1.equals(d3));
    }

    @Test
    public void testIsLogicalPrimitive() throws Exception {
        // Access the private method via reflection (allowed for testing)
        java.lang.reflect.Method m = GraphComparator.class.getDeclaredMethod("isLogicalPrimitive", Class.class);
        m.setAccessible(true);

        assertTrue((Boolean) m.invoke(null, int.class));
        assertTrue((Boolean) m.invoke(null, Integer.class));
        assertTrue((Boolean) m.invoke(null, String.class));
        assertTrue((Boolean) m.invoke(null, Date.class));
        assertTrue((Boolean) m.invoke(null, Calendar.class));
        assertTrue((Boolean) m.invoke(null, TimeZone.class));
        assertTrue((Boolean) m.invoke(null, Boolean.class));
        assertTrue((Boolean) m.invoke(null, Character.class));

        assertFalse((Boolean) m.invoke(null, SimpleNode.class));
        assertFalse((Boolean) m.invoke(null, List.class));
    }

    @Test
    public void testIsIdObject() throws Exception {
        java.lang.reflect.Method m = GraphComparator.class.getDeclaredMethod("isIdObject", Object.class, GraphComparator.ID.class);
        m.setAccessible(true);

        SimpleNode node = new SimpleNode(5);
        SimpleNode noId = new SimpleNode(null); // id field null, still considered ID object (fetcher returns null)

        assertTrue((Boolean) m.invoke(null, node, ID_FETCHER));
        assertTrue((Boolean) m.invoke(null, noId, ID_FETCHER));
        assertFalse((Boolean) m.invoke(null, "string", ID_FETCHER));
        assertFalse((Boolean) m.invoke(null, new int[]{1,2,3}, ID_FETCHER));
    }

    @Test
    public void testCompareWhenSourceAndTargetAreSameInstance() {
        SimpleNode src = new SimpleNode(1);
        src.name = "same";

        List<GraphComparator.Delta> deltas = GraphComparator.compare(src, src, ID_FETCHER);
        assertTrue(deltas.isEmpty());
    }

    @Test
    public void testCompareNullValues() {
        SimpleNode src = new SimpleNode(1);
        src.name = null;

        SimpleNode tgt = new SimpleNode(1);
        tgt.name = "now set";

        List<GraphComparator.Delta> deltas = GraphComparator.compare(src, tgt, ID_FETCHER);
        assertThat(deltas, hasSize(1));
        GraphComparator.Delta d = deltas.get(0);
        assertEquals(GraphComparator.Delta.Command.OBJECT_ASSIGN_FIELD, d.getCmd());
        assertNull(d.getSourceValue());
        assertEquals("now set", d.getTargetValue());
    }

    @Test
    public void testCompareDifferentConcreteCollectionTypes() {
        // List implementation differs but should be considered equal if contents match
        SimpleNode src = new SimpleNode(1);
        src.list = new ArrayList<>(Arrays.asList(new SimpleNode(10)));

        SimpleNode tgt = new SimpleNode(1);
        tgt.list = new LinkedList<>(Arrays.asList(new SimpleNode(10)));

        List<GraphComparator.Delta> deltas = GraphComparator.compare(src, tgt, ID_FETCHER);
        // No delta because contents are equal despite different concrete class
        assertTrue(deltas.isEmpty());
    }

    @Test
    public void testGetJavaDeltaProcessorIsNotNull() {
        GraphComparator.DeltaProcessor processor = GraphComparator.getJavaDeltaProcessor();
        assertNotNull(processor);
        // Verify that the processor is indeed the private inner class
        assertEquals("GraphComparator$JavaDeltaProcessor", processor.getClass().getName());
    }
}
