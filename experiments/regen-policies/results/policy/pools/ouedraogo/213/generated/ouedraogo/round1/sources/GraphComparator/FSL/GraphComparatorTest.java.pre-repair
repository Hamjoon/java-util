package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Field;
import java.util.*;

public class GraphComparatorTest {

    /* --------------------------------------------------------------
     * Helper classes used in the tests
     * -------------------------------------------------------------- */
    public static class IdBean {
        public Long id;
        public String name;
        public int[] numbers;
        public Set<String> tags;
        public Map<String, Integer> scores;
        public List<String> items;

        public IdBean(Long id) {
            this.id = id;
        }
    }

    /* --------------------------------------------------------------
     * ID fetcher implementation for the test beans
     * -------------------------------------------------------------- */
    private static final GraphComparator.ID ID_FETCHER = new GraphComparator.ID() {
        @Override
        public Object getId(Object objectToId) {
            try {
                Field f = objectToId.getClass().getDeclaredField("id");
                f.setAccessible(true);
                return f.get(objectToId);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    };

    /* --------------------------------------------------------------
     * 1. Delta equality / hashCode / toString
     * -------------------------------------------------------------- */
    @Test
    public void testDeltaEqualityAndHashCode() {
        GraphComparator.Delta d1 = new GraphComparator.Delta(1L, "field", "ptr", "src", "tgt", null);
        GraphComparator.Delta d2 = new GraphComparator.Delta(2L, "other", "ptr", "a", "b", null);
        GraphComparator.Delta d3 = new GraphComparator.Delta(1L, "field", "different", "src", "tgt", null);

        assertEquals(d1, d2); // same srcPtr -> equal
        assertEquals(d1.hashCode(), d2.hashCode());
        assertNotEquals(d1, d3);
        assertThat(d1.toString(), containsString("fieldName='field'"));
    }

    /* --------------------------------------------------------------
     * 2. Command.fromName – valid and invalid inputs
     * -------------------------------------------------------------- */
    @Test
    public void testCommandFromNameValid() {
        assertEquals(GraphComparator.Delta.Command.OBJECT_ASSIGN_FIELD,
                GraphComparator.Delta.Command.fromName("object.assignfield"));
        assertEquals(GraphComparator.Delta.Command.SET_ADD,
                GraphComparator.Delta.Command.fromName("set.add"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCommandFromNameInvalid() {
        GraphComparator.Delta.Command.fromName("non.existing");
    }

    /* --------------------------------------------------------------
     * 3. Primitive field change generates OBJECT_ASSIGN_FIELD delta
     * -------------------------------------------------------------- */
    @Test
    public void testComparePrimitiveFieldChange() {
        IdBean src = new IdBean(1L);
        src.name = "Alice";

        IdBean tgt = new IdBean(1L);
        tgt.name = "Bob";

        List<GraphComparator.Delta> deltas = GraphComparator.compare(src, tgt, ID_FETCHER);
        assertThat(deltas, hasSize(1));
        GraphComparator.Delta d = deltas.get(0);
        assertEquals(GraphComparator.Delta.Command.OBJECT_ASSIGN_FIELD, d.getCmd());
        assertEquals("name", d.getFieldName());
        assertEquals("Alice", d.getSourceValue());
        assertEquals("Bob", d.getTargetValue());
    }

    /* --------------------------------------------------------------
     * 4. Array comparison – resize and element set
     * -------------------------------------------------------------- */
    @Test
    public void testCompareArrayResizeAndSet() {
        IdBean src = new IdBean(1L);
        src.numbers = new int[]{1, 2};

        IdBean tgt = new IdBean(1L);
        tgt.numbers = new int[]{1, 3, 4};

        List<GraphComparator.Delta> deltas = GraphComparator.compare(src, tgt, ID_FETCHER);
        // Expect one resize + two set element deltas (index 1 changed, index 2 added)
        assertThat(deltas, hasSize(3));

        boolean resizeSeen = false;
        Set<Integer> setIndices = new HashSet<>();
        for (GraphComparator.Delta d : deltas) {
            if (d.getCmd() == GraphComparator.Delta.Command.ARRAY_RESIZE) {
                resizeSeen = true;
                assertEquals(3, d.getOptionalKey());
            } else if (d.getCmd() == GraphComparator.Delta.Command.ARRAY_SET_ELEMENT) {
                setIndices.add((Integer) d.getOptionalKey());
                if ((Integer) d.getOptionalKey() == 1) {
                    assertEquals(2, d.getSourceValue());
                    assertEquals(3, d.getTargetValue());
                }
                if ((Integer) d.getOptionalKey() == 2) {
                    assertNull(d.getSourceValue());
                    assertEquals(4, d.getTargetValue());
                }
            }
        }
        assertTrue(resizeSeen);
        assertThat(setIndices, containsInAnyOrder(1, 2));
    }

    /* --------------------------------------------------------------
     * 5. Set comparison – add and remove
     * -------------------------------------------------------------- */
    @Test
    public void testCompareSetAddRemove() {
        IdBean src = new IdBean(1L);
        src.tags = new HashSet<>(Arrays.asList("red", "green"));

        IdBean tgt = new IdBean(1L);
        tgt.tags = new HashSet<>(Arrays.asList("green", "blue"));

        List<GraphComparator.Delta> deltas = GraphComparator.compare(src, tgt, ID_FETCHER);
        // Expect one remove (red) and one add (blue)
        assertThat(deltas, hasSize(2));
        boolean addSeen = false, removeSeen = false;
        for (GraphComparator.Delta d : deltas) {
            if (d.getCmd() == GraphComparator.Delta.Command.SET_ADD) {
                addSeen = true;
                assertEquals("blue", d.getTargetValue());
            } else if (d.getCmd() == GraphComparator.Delta.Command.SET_REMOVE) {
                removeSeen = true;
                assertEquals("red", d.getSourceValue());
            }
        }
        assertTrue(addSeen && removeSeen);
    }

    /* --------------------------------------------------------------
     * 6. Map comparison – put and remove
     * -------------------------------------------------------------- */
    @Test
    public void testCompareMapPutRemove() {
        IdBean src = new IdBean(1L);
        src.scores = new HashMap<>();
        src.scores.put("a", 1);
        src.scores.put("b", 2);

        IdBean tgt = new IdBean(1L);
        tgt.scores = new HashMap<>();
        tgt.scores.put("a", 10); // changed value
        tgt.scores.put("c", 3);  // new entry

        List<GraphComparator.Delta> deltas = GraphComparator.compare(src, tgt, ID_FETCHER);
        // Expect: MAP_PUT for key "a", MAP_REMOVE for key "b", MAP_PUT for key "c"
        assertThat(deltas, hasSize(3));

        Set<GraphComparator.Delta.Command> cmds = new HashSet<>();
        Set<String> keys = new HashSet<>();
        for (GraphComparator.Delta d : deltas) {
            cmds.add(d.getCmd());
            keys.add((String) d.getOptionalKey());
        }
        assertTrue(cmds.containsAll(Arrays.asList(
                GraphComparator.Delta.Command.MAP_PUT,
                GraphComparator.Delta.Command.MAP_REMOVE)));
        assertTrue(keys.containsAll(Arrays.asList("a", "b", "c")));
    }

    /* --------------------------------------------------------------
     * 7. List comparison – resize and element set
     * -------------------------------------------------------------- */
    @Test
    public void testCompareListResizeAndSet() {
        IdBean src = new IdBean(1L);
        src.items = new ArrayList<>(Arrays.asList("one", "two"));

        IdBean tgt = new IdBean(1L);
        tgt.items = new ArrayList<>(Arrays.asList("one", "three", "four"));

        List<GraphComparator.Delta> deltas = GraphComparator.compare(src, tgt, ID_FETCHER);
        // Expect resize + two set element deltas (index 1 changed, index 2 added)
        assertThat(deltas, hasSize(3));

        boolean resizeSeen = false;
        Set<Integer> setIdx = new HashSet<>();
        for (GraphComparator.Delta d : deltas) {
            if (d.getCmd() == GraphComparator.Delta.Command.LIST_RESIZE) {
                resizeSeen = true;
                assertEquals(3, d.getOptionalKey());
            } else if (d.getCmd() == GraphComparator.Delta.Command.LIST_SET_ELEMENT) {
                setIdx.add((Integer) d.getOptionalKey());
                if ((Integer) d.getOptionalKey() == 1) {
                    assertEquals("two", d.getSourceValue());
                    assertEquals("three", d.getTargetValue());
                }
                if ((Integer) d.getOptionalKey() == 2) {
                    assertNull(d.getSourceValue());
                    assertEquals("four", d.getTargetValue());
                }
            }
        }
        assertTrue(resizeSeen);
        assertThat(setIdx, containsInAnyOrder(1, 2));
    }

    /* --------------------------------------------------------------
     * 8. ApplyDelta – successful mutation of source to match target
     * -------------------------------------------------------------- */
    @Test
    public void testApplyDeltaMakesSourceEqualTarget() {
        // Build source object
        IdBean source = new IdBean(1L);
        source.name = "Alice";
        source.numbers = new int[]{5, 6};
        source.tags = new HashSet<>(Arrays.asList("x"));
        source.scores = new HashMap<>();
        source.scores.put("k1", 100);
        source.items = new ArrayList<>(Arrays.asList("a", "b"));

        // Build target object with several differences
        IdBean target = new IdBean(1L);
        target.name = "Bob";                     // primitive field change
        target.numbers = new int[]{5, 7, 8};     // array resize + element change
        target.tags = new HashSet<>(Arrays.asList("y")); // set replace
        target.scores = new HashMap<>();
        target.scores.put("k1", 200);            // map put (value changed)
        target.scores.put("k2", 300);            // map put (new key)
        target.items = new ArrayList<>(Arrays.asList("a", "c")); // list resize + element change

        // Generate deltas
        List<GraphComparator.Delta> deltas = GraphComparator.compare(source, target, ID_FETCHER);
        // Apply them
        List<GraphComparator.DeltaError> errors = GraphComparator.applyDelta(source, deltas,
                ID_FETCHER, GraphComparator.getJavaDeltaProcessor());

        assertTrue("No errors expected", errors.isEmpty());

        // Verify source now equals target (field‑by‑field)
        assertEquals(target.name, source.name);
        assertArrayEquals(target.numbers, source.numbers);
        assertEquals(target.tags, source.tags);
        assertEquals(target.scores, source.scores);
        assertEquals(target.items, source.items);
    }

    /* --------------------------------------------------------------
     * 9. ApplyDelta – error when field is missing
     * -------------------------------------------------------------- */
    @Test
    public void testApplyDeltaMissingFieldProducesError() {
        // Source object with a single field
        class Simple {
            public Long id = 1L;
            public String present = "ok";
        }
        Simple src = new Simple();
        Simple tgt = new Simple();
        tgt.present = "changed";

        // Manually craft a Delta that refers to a non‑existent field
        GraphComparator.Delta bogus = new GraphComparator.Delta(1L, "nonexistent", "ptr", "x", "y", null);
        bogus.setCmd(GraphComparator.Delta.Command.OBJECT_ASSIGN_FIELD);

        List<GraphComparator.DeltaError> errors = GraphComparator.applyDelta(src,
                Collections.singletonList(bogus), ID_FETCHER, GraphComparator.getJavaDeltaProcessor());

        assertThat(errors, hasSize(1));
        GraphComparator.DeltaError err = errors.get(0);
        assertThat(err.getError(), containsString("field name missing"));
        assertEquals(bogus, err.getSourceValue() == null ? null : err);
    }

    /* --------------------------------------------------------------
     * 10. DeltaError string representation
     * -------------------------------------------------------------- */
    @Test
    public void testDeltaErrorToString() {
        GraphComparator.Delta base = new GraphComparator.Delta(1L, "f", "p", "src", "tgt", null);
        base.setCmd(GraphComparator.Delta.Command.OBJECT_ASSIGN_FIELD);
        GraphComparator.DeltaError de = new GraphComparator.DeltaError("boom", base);
        assertThat(de.toString(), both(containsString("boom")).and(containsString("Delta {")));
    }
}
