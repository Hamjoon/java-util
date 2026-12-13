package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Field;
import java.util.*;

public class GraphComparatorTest {

    /* -------------------------------------------------------------
     * Helper classes used in the tests
     * ------------------------------------------------------------- */

    /** Simple POJO used as a graph node – has an explicit id field. */
    public static class SimpleNode {
        public long id;
        public String name;
        public SimpleNode child;   // to allow nested comparison

        public SimpleNode(long id, String name) {
            this.id = id;
            this.name = name;
        }
    }

    /** ID fetcher that returns the `id` field of SimpleNode, otherwise the
     *  object's identity hash code. */
    private static final GraphComparator.ID ID_FETCHER = new GraphComparator.ID() {
        @Override
        public Object getId(Object objectToId) {
            if (objectToId instanceof SimpleNode) {
                return ((SimpleNode) objectToId).id;
            }
            // fallback – use identity hash code (guaranteed non‑null)
            return System.identityHashCode(objectToId);
        }
    };

    /* -------------------------------------------------------------
     * 1. List all public methods of GraphComparator (reflection sanity test)
     * ------------------------------------------------------------- */
    @Test
    public void testPublicMethodSignatures() {
        Set<String> expected = new HashSet<>(Arrays.asList(
                "compare",
                "applyDelta",
                "getJavaDeltaProcessor"
        ));

        Set<String> actual = new HashSet<>();
        for (java.lang.reflect.Method m : GraphComparator.class.getDeclaredMethods()) {
            if (java.lang.reflect.Modifier.isPublic(m.getModifiers())) {
                actual.add(m.getName());
            }
        }
        assertTrue("Public methods should contain exactly the expected ones",
                actual.containsAll(expected) && expected.containsAll(actual));
    }

    /* -------------------------------------------------------------
     * 2. Basic compare tests
     * ------------------------------------------------------------- */

    @Test
    public void testCompareIdenticalPrimitives() {
        List<GraphComparator.Delta> deltas = GraphComparator.compare(42, 42, ID_FETCHER);
        assertTrue("No deltas expected when primitives are equal", deltas.isEmpty());
    }

    @Test
    public void testCompareNullSourceVsNonNullTarget() {
        List<GraphComparator.Delta> deltas = GraphComparator.compare(null, "hello", ID_FETCHER);
        assertEquals(1, deltas.size());
        GraphComparator.Delta d = deltas.get(0);
        assertEquals(GraphComparator.Delta.Command.OBJECT_ASSIGN_FIELD, d.getCmd());
        assertNull(d.getSourceValue());
        assertEquals("hello", d.getTargetValue());
    }

    @Test
    public void testCompareArrayResize() {
        int[] src = new int[]{1, 2, 3};
        int[] tgt = new int[]{1, 2, 3, 4, 5};

        List<GraphComparator.Delta> deltas = GraphComparator.compare(src, tgt, ID_FETCHER);

        // Expect one ARRAY_RESIZE delta and two ARRAY_SET_ELEMENT deltas for the new elems
        boolean hasResize = deltas.stream()
                .anyMatch(d -> d.getCmd() == GraphComparator.Delta.Command.ARRAY_RESIZE);
        assertTrue("Resize delta expected for differing array lengths", hasResize);

        long newSize = (Long) deltas.stream()
                .filter(d -> d.getCmd() == GraphComparator.Delta.Command.ARRAY_RESIZE)
                .findFirst()
                .get()
                .getOptionalKey();
        assertEquals(5L, newSize);
    }

    /* -------------------------------------------------------------
     * 3. Delta.Command.fromName edge cases
     * ------------------------------------------------------------- */

    @Test
    public void testDeltaCommandFromNameValid() {
        GraphComparator.Delta.Command cmd = GraphComparator.Delta.Command.fromName("array.setelement");
        assertEquals(GraphComparator.Delta.Command.ARRAY_SET_ELEMENT, cmd);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testDeltaCommandFromNameInvalid() {
        GraphComparator.Delta.Command.fromName("non.existent.command");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testDeltaCommandFromNameNull() {
        GraphComparator.Delta.Command.fromName(null);
    }

    /* -------------------------------------------------------------
     * 4. applyDelta success – OBJECT_ASSIGN_FIELD
     * ------------------------------------------------------------- */

    @Test
    public void testApplyDeltaObjectAssignFieldSuccess() throws Exception {
        SimpleNode node = new SimpleNode(1L, "oldName");
        // Build a delta that changes the 'name' field to "newName"
        GraphComparator.Delta delta = new GraphComparator.Delta(
                node.id,               // id of the object to modify
                "name",                // field name
                GraphComparator.ROOT, // srcPtr (not used by processor)
                node.name,             // source value (old)
                "newName",             // target value (new)
                null);                 // optionalKey not needed
        delta.setCmd(GraphComparator.Delta.Command.OBJECT_ASSIGN_FIELD);

        List<GraphComparator.Delta> cmds = Collections.singletonList(delta);
        GraphComparator.DeltaProcessor processor = GraphComparator.getJavaDeltaProcessor();

        List<GraphComparator.DeltaError> errors = GraphComparator.applyDelta(node, cmds, ID_FETCHER, processor);
        assertTrue("No errors expected when applying a valid OBJECT_ASSIGN_FIELD", errors.isEmpty());
        assertEquals("newName", node.name);
    }

    /* -------------------------------------------------------------
     * 5. applyDelta error – unknown field name
     * ------------------------------------------------------------- */

    @Test
    public void testApplyDeltaUnknownFieldError() {
        SimpleNode node = new SimpleNode(2L, "foo");
        GraphComparator.Delta delta = new GraphComparator.Delta(
                node.id,
                "nonExistentField",
                GraphComparator.ROOT,
                null,
                "bar",
                null);
        delta.setCmd(GraphComparator.Delta.Command.OBJECT_ASSIGN_FIELD);

        List<GraphComparator.Delta> cmds = Collections.singletonList(delta);
        GraphComparator.DeltaProcessor processor = GraphComparator.getJavaDeltaProcessor();

        List<GraphComparator.DeltaError> errors = GraphComparator.applyDelta(node, cmds, ID_FETCHER, processor);
        assertEquals(1, errors.size());
        GraphComparator.DeltaError err = errors.get(0);
        assertTrue(err.getError().contains("field name missing"));
        assertEquals(GraphComparator.Delta.Command.OBJECT_ASSIGN_FIELD, err.getCmd());
    }

    /* -------------------------------------------------------------
     * 6. applyDelta error – ARRAY_RESIZE on non‑array field
     * ------------------------------------------------------------- */

    public static class BeanWithList {
        public List<String> list = new ArrayList<>(Arrays.asList("a", "b"));
    }

    @Test
    public void testApplyDeltaArrayResizeWrongFieldError() {
        BeanWithList bean = new BeanWithList();

        GraphComparator.Delta delta = new GraphComparator.Delta(
                0L,                     // root id (bean has no id – use dummy)
                "list",                 // field is a List, not an array
                GraphComparator.ROOT,
                bean.list,
                null,
                5);                     // optionalKey = new size
        delta.setCmd(GraphComparator.Delta.Command.ARRAY_RESIZE);

        List<GraphComparator.Delta> cmds = Collections.singletonList(delta);
        GraphComparator.DeltaProcessor processor = GraphComparator.getJavaDeltaProcessor();

        List<GraphComparator.DeltaError> errors = GraphComparator.applyDelta(bean, cmds, ID_FETCHER, processor);
        assertEquals(1, errors.size());
        GraphComparator.DeltaError err = errors.get(0);
        assertTrue(err.getError().contains("field: list is not an Array [] type"));
        assertEquals(GraphComparator.Delta.Command.ARRAY_RESIZE, err.getCmd());
    }

    /* -------------------------------------------------------------
     * 7. applyDelta with failFast flag – should stop after first error
     * ------------------------------------------------------------- */

    @Test
    public void testApplyDeltaFailFastStopsAfterFirstError() {
        SimpleNode node = new SimpleNode(3L, "x");

        // First delta – valid change
        GraphComparator.Delta good = new GraphComparator.Delta(
                node.id, "name", GraphComparator.ROOT, node.name, "y", null);
        good.setCmd(GraphComparator.Delta.Command.OBJECT_ASSIGN_FIELD);

        // Second delta – will fail (unknown field)
        GraphComparator.Delta bad = new GraphComparator.Delta(
                node.id, "doesNotExist", GraphComparator.ROOT, null, "z", null);
        bad.setCmd(GraphComparator.Delta.Command.OBJECT_ASSIGN_FIELD);

        List<GraphComparator.Delta> cmds = Arrays.asList(good, bad);
        GraphComparator.DeltaProcessor processor = GraphComparator.getJavaDeltaProcessor();

        // failFast = true
        List<GraphComparator.DeltaError> errors = GraphComparator.applyDelta(
                node, cmds, ID_FETCHER, processor, true);

        // Only one error should be reported because processing stops after the first failure
        assertEquals(1, errors.size());
        assertEquals("y", node.name); // first delta applied
    }
}
