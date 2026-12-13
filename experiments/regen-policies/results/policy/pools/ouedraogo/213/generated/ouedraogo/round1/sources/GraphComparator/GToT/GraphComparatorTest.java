package com.cedarsoftware.util;

import com.cedarsoftware.util.GraphComparator;
import com.cedarsoftware.util.GraphComparator.Delta;
import com.cedarsoftware.util.GraphComparator.Delta.Command;
import com.cedarsoftware.util.GraphComparator.DeltaError;
import com.cedarsoftware.util.GraphComparator.ID;
import com.cedarsoftware.util.GraphComparator.DeltaProcessor;
import com.cedarsoftware.util.GraphComparator.DeltaProcessor.Helper;
import org.junit.Test;

import java.lang.reflect.Field;
import java.math.BigInteger;
import java.util.*;

import static org.junit.Assert.*;

public class GraphComparatorTest {

    /* --------------------------------------------------------------
     * Helper POJO used for ID‑based graph comparison
     * -------------------------------------------------------------- */
    public static class Person {
        public Long id;
        public String name;
        public int age;
        public int[] scores;
        public List<String> tags;
        public Set<String> nicknames;
        public Map<String, Integer> attributes;

        public Person(Long id) {
            this.id = id;
            this.scores = new int[0];
            this.tags = new ArrayList<>();
            this.nicknames = new HashSet<>();
            this.attributes = new HashMap<>();
        }
    }

    /* --------------------------------------------------------------
     * Simple ID fetcher – returns the public field “id”
     * -------------------------------------------------------------- */
    private static final ID PERSON_ID_FETCHER = new ID() {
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
     * 1. Tests for Delta – equals / hashCode / toString
     * -------------------------------------------------------------- */
    @Test
    public void testDeltaEqualityAndHashCode() {
        Delta d1 = new Delta(1L, "field", "ptr", null, null, null);
        Delta d2 = new Delta(2L, "other", "ptr", null, null, null);
        Delta d3 = new Delta(3L, "field", "different", null, null, null);

        assertTrue(d1.equals(d2));                     // equality based on srcPtr only
        assertFalse(d1.equals(d3));
        assertEquals(d1.hashCode(), d2.hashCode());
        assertNotEquals(d1.hashCode(), d3.hashCode());

        String s = d1.toString();
        assertTrue(s.contains("field"));
        assertTrue(s.contains("ptr"));
    }

    /* --------------------------------------------------------------
     * 2. Tests for Command.fromName – normal & error cases
     * -------------------------------------------------------------- */
    @Test
    public void testCommandFromNameValid() {
        for (Command cmd : Command.values()) {
            assertEquals(cmd, Command.fromName(cmd.getName()));
            // case‑insensitivity
            assertEquals(cmd, Command.fromName(cmd.getName().toUpperCase()));
        }
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCommandFromNameNull() {
        Command.fromName(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCommandFromNameEmpty() {
        Command.fromName("   ");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCommandFromNameUnknown() {
        Command.fromName("nonexistent");
    }

    /* --------------------------------------------------------------
     * 3. Tests for DeltaError – getters and toString formatting
     * -------------------------------------------------------------- */
    @Test
    public void testDeltaErrorBehaviour() {
        Delta base = new Delta(5L, "field", "ptr", "old", "new", null);
        DeltaError err = new DeltaError("boom", base);
        assertEquals("boom", err.getError());
        String txt = err.toString();
        assertTrue(txt.startsWith("boom ("));
        assertTrue(txt.contains("Delta {"));
    }

    /* --------------------------------------------------------------
     * 4. Basic compare – identical graphs produce no deltas
     * -------------------------------------------------------------- */
    @Test
    public void testCompareIdenticalObjects() {
        Person a = new Person(1L);
        a.name = "Alice";
        a.age = 30;
        a.scores = new int[]{1, 2, 3};
        a.tags.addAll(Arrays.asList("t1", "t2"));
        a.nicknames.addAll(Arrays.asList("Al", "Lice"));
        a.attributes.put("height", 170);

        List<Delta> deltas = GraphComparator.compare(a, a, PERSON_ID_FETCHER);
        assertTrue(deltas.isEmpty());
    }

    /* --------------------------------------------------------------
     * 5. Primitive field change – OBJECT_ASSIGN_FIELD delta
     * -------------------------------------------------------------- */
    @Test
    public void testComparePrimitiveChange() {
        Person src = new Person(1L);
        src.age = 25;

        Person tgt = new Person(1L);
        tgt.age = 26; // changed

        List<Delta> deltas = GraphComparator.compare(src, tgt, PERSON_ID_FETCHER);
        assertEquals(1, deltas.size());

        Delta d = deltas.get(0);
        assertEquals(Command.OBJECT_ASSIGN_FIELD, d.getCmd());
        assertEquals("age", d.getFieldName());
        assertEquals(25, d.getSourceValue());
        assertEquals(26, d.getTargetValue());
    }

    /* --------------------------------------------------------------
     * 6. Array resize and element change
     * -------------------------------------------------------------- */
    @Test
    public void testCompareArrayResizeAndSet() {
        Person src = new Person(1L);
        src.scores = new int[]{1, 2, 3};

        Person tgt = new Person(1L);
        tgt.scores = new int[]{1, 9, 3, 4}; // resize + element change at index 1

        List<Delta> deltas = GraphComparator.compare(src, tgt, PERSON_ID_FETCHER);
        // expect one resize and one set‑element delta
        assertEquals(2, deltas.size());

        boolean resizeSeen = false, setSeen = false;
        for (Delta d : deltas) {
            if (d.getCmd() == Command.ARRAY_RESIZE) {
                resizeSeen = true;
                assertEquals(4, d.getOptionalKey()); // new length
            } else if (d.getCmd() == Command.ARRAY_SET_ELEMENT) {
                setSeen = true;
                assertEquals(1, d.getOptionalKey()); // index
                assertEquals(2, d.getSourceValue()); // old value
                assertEquals(9, d.getTargetValue()); // new value
            }
        }
        assertTrue(resizeSeen && setSeen);
    }

    /* --------------------------------------------------------------
     * 7. Set add / remove detection
     * -------------------------------------------------------------- */
    @Test
    public void testCompareSetAddRemove() {
        Person src = new Person(1L);
        src.nicknames.addAll(Arrays.asList("Al", "Lice"));

        Person tgt = new Person(1L);
        tgt.nicknames.addAll(Arrays.asList("Al", "Bob")); // “Lice” removed, “Bob” added

        List<Delta> deltas = GraphComparator.compare(src, tgt, PERSON_ID_FETCHER);
        assertEquals(2, deltas.size());

        Set<Command> cmds = new HashSet<>();
        for (Delta d : deltas) {
            cmds.add(d.getCmd());
        }
        assertTrue(cmds.contains(Command.SET_REMOVE));
        assertTrue(cmds.contains(Command.SET_ADD));
    }

    /* --------------------------------------------------------------
     * 8. Map put / remove detection
     * -------------------------------------------------------------- */
    @Test
    public void testCompareMapPutRemove() {
        Person src = new Person(1L);
        src.attributes.put("height", 170);
        src.attributes.put("weight", 70);

        Person tgt = new Person(1L);
        tgt.attributes.put("height", 175); // changed value
        tgt.attributes.put("age", 30);      // new entry

        List<Delta> deltas = GraphComparator.compare(src, tgt, PERSON_ID_FETCHER);
        assertEquals(2, deltas.size());

        Set<Command> cmds = new HashSet<>();
        for (Delta d : deltas) {
            cmds.add(d.getCmd());
        }
        assertTrue(cmds.contains(Command.MAP_PUT));
        // there is no MAP_REMOVE because source key “weight” is simply absent in target → remove
        boolean hasRemove = deltas.stream().anyMatch(d -> d.getCmd() == Command.MAP_REMOVE);
        assertTrue(hasRemove);
    }

    /* --------------------------------------------------------------
     * 9. List resize and element set detection
     * -------------------------------------------------------------- */
    @Test
    public void testCompareListResizeAndSet() {
        Person src = new Person(1L);
        src.tags = new ArrayList<>(Arrays.asList("t1", "t2"));

        Person tgt = new Person(1L);
        tgt.tags = new ArrayList<>(Arrays.asList("t1", "changed", "t3")); // resize to 3, element 1 changed

        List<Delta> deltas = GraphComparator.compare(src, tgt, PERSON_ID_FETCHER);
        // one resize + one set‑element
        assertEquals(2, deltas.size());

        boolean resize = false, set = false;
        for (Delta d : deltas) {
            if (d.getCmd() == Command.LIST_RESIZE) {
                resize = true;
                assertEquals(3, d.getOptionalKey());
            } else if (d.getCmd() == Command.LIST_SET_ELEMENT) {
                set = true;
                assertEquals(1, d.getOptionalKey());
                assertEquals("t2", d.getSourceValue());
                assertEquals("changed", d.getTargetValue());
            }
        }
        assertTrue(resize && set);
    }

    /* --------------------------------------------------------------
     * 10. Orphan detection – object present in source but not in target
     * -------------------------------------------------------------- */
    @Test
    public void testOrphanDetection() {
        Person src = new Person(1L);
        Person extra = new Person(2L); // will become orphan
        // attach extra to src via a list field (tags) just to make it reachable
        src.tags = new ArrayList<>(Arrays.asList("a"));
        src.nicknames = new HashSet<>(Arrays.asList("x"));
        // make a dummy map entry that references extra (simulating a graph node)
        src.attributes.put("extra", 999);

        Person tgt = new Person(1L);
        tgt.tags = new ArrayList<>(Arrays.asList("a"));
        tgt.nicknames = new HashSet<>(Arrays.asList("x"));
        tgt.attributes.put("extra", 999);

        // Compare with an ID fetcher that can handle Person objects (already defined)
        List<Delta> deltas = GraphComparator.compare(src, tgt, PERSON_ID_FETCHER);
        // there should be exactly one orphan delta for id 2L
        boolean foundOrphan = deltas.stream()
                .anyMatch(d -> d.getCmd() == Command.OBJECT_ORPHAN && Objects.equals(d.getId(), 2L));
        assertTrue(foundOrphan);
    }

    /* --------------------------------------------------------------
     * 11. applyDelta – successful mutation using JavaDeltaProcessor
     * -------------------------------------------------------------- */
    @Test
    public void testApplyDeltaSuccess() throws Exception {
        Person src = new Person(1L);
        src.age = 20;
        src.scores = new int[]{5, 6};
        src.tags = new ArrayList<>(Arrays.asList("old"));
        src.nicknames = new HashSet<>(Arrays.asList("oldNick"));
        src.attributes.put("k", 1);

        // Build a delta list manually that will change several fields
        List<Delta> cmds = new ArrayList<>();

        // OBJECT_ASSIGN_FIELD on age
        Delta ageDelta = new Delta(1L, "age", "agePtr", 20, 21, null);
        ageDelta.setCmd(Command.OBJECT_ASSIGN_FIELD);
        cmds.add(ageDelta);

        // ARRAY_RESIZE on scores to length 3
        Delta resizeDelta = new Delta(1L, "scores", "scoresPtr", src.scores, null, 3);
        resizeDelta.setCmd(Command.ARRAY_RESIZE);
        cmds.add(resizeDelta);

        // ARRAY_SET_ELEMENT at index 2 (new element)
        Delta setDelta = new Delta(1L, "scores", "scoresPtr[2]", null, 9, 2);
        setDelta.setCmd(Command.ARRAY_SET_ELEMENT);
        cmds.add(setDelta);

        // LIST_RESIZE on tags to size 2
        Delta listResize = new Delta(1L, "tags", "tagsPtr", src.tags, null, 2);
        listResize.setCmd(Command.LIST_RESIZE);
        cmds.add(listResize);

        // LIST_SET_ELEMENT at index 1
        Delta listSet = new Delta(1L, "tags", "tagsPtr{1}", null, "newTag", 1);
        listSet.setCmd(Command.LIST_SET_ELEMENT);
        cmds.add(listSet);

        // SET_ADD on nicknames
        Delta setAdd = new Delta(1L, "nicknames", "nicknamesPtr.add(12345)", null, "newNick", null);
        setAdd.setCmd(Command.SET_ADD);
        cmds.add(setAdd);

        // MAP_PUT on attributes
        Delta mapPut = new Delta(1L, "attributes", "attributesPtr['newKey']", null, 42, "newKey");
        mapPut.setCmd(Command.MAP_PUT);
        cmds.add(mapPut);

        // Apply
        List<DeltaError> errors = GraphComparator.applyDelta(src, cmds, PERSON_ID_FETCHER,
                GraphComparator.getJavaDeltaProcessor());

        assertTrue(errors.isEmpty());

        // Verify mutations
        assertEquals(21, src.age);
        assertArrayEquals(new int[]{5, 6, 9}, src.scores);
        assertEquals(2, src.tags.size());
        assertEquals("newTag", src.tags.get(1));
        assertTrue(src.nicknames.contains("newNick"));
        assertEquals(Integer.valueOf(42), src.attributes.get("newKey"));
    }

    /* --------------------------------------------------------------
     * 12. applyDelta – error handling (missing field, wrong command, source not found)
     * -------------------------------------------------------------- */
    @Test
    public void testApplyDeltaErrorScenarios() {
        Person src = new Person(1L);
        src.age = 10;

        // 1) Command refers to a non‑existent field
        Delta badField = new Delta(1L, "nonExisting", "ptr", null, null, null);
        badField.setCmd(Command.OBJECT_ASSIGN_FIELD);

        // 2) Source object id not present in the graph
        Delta unknownId = new Delta(99L, "age", "ptr", null, 99, null);
        unknownId.setCmd(Command.OBJECT_ASSIGN_FIELD);

        // 3) ARRAY_SET_ELEMENT on a non‑array field (age is int)
        Delta wrongCmd = new Delta(1L, "age", "ptr", null, 5, 0);
        wrongCmd.setCmd(Command.ARRAY_SET_ELEMENT);

        List<Delta> cmds = Arrays.asList(badField, unknownId, wrongCmd);
        List<DeltaError> errors = GraphComparator.applyDelta(src, cmds, PERSON_ID_FETCHER,
                GraphComparator.getJavaDeltaProcessor());

        // Expect three errors, each containing the command name
        assertEquals(3, errors.size());

        List<String> msgs = new ArrayList<>();
        for (DeltaError e : errors) {
            msgs.add(e.getError());
        }

        assertTrue(msgs.stream().anyMatch(m -> m.contains("OBJECT_ASSIGN_FIELD") && m.contains("field name missing")));
        assertTrue(msgs.stream().anyMatch(m -> m.contains("OBJECT_ASSIGN_FIELD") && m.contains("source object not found")));
        assertTrue(msgs.stream().anyMatch(m -> m.contains("ARRAY_SET_ELEMENT") && m.contains("is not an Array [] type")));
    }

    /* --------------------------------------------------------------
     * 13. Helper.getResizeValue – validates integer optionalKey handling
     * -------------------------------------------------------------- */
    @Test
    public void testHelperGetResizeValueValid() throws Exception {
        // Use reflection to invoke the private static method
        java.lang.reflect.Method m = Helper.class.getDeclaredMethod("getResizeValue", Delta.class);
        m.setAccessible(true);

        Delta d = new Delta(1L, "field", "ptr", null, null, 5);
        d.setCmd(Command.LIST_RESIZE);
        int val = (int) m.invoke(null, d);
        assertEquals(5, val);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testHelperGetResizeValueInvalid() throws Exception {
        java.lang.reflect.Method m = Helper.class.getDeclaredMethod("getResizeValue", Delta.class);
        m.setAccessible(true);

        Delta d = new Delta(1L, "field", "ptr", null, null, -1);
        d.setCmd(Command.LIST_RESIZE);
        m.invoke(null, d); // should throw IllegalArgumentException wrapped in InvocationTargetException
    }
}
