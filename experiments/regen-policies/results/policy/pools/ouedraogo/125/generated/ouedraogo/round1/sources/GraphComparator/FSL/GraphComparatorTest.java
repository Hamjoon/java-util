package com.cedarsoftware.util;

import com.cedarsoftware.util.GraphComparator.Delta;
import com.cedarsoftware.util.GraphComparator.DeltaError;
import com.cedarsoftware.util.GraphComparator.DeltaProcessor;
import com.cedarsoftware.util.GraphComparator.ID;
import com.cedarsoftware.util.GraphComparator.Delta.Command;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.*;

import static org.junit.Assert.*;

public class GraphComparatorTest {

    /** Simple POJO used for ID based testing */
    public static class SimpleNode {
        public Long id;
        public String name;

        public SimpleNode(Long id, String name) {
            this.id = id;
            this.name = name;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof SimpleNode)) return false;
            SimpleNode that = (SimpleNode) o;
            return Objects.equals(id, that.id) && Objects.equals(name, that.name);
        }

        @Override
        public int hashCode() {
            return Objects.hash(id, name);
        }
    }

    /** Bean that holds various collection/array fields – used for applyDelta tests */
    public static class TestBean {
        public int[] intArray;
        public SimpleNode[] nodeArray;
        public List<SimpleNode> nodeList;
        public Set<SimpleNode> nodeSet;
        public Map<String, SimpleNode> nodeMap;
        public String simpleField;

        public TestBean() {
            // initialise to avoid NPE in processor
            intArray = new int[0];
            nodeArray = new SimpleNode[0];
            nodeList = new ArrayList<>();
            nodeSet = new HashSet<>();
            nodeMap = new HashMap<>();
        }
    }

    /** ID implementation that returns the “id” field of SimpleNode (or the object itself for non‑SimpleNode) */
    private static final ID ID_FETCHER = new ID() {
        @Override
        public Object getId(Object objectToId) {
            if (objectToId instanceof SimpleNode) {
                return ((SimpleNode) objectToId).id;
            }
            return objectToId; // fallback – not used for primitives etc.
        }
    };

    /* ---------------------------------------------------------------------- */
    /*  Private helper to invoke the private static method isLogicalPrimitive   */
    /* ---------------------------------------------------------------------- */
    private static boolean isLogicalPrimitive(Class<?> c) throws Exception {
        java.lang.reflect.Method m = GraphComparator.class.getDeclaredMethod("isLogicalPrimitive", Class.class);
        m.setAccessible(true);
        return (boolean) m.invoke(null, c);
    }

    /* ---------------------------------------------------------------------- */
    /*  Private helper to invoke the private static method isIdObject          */
    /* ---------------------------------------------------------------------- */
    private static boolean isIdObject(Object o) throws Exception {
        java.lang.reflect.Method m = GraphComparator.class.getDeclaredMethod("isIdObject", Object.class, ID.class);
        m.setAccessible(true);
        return (boolean) m.invoke(null, o, ID_FETCHER);
    }

    @Test
    public void testIsLogicalPrimitive() throws Exception {
        assertTrue(isLogicalPrimitive(int.class));
        assertTrue(isLogicalPrimitive(Integer.class));
        assertTrue(isLogicalPrimitive(String.class));
        assertTrue(isLogicalPrimitive(Date.class));
        assertTrue(isLogicalPrimitive(Calendar.class));
        assertTrue(isLogicalPrimitive(TimeZone.class));
        assertTrue(isLogicalPrimitive(Character.class));
        assertTrue(isLogicalPrimitive(Boolean.class));
        assertFalse(isLogicalPrimitive(SimpleNode.class));
        assertFalse(isLogicalPrimitive(Object[].class));
    }

    @Test
    public void testIsIdObject() throws Exception {
        SimpleNode node = new SimpleNode(1L, "A");
        assertTrue(isIdObject(node));
        assertFalse(isIdObject(null));
        assertFalse(isIdObject(42));
        assertFalse(isIdObject(new int[]{1,2}));
        assertFalse(isIdObject(new ArrayList<>()));
        assertFalse(isIdObject(new HashMap<>()));
        assertFalse(isIdObject("string"));
    }

    @Test
    public void testDeltaEqualsAndHashCode() {
        Delta d1 = new Delta(1L, "field", "ptr", "src", "tgt", null);
        Delta d2 = new Delta(2L, "other", "ptr", "a", "b", null);
        Delta d3 = new Delta(3L, "x", "different", "c", "d", null);

        assertEquals(d1, d2); // same srcPtr -> equal
        assertEquals(d1.hashCode(), d2.hashCode());

        assertNotEquals(d1, d3);
    }

    @Test
    public void testCommandFromNameValidAndInvalid() {
        assertEquals(Command.ARRAY_SET_ELEMENT, Command.fromName("array.setElement"));
        assertEquals(Command.MAP_REMOVE, Command.fromName("MAP_REMOVE"));
        try {
            Command.fromName("nonexistent");
            fail("Expected IllegalArgumentException for unknown command");
        } catch (IllegalArgumentException e) {
            // expected
        }
        try {
            Command.fromName(null);
            fail("Expected IllegalArgumentException for null name");
        } catch (IllegalArgumentException e) {
            // expected
        }
    }

    @Test
    public void testComparePrimitiveArray() {
        int[] src = new int[]{1, 2, 3};
        int[] tgt = new int[]{1, 4, 3, 5};

        List<Delta> deltas = GraphComparator.compare(src, tgt, ID_FETCHER);

        // Expect one resize + two set element deltas
        assertEquals(3, deltas.size());

        boolean hasResize = false, hasSet1 = false, hasSet2 = false;
        for (Delta d : deltas) {
            switch (d.getCmd()) {
                case ARRAY_RESIZE:
                    hasResize = true;
                    assertEquals(4, d.getOptionalKey()); // new length
                    break;
                case ARRAY_SET_ELEMENT:
                    int idx = (Integer) d.getOptionalKey();
                    if (idx == 1) {
                        hasSet1 = true;
                        assertEquals(2, d.getSourceValue());
                        assertEquals(4, d.getTargetValue());
                    } else if (idx == 3) {
                        hasSet2 = true;
                        assertNull(d.getSourceValue());
                        assertEquals(5, d.getTargetValue());
                    }
                    break;
                default:
                    fail("Unexpected command: " + d.getCmd());
            }
        }
        assertTrue(hasResize);
        assertTrue(hasSet1);
        assertTrue(hasSet2);
    }

    @Test
    public void testCompareObjectArrayWithIdObjects() {
        SimpleNode a1 = new SimpleNode(1L, "A");
        SimpleNode a2 = new SimpleNode(2L, "B");
        SimpleNode a3 = new SimpleNode(3L, "C");

        SimpleNode[] src = new SimpleNode[]{a1, a2};
        SimpleNode[] tgt = new SimpleNode[]{a1, new SimpleNode(2L, "B-modified"), a3};

        List<Delta> deltas = GraphComparator.compare(src, tgt, ID_FETCHER);

        // Expect a resize (target length 3) and a set element for index 2 (new element)
        // plus a delta for the changed field of element 1 (id=2) – that delta will be
        // generated by the recursive stack when comparing fields of the SimpleNode.
        boolean hasResize = false;
        boolean hasSetNew = false;
        boolean hasFieldChange = false;

        for (Delta d : deltas) {
            if (d.getCmd() == Command.ARRAY_RESIZE) {
                hasResize = true;
                assertEquals(3, d.getOptionalKey());
            } else if (d.getCmd() == Command.ARRAY_SET_ELEMENT && (Integer) d.getOptionalKey() == 2) {
                hasSetNew = true;
                assertNull(d.getSourceValue());
                assertEquals(a3, d.getTargetValue());
            } else if (d.getCmd() == Command.OBJECT_ASSIGN_FIELD && "name".equals(d.getFieldName())) {
                hasFieldChange = true;
                assertEquals("B", d.getSourceValue());
                assertEquals("B-modified", d.getTargetValue());
            }
        }

        assertTrue(hasResize);
        assertTrue(hasSetNew);
        assertTrue(hasFieldChange);
    }

    @Test
    public void testCompareSetsAddRemove() {
        SimpleNode n1 = new SimpleNode(1L, "A");
        SimpleNode n2 = new SimpleNode(2L, "B");
        SimpleNode n3 = new SimpleNode(3L, "C");

        Set<SimpleNode> src = new HashSet<>(Arrays.asList(n1, n2));
        Set<SimpleNode> tgt = new HashSet<>(Arrays.asList(n1, n3));

        List<Delta> deltas = GraphComparator.compare(src, tgt, ID_FETCHER);

        boolean removeFound = false;
        boolean addFound = false;
        for (Delta d : deltas) {
            if (d.getCmd() == Command.SET_REMOVE) {
                removeFound = true;
                assertEquals(n2, d.getSourceValue());
            } else if (d.getCmd() == Command.SET_ADD) {
                addFound = true;
                assertEquals(n3, d.getTargetValue());
            }
        }
        assertTrue(removeFound);
        assertTrue(addFound);
    }

    @Test
    public void testCompareMapsPutRemove() {
        SimpleNode v1 = new SimpleNode(1L, "V1");
        SimpleNode v2 = new SimpleNode(2L, "V2");
        SimpleNode v3 = new SimpleNode(3L, "V3");

        Map<String, SimpleNode> src = new HashMap<>();
        src.put("k1", v1);
        src.put("k2", v2);

        Map<String, SimpleNode> tgt = new HashMap<>();
        tgt.put("k1", v1); // unchanged
        tgt.put("k2", v3); // changed value
        tgt.put("k3", v3); // new entry

        List<Delta> deltas = GraphComparator.compare(src, tgt, ID_FETCHER);

        boolean putK2 = false, putK3 = false, removeK2 = false;
        for (Delta d : deltas) {
            if (d.getCmd() == Command.MAP_PUT && "k2".equals(d.getOptionalKey())) {
                putK2 = true;
                assertEquals(v2, d.getSourceValue());
                assertEquals(v3, d.getTargetValue());
            } else if (d.getCmd() == Command.MAP_PUT && "k3".equals(d.getOptionalKey())) {
                putK3 = true;
                assertNull(d.getSourceValue());
                assertEquals(v3, d.getTargetValue());
            } else if (d.getCmd() == Command.MAP_REMOVE && "k2".equals(d.getOptionalKey())) {
                // not expected because we have a put for same key; only remove when key missing.
                removeK2 = true;
            }
        }
        assertTrue(putK2);
        assertTrue(putK3);
        assertFalse(removeK2);
    }

    @Test
    public void testCompareListsResizeAndSet() {
        SimpleNode n1 = new SimpleNode(1L, "A");
        SimpleNode n2 = new SimpleNode(2L, "B");
        SimpleNode n2b = new SimpleNode(2L, "B-mod");
        SimpleNode n3 = new SimpleNode(3L, "C");

        List<SimpleNode> src = new ArrayList<>(Arrays.asList(n1, n2));
        List<SimpleNode> tgt = new ArrayList<>(Arrays.asList(n1, n2b, n3));

        List<Delta> deltas = GraphComparator.compare(src, tgt, ID_FETCHER);

        boolean hasResize = false, hasSetIdx1 = false, hasSetIdx2 = false;
        for (Delta d : deltas) {
            if (d.getCmd() == Command.LIST_RESIZE) {
                hasResize = true;
                assertEquals(3, d.getOptionalKey());
            } else if (d.getCmd() == Command.LIST_SET_ELEMENT) {
                int idx = (Integer) d.getOptionalKey();
                if (idx == 1) {
                    hasSetIdx1 = true;
                    assertEquals(n2, d.getSourceValue());
                    assertEquals(n2b, d.getTargetValue());
                } else if (idx == 2) {
                    hasSetIdx2 = true;
                    assertNull(d.getSourceValue());
                    assertEquals(n3, d.getTargetValue());
                }
            }
        }
        assertTrue(hasResize);
        assertTrue(hasSetIdx1);
        assertTrue(hasSetIdx2);
    }

    @Test
    public void testApplyDeltaSuccess() {
        // Prepare bean with initial state
        TestBean bean = new TestBean();
        bean.intArray = new int[]{1, 2, 3};
        bean.nodeList = new ArrayList<>(Arrays.asList(new SimpleNode(1L, "A")));
        bean.nodeSet = new HashSet<>(Arrays.asList(new SimpleNode(2L, "B")));
        bean.nodeMap = new HashMap<>();
        bean.nodeMap.put("k1", new SimpleNode(3L, "C"));
        bean.simpleField = "old";

        // Build deltas:
        List<Delta> deltas = new ArrayList<>();

        // Resize intArray to length 4
        Delta resizeArray = new Delta(0L, "intArray", "-root-.intArray", null, null, 4);
        resizeArray.setCmd(Command.ARRAY_RESIZE);
        deltas.add(resizeArray);

        // Set element 3 (new slot) to value 9
        Delta setArrayElem = new Delta(0L, "intArray", "-root-.intArray[3]", null, 9, 3);
        setArrayElem.setCmd(Command.ARRAY_SET_ELEMENT);
        deltas.add(setArrayElem);

        // Change simpleField value
        Delta assignField = new Delta(0L, "simpleField", "-root-.simpleField", "old", "new", null);
        assignField.setCmd(Command.OBJECT_ASSIGN_FIELD);
        deltas.add(assignField);

        // Add a new SimpleNode to nodeSet
        SimpleNode newSetNode = new SimpleNode(4L, "D");
        Delta setAdd = new Delta(0L, "nodeSet", "-root-.nodeSet.add(" + System.identityHashCode(newSetNode) + ")", null, newSetNode, null);
        setAdd.setCmd(Command.SET_ADD);
        deltas.add(setAdd);

        // Put a new entry into nodeMap
        SimpleNode mapVal = new SimpleNode(5L, "E");
        Delta mapPut = new Delta(0L, "nodeMap", "-root-.nodeMap['" + System.identityHashCode("k2") + "']", null, mapVal, "k2");
        mapPut.setCmd(Command.MAP_PUT);
        deltas.add(mapPut);

        // Apply using the built‑in JavaDeltaProcessor
        List<DeltaError> errors = GraphComparator.applyDelta(bean, deltas, ID_FETCHER, GraphComparator.getJavaDeltaProcessor());

        assertTrue("No errors expected", errors.isEmpty());

        // Verify changes
        assertEquals(4, bean.intArray.length);
        assertEquals(9, bean.intArray[3]);

        assertEquals("new", bean.simpleField);

        assertTrue(bean.nodeSet.contains(newSetNode));

        assertEquals(mapVal, bean.nodeMap.get("k2"));
    }

    @Test
    public void testApplyDeltaErrorMissingField() {
        TestBean bean = new TestBean();

        // Create a delta that refers to a non‑existent field
        Delta badDelta = new Delta(0L, "nonExistent", "-root-.nonExistent", null, "value", null);
        badDelta.setCmd(Command.OBJECT_ASSIGN_FIELD);
        List<Delta> deltas = Collections.singletonList(badDelta);

        List<DeltaError> errors = GraphComparator.applyDelta(bean, deltas, ID_FETCHER, GraphComparator.getJavaDeltaProcessor());

        assertEquals(1, errors.size());
        DeltaError err = errors.get(0);
        assertTrue(err.getError().contains("field name missing"));
        assertEquals(badDelta, err.getSourceValue()); // sourceValue of DeltaError is the same Delta
    }
}
