package com.cedarsoftware.util;

import org.junit.Test;
import org.junit.Before;

import java.lang.reflect.Field;
import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class GraphComparatorTest {

    /** Simple bean used for the tests – contains an id field and a variety of mutable fields. */
    public static class TestBean {
        public Long id;
        public String name;
        public int[] intArray;
        public String[] strArray;
        public List<String> list;
        public Set<String> set;
        public Map<String, Integer> map;

        public TestBean(Long id) {
            this.id = id;
        }
    }

    /** ID fetcher that simply returns the {@code id} field of a {@link TestBean}. */
    private static final GraphComparator.ID ID_FETCHER = new GraphComparator.ID() {
        @Override
        public Object getId(Object objectToId) {
            return ((TestBean) objectToId).id;
        }
    };

    private TestBean source;
    private TestBean target;

    @Before
    public void setUp() {
        source = new TestBean(1L);
        target = new TestBean(1L);
    }

    /** Helper to locate a delta with a given command in a collection. */
    private GraphComparator.Delta findDelta(Collection<GraphComparator.Delta> deltas,
                                           GraphComparator.Delta.Command cmd) {
        for (GraphComparator.Delta d : deltas) {
            if (d.getCmd() == cmd) {
                return d;
            }
        }
        return null;
    }

    @Test
    public void testLogicalPrimitiveDifferenceProducesObjectAssignField() {
        source.name = "Alice";
        target.name = "Bob";

        List<GraphComparator.Delta> deltas = GraphComparator.compare(source, target, ID_FETCHER);
        GraphComparator.Delta delta = findDelta(deltas, GraphComparator.Delta.Command.OBJECT_ASSIGN_FIELD);
        assertNotNull("Expected OBJECT_ASSIGN_FIELD delta for differing primitive field", delta);
        assertEquals("name", delta.getFieldName());
        assertEquals("Alice", delta.getSourceValue());
        assertEquals("Bob", delta.getTargetValue());
    }

    @Test
    public void testArrayResizeDeltaGenerated() {
        source.intArray = new int[]{1, 2};
        target.intArray = new int[]{1, 2, 3, 4};

        List<GraphComparator.Delta> deltas = GraphComparator.compare(source, target, ID_FETCHER);
        GraphComparator.Delta delta = findDelta(deltas, GraphComparator.Delta.Command.ARRAY_RESIZE);
        assertNotNull("Expected ARRAY_RESIZE delta when target array is larger", delta);
        assertEquals(4, delta.getOptionalKey()); // new length
    }

    @Test
    public void testArraySetElementDeltaGenerated() {
        source.intArray = new int[]{5, 6, 7};
        target.intArray = new int[]{5, 99, 7};

        List<GraphComparator.Delta> deltas = GraphComparator.compare(source, target, ID_FETCHER);
        GraphComparator.Delta delta = findDelta(deltas, GraphComparator.Delta.Command.ARRAY_SET_ELEMENT);
        assertNotNull("Expected ARRAY_SET_ELEMENT delta for differing element", delta);
        assertEquals("[1]", delta.getFieldName()); // fieldName is inherited from parent delta (null here)
        assertEquals(1, delta.getOptionalKey());   // index of element
        assertEquals(6, delta.getSourceValue());
        assertEquals(99, delta.getTargetValue());
    }

    @Test
    public void testSetAddAndRemoveDeltas() {
        source.set = new HashSet<>(Arrays.asList("a", "b"));
        target.set = new HashSet<>(Arrays.asList("b", "c"));

        List<GraphComparator.Delta> deltas = GraphComparator.compare(source, target, ID_FETCHER);
        GraphComparator.Delta removeDelta = findDelta(deltas, GraphComparator.Delta.Command.SET_REMOVE);
        GraphComparator.Delta addDelta = findDelta(deltas, GraphComparator.Delta.Command.SET_ADD);

        assertNotNull("Expected SET_REMOVE delta for element only in source", removeDelta);
        assertEquals("a", removeDelta.getSourceValue());

        assertNotNull("Expected SET_ADD delta for element only in target", addDelta);
        assertEquals("c", addDelta.getTargetValue());
    }

    @Test
    public void testMapPutAndRemoveDeltas() {
        source.map = new HashMap<>();
        source.map.put("k1", 1);
        source.map.put("k2", 2);

        target.map = new HashMap<>();
        target.map.put("k1", 10); // value change
        target.map.put("k3", 3);  // new entry

        List<GraphComparator.Delta> deltas = GraphComparator.compare(source, target, ID_FETCHER);

        // Expect a MAP_PUT for changed value of k1
        GraphComparator.Delta putDeltaK1 = null;
        // Expect a MAP_PUT for new key k3
        GraphComparator.Delta putDeltaK3 = null;
        // Expect a MAP_REMOVE for key k2 (absent in target)
        GraphComparator.Delta removeDeltaK2 = null;

        for (GraphComparator.Delta d : deltas) {
            if (d.getCmd() == GraphComparator.Delta.Command.MAP_PUT && "k1".equals(d.getOptionalKey())) {
                putDeltaK1 = d;
            }
            if (d.getCmd() == GraphComparator.Delta.Command.MAP_PUT && "k3".equals(d.getOptionalKey())) {
                putDeltaK3 = d;
            }
            if (d.getCmd() == GraphComparator.Delta.Command.MAP_REMOVE && "k2".equals(d.getOptionalKey())) {
                removeDeltaK2 = d;
            }
        }

        assertNotNull("Expected MAP_PUT delta for changed key k1", putDeltaK1);
        assertEquals(1, putDeltaK1.getSourceValue());
        assertEquals(10, putDeltaK1.getTargetValue());

        assertNotNull("Expected MAP_PUT delta for new key k3", putDeltaK3);
        assertNull(putDeltaK3.getSourceValue());
        assertEquals(3, putDeltaK3.getTargetValue());

        assertNotNull("Expected MAP_REMOVE delta for missing key k2", removeDeltaK2);
        assertEquals(2, removeDeltaK2.getSourceValue());
        assertNull(removeDeltaK2.getTargetValue());
    }

    @Test
    public void testListResizeAndSetElementDeltas() {
        source.list = new ArrayList<>(Arrays.asList("x", "y"));
        target.list = new ArrayList<>(Arrays.asList("x", "z", "w"));

        List<GraphComparator.Delta> deltas = GraphComparator.compare(source, target, ID_FETCHER);

        GraphComparator.Delta resizeDelta = findDelta(deltas, GraphComparator.Delta.Command.LIST_RESIZE);
        GraphComparator.Delta setDelta = findDelta(deltas, GraphComparator.Delta.Command.LIST_SET_ELEMENT);

        assertNotNull("Expected LIST_RESIZE delta when target list larger", resizeDelta);
        assertEquals(3, resizeDelta.getOptionalKey());

        assertNotNull("Expected LIST_SET_ELEMENT delta for changed element", setDelta);
        assertEquals(1, setDelta.getOptionalKey()); // index 1 changed from "y" to "z"
        assertEquals("y", setDelta.getSourceValue());
        assertEquals("z", setDelta.getTargetValue());
    }

    @Test
    public void testOrphanDetection() {
        // source has an extra bean (id 2) not present in target
        TestBean extra = new TestBean(2L);
        source = new TestBean(1L);
        target = new TestBean(1L);

        // Build graphs with Traverser (the library will walk the objects). Adding the extra bean as a field.
        source.extra = extra; // add a dynamic field via reflection later

        // Use reflection to add a field named "extra" to source at runtime – this is only for test purposes.
        // Since we cannot modify the class definition, we use a Map wrapper to simulate a graph containing the extra node.
        // The Traverser will still encounter the extra object because it is reachable from source via a field.
        // To make it reachable, we store it in a dedicated field inside source using a Map.
        source.map = new HashMap<>();
        source.map.put("extra", extra);

        List<GraphComparator.Delta> deltas = GraphComparator.compare(source, target, ID_FETCHER);
        GraphComparator.Delta orphanDelta = null;
        for (GraphComparator.Delta d : deltas) {
            if (d.getCmd() == GraphComparator.Delta.Command.OBJECT_ORPHAN) {
                orphanDelta = d;
                break;
            }
        }
        assertNotNull("Expected OBJECT_ORPHAN delta for node present only in source", orphanDelta);
        assertEquals(2L, orphanDelta.getId());
    }

    @Test
    public void testCommandFromNameValidAndInvalid() {
        GraphComparator.Delta.Command cmd = GraphComparator.Delta.Command.fromName("array.setelement");
        assertEquals(GraphComparator.Delta.Command.ARRAY_SET_ELEMENT, cmd);

        try {
            GraphComparator.Delta.Command.fromName("non.existent");
            fail("Expected IllegalArgumentException for unknown command name");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("Unknown Command enum"));
        }
    }

    @Test
    public void testDeltaEqualsAndHashCode() {
        GraphComparator.Delta d1 = new GraphComparator.Delta(1L, "field", "ptr", "src", "tgt", null);
        GraphComparator.Delta d2 = new GraphComparator.Delta(2L, "other", "ptr", "src2", "tgt2", null);
        GraphComparator.Delta d3 = new GraphComparator.Delta(3L, "field", "different", "src", "tgt", null);

        assertTrue(d1.equals(d2)); // same srcPtr => equal
        assertEquals(d1.hashCode(), d2.hashCode());

        assertFalse(d1.equals(d3));
        assertNotEquals(d1.hashCode(), d3.hashCode());
    }

    @Test
    public void testApplyDeltaUpdatesSourceGraph() {
        // Prepare source bean
        source.name = "oldName";
        source.intArray = new int[]{1, 2, 3};
        source.list = new ArrayList<>(Arrays.asList("a", "b"));
        source.set = new HashSet<>(Arrays.asList("x"));
        source.map = new HashMap<>();
        source.map.put("k", 5);

        // Prepare target bean with several differences
        target.name = "newName";
        target.intArray = new int[]{1, 99, 3, 4}; // element change + resize
        target.list = new ArrayList<>(Arrays.asList("a", "c", "d"));
        target.set = new HashSet<>(Arrays.asList("x", "y"));
        target.map = new HashMap<>();
        target.map.put("k", 5); // unchanged
        target.map.put("newKey", 10); // new entry

        // Generate deltas
        List<GraphComparator.Delta> deltas = GraphComparator.compare(source, target, ID_FETCHER);
        // Apply them
        List<GraphComparator.DeltaError> errors = GraphComparator.applyDelta(source, deltas,
                ID_FETCHER, GraphComparator.getJavaDeltaProcessor());

        assertTrue("No errors expected when applying valid deltas", errors.isEmpty());

        // Verify that source now matches target
        assertEquals(target.name, source.name);
        assertArrayEquals(target.intArray, source.intArray);
        assertEquals(target.list, source.list);
        assertEquals(target.set, source.set);
        assertEquals(target.map, source.map);
    }

    @Test
    public void testApplyDeltaWithInvalidFieldGeneratesError() {
        // Bean with a field that will be referenced by a delta but does not exist
        source.name = "foo";
        target.name = "bar";

        // Manually create a delta that refers to a non‑existent field
        GraphComparator.Delta badDelta = new GraphComparator.Delta(1L, "nonexistentField", "-root-.nonexistentField",
                "foo", "bar", null);
        badDelta.setCmd(GraphComparator.Delta.Command.OBJECT_ASSIGN_FIELD);
        List<GraphComparator.Delta> deltas = Collections.singletonList(badDelta);

        List<GraphComparator.DeltaError> errors = GraphComparator.applyDelta(source, deltas,
                ID_FETCHER, GraphComparator.getJavaDeltaProcessor());

        assertEquals("One error expected due to missing field", 1, errors.size());
        assertThat(errors.get(0).getError(), containsString("field name missing"));
    }

    @Test
    public void testArrayResizeProcessorValidatesArrayField() throws Exception {
        // Bean with a non‑array field
        class BadBean {
            public String notAnArray = "oops";
            public Long id = 10L;
        }
        BadBean bean = new BadBean();

        GraphComparator.ID idFetcher = o -> ((BadBean) o).id;

        GraphComparator.Delta delta = new GraphComparator.Delta(10L, "notAnArray", "-root-.notAnArray",
                null, null, 5);
        delta.setCmd(GraphComparator.Delta.Command.ARRAY_RESIZE);

        GraphComparator.DeltaProcessor processor = GraphComparator.getJavaDeltaProcessor();

        try {
            processor.processArrayResize(bean, BadBean.class.getDeclaredField("notAnArray"), delta);
            fail("Expected RuntimeException because field is not an array");
        } catch (RuntimeException e) {
            assertThat(e.getMessage(), containsString("is not an Array [] type"));
        }
    }
}
