package com.cedarsoftware.util;

import org.junit.Test;
import org.junit.Before;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Field;
import java.util.*;

public class GraphComparatorTest {

    /** Simple POJO used for graph comparison tests. */
    public static class Node {
        public Long id;
        public int[] numbers;
        public List<Integer> numberList;
        public Set<String> tags;
        public Map<String, Integer> scores;
        public String name;

        public Node(Long id) {
            this.id = id;
        }
    }

    /** ID implementation that uses the public `id` field of Node. */
    private static final GraphComparator.ID NODE_ID_FETCHER = new GraphComparator.ID() {
        @Override
        public Object getId(Object objectToId) {
            return ((Node) objectToId).id;
        }
    };

    private Node source;
    private Node target;

    @Before
    public void setUp() {
        source = new Node(1L);
        source.numbers = new int[]{1, 2, 3};
        source.numberList = new ArrayList<>(Arrays.asList(10, 20));
        source.tags = new HashSet<>(Arrays.asList("alpha", "beta"));
        source.scores = new HashMap<>();
        source.scores.put("math", 90);
        source.name = "source";

        target = new Node(1L);
        // array resized + element changed
        target.numbers = new int[]{1, 99, 3, 4};
        // list element changed and one element added
        target.numberList = new ArrayList<>(Arrays.asList(10, 30, 40));
        // one tag removed, one added
        target.tags = new HashSet<>(Arrays.asList("beta", "gamma"));
        // map entry changed, one added, one removed
        target.scores = new HashMap<>();
        target.scores.put("math", 95);      // changed value
        target.scores.put("science", 85);   // new entry
        // name changed
        target.name = "target";
    }

    // ----------------------------------------------------------------------
    // 1. List public methods of GraphComparator (including inner public types)
    // ----------------------------------------------------------------------
    /*
     * public static List<Delta> compare(Object source, Object target, final ID idFetcher)
     * public static List<DeltaError> applyDelta(Object source, List<Delta> commands,
     *                                          final ID idFetcher, DeltaProcessor deltaProcessor,
     *                                          boolean ... failFast)
     * public static DeltaProcessor getJavaDeltaProcessor()
     *
     * public static class Delta implements Serializable { ... }
     * public static class DeltaError extends Delta { ... }
     * public interface ID { Object getId(Object objectToId); }
     * public enum Command { ...; public static Command fromName(String name); }
     */

    // ----------------------------------------------------------------------
    // 2. Basic functionality tests for compare()
    // ----------------------------------------------------------------------
    @Test
    public void testCompareBasicDifferences() {
        List<GraphComparator.Delta> deltas = GraphComparator.compare(source, target, NODE_ID_FETCHER);

        // Expect deltas for:
        // - ARRAY_RESIZE (numbers array length change)
        // - ARRAY_SET_ELEMENT (numbers[1] changed, numbers[3] added)
        // - LIST_RESIZE (list size change)
        // - LIST_SET_ELEMENT (list[1] changed, list[2] added)
        // - SET_REMOVE (remove "alpha")
        // - SET_ADD (add "gamma")
        // - MAP_PUT (math score change, science new entry)
        // - MAP_REMOVE (no removal in this scenario)
        // - OBJECT_ASSIGN_FIELD (name change)
        // - OBJECT_ORPHAN (none expected)

        Set<GraphComparator.Delta.Command> cmds = new HashSet<>();
        for (GraphComparator.Delta d : deltas) {
            cmds.add(d.getCmd());
        }

        assertTrue(cmds.contains(GraphComparator.Delta.Command.ARRAY_RESIZE));
        assertTrue(cmds.contains(GraphComparator.Delta.Command.ARRAY_SET_ELEMENT));
        assertTrue(cmds.contains(GraphComparator.Delta.Command.LIST_RESIZE));
        assertTrue(cmds.contains(GraphComparator.Delta.Command.LIST_SET_ELEMENT));
        assertTrue(cmds.contains(GraphComparator.Delta.Command.SET_REMOVE));
        assertTrue(cmds.contains(GraphComparator.Delta.Command.SET_ADD));
        assertTrue(cmds.contains(GraphComparator.Delta.Command.MAP_PUT));
        assertTrue(cmds.contains(GraphComparator.Delta.Command.OBJECT_ASSIGN_FIELD));

        // Verify specific optionalKey values for resize commands
        GraphComparator.Delta arrayResize = findDelta(deltas, GraphComparator.Delta.Command.ARRAY_RESIZE);
        assertNotNull(arrayResize);
        assertEquals(4, arrayResize.getOptionalKey()); // target array length

        GraphComparator.Delta listResize = findDelta(deltas, GraphComparator.Delta.Command.LIST_RESIZE);
        assertNotNull(listResize);
        assertEquals(3, listResize.getOptionalKey()); // target list size
    }

    private GraphComparator.Delta findDelta(List<GraphComparator.Delta> list, GraphComparator.Delta.Command cmd) {
        for (GraphComparator.Delta d : list) {
            if (cmd.equals(d.getCmd())) {
                return d;
            }
        }
        return null;
    }

    // ----------------------------------------------------------------------
    // 3. Edge case: source null, target non‑null
    // ----------------------------------------------------------------------
    @Test
    public void testCompareSourceNull() {
        Node tgt = new Node(2L);
        tgt.name = "onlyTarget";

        List<GraphComparator.Delta> deltas = GraphComparator.compare(null, tgt, NODE_ID_FETCHER);
        assertEquals(1, deltas.size());
        GraphComparator.Delta d = deltas.get(0);
        assertEquals(GraphComparator.Delta.Command.OBJECT_ASSIGN_FIELD, d.getCmd());
        assertNull(d.getSourceValue());
        assertEquals(tgt, d.getTargetValue());
    }

    // ----------------------------------------------------------------------
    // 4. Edge case: different non‑collection class types
    // ----------------------------------------------------------------------
    @Test
    public void testCompareDifferentClassTypes() {
        String src = "string";
        Integer tgt = 5;
        List<GraphComparator.Delta> deltas = GraphComparator.compare(src, tgt, NODE_ID_FETCHER);
        assertEquals(1, deltas.size());
        GraphComparator.Delta d = deltas.get(0);
        assertEquals(GraphComparator.Delta.Command.OBJECT_FIELD_TYPE_CHANGED, d.getCmd());
    }

    // ----------------------------------------------------------------------
    // 5. Command.fromName() normal and error cases
    // ----------------------------------------------------------------------
    @Test
    public void testCommandFromNameValid() {
        GraphComparator.Delta.Command cmd = GraphComparator.Delta.Command.fromName("array.setElement");
        assertEquals(GraphComparator.Delta.Command.ARRAY_SET_ELEMENT, cmd);

        // case‑insensitivity
        assertEquals(GraphComparator.Delta.Command.MAP_PUT,
                GraphComparator.Delta.Command.fromName("MaP.PuT"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCommandFromNameNull() {
        GraphComparator.Delta.Command.fromName(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCommandFromNameEmpty() {
        GraphComparator.Delta.Command.fromName("   ");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCommandFromNameUnknown() {
        GraphComparator.Delta.Command.fromName("not.a.real.command");
    }

    // ----------------------------------------------------------------------
    // 6. applyDelta() – successful mutation using JavaDeltaProcessor
    // ----------------------------------------------------------------------
    @Test
    public void testApplyDeltaSuccess() throws Exception {
        // Produce deltas from compare()
        List<GraphComparator.Delta> deltas = GraphComparator.compare(source, target, NODE_ID_FETCHER);
        // Apply them
        List<GraphComparator.DeltaError> errors = GraphComparator.applyDelta(source, deltas,
                NODE_ID_FETCHER, GraphComparator.getJavaDeltaProcessor());

        assertTrue(errors.isEmpty());

        // Verify mutations
        assertArrayEquals(new int[]{1, 99, 3, 4}, source.numbers);
        assertEquals(Arrays.asList(10, 30, 40), source.numberList);
        assertThat(source.tags, containsInAnyOrder("beta", "gamma"));
        assertEquals(Integer.valueOf(95), source.scores.get("math"));
        assertEquals(Integer.valueOf(85), source.scores.get("science"));
        assertEquals("target", source.name);
    }

    // ----------------------------------------------------------------------
    // 7. applyDelta() – error handling (missing field)
    // ----------------------------------------------------------------------
    @Test
    public void testApplyDeltaMissingFieldError() {
        // Create a delta that refers to a non‑existent field
        GraphComparator.Delta bogus = new GraphComparator.Delta(1L, "nonExistent", "-root-", null, "value", null);
        bogus.setCmd(GraphComparator.Delta.Command.OBJECT_ASSIGN_FIELD);
        List<GraphComparator.Delta> list = Collections.singletonList(bogus);

        List<GraphComparator.DeltaError> errors = GraphComparator.applyDelta(source, list,
                NODE_ID_FETCHER, GraphComparator.getJavaDeltaProcessor());

        assertEquals(1, errors.size());
        GraphComparator.DeltaError err = errors.get(0);
        assertTrue(err.getError().contains("field name missing"));
        assertEquals(bogus, err.getId()); // the delta that caused the error is kept inside
    }

    // ----------------------------------------------------------------------
    // 8. applyDelta() – error handling (source object not found)
    // ----------------------------------------------------------------------
    @Test
    public void testApplyDeltaSourceNotFoundError() {
        // Delta refers to an id that does not exist in the source graph
        GraphComparator.Delta missing = new GraphComparator.Delta(999L, "name", "-root-", null, "new", null);
        missing.setCmd(GraphComparator.Delta.Command.OBJECT_ASSIGN_FIELD);
        List<GraphComparator.Delta> list = Collections.singletonList(missing);

        List<GraphComparator.DeltaError> errors = GraphComparator.applyDelta(source, list,
                NODE_ID_FETCHER, GraphComparator.getJavaDeltaProcessor());

        assertEquals(1, errors.size());
        assertTrue(errors.get(0).getError().contains("source object not found"));
    }

    // ----------------------------------------------------------------------
    // 9. applyDelta() – failFast behavior
    // ----------------------------------------------------------------------
    @Test
    public void testApplyDeltaFailFastStopsAfterFirstError() {
        // Two deltas: first is bogus, second would be valid if reached
        GraphComparator.Delta bad = new GraphComparator.Delta(1L, "noSuchField", "-root-", null, "x", null);
        bad.setCmd(GraphComparator.Delta.Command.OBJECT_ASSIGN_FIELD);
        GraphComparator.Delta good = new GraphComparator.Delta(1L, "name", "-root-", source.name, "newName", null);
        good.setCmd(GraphComparator.Delta.Command.OBJECT_ASSIGN_FIELD);
        List<GraphComparator.Delta> list = Arrays.asList(bad, good);

        List<GraphComparator.DeltaError> errors = GraphComparator.applyDelta(source, list,
                NODE_ID_FETCHER, GraphComparator.getJavaDeltaProcessor(), true); // failFast = true

        // Only the first error should be reported
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).getError().contains("field name missing"));
        // Ensure the second delta was NOT applied
        assertEquals("source", source.name);
    }

    // ----------------------------------------------------------------------
    // 10. Delta equals / hashCode based on srcPtr
    // ----------------------------------------------------------------------
    @Test
    public void testDeltaEqualsAndHashCode() {
        GraphComparator.Delta d1 = new GraphComparator.Delta(1L, "field", "ptr", null, null, null);
        GraphComparator.Delta d2 = new GraphComparator.Delta(2L, "other", "ptr", null, null, null);
        GraphComparator.Delta d3 = new GraphComparator.Delta(3L, "field", "different", null, null, null);

        assertEquals(d1, d2);
        assertNotEquals(d1, d3);
        assertEquals(d1.hashCode(), d2.hashCode());
        assertNotEquals(d1.hashCode(), d3.hashCode());
    }

    // ----------------------------------------------------------------------
    // 11. DeltaError toString includes error message
    // ----------------------------------------------------------------------
    @Test
    public void testDeltaErrorToString() {
        GraphComparator.Delta base = new GraphComparator.Delta(1L, "field", "ptr", null, null, null);
        GraphComparator.DeltaError err = new GraphComparator.DeltaError("boom!", base);
        String s = err.toString();
        assertThat(s, containsString("boom!"));
        assertThat(s, containsString("Delta"));
    }
}
