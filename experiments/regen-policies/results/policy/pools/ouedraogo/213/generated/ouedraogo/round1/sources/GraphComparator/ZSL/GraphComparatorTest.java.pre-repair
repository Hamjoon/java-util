package com.cedarsoftware.util;

import com.cedarsoftware.util.GraphComparator.Delta;
import com.cedarsoftware.util.GraphComparator.DeltaError;
import com.cedarsoftware.util.GraphComparator.Delta.Command;
import com.cedarsoftware.util.GraphComparator.ID;
import com.cedarsoftware.util.GraphComparator.DeltaProcessor;
import org.junit.Test;

import java.lang.reflect.Field;
import java.math.BigInteger;
import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class GraphComparatorTest {

    /** Simple POJO used for ID based comparison */
    public static class Node {
        public Long id;
        public int intValue;
        public String strValue;
        public Node child;
        public int[] intArray;
        public List<String> strList;
        public Set<String> strSet;
        public Map<String, Integer> strMap;

        public Node(Long id) {
            this.id = id;
        }
    }

    /** ID implementation that returns the public field “id” */
    private static final ID ID_FETCHER = new ID() {
        @Override
        public Object getId(Object objectToId) {
            try {
                Field f = objectToId.getClass().getField("id");
                return f.get(objectToId);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    };

    /** Helper to build a fresh source/target pair with same structure */
    private Node createNode(Long id, int intValue, String strValue) {
        Node n = new Node(id);
        n.intValue = intValue;
        n.strValue = strValue;
        n.intArray = new int[]{1,2,3};
        n.strList = new ArrayList<>(Arrays.asList("a","b"));
        n.strSet = new LinkedHashSet<>(Arrays.asList("x","y"));
        n.strMap = new HashMap<>();
        n.strMap.put("k1", 10);
        n.strMap.put("k2", 20);
        return n;
    }

    @Test
    public void testDeltaEqualsAndHashCode() {
        Delta d1 = new Delta(1L, "field", "ptr1", null, null, null);
        Delta d2 = new Delta(2L, "other", "ptr1", null, null, null);
        Delta d3 = new Delta(3L, "field", "ptr2", null, null, null);
        assertTrue(d1.equals(d2));
        assertFalse(d1.equals(d3));
        assertEquals(d1.hashCode(), d2.hashCode());
        assertNotEquals(d1.hashCode(), d3.hashCode());
    }

    @Test
    public void testCommandFromNameValidAndInvalid() {
        assertEquals(Command.OBJECT_ASSIGN_FIELD, Command.fromName("object.assignfield"));
        assertEquals(Command.LIST_RESIZE, Command.fromName("list.resize"));
        try {
            Command.fromName("nonexistent");
            fail("Expected IllegalArgumentException for unknown command");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("Unknown Command enum"));
        }
        try {
            Command.fromName(null);
            fail("Expected IllegalArgumentException for null");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("Name is required"));
        }
    }

    @Test
    public void testCompareLogicalPrimitiveChange() {
        Node src = createNode(1L, 10, "hello");
        Node tgt = createNode(1L, 20, "hello"); // intValue changed

        List<Delta> deltas = GraphComparator.compare(src, tgt, ID_FETCHER);
        // Expect one OBJECT_ASSIGN_FIELD delta for intValue field
        assertEquals(1, deltas.size());
        Delta d = deltas.get(0);
        assertEquals(Command.OBJECT_ASSIGN_FIELD, d.getCmd());
        assertEquals("intValue", d.getFieldName());
        assertEquals(10, d.getSourceValue());
        assertEquals(20, d.getTargetValue());
    }

    @Test
    public void testCompareFieldTypeChanged() {
        Node src = createNode(1L, 10, "hello");
        Node tgt = createNode(1L, 10, "hello");
        // Change type of a field via reflection: replace strValue (String) with Integer using a subclass
        tgt.strValue = null; // will become a different type later
        // Insert a different type via a map entry (Object type)
        tgt.strMap = new HashMap<>();
        tgt.strMap.put("k1", 10); // same
        tgt.strMap.put("k2", "twenty"); // String instead of Integer

        List<Delta> deltas = GraphComparator.compare(src, tgt, ID_FETCHER);
        // Expect a OBJECT_FIELD_TYPE_CHANGED for the mismatched map value
        boolean found = deltas.stream()
                .anyMatch(d -> d.getCmd() == Command.OBJECT_FIELD_TYPE_CHANGED);
        assertTrue("Should have OBJECT_FIELD_TYPE_CHANGED delta", found);
    }

    @Test
    public void testCompareArrayResizeAndSetElement() {
        Node src = createNode(1L, 0, null);
        src.intArray = new int[]{1,2,3};

        Node tgt = createNode(1L, 0, null);
        tgt.intArray = new int[]{1,9,3,4}; // element changed at index 1, added element at index 3

        List<Delta> deltas = GraphComparator.compare(src, tgt, ID_FETCHER);
        // Should contain one ARRAY_RESIZE and one ARRAY_SET_ELEMENT
        boolean resize = deltas.stream().anyMatch(d -> d.getCmd() == Command.ARRAY_RESIZE);
        boolean setElem = deltas.stream().anyMatch(d -> d.getCmd() == Command.ARRAY_SET_ELEMENT);
        assertTrue(resize);
        assertTrue(setElem);
        // Verify optionalKey for resize is the new length (4)
        Delta resizeDelta = deltas.stream()
                .filter(d -> d.getCmd() == Command.ARRAY_RESIZE)
                .findFirst()
                .orElse(null);
        assertNotNull(resizeDelta);
        assertEquals(4, resizeDelta.getOptionalKey());
    }

    @Test
    public void testCompareSetAddRemove() {
        Node src = createNode(1L, 0, null);
        src.strSet = new LinkedHashSet<>(Arrays.asList("a","b"));
        Node tgt = createNode(1L, 0, null);
        tgt.strSet = new LinkedHashSet<>(Arrays.asList("b","c")); // remove "a", add "c"

        List<Delta> deltas = GraphComparator.compare(src, tgt, ID_FETCHER);
        assertThat(deltas, hasSize(2));
        assertTrue(deltas.stream().anyMatch(d -> d.getCmd() == Command.SET_REMOVE && "a".equals(d.getSourceValue())));
        assertTrue(deltas.stream().anyMatch(d -> d.getCmd() == Command.SET_ADD && "c".equals(d.getTargetValue())));
    }

    @Test
    public void testCompareMapPutRemove() {
        Node src = createNode(1L, 0, null);
        src.strMap = new HashMap<>();
        src.strMap.put("k1", 1);
        src.strMap.put("k2", 2);

        Node tgt = createNode(1L, 0, null);
        tgt.strMap = new HashMap<>();
        tgt.strMap.put("k2", 2);               // unchanged
        tgt.strMap.put("k3", 3);               // new entry
        // k1 removed

        List<Delta> deltas = GraphComparator.compare(src, tgt, ID_FETCHER);
        assertThat(deltas, hasSize(2));
        assertTrue(deltas.stream().anyMatch(d -> d.getCmd() == Command.MAP_REMOVE && "k1".equals(d.getOptionalKey())));
        assertTrue(deltas.stream().anyMatch(d -> d.getCmd() == Command.MAP_PUT && "k3".equals(d.getOptionalKey())));
    }

    @Test
    public void testCompareListResizeAndSetElement() {
        Node src = createNode(1L, 0, null);
        src.strList = new ArrayList<>(Arrays.asList("x","y"));
        Node tgt = createNode(1L, 0, null);
        tgt.strList = new ArrayList<>(Arrays.asList("x","z","w")); // change index1, add index2

        List<Delta> deltas = GraphComparator.compare(src, tgt, ID_FETCHER);
        // Expect one LIST_RESIZE (size 3) and one LIST_SET_ELEMENT (change at index 1)
        assertTrue(deltas.stream().anyMatch(d -> d.getCmd() == Command.LIST_RESIZE));
        assertTrue(deltas.stream().anyMatch(d -> d.getCmd() == Command.LIST_SET_ELEMENT));
    }

    @Test
    public void testOrphanDetection() {
        Node src = createNode(1L, 0, null);
        Node extra = createNode(2L, 0, null);
        src.child = extra; // extra node only in source

        Node tgt = createNode(1L, 0, null); // no child

        List<Delta> deltas = GraphComparator.compare(src, tgt, ID_FETCHER);
        // Should contain an OBJECT_ORPHAN delta for id 2
        boolean orphan = deltas.stream()
                .anyMatch(d -> d.getCmd() == Command.OBJECT_ORPHAN && d.getId().equals(2L));
        assertTrue("Orphan delta expected for extra node", orphan);
    }

    @Test
    public void testApplyDeltaChangesSourceToMatchTarget() {
        Node src = createNode(1L, 5, "src");
        src.intArray = new int[]{1,2,3};
        src.strList = new ArrayList<>(Arrays.asList("a","b"));
        src.strSet = new LinkedHashSet<>(Arrays.asList("s1"));
        src.strMap = new HashMap<>();
        src.strMap.put("k1", 100);

        Node tgt = createNode(1L, 9, "tgt");
        tgt.intArray = new int[]{1,9,3,4};
        tgt.strList = new ArrayList<>(Arrays.asList("a","c"));
        tgt.strSet = new LinkedHashSet<>(Arrays.asList("s1","s2"));
        tgt.strMap = new HashMap<>();
        tgt.strMap.put("k1", 200);   // changed value
        tgt.strMap.put("k2", 300);   // added entry

        List<Delta> deltas = GraphComparator.compare(src, tgt, ID_FETCHER);
        // Apply to source
        List<DeltaError> errors = GraphComparator.applyDelta(src, deltas, ID_FETCHER, GraphComparator.getJavaDeltaProcessor());
        assertTrue("No errors expected when applying valid deltas", errors.isEmpty());

        // Verify that source now matches target
        assertEquals(tgt.intValue, src.intValue);
        assertEquals(tgt.strValue, src.strValue);
        assertArrayEquals(tgt.intArray, src.intArray);
        assertEquals(tgt.strList, src.strList);
        assertEquals(tgt.strSet, src.strSet);
        assertEquals(tgt.strMap, src.strMap);
    }

    @Test
    public void testDeltaErrorToString() {
        Delta d = new Delta(1L, "field", "ptr", "old", "new", null);
        d.setCmd(Command.OBJECT_ASSIGN_FIELD);
        DeltaError err = new DeltaError("some error", d);
        String s = err.toString();
        assertThat(s, containsString("some error"));
        assertThat(s, containsString("Delta {"));
        assertThat(s, containsString("cmd='OBJECT_ASSIGN_FIELD'"));
    }

    @Test
    public void testHelperGetResizeValueValidation() throws Exception {
        // Directly test the private helper via reflection (allowed as part of same package)
        java.lang.reflect.Method m = DeltaProcessor.Helper.class.getDeclaredMethod("getResizeValue", Delta.class);
        m.setAccessible(true);
        Delta d = new Delta(1L, "field", "ptr", null, null, -1);
        d.setCmd(Command.LIST_RESIZE);
        try {
            m.invoke(null, d);
            fail("Expected IllegalArgumentException for negative optionalKey");
        } catch (java.lang.reflect.InvocationTargetException ite) {
            assertTrue(ite.getCause() instanceof IllegalArgumentException);
        }

        // Valid integer
        Delta d2 = new Delta(1L, "field", "ptr", null, null, BigInteger.valueOf(5));
        d2.setCmd(Command.LIST_RESIZE);
        Object result = m.invoke(null, d2);
        assertEquals(5, result);
    }
}
