package com.cedarsoftware.util;

import com.cedarsoftware.util.GraphComparator.Delta;
import com.cedarsoftware.util.GraphComparator.DeltaError;
import com.cedarsoftware.util.GraphComparator.Delta.Command;
import com.cedarsoftware.util.GraphComparator.ID;
import com.cedarsoftware.util.GraphComparator.DeltaProcessor;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.*;

import static org.junit.Assert.*;

public class GraphComparatorTest {

    /* ----------------------------------------------------------------------
     * Helper POJO used for ID‑based graph comparison.
     * ---------------------------------------------------------------------- */
    public static class Sample {
        public int id;                     // unique identifier used by ID getter
        public int[] numbers;              // array field
        public Set<Integer> intSet;       // set field
        public Map<String, Integer> map;   // map field
        public List<String> strList;       // list field
        public String name;               // simple field

        public Sample(int id) {
            this.id = id;
        }
    }

    /* ----------------------------------------------------------------------
     * Simple ID implementation that returns the public `id` field.
     * ---------------------------------------------------------------------- */
    private static final ID ID_FETCHER = obj -> ((Sample) obj).id;

    /* ----------------------------------------------------------------------
     * 1. Delta equals / hashCode / toString
     * ---------------------------------------------------------------------- */
    @Test
    public void testDeltaEqualityAndHashCode() {
        Delta d1 = new Delta(1L, "field", "ptr", "src", "tgt", null);
        Delta d2 = new Delta(2L, "other", "ptr", "x", "y", null); // same srcPtr -> equal
        Delta d3 = new Delta(3L, "field", "differentPtr", "a", "b", null);

        assertEquals(d1, d2);
        assertEquals(d1.hashCode(), d2.hashCode());

        assertNotEquals(d1, d3);
        assertNotEquals(d1.hashCode(), d3.hashCode());

        String s = d1.toString();
        assertTrue(s.contains("id=1"));
        assertTrue(s.contains("fieldName='field'"));
        assertTrue(s.contains("srcPtr=ptr"));
    }

    /* ----------------------------------------------------------------------
     * 2. Command.fromName – valid and invalid inputs
     * ---------------------------------------------------------------------- */
    @Test
    public void testCommandFromName() {
        assertEquals(Command.OBJECT_ASSIGN_FIELD, Command.fromName("object.assignfield"));
        assertEquals(Command.ARRAY_RESIZE, Command.fromName("ARRAY.RESIZE"));
        assertEquals(Command.LIST_SET_ELEMENT, Command.fromName("list.setElement"));

        try {
            Command.fromName("non.existent");
            fail("Expected IllegalArgumentException for unknown command");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Unknown Command"));
        }

        try {
            Command.fromName(null);
            fail("Expected IllegalArgumentException for null");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Name is required"));
        }
    }

    /* ----------------------------------------------------------------------
     * 3. DeltaError string representation
     * ---------------------------------------------------------------------- */
    @Test
    public void testDeltaErrorToString() {
        Delta base = new Delta(1L, "field", "ptr", "src", "tgt", null);
        base.setCmd(Command.OBJECT_ASSIGN_FIELD);
        DeltaError err = new DeltaError("boom!", base);
        String s = err.toString();
        assertTrue(s.startsWith("boom! ("));
        assertTrue(s.contains("OBJECT_ASSIGN_FIELD"));
    }

    /* ----------------------------------------------------------------------
     * 4. Primitive field change detection (OBJECT_ASSIGN_FIELD)
     * ---------------------------------------------------------------------- */
    @Test
    public void testComparePrimitiveFieldChange() {
        Sample src = new Sample(1);
        src.name = "Alice";

        Sample tgt = new Sample(1);
        tgt.name = "Bob"; // changed

        List<Delta> deltas = GraphComparator.compare(src, tgt, ID_FETCHER);
        assertEquals(1, deltas.size());
        Delta d = deltas.get(0);
        assertEquals(Command.OBJECT_ASSIGN_FIELD, d.getCmd());
        assertEquals("name", d.getFieldName());
        assertEquals("Alice", d.getSourceValue());
        assertEquals("Bob", d.getTargetValue());
    }

    /* ----------------------------------------------------------------------
     * 5. Array comparison – resize + set element
     * ---------------------------------------------------------------------- */
    @Test
    public void testCompareArrayResizeAndSetElement() {
        Sample src = new Sample(1);
        src.numbers = new int[]{1, 2};

        Sample tgt = new Sample(1);
        tgt.numbers = new int[]{1, 9, 3};

        List<Delta> deltas = GraphComparator.compare(src, tgt, ID_FETCHER);
        // Expect one ARRAY_RESIZE and one ARRAY_SET_ELEMENT (index 1 changed)
        assertEquals(2, deltas.size());

        boolean resizeSeen = false, setSeen = false;
        for (Delta d : deltas) {
            if (d.getCmd() == Command.ARRAY_RESIZE) {
                resizeSeen = true;
                assertEquals(3, d.getOptionalKey()); // new length
            } else if (d.getCmd() == Command.ARRAY_SET_ELEMENT) {
                setSeen = true;
                assertEquals(1, d.getOptionalKey()); // index
                assertEquals(2, d.getSourceValue()); // old value
                assertEquals(9, d.getTargetValue()); // new value
            }
        }
        assertTrue(resizeSeen);
        assertTrue(setSeen);
    }

    /* ----------------------------------------------------------------------
     * 6. Set comparison – add and remove
     * ---------------------------------------------------------------------- */
    @Test
    public void testCompareSetAddRemove() {
        Sample src = new Sample(1);
        src.intSet = new HashSet<>(Arrays.asList(1, 2));

        Sample tgt = new Sample(1);
        tgt.intSet = new HashSet<>(Arrays.asList(2, 3));

        List<Delta> deltas = GraphComparator.compare(src, tgt, ID_FETCHER);
        // Expect remove 1, add 3
        assertEquals(2, deltas.size());

        boolean removed = false, added = false;
        for (Delta d : deltas) {
            if (d.getCmd() == Command.SET_REMOVE) {
                removed = true;
                assertEquals(1, d.getSourceValue());
            } else if (d.getCmd() == Command.SET_ADD) {
                added = true;
                assertEquals(3, d.getTargetValue());
            }
        }
        assertTrue(removed);
        assertTrue(added);
    }

    /* ----------------------------------------------------------------------
     * 7. Map comparison – put (value change) and put (new key)
     * ---------------------------------------------------------------------- */
    @Test
    public void testCompareMapPutRemove() {
        Sample src = new Sample(1);
        src.map = new HashMap<>();
        src.map.put("a", 1);
        src.map.put("b", 2);

        Sample tgt = new Sample(1);
        tgt.map = new HashMap<>();
        tgt.map.put("a", 10); // changed value
        tgt.map.put("c", 3);   // new entry

        List<Delta> deltas = GraphComparator.compare(src, tgt, ID_FETCHER);
        // Expect two MAP_PUT (a changed, c added)
        assertEquals(2, deltas.size());
        Set<String> keys = new HashSet<>();
        for (Delta d : deltas) {
            assertEquals(Command.MAP_PUT, d.getCmd());
            keys.add((String) d.getOptionalKey());
        }
        assertTrue(keys.containsAll(Arrays.asList("a", "c")));
    }

    /* ----------------------------------------------------------------------
     * 8. List comparison – resize and element change
     * ---------------------------------------------------------------------- */
    @Test
    public void testCompareListResizeAndSetElement() {
        Sample src = new Sample(1);
        src.strList = new ArrayList<>(Arrays.asList("x", "y"));

        Sample tgt = new Sample(1);
        tgt.strList = new ArrayList<>(Arrays.asList("x", "z", "w"));

        List<Delta> deltas = GraphComparator.compare(src, tgt, ID_FETCHER);
        // Expect LIST_RESIZE + LIST_SET_ELEMENT for index 1 (y->z) and index 2 (null->w)
        assertEquals(3, deltas.size());

        boolean resizeSeen = false;
        int setCount = 0;
        for (Delta d : deltas) {
            if (d.getCmd() == Command.LIST_RESIZE) {
                resizeSeen = true;
                assertEquals(3, d.getOptionalKey());
            } else if (d.getCmd() == Command.LIST_SET_ELEMENT) {
                setCount++;
                if ((int) d.getOptionalKey() == 1) {
                    assertEquals("y", d.getSourceValue());
                    assertEquals("z", d.getTargetValue());
                } else if ((int) d.getOptionalKey() == 2) {
                    assertNull(d.getSourceValue());
                    assertEquals("w", d.getTargetValue());
                }
            }
        }
        assertTrue(resizeSeen);
        assertEquals(2, setCount);
    }

    /* ----------------------------------------------------------------------
     * 9. Orphan detection – object present in source but not in target
     * ---------------------------------------------------------------------- */
    @Test
    public void testOrphanDetection() {
        Sample src = new Sample(1);
        Sample extra = new Sample(2); // not present in target
        src.intSet = new HashSet<>();

        Sample tgt = new Sample(1);
        tgt.intSet = new HashSet<>();

        // Build a graph where extra is reachable from src via a field
        src.map = new HashMap<>();
        src.map.put("extra", extra.id); // use id as value (any object)

        // Target does NOT contain the extra object
        List<Delta> deltas = GraphComparator.compare(src, tgt, ID_FETCHER);
        boolean orphanFound = false;
        for (Delta d : deltas) {
            if (d.getCmd() == Command.OBJECT_ORPHAN && d.getId().equals(2L)) {
                orphanFound = true;
            }
        }
        assertTrue("Orphan delta should be present for id 2", orphanFound);
    }

    /* ----------------------------------------------------------------------
     * 10. ApplyDelta – successful ARRAY_SET_ELEMENT
     * ---------------------------------------------------------------------- */
    @Test
    public void testApplyDeltaArraySetElementSuccess() throws Exception {
        Sample src = new Sample(1);
        src.numbers = new int[]{5, 5};

        // Build a delta that sets index 1 to 9
        Delta delta = new Delta(1L, "numbers", "(123)[1]", src.numbers[1], 9, 1);
        delta.setCmd(Command.ARRAY_SET_ELEMENT);

        List<Delta> commands = Collections.singletonList(delta);
        List<DeltaError> errors = GraphComparator.applyDelta(src, commands, ID_FETCHER,
                GraphComparator.getJavaDeltaProcessor());

        assertTrue(errors.isEmpty());
        assertArrayEquals(new int[]{5, 9}, src.numbers);
    }

    /* ----------------------------------------------------------------------
     * 11. ApplyDelta – ARRAY_SET_ELEMENT with non‑array field (error path)
     * ---------------------------------------------------------------------- */
    @Test
    public void testApplyDeltaArraySetElementInvalidField() {
        Sample src = new Sample(1);
        src.name = "test";

        Delta delta = new Delta(1L, "name", "(123).name", "test", "new", 0);
        delta.setCmd(Command.ARRAY_SET_ELEMENT);

        List<DeltaError> errors = GraphComparator.applyDelta(src,
                Collections.singletonList(delta), ID_FETCHER,
                GraphComparator.getJavaDeltaProcessor());

        assertEquals(1, errors.size());
        assertTrue(errors.get(0).getError().contains("field: name is not an Array"));
    }

    /* ----------------------------------------------------------------------
     * 12. ApplyDelta – ARRAY_RESIZE success
     * ---------------------------------------------------------------------- */
    @Test
    public void testApplyDeltaArrayResizeSuccess() {
        Sample src = new Sample(1);
        src.numbers = new int[]{1, 2, 3};

        Delta delta = new Delta(1L, "numbers", "(123)", src.numbers, null, 5);
        delta.setCmd(Command.ARRAY_RESIZE);

        List<DeltaError> errors = GraphComparator.applyDelta(src,
                Collections.singletonList(delta), ID_FETCHER,
                GraphComparator.getJavaDeltaProcessor());

        assertTrue(errors.isEmpty());
        assertEquals(5, src.numbers.length);
        assertArrayEquals(new int[]{1, 2, 3, 0, 0}, src.numbers);
    }

    /* ----------------------------------------------------------------------
     * 13. ApplyDelta – ARRAY_RESIZE with negative optionalKey (exception)
     * ---------------------------------------------------------------------- */
    @Test
    public void testApplyDeltaArrayResizeInvalidKey() {
        Sample src = new Sample(1);
        src.numbers = new int[]{1, 2};

        Delta delta = new Delta(1L, "numbers", "(123)", src.numbers, null, -1);
        delta.setCmd(Command.ARRAY_RESIZE);

        List<DeltaError> errors = GraphComparator.applyDelta(src,
                Collections.singletonList(delta), ID_FETCHER,
                GraphComparator.getJavaDeltaProcessor());

        assertEquals(1, errors.size());
        assertTrue(errors.get(0).getError().contains("must be a integer value 0 or greater"));
    }

    /* ----------------------------------------------------------------------
     * 14. ApplyDelta – Set add / remove
     * ---------------------------------------------------------------------- */
    @Test
    public void testApplyDeltaSetAddRemove() {
        Sample src = new Sample(1);
        src.intSet = new HashSet<>(Arrays.asList(1, 2));

        Delta add = new Delta(1L, "intSet", "(123).add", null, 3, null);
        add.setCmd(Command.SET_ADD);
        Delta remove = new Delta(1L, "intSet", "(123).remove", 2, null, null);
        remove.setCmd(Command.SET_REMOVE);

        List<DeltaError> errors = GraphComparator.applyDelta(src,
                Arrays.asList(add, remove), ID_FETCHER,
                GraphComparator.getJavaDeltaProcessor());

        assertTrue(errors.isEmpty());
        assertTrue(src.intSet.containsAll(Arrays.asList(1, 3)));
        assertFalse(src.intSet.contains(2));
    }

    /* ----------------------------------------------------------------------
     * 15. ApplyDelta – Map put / remove
     * ---------------------------------------------------------------------- */
    @Test
    public void testApplyDeltaMapPutRemove() {
        Sample src = new Sample(1);
        src.map = new HashMap<>();
        src.map.put("a", 1);
        src.map.put("b", 2);

        Delta put = new Delta(1L, "map", "(123)['c']", null, 3, "c");
        put.setCmd(Command.MAP_PUT);
        Delta remove = new Delta(1L, "map", "(123)['b']", 2, null, "b");
        remove.setCmd(Command.MAP_REMOVE);

        List<DeltaError> errors = GraphComparator.applyDelta(src,
                Arrays.asList(put, remove), ID_FETCHER,
                GraphComparator.getJavaDeltaProcessor());

        assertTrue(errors.isEmpty());
        assertEquals(Integer.valueOf(1), src.map.get("a"));
        assertEquals(Integer.valueOf(3), src.map.get("c"));
        assertFalse(src.map.containsKey("b"));
    }

    /* ----------------------------------------------------------------------
     * 16. ApplyDelta – List resize and set element
     * ---------------------------------------------------------------------- */
    @Test
    public void testApplyDeltaListResizeAndSet() {
        Sample src = new Sample(1);
        src.strList = new ArrayList<>(Arrays.asList("x", "y"));

        Delta resize = new Delta(1L, "strList", "(123)", src.strList, null, 4);
        resize.setCmd(Command.LIST_RESIZE);
        Delta set = new Delta(1L, "strList", "(123){2}", null, "z", 2);
        set.setCmd(Command.LIST_SET_ELEMENT);

        List<DeltaError> errors = GraphComparator.applyDelta(src,
                Arrays.asList(resize, set), ID_FETCHER,
                GraphComparator.getJavaDeltaProcessor());

        assertTrue(errors.isEmpty());
        assertEquals(4, src.strList.size());
        assertEquals("z", src.strList.get(2));
        assertNull(src.strList.get(3));
    }

    /* ----------------------------------------------------------------------
     * 17. ApplyDelta – OBJECT_ASSIGN_FIELD success and missing field error
     * ---------------------------------------------------------------------- */
    @Test
    public void testApplyDeltaObjectAssignField() {
        Sample src = new Sample(1);
        src.name = "old";

        // successful assignment
        Delta assign = new Delta(1L, "name", "(123).name", "old", "new", null);
        assign.setCmd(Command.OBJECT_ASSIGN_FIELD);
        List<DeltaError> errors1 = GraphComparator.applyDelta(src,
                Collections.singletonList(assign), ID_FETCHER,
                GraphComparator.getJavaDeltaProcessor());

        assertTrue(errors1.isEmpty());
        assertEquals("new", src.name);

        // attempt to assign to a non‑existent field
        Delta bad = new Delta(1L, "nonexistent", "(123).nonexistent", null, "x", null);
        bad.setCmd(Command.OBJECT_ASSIGN_FIELD);
        List<DeltaError> errors2 = GraphComparator.applyDelta(src,
                Collections.singletonList(bad), ID_FETCHER,
                GraphComparator.getJavaDeltaProcessor());

        assertEquals(1, errors2.size());
        assertTrue(errors2.get(0).getError().contains("field name missing"));
    }

    /* ----------------------------------------------------------------------
     * 18. ApplyDelta – OBJECT_ORPHAN (no operation, should be no error)
     * ---------------------------------------------------------------------- */
    @Test
    public void testApplyDeltaObjectOrphanNoError() {
        Sample src = new Sample(1);
        src.name = "keep";

        Delta orphan = new Delta(99L, null, "", null, null, null);
        orphan.setCmd(Command.OBJECT_ORPHAN);

        List<DeltaError> errors = GraphComparator.applyDelta(src,
                Collections.singletonList(orphan), ID_FETCHER,
                GraphComparator.getJavaDeltaProcessor());

        assertTrue(errors.isEmpty());
    }
}
