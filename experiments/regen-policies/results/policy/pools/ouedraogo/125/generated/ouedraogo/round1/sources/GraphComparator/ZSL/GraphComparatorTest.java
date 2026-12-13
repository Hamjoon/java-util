package com.cedarsoftware.util;

import com.cedarsoftware.util.GraphComparator;
import com.cedarsoftware.util.GraphComparator.Delta;
import com.cedarsoftware.util.GraphComparator.DeltaError;
import com.cedarsoftware.util.GraphComparator.DeltaProcessor;
import com.cedarsoftware.util.GraphComparator.ID;
import com.cedarsoftware.util.GraphComparator.Delta.Command;

import org.junit.Test;

import java.lang.reflect.Field;
import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class GraphComparatorTest {

    /** Simple POJO used for ID based graph comparison. */
    public static class TestNode {
        public Long id;                       // unique identifier
        public String name;                   // primitive field
        public int[] numbers;                 // array field
        public List<String> list;             // list field
        public Set<String> set;               // set field
        public Map<String, Integer> map;      // map field
        public TestNode child;                // reference to another node

        public TestNode(Long id) {
            this.id = id;
        }
    }

    /** ID fetcher that simply returns the Long id field of TestNode. */
    private static final ID TEST_ID_FETCHER = new ID() {
        @Override
        public Object getId(Object objectToId) {
            return ((TestNode) objectToId).id;
        }
    };

    /** Helper to build a node with given values. */
    private TestNode buildNode(Long id, String name, int[] numbers,
                               List<String> list, Set<String> set,
                               Map<String, Integer> map, TestNode child) {
        TestNode n = new TestNode(id);
        n.name = name;
        n.numbers = numbers;
        n.list = list;
        n.set = set;
        n.map = map;
        n.child = child;
        return n;
    }

    @Test
    public void testDeltaEqualsAndHashCode() {
        Delta d1 = new Delta(1L, "field", "ptr", null, null, null);
        Delta d2 = new Delta(2L, "other", "ptr", null, null, null);
        Delta d3 = new Delta(3L, "field", "differentPtr", null, null, null);

        assertEquals(d1, d2); // equality based on srcPtr only
        assertNotEquals(d1, d3);
        assertEquals(d1.hashCode(), d2.hashCode());
        assertNotEquals(d1.hashCode(), d3.hashCode());
    }

    @Test
    public void testCommandFromNameValidAndInvalid() {
        assertEquals(Command.ARRAY_SET_ELEMENT, Command.fromName("array.setElement"));
        assertEquals(Command.LIST_RESIZE, Command.fromName("list.resize"));
        assertEquals(Command.OBJECT_ORPHAN, Command.fromName("object.orphan"));

        try {
            Command.fromName("non.existing");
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
    public void testComparePrimitiveFieldChange() {
        TestNode src = buildNode(1L, "Alice", null, null, null, null, null);
        TestNode tgt = buildNode(1L, "Bob", null, null, null, null, null);

        List<Delta> deltas = GraphComparator.compare(src, tgt, TEST_ID_FETCHER);
        assertThat(deltas, hasSize(1));
        Delta d = deltas.get(0);
        assertEquals(Command.OBJECT_ASSIGN_FIELD, d.getCmd());
        assertEquals("name", d.getFieldName());
        assertEquals("Alice", d.getSourceValue());
        assertEquals("Bob", d.getTargetValue());
    }

    @Test
    public void testCompareArrayResizeAndSetElement() {
        TestNode src = buildNode(1L, null, new int[]{1, 2, 3}, null, null, null, null);
        TestNode tgt = buildNode(1L, null, new int[]{1, 4}, null, null, null, null);

        List<Delta> deltas = GraphComparator.compare(src, tgt, TEST_ID_FETCHER);
        // Expect one ARRAY_RESIZE and one ARRAY_SET_ELEMENT
        assertThat(deltas, hasSize(2));

        boolean resizeFound = false, setFound = false;
        for (Delta d : deltas) {
            if (d.getCmd() == Command.ARRAY_RESIZE) {
                resizeFound = true;
                assertEquals(2, d.getOptionalKey());
            } else if (d.getCmd() == Command.ARRAY_SET_ELEMENT) {
                setFound = true;
                assertEquals(1, d.getOptionalKey()); // index
                assertEquals(2, d.getSourceValue());
                assertEquals(4, d.getTargetValue());
            }
        }
        assertTrue(resizeFound);
        assertTrue(setFound);
    }

    @Test
    public void testCompareSetAddAndRemove() {
        Set<String> srcSet = new HashSet<>(Arrays.asList("a", "b"));
        Set<String> tgtSet = new HashSet<>(Arrays.asList("b", "c"));
        TestNode src = buildNode(1L, null, null, null, srcSet, null, null);
        TestNode tgt = buildNode(1L, null, null, null, tgtSet, null, null);

        List<Delta> deltas = GraphComparator.compare(src, tgt, TEST_ID_FETCHER);
        // Expect one SET_REMOVE (a) and one SET_ADD (c)
        assertThat(deltas, hasSize(2));

        Set<Command> cmds = new HashSet<>();
        Set<Object> values = new HashSet<>();
        for (Delta d : deltas) {
            cmds.add(d.getCmd());
            values.add(d.getTargetValue() != null ? d.getTargetValue() : d.getSourceValue());
        }
        assertTrue(cmds.contains(Command.SET_REMOVE));
        assertTrue(cmds.contains(Command.SET_ADD));
        assertTrue(values.contains("a"));
        assertTrue(values.contains("c"));
    }

    @Test
    public void testCompareMapPutAndRemove() {
        Map<String, Integer> srcMap = new HashMap<>();
        srcMap.put("k1", 1);
        srcMap.put("k2", 2);
        Map<String, Integer> tgtMap = new HashMap<>();
        tgtMap.put("k2", 2);
        tgtMap.put("k3", 3);
        TestNode src = buildNode(1L, null, null, null, null, srcMap, null);
        TestNode tgt = buildNode(1L, null, null, null, null, tgtMap, null);

        List<Delta> deltas = GraphComparator.compare(src, tgt, TEST_ID_FETCHER);
        // Expect MAP_REMOVE for k1 and MAP_PUT for k3
        assertThat(deltas, hasSize(2));

        boolean removeFound = false, putFound = false;
        for (Delta d : deltas) {
            if (d.getCmd() == Command.MAP_REMOVE) {
                removeFound = true;
                assertEquals("k1", d.getOptionalKey());
            } else if (d.getCmd() == Command.MAP_PUT) {
                putFound = true;
                assertEquals("k3", d.getOptionalKey());
                assertEquals(3, d.getTargetValue());
            }
        }
        assertTrue(removeFound);
        assertTrue(putFound);
    }

    @Test
    public void testCompareListResizeAndSetElements() {
        List<String> srcList = new ArrayList<>(Arrays.asList("x", "y"));
        List<String> tgtList = new ArrayList<>(Arrays.asList("x", "z", "w"));
        TestNode src = buildNode(1L, null, null, srcList, null, null, null);
        TestNode tgt = buildNode(1L, null, null, tgtList, null, null, null);

        List<Delta> deltas = GraphComparator.compare(src, tgt, TEST_ID_FETCHER);
        // Expect LIST_RESIZE, plus two LIST_SET_ELEMENT (index 1 change, index 2 addition)
        assertThat(deltas, hasSize(3));

        boolean resize = false;
        Set<Integer> setIndices = new HashSet<>();
        for (Delta d : deltas) {
            if (d.getCmd() == Command.LIST_RESIZE) {
                resize = true;
                assertEquals(3, d.getOptionalKey());
            } else if (d.getCmd() == Command.LIST_SET_ELEMENT) {
                setIndices.add((Integer) d.getOptionalKey());
                if ((Integer) d.getOptionalKey() == 1) {
                    assertEquals("y", d.getSourceValue());
                    assertEquals("z", d.getTargetValue());
                } else if ((Integer) d.getOptionalKey() == 2) {
                    assertNull(d.getSourceValue());
                    assertEquals("w", d.getTargetValue());
                }
            }
        }
        assertTrue(resize);
        assertEquals(new HashSet<>(Arrays.asList(1, 2)), setIndices);
    }

    @Test
    public void testApplyDeltaWithJavaProcessor() {
        // Build source and target nodes with differences in array, list, set and map.
        TestNode src = buildNode(1L, "Alice",
                new int[]{1, 2, 3},
                new ArrayList<>(Arrays.asList("a", "b")),
                new HashSet<>(Arrays.asList("x")),
                new HashMap<>(Collections.singletonMap("k", 10)),
                null);

        TestNode tgt = buildNode(1L, "Bob",
                new int[]{1, 4},
                new ArrayList<>(Arrays.asList("a", "c", "d")),
                new HashSet<>(Arrays.asList("x", "y")),
                new HashMap<>(Collections.singletonMap("k", 20)),
                null);

        List<Delta> deltas = GraphComparator.compare(src, tgt, TEST_ID_FETCHER);
        // Apply deltas to src
        List<DeltaError> errors = GraphComparator.applyDelta(src, deltas, TEST_ID_FETCHER,
                GraphComparator.getJavaDeltaProcessor());

        assertTrue("No errors expected", errors.isEmpty());

        // Verify primitive field changed
        assertEquals("Bob", src.name);

        // Verify array resized to length 2 and element 1 changed to 4
        assertEquals(2, src.numbers.length);
        assertArrayEquals(new int[]{1, 4}, src.numbers);

        // Verify list resized to 3, elements updated
        assertEquals(3, src.list.size());
        assertEquals(Arrays.asList("a", "c", "d"), src.list);

        // Verify set added "y"
        assertThat(src.set, containsInAnyOrder("x", "y"));

        // Verify map value updated
        assertEquals(Integer.valueOf(20), src.map.get("k"));
    }

    @Test
    public void testApplyDeltaErrorWhenFieldMissing() {
        // Create a delta that references a non‑existent field on TestNode
        Delta bogus = new Delta(1L, "nonExistentField", "ptr", null, "value", null);
        bogus.setCmd(Command.OBJECT_ASSIGN_FIELD);
        List<Delta> deltas = Collections.singletonList(bogus);

        List<DeltaError> errors = GraphComparator.applyDelta(buildNode(1L, null, null, null, null, null, null),
                deltas, TEST_ID_FETCHER, GraphComparator.getJavaDeltaProcessor());

        assertEquals(1, errors.size());
        DeltaError err = errors.get(0);
        assertThat(err.getError(), containsString("field name missing"));
        assertEquals(bogus, err);
    }

    @Test
    public void testIsLogicalPrimitiveViaReflection() throws Exception {
        // Access private method isLogicalPrimitive
        java.lang.reflect.Method m = GraphComparator.class.getDeclaredMethod("isLogicalPrimitive", Class.class);
        m.setAccessible(true);
        assertTrue((Boolean) m.invoke(null, int.class));
        assertTrue((Boolean) m.invoke(null, Integer.class));
        assertTrue((Boolean) m.invoke(null, String.class));
        assertTrue((Boolean) m.invoke(null, Date.class));
        assertTrue((Boolean) m.invoke(null, Boolean.class));
        assertTrue((Boolean) m.invoke(null, Calendar.class));
        assertFalse((Boolean) m.invoke(null, List.class));
        assertFalse((Boolean) m.invoke(null, Object.class));
    }

    @Test
    public void testIsIdObjectViaReflection() throws Exception {
        java.lang.reflect.Method m = GraphComparator.class.getDeclaredMethod("isIdObject", Object.class, ID.class);
        m.setAccessible(true);

        TestNode node = new TestNode(99L);
        assertTrue((Boolean) m.invoke(null, node, TEST_ID_FETCHER));

        // Primitive wrapper is not an ID object
        assertFalse((Boolean) m.invoke(null, Integer.valueOf(5), TEST_ID_FETCHER));

        // Null returns false
        assertFalse((Boolean) m.invoke(null, null, TEST_ID_FETCHER));
    }

    @Test
    public void testHelperGetResizeValueValidAndInvalid() throws Exception {
        // Use the private helper method getResizeValue to ensure validation works
        java.lang.reflect.Method m = GraphComparator.DeltaProcessor.Helper.class.getDeclaredMethod("getResizeValue", Delta.class);
        m.setAccessible(true);

        Delta good = new Delta(1L, "field", "ptr", null, null, 5);
        good.setCmd(Command.ARRAY_RESIZE);
        assertEquals(5, m.invoke(null, good));

        Delta bad = new Delta(1L, "field", "ptr", null, null, -1);
        bad.setCmd(Command.ARRAY_RESIZE);
        try {
            m.invoke(null, bad);
            fail("Expected IllegalArgumentException for negative resize value");
        } catch (java.lang.reflect.InvocationTargetException e) {
            assertTrue(e.getCause() instanceof IllegalArgumentException);
        }

        Delta notNumber = new Delta(1L, "field", "ptr", null, null, "string");
        notNumber.setCmd(Command.ARRAY_RESIZE);
        try {
            m.invoke(null, notNumber);
            fail("Expected IllegalArgumentException for non‑numeric optionalKey");
        } catch (java.lang.reflect.InvocationTargetException e) {
            assertTrue(e.getCause() instanceof IllegalArgumentException);
        }
    }

    @Test
    public void testDeltaProcessorHelperGetStringValue() throws Exception {
        java.lang.reflect.Method m = GraphComparator.DeltaProcessor.Helper.class.getDeclaredMethod("getStringValue", Object.class);
        m.setAccessible(true);

        assertEquals("null", m.invoke(null, null));
        assertEquals("123", m.invoke(null, Integer.valueOf(123)));
        int[] arr = new int[]{1, 2, 3};
        assertEquals("[1,2,3]", m.invoke(null, arr));
        String[] sarr = new String[]{"a", null, "c"};
        assertEquals("[a,null,c]", m.invoke(null, sarr));
    }

    @Test
    public void testDeltaProcessorHelperGetFieldValueAsSuccess() throws Exception {
        // Create a simple holder with a public field to fetch via reflection
        class Holder {
            public List<String> list = new ArrayList<>(Arrays.asList("x"));
        }
        Holder holder = new Holder();

        // Build a dummy Delta for context
        Delta delta = new Delta(1L, "list", "ptr", null, null, null);
        delta.setCmd(Command.SET_ADD);

        Field field = Holder.class.getDeclaredField("list");
        // Access private helper method
        java.lang.reflect.Method getFieldValueAs = GraphComparator.DeltaProcessor.Helper.class.getDeclaredMethod(
                "getFieldValueAs", Object.class, Field.class, Class.class, Delta.class);
        getFieldValueAs.setAccessible(true);

        Object result = getFieldValueAs.invoke(null, holder, field, List.class, delta);
        assertTrue(result instanceof List);
        assertEquals(Collections.singletonList("x"), result);
    }

    @Test
    public void testDeltaProcessorHelperGetFieldValueAsFailure() throws Exception {
        class BadHolder {
            private List<String> list = new ArrayList<>();
        }
        BadHolder holder = new BadHolder();
        Delta delta = new Delta(1L, "list", "ptr", null, null, null);
        delta.setCmd(Command.SET_ADD);
        Field field = BadHolder.class.getDeclaredField("list");
        java.lang.reflect.Method getFieldValueAs = GraphComparator.DeltaProcessor.Helper.class.getDeclaredMethod(
                "getFieldValueAs", Object.class, Field.class, Class.class, Delta.class);
        getFieldValueAs.setAccessible(true);
        try {
            getFieldValueAs.invoke(null, holder, field, Set.class, delta);
            fail("Expected RuntimeException due to type mismatch");
        } catch (java.lang.reflect.InvocationTargetException e) {
            assertTrue(e.getCause() instanceof ClassCastException);
        }
    }
}
