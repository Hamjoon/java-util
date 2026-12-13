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

    /* --------------------------------------------------------------
     * Helper classes used throughout the test suite
     * -------------------------------------------------------------- */
    public static class SimpleBean {
        public Long id;
        public int[] numbers;
        public List<String> strings;
        public Set<Integer> intSet;
        public Map<String,Integer> map;

        public SimpleBean(Long id) { this.id = id; }
    }

    /** ID implementation that reads the public field named "id". */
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

    /* --------------------------------------------------------------
     * 1. Logical primitive difference -> OBJECT_ASSIGN_FIELD
     * -------------------------------------------------------------- */
    @Test
    public void testLogicalPrimitiveDifferenceCreatesAssignFieldDelta() {
        Integer src = 5;
        Integer tgt = 7;

        List<Delta> deltas = GraphComparator.compare(src, tgt, ID_FETCHER);
        assertEquals(1, deltas.size());

        Delta d = deltas.get(0);
        assertEquals(Command.OBJECT_ASSIGN_FIELD, d.getCmd());
        assertEquals(src, d.getSourceValue());
        assertEquals(tgt, d.getTargetValue());
    }

    /* --------------------------------------------------------------
     * 2. Array resize and element set
     * -------------------------------------------------------------- */
    @Test
    public void testArrayResizeAndSetElementDeltas() {
        SimpleBean src = new SimpleBean(1L);
        src.numbers = new int[]{1, 2};

        SimpleBean tgt = new SimpleBean(1L);
        tgt.numbers = new int[]{1, 2, 99};

        List<Delta> deltas = GraphComparator.compare(src, tgt, ID_FETCHER);
        // Expect two deltas: resize and set element at index 2
        assertEquals(2, deltas.size());

        // Find resize delta
        Delta resize = deltas.stream()
                .filter(d -> d.getCmd() == Command.ARRAY_RESIZE)
                .findFirst()
                .orElse(null);
        assertNotNull(resize);
        assertEquals(3, resize.getOptionalKey());

        // Find set‑element delta
        Delta set = deltas.stream()
                .filter(d -> d.getCmd() == Command.ARRAY_SET_ELEMENT)
                .findFirst()
                .orElse(null);
        assertNotNull(set);
        assertEquals(2, set.getOptionalKey()); // index
        assertEquals(99, set.getTargetValue());
    }

    /* --------------------------------------------------------------
     * 3. Set add / remove detection
     * -------------------------------------------------------------- */
    @Test
    public void testSetAddAndRemoveDeltas() {
        SimpleBean src = new SimpleBean(1L);
        src.intSet = new HashSet<>(Arrays.asList(1, 2));

        SimpleBean tgt = new SimpleBean(1L);
        tgt.intSet = new HashSet<>(Arrays.asList(2, 3));

        List<Delta> deltas = GraphComparator.compare(src, tgt, ID_FETCHER);
        assertEquals(2, deltas.size());

        boolean removed = deltas.stream().anyMatch(d ->
                d.getCmd() == Command.SET_REMOVE && d.getSourceValue().equals(1));
        boolean added = deltas.stream().anyMatch(d ->
                d.getCmd() == Command.SET_ADD && d.getTargetValue().equals(3));

        assertTrue("Expected a SET_REMOVE delta for element 1", removed);
        assertTrue("Expected a SET_ADD delta for element 3", added);
    }

    /* --------------------------------------------------------------
     * 4. Map put / remove detection
     * -------------------------------------------------------------- */
    @Test
    public void testMapPutAndRemoveDeltas() {
        SimpleBean src = new SimpleBean(1L);
        src.map = new HashMap<>();
        src.map.put("a", 1);
        src.map.put("b", 2);

        SimpleBean tgt = new SimpleBean(1L);
        tgt.map = new HashMap<>();
        tgt.map.put("b", 2);
        tgt.map.put("c", 3);

        List<Delta> deltas = GraphComparator.compare(src, tgt, ID_FETCHER);
        assertEquals(2, deltas.size());

        boolean removed = deltas.stream().anyMatch(d ->
                d.getCmd() == Command.MAP_REMOVE && d.getOptionalKey().equals("a"));
        boolean added = deltas.stream().anyMatch(d ->
                d.getCmd() == Command.MAP_PUT && d.getOptionalKey().equals("c") && d.getTargetValue().equals(3));

        assertTrue("Expected a MAP_REMOVE delta for key 'a'", removed);
        assertTrue("Expected a MAP_PUT delta for key 'c' with value 3", added);
    }

    /* --------------------------------------------------------------
     * 5. List resize and set‑element detection
     * -------------------------------------------------------------- */
    @Test
    public void testListResizeAndSetElementDeltas() {
        SimpleBean src = new SimpleBean(1L);
        src.strings = new ArrayList<>(Collections.singletonList("x"));

        SimpleBean tgt = new SimpleBean(1L);
        tgt.strings = new ArrayList<>(Arrays.asList("x", "y"));

        List<Delta> deltas = GraphComparator.compare(src, tgt, ID_FETCHER);
        assertEquals(2, deltas.size());

        Delta resize = deltas.stream()
                .filter(d -> d.getCmd() == Command.LIST_RESIZE)
                .findFirst()
                .orElse(null);
        assertNotNull(resize);
        assertEquals(2, resize.getOptionalKey());

        Delta set = deltas.stream()
                .filter(d -> d.getCmd() == Command.LIST_SET_ELEMENT)
                .findFirst()
                .orElse(null);
        assertNotNull(set);
        assertEquals(1, set.getOptionalKey()); // index
        assertEquals("y", set.getTargetValue());
    }

    /* --------------------------------------------------------------
     * 6. Orphan detection
     * -------------------------------------------------------------- */
    @Test
    public void testOrphanDetectionProducesOrphanDelta() {
        SimpleBean src = new SimpleBean(1L);
        SimpleBean child1 = new SimpleBean(10L);
        SimpleBean child2 = new SimpleBean(20L);
        src.strings = new ArrayList<>(Arrays.asList("keep"));
        src.map = new HashMap<>();
        src.map.put("c1", 1);
        src.map.put("c2", 2);
        // embed children in a set for traversal
        src.intSet = new HashSet<>(Arrays.asList(10, 20));

        // target only contains child1
        SimpleBean tgt = new SimpleBean(1L);
        tgt.intSet = new HashSet<>(Collections.singleton(10));

        List<Delta> deltas = GraphComparator.compare(src, tgt, ID_FETCHER);
        boolean orphanFound = deltas.stream()
                .anyMatch(d -> d.getCmd() == Command.OBJECT_ORPHAN && d.getId().equals(20L));
        assertTrue("Expected an OBJECT_ORPHAN delta for id 20", orphanFound);
    }

    /* --------------------------------------------------------------
     * 7. Apply delta – successful modification of an array
     * -------------------------------------------------------------- */
    @Test
    public void testApplyDeltaResizesArrayAndSetsElement() {
        SimpleBean src = new SimpleBean(1L);
        src.numbers = new int[]{5, 6};

        SimpleBean tgt = new SimpleBean(1L);
        tgt.numbers = new int[]{5, 6, 42};

        // generate deltas
        List<Delta> deltas = GraphComparator.compare(src, tgt, ID_FETCHER);
        assertEquals(2, deltas.size());

        // apply them
        List<DeltaError> errors = GraphComparator.applyDelta(src, deltas,
                ID_FETCHER, GraphComparator.getJavaDeltaProcessor());

        assertTrue("No errors expected when applying valid deltas", errors.isEmpty());
        assertArrayEquals(new int[]{5, 6, 42}, src.numbers);
    }

    /* --------------------------------------------------------------
     * 8. Apply delta – error handling (unknown field)
     * -------------------------------------------------------------- */
    @Test
    public void testApplyDeltaProducesErrorWhenFieldMissing() {
        SimpleBean src = new SimpleBean(1L);
        src.numbers = new int[]{1};

        // Manually craft a delta that refers to a non‑existent field "noSuchField"
        Delta badDelta = new Delta(1L, "noSuchField", "root", src.numbers, new int[]{9}, null);
        badDelta.setCmd(Command.OBJECT_ASSIGN_FIELD);

        List<DeltaError> errors = GraphComparator.applyDelta(src,
                Collections.singletonList(badDelta),
                ID_FETCHER,
                GraphComparator.getJavaDeltaProcessor());

        assertEquals(1, errors.size());
        DeltaError err = errors.get(0);
        assertTrue(err.getError().contains("field name missing"));
        assertEquals(badDelta, err.getSourceValue()); // the source delta is kept inside the error
    }

    /* --------------------------------------------------------------
     * 9. Delta equals / hashCode based on srcPtr
     * -------------------------------------------------------------- */
    @Test
    public void testDeltaEqualsAndHashCodeUseSrcPtr() {
        Delta d1 = new Delta(1L, "field", "ptr", null, null, null);
        Delta d2 = new Delta(2L, "other", "ptr", null, null, null);
        Delta d3 = new Delta(1L, "field", "different", null, null, null);

        assertEquals(d1, d2); // same srcPtr
        assertNotEquals(d1, d3);
        assertEquals(d1.hashCode(), d2.hashCode());
        assertNotEquals(d1.hashCode(), d3.hashCode());
    }

    /* --------------------------------------------------------------
     * 10. Command.fromName validation
     * -------------------------------------------------------------- */
    @Test
    public void testCommandFromNameValidAndInvalid() {
        assertEquals(Command.ARRAY_SET_ELEMENT, Command.fromName("array.setElement"));
        assertEquals(Command.MAP_REMOVE, Command.fromName("MAP.REMOVE")); // case‑insensitive

        try {
            Command.fromName("nonexistent");
            fail("Expected IllegalArgumentException for unknown command");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Unknown Command enum"));
        }
    }
}
