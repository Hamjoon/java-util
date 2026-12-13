package com.cedarsoftware.util;

import org.junit.Test;
import org.junit.Before;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Field;
import java.util.*;

public class GraphComparatorTest {

    /* -------------------------------------------------------------
     * Helper POJOs used in the tests
     * ------------------------------------------------------------- */
    public static class SimpleNode {
        public Long id;
        public String name;
        public int[] numbers;
        public Set<String> tags;
        public Map<String, Integer> scores;
        public List<String> notes;

        public SimpleNode(Long id) {
            this.id = id;
        }
    }

    private GraphComparator.ID idFetcher;

    @Before
    public void setUp() {
        // ID fetcher that simply returns the public field "id"
        idFetcher = new GraphComparator.ID() {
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
    }

    /* -------------------------------------------------------------
     * 1. Basic compare – logical primitive mismatch
     * ------------------------------------------------------------- */
    @Test
    public void testCompareLogicalPrimitiveDifference() {
        String src = "hello";
        String tgt = "world";

        List<GraphComparator.Delta> deltas = GraphComparator.compare(src, tgt, idFetcher);
        assertThat(deltas, hasSize(1));
        GraphComparator.Delta d = deltas.get(0);
        assertEquals(GraphComparator.Delta.Command.OBJECT_ASSIGN_FIELD, d.getCmd());
        assertEquals(src, d.getSourceValue());
        assertEquals(tgt, d.getTargetValue());
    }

    /* -------------------------------------------------------------
     * 2. Compare arrays – resize + element set
     * ------------------------------------------------------------- */
    @Test
    public void testCompareArrayResizeAndSetElement() {
        int[] src = {1, 2, 3};
        int[] tgt = {1, 9, 3, 4};

        List<GraphComparator.Delta> deltas = GraphComparator.compare(src, tgt, idFetcher);
        // Expect one resize and two set element deltas (index 1 changed, index 3 added)
        assertThat(deltas, hasSize(3));

        boolean resizeSeen = false;
        boolean setIdx1 = false;
        boolean setIdx3 = false;
        for (GraphComparator.Delta d : deltas) {
            if (d.getCmd() == GraphComparator.Delta.Command.ARRAY_RESIZE) {
                resizeSeen = true;
                assertEquals(4, d.getOptionalKey());
            } else if (d.getCmd() == GraphComparator.Delta.Command.ARRAY_SET_ELEMENT) {
                int idx = (Integer) d.getOptionalKey();
                if (idx == 1) {
                    setIdx1 = true;
                    assertEquals(2, d.getSourceValue());
                    assertEquals(9, d.getTargetValue());
                } else if (idx == 3) {
                    setIdx3 = true;
                    assertNull(d.getSourceValue());
                    assertEquals(4, d.getTargetValue());
                }
            }
        }
        assertTrue(resizeSeen);
        assertTrue(setIdx1);
        assertTrue(setIdx3);
    }

    /* -------------------------------------------------------------
     * 3. Compare Sets – add and remove
     * ------------------------------------------------------------- */
    @Test
    public void testCompareSetAddRemove() {
        Set<String> src = new HashSet<>(Arrays.asList("a", "b"));
        Set<String> tgt = new HashSet<>(Arrays.asList("b", "c"));

        List<GraphComparator.Delta> deltas = GraphComparator.compare(src, tgt, idFetcher);
        // Expect one remove (a) and one add (c)
        assertThat(deltas, hasSize(2));

        boolean removedA = false, addedC = false;
        for (GraphComparator.Delta d : deltas) {
            if (d.getCmd() == GraphComparator.Delta.Command.SET_REMOVE) {
                assertEquals("a", d.getSourceValue());
                removedA = true;
            } else if (d.getCmd() == GraphComparator.Delta.Command.SET_ADD) {
                assertEquals("c", d.getTargetValue());
                addedC = true;
            }
        }
        assertTrue(removedA);
        assertTrue(addedC);
    }

    /* -------------------------------------------------------------
     * 4. Compare Maps – put and remove
     * ------------------------------------------------------------- */
    @Test
    public void testCompareMapPutRemove() {
        Map<String, Integer> src = new HashMap<>();
        src.put("x", 1);
        src.put("y", 2);

        Map<String, Integer> tgt = new HashMap<>();
        tgt.put("y", 2); // unchanged
        tgt.put("z", 3); // new entry

        List<GraphComparator.Delta> deltas = GraphComparator.compare(src, tgt, idFetcher);
        // Expect one remove (key x) and one put (key z)
        assertThat(deltas, hasSize(2));

        boolean removedX = false, putZ = false;
        for (GraphComparator.Delta d : deltas) {
            if (d.getCmd() == GraphComparator.Delta.Command.MAP_REMOVE) {
                assertEquals("x", d.getOptionalKey());
                assertEquals(1, d.getSourceValue());
                removedX = true;
            } else if (d.getCmd() == GraphComparator.Delta.Command.MAP_PUT) {
                assertEquals("z", d.getOptionalKey());
                assertEquals(3, d.getTargetValue());
                putZ = true;
            }
        }
        assertTrue(removedX);
        assertTrue(putZ);
    }

    /* -------------------------------------------------------------
     * 5. Orphan detection – node present only in source
     * ------------------------------------------------------------- */
    @Test
    public void testOrphanDetection() {
        SimpleNode src = new SimpleNode(1L);
        SimpleNode tgt = new SimpleNode(2L); // different id, not an orphan of src

        List<GraphComparator.Delta> deltas = GraphComparator.compare(src, tgt, idFetcher);
        // Expect OBJECT_ASSIGN_FIELD for root id mismatch and OBJECT_ORPHAN for src node
        boolean orphanSeen = false;
        for (GraphComparator.Delta d : deltas) {
            if (d.getCmd() == GraphComparator.Delta.Command.OBJECT_ORPHAN) {
                orphanSeen = true;
                assertEquals(1L, d.getId());
            }
        }
        assertTrue(orphanSeen);
    }

    /* -------------------------------------------------------------
     * 6. applyDelta – successful ARRAY_SET_ELEMENT
     * ------------------------------------------------------------- */
    @Test
    public void testApplyDeltaArraySetElementSuccess() throws Exception {
        // Object with an int[] field
        class Container {
            public int[] data = {5, 6, 7};
        }
        Container container = new Container();

        // Build delta to set index 1 to 99
        GraphComparator.Delta delta = new GraphComparator.Delta(
                0L,               // dummy id (not used for root)
                "data",           // field name
                "(root).data[1]", // srcPtr (any string)
                container.data[1],
                99,
                1                // optionalKey = index
        );
        delta.setCmd(GraphComparator.Delta.Command.ARRAY_SET_ELEMENT);

        List<GraphComparator.Delta> commands = Collections.singletonList(delta);
        List<GraphComparator.DeltaError> errors = GraphComparator.applyDelta(
                container,
                commands,
                idFetcher,
                GraphComparator.getJavaDeltaProcessor()
        );

        assertTrue(errors.isEmpty());
        assertArrayEquals(new int[]{5, 99, 7}, container.data);
    }

    /* -------------------------------------------------------------
     * 7. applyDelta – ARRAY_SET_ELEMENT out of bounds → error
     * ------------------------------------------------------------- */
    @Test
    public void testApplyDeltaArraySetElementOutOfBounds() {
        class Container {
            public int[] data = {1, 2};
        }
        Container container = new Container();

        GraphComparator.Delta delta = new GraphComparator.Delta(
                0L, "data", "(root).data[5]", null, 42, 5);
        delta.setCmd(GraphComparator.Delta.Command.ARRAY_SET_ELEMENT);

        List<GraphComparator.DeltaError> errors = GraphComparator.applyDelta(
                container,
                Collections.singletonList(delta),
                idFetcher,
                GraphComparator.getJavaDeltaProcessor()
        );

        assertThat(errors, hasSize(1));
        GraphComparator.DeltaError err = errors.get(0);
        assertThat(err.getError(), containsString("index out of bounds"));
        assertEquals(delta, err);
    }

    /* -------------------------------------------------------------
     * 8. applyDelta – OBJECT_ASSIGN_FIELD success
     * ------------------------------------------------------------- */
    @Test
    public void testApplyDeltaObjectAssignFieldSuccess() {
        class Bean {
            public String text = "old";
        }
        Bean bean = new Bean();

        GraphComparator.Delta delta = new GraphComparator.Delta(
                0L, "text", "(root).text", bean.text, "new", null);
        delta.setCmd(GraphComparator.Delta.Command.OBJECT_ASSIGN_FIELD);

        List<GraphComparator.DeltaError> errors = GraphComparator.applyDelta(
                bean,
                Collections.singletonList(delta),
                idFetcher,
                GraphComparator.getJavaDeltaProcessor()
        );

        assertTrue(errors.isEmpty());
        assertEquals("new", bean.text);
    }

    /* -------------------------------------------------------------
     * 9. applyDelta – missing field → error
     * ------------------------------------------------------------- */
    @Test
    public void testApplyDeltaMissingFieldError() {
        class Bean {
            public String existing = "ok";
        }
        Bean bean = new Bean();

        GraphComparator.Delta delta = new GraphComparator.Delta(
                0L, "nonexistent", "(root).nonexistent", null, "value", null);
        delta.setCmd(GraphComparator.Delta.Command.OBJECT_ASSIGN_FIELD);

        List<GraphComparator.DeltaError> errors = GraphComparator.applyDelta(
                bean,
                Collections.singletonList(delta),
                idFetcher,
                GraphComparator.getJavaDeltaProcessor()
        );

        assertThat(errors, hasSize(1));
        GraphComparator.DeltaError err = errors.get(0);
        assertThat(err.getError(), containsString("field name missing"));
        assertEquals(delta, err);
    }

    /* -------------------------------------------------------------
     * 10. Delta equals / hashCode based on srcPtr
     * ------------------------------------------------------------- */
    @Test
    public void testDeltaEqualsAndHashCode() {
        GraphComparator.Delta d1 = new GraphComparator.Delta(1L, "f", "ptr", null, null, null);
        d1.setCmd(GraphComparator.Delta.Command.OBJECT_ASSIGN_FIELD);
        GraphComparator.Delta d2 = new GraphComparator.Delta(2L, "g", "ptr", null, null, null);
        d2.setCmd(GraphComparator.Delta.Command.OBJECT_ORPHAN);

        assertEquals(d1, d2); // same srcPtr => equal
        assertEquals(d1.hashCode(), d2.hashCode());

        GraphComparator.Delta d3 = new GraphComparator.Delta(3L, "h", "different", null, null, null);
        assertNotEquals(d1, d3);
    }

    /* -------------------------------------------------------------
     * 11. DeltaError toString includes error message
     * ------------------------------------------------------------- */
    @Test
    public void testDeltaErrorToString() {
        GraphComparator.Delta base = new GraphComparator.Delta(5L, "fld", "ptr", "src", "tgt", null);
        base.setCmd(GraphComparator.Delta.Command.OBJECT_ASSIGN_FIELD);
        GraphComparator.DeltaError err = new GraphComparator.DeltaError("boom!", base);
        String s = err.toString();
        assertThat(s, containsString("boom!"));
        assertThat(s, containsString("OBJECT_ASSIGN_FIELD"));
    }

    /* -------------------------------------------------------------
     * 12. Command.fromName – valid and invalid inputs
     * ------------------------------------------------------------- */
    @Test
    public void testCommandFromNameValid() {
        GraphComparator.Delta.Command cmd = GraphComparator.Delta.Command.fromName("array.setElement");
        assertEquals(GraphComparator.Delta.Command.ARRAY_SET_ELEMENT, cmd);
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
        GraphComparator.Delta.Command.fromName("unknown.command");
    }

    /* -------------------------------------------------------------
     * 13. applyDelta – unknown command (null) produces error entry
     * ------------------------------------------------------------- */
    @Test
    public void testApplyDeltaUnknownCommand() {
        class Dummy { public String field = "x"; }
        Dummy dummy = new Dummy();

        GraphComparator.Delta delta = new GraphComparator.Delta(
                0L, "field", "(root).field", "x", "y", null);
        // leave cmd null to trigger default case
        List<GraphComparator.DeltaError> errors = GraphComparator.applyDelta(
                dummy,
                Collections.singletonList(delta),
                idFetcher,
                GraphComparator.getJavaDeltaProcessor()
        );

        assertThat(errors, hasSize(1));
        assertThat(errors.get(0).getError(), containsString("Unknown command"));
    }

    /* -------------------------------------------------------------
     * 14. compare – handling of custom Collection that is not List/Set
     * ------------------------------------------------------------- */
    @Test(expected = RuntimeException.class)
    public void testCompareCustomCollectionThrows() {
        class CustomCollection<E> extends AbstractCollection<E> {
            @Override
            public Iterator<E> iterator() { return Collections.emptyIterator(); }
            @Override
            public int size() { return 0; }
        }

        CustomCollection<String> src = new CustomCollection<>();
        CustomCollection<String> tgt = new CustomCollection<>();

        // The compare method should hit the "custom Collection" branch and throw.
        GraphComparator.compare(src, tgt, idFetcher);
    }
}
