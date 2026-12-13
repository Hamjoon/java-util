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
     * Simple test bean used by the tests.  All fields are package‑private
     * so that ReflectionUtils (used inside GraphComparator) can discover
     * them without requiring getters/setters.
     * -------------------------------------------------------------- */
    static class Person {
        Long id;
        String name;
        int[] numbers;
        List<String> tags;
        Set<Person> friends;
        Map<String, Person> attributes;

        Person(Long id) {
            this.id = id;
        }
    }

    /** ID fetcher that simply returns the value of the `id` field. */
    private final ID idFetcher = new ID() {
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

    /** Helper to locate a field on Person by name. */
    private Field getField(String name) {
        try {
            Field f = Person.class.getDeclaredField(name);
            f.setAccessible(true);
            return f;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /* --------------------------------------------------------------
     * 1. Verify that Delta equality / hashCode is based on srcPtr only.
     * -------------------------------------------------------------- */
    @Test
    public void testDeltaEqualsAndHashCode() {
        Delta d1 = new Delta(1L, "field", "ptr", null, null, null);
        Delta d2 = new Delta(2L, "other", "ptr", null, null, null);
        Delta d3 = new Delta(1L, "field", "different", null, null, null);

        assertTrue(d1.equals(d2));
        assertEquals(d1.hashCode(), d2.hashCode());

        assertFalse(d1.equals(d3));
        assertNotEquals(d1.hashCode(), d3.hashCode());
    }

    /* --------------------------------------------------------------
     * 2. Test Command.fromName with valid and invalid values.
     * -------------------------------------------------------------- */
    @Test
    public void testCommandFromName() {
        assertEquals(Command.ARRAY_SET_ELEMENT, Command.fromName("array.setelement"));
        assertEquals(Command.OBJECT_ASSIGN_FIELD, Command.fromName("OBJECT.ASSIGN.FIELD"));
        try {
            Command.fromName("non.existent");
            fail("Expected IllegalArgumentException for unknown command");
        } catch (IllegalArgumentException ignored) {
        }
        try {
            Command.fromName(null);
            fail("Expected IllegalArgumentException for null name");
        } catch (IllegalArgumentException ignored) {
        }
    }

    /* --------------------------------------------------------------
     * 3. Compare two Person graphs and verify a variety of delta types.
     * -------------------------------------------------------------- */
    @Test
    public void testCompareGeneratesAllDeltaTypes() {
        // ---- source graph -------------------------------------------------
        Person src = new Person(1L);
        src.name = "Alice";
        src.numbers = new int[]{1, 2};
        src.tags = new ArrayList<>(Arrays.asList("red", "blue"));
        src.friends = new HashSet<>();
        src.attributes = new HashMap<>();

        Person extra = new Person(99L); // will become an orphan
        src.friends.add(extra);
        src.attributes.put("key1", extra);

        // ---- target graph -------------------------------------------------
        Person tgt = new Person(1L);
        tgt.name = "Bob"; // name change -> OBJECT_ASSIGN_FIELD
        tgt.numbers = new int[]{1, 2, 3}; // resize + new element -> ARRAY_RESIZE, ARRAY_SET_ELEMENT
        tgt.tags = new ArrayList<>(Arrays.asList("red", "green", "blue")); // resize + element change
        tgt.friends = new HashSet<>();
        Person newFriend = new Person(2L);
        tgt.friends.add(newFriend); // SET_ADD
        tgt.attributes = new HashMap<>();
        tgt.attributes.put("key1", newFriend); // MAP_PUT (different id)
        tgt.attributes.put("key2", newFriend); // MAP_PUT (new key)

        List<Delta> deltas = GraphComparator.compare(src, tgt, idFetcher);

        // Collect command types for easier assertions
        Set<Command> cmds = new HashSet<>();
        for (Delta d : deltas) {
            cmds.add(d.getCmd());
        }

        // Expected command set
        assertTrue("Should contain OBJECT_ASSIGN_FIELD for name change", cmds.contains(Command.OBJECT_ASSIGN_FIELD));
        assertTrue("Should contain ARRAY_RESIZE for numbers resize", cmds.contains(Command.ARRAY_RESIZE));
        assertTrue("Should contain ARRAY_SET_ELEMENT for new numbers element", cmds.contains(Command.ARRAY_SET_ELEMENT));
        assertTrue("Should contain LIST_RESIZE for tags resize", cmds.contains(Command.LIST_RESIZE));
        assertTrue("Should contain LIST_SET_ELEMENT for tags element change", cmds.contains(Command.LIST_SET_ELEMENT));
        assertTrue("Should contain SET_ADD for new friend", cmds.contains(Command.SET_ADD));
        assertTrue("Should contain SET_REMOVE for orphan friend", cmds.contains(Command.SET_REMOVE));
        assertTrue("Should contain MAP_PUT for changed map entry", cmds.contains(Command.MAP_PUT));
        assertTrue("Should contain MAP_PUT for new map entry", cmds.contains(Command.MAP_PUT));
        assertTrue("Should contain MAP_REMOVE for orphan attribute", cmds.contains(Command.MAP_REMOVE));
        assertTrue("Should contain OBJECT_ORPHAN for extra friend", cmds.contains(Command.OBJECT_ORPHAN));

        // Verify orphan detection: there must be exactly one OBJECT_ORPHAN delta for id 99
        long orphanCount = deltas.stream()
                .filter(d -> d.getCmd() == Command.OBJECT_ORPHAN && d.getId().equals(99L))
                .count();
        assertEquals(1L, orphanCount);
    }

    /* --------------------------------------------------------------
     * 4. Apply a simple ARRAY_SET_ELEMENT delta and verify mutation.
     * -------------------------------------------------------------- */
    @Test
    public void testApplyDeltaArraySetElement() {
        Person p = new Person(10L);
        p.numbers = new int[]{5, 6};

        // Build delta to change index 1 from 6 to 99
        Delta delta = new Delta(p.id, "numbers", "dummyPtr", 6, 99, 1);
        delta.setCmd(Command.ARRAY_SET_ELEMENT);

        List<Delta> list = Collections.singletonList(delta);
        DeltaProcessor processor = GraphComparator.getJavaDeltaProcessor();

        List<DeltaError> errors = GraphComparator.applyDelta(p, list, idFetcher, processor);
        assertTrue(errors.isEmpty());

        assertArrayEquals(new int[]{5, 99}, p.numbers);
    }

    /* --------------------------------------------------------------
     * 5. Apply an ARRAY_RESIZE delta and verify new size.
     * -------------------------------------------------------------- */
    @Test
    public void testApplyDeltaArrayResize() {
        Person p = new Person(11L);
        p.numbers = new int[]{1, 2, 3};

        Delta delta = new Delta(p.id, "numbers", "ptr", null, null, 5);
        delta.setCmd(Command.ARRAY_RESIZE);

        List<Delta> list = Collections.singletonList(delta);
        DeltaProcessor processor = GraphComparator.getJavaDeltaProcessor();

        List<DeltaError> errors = GraphComparator.applyDelta(p, list, idFetcher, processor);
        assertTrue(errors.isEmpty());

        assertEquals(5, p.numbers.length);
        // Existing values should be preserved
        assertEquals(1, p.numbers[0]);
        assertEquals(2, p.numbers[1]);
        assertEquals(3, p.numbers[2]);
        // New slots default to 0 (int array)
        assertEquals(0, p.numbers[3]);
        assertEquals(0, p.numbers[4]);
    }

    /* --------------------------------------------------------------
     * 6. Apply LIST_RESIZE and LIST_SET_ELEMENT deltas.
     * -------------------------------------------------------------- */
    @Test
    public void testApplyDeltaListOperations() {
        Person p = new Person(12L);
        p.tags = new ArrayList<>(Arrays.asList("a", "b"));

        Delta resize = new Delta(p.id, "tags", "ptr", null, null, 4);
        resize.setCmd(Command.LIST_RESIZE);

        Delta setElem = new Delta(p.id, "tags", "ptr", null, "d", 3);
        setElem.setCmd(Command.LIST_SET_ELEMENT);

        List<Delta> deltas = Arrays.asList(resize, setElem);
        DeltaProcessor processor = GraphComparator.getJavaDeltaProcessor();

        List<DeltaError> errors = GraphComparator.applyDelta(p, deltas, idFetcher, processor);
        assertTrue(errors.isEmpty());

        assertEquals(4, p.tags.size());
        assertEquals("a", p.tags.get(0));
        assertEquals("b", p.tags.get(1));
        assertNull(p.tags.get(2));
        assertEquals("d", p.tags.get(3));
    }

    /* --------------------------------------------------------------
     * 7. Apply SET_ADD and SET_REMOVE deltas.
     * -------------------------------------------------------------- */
    @Test
    public void testApplyDeltaSetOperations() {
        Person p = new Person(13L);
        p.friends = new HashSet<>();

        Person friend = new Person(20L);
        Delta add = new Delta(p.id, "friends", "ptr", null, friend, null);
        add.setCmd(Command.SET_ADD);

        Delta remove = new Delta(p.id, "friends", "ptr", friend, null, null);
        remove.setCmd(Command.SET_REMOVE);

        // First add, then remove
        List<Delta> deltas = Arrays.asList(add, remove);
        DeltaProcessor processor = GraphComparator.getJavaDeltaProcessor();

        List<DeltaError> errors = GraphComparator.applyDelta(p, deltas, idFetcher, processor);
        assertTrue(errors.isEmpty());

        assertTrue(p.friends.isEmpty());
    }

    /* --------------------------------------------------------------
     * 8. Apply MAP_PUT and MAP_REMOVE deltas.
     * -------------------------------------------------------------- */
    @Test
    public void testApplyDeltaMapOperations() {
        Person p = new Person(14L);
        p.attributes = new HashMap<>();

        Person value = new Person(30L);
        Delta put = new Delta(p.id, "attributes", "ptr", null, value, "keyX");
        put.setCmd(Command.MAP_PUT);

        Delta remove = new Delta(p.id, "attributes", "ptr", value, null, "keyX");
        remove.setCmd(Command.MAP_REMOVE);

        List<Delta> deltas = Arrays.asList(put, remove);
        DeltaProcessor processor = GraphComparator.getJavaDeltaProcessor();

        List<DeltaError> errors = GraphComparator.applyDelta(p, deltas, idFetcher, processor);
        assertTrue(errors.isEmpty());

        assertTrue(p.attributes.isEmpty());
    }

    /* --------------------------------------------------------------
     * 9. Verify OBJECT_ORPHAN delta is ignored by the processor (no error).
     * -------------------------------------------------------------- */
    @Test
    public void testApplyDeltaObjectOrphanIsNoOp() {
        Person p = new Person(15L);
        p.name = "initial";

        Delta orphan = new Delta(999L, null, "", null, null, null);
        orphan.setCmd(Command.OBJECT_ORPHAN);

        List<Delta> deltas = Collections.singletonList(orphan);
        DeltaProcessor processor = GraphComparator.getJavaDeltaProcessor();

        List<DeltaError> errors = GraphComparator.applyDelta(p, deltas, idFetcher, processor);
        // No error should be produced; orphan is a no‑op.
        assertTrue(errors.isEmpty());
    }

    /* --------------------------------------------------------------
     * 10. Verify OBJECT_ASSIGN_FIELD updates a simple field.
     * -------------------------------------------------------------- */
    @Test
    public void testApplyDeltaObjectAssignField() throws Exception {
        Person p = new Person(16L);
        p.name = "old";

        Delta delta = new Delta(p.id, "name", "ptr", "old", "new", null);
        delta.setCmd(Command.OBJECT_ASSIGN_FIELD);

        List<Delta> deltas = Collections.singletonList(delta);
        DeltaProcessor processor = GraphComparator.getJavaDeltaProcessor();

        List<DeltaError> errors = GraphComparator.applyDelta(p, deltas, idFetcher, processor);
        assertTrue(errors.isEmpty());

        assertEquals("new", p.name);
    }

    /* --------------------------------------------------------------
     * 11. Verify that an illegal command leads to a DeltaError.
     * -------------------------------------------------------------- */
    @Test
    public void testApplyDeltaInvalidCommandProducesError() {
        Person p = new Person(17L);
        // Intentionally use a non‑existent field name.
        Delta delta = new Delta(p.id, "nonExisting", "ptr", null, null, null);
        delta.setCmd(Command.OBJECT_ASSIGN_FIELD);

        List<Delta> deltas = Collections.singletonList(delta);
        DeltaProcessor processor = GraphComparator.getJavaDeltaProcessor();

        List<DeltaError> errors = GraphComparator.applyDelta(p, deltas, idFetcher, processor);
        assertEquals(1, errors.size());
        DeltaError err = errors.get(0);
        assertTrue(err.getError().contains("field name missing"));
    }
}
