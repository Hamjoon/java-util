package com.cedarsoftware.util;

import com.cedarsoftware.util.GraphComparator;
import com.cedarsoftware.util.GraphComparator.Delta;
import com.cedarsoftware.util.GraphComparator.Delta.Command;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import java.lang.reflect.Field;
import java.util.List;

/**
 * Tests for {@link GraphComparator#compare(Object, Object, GraphComparator.ID)}.
 */
public class GraphComparator_compare_1_SBTest {

    /** Simple POJO used for the tests – it has an ID field and a regular field. */
    public static class Person {
        public final int id;
        public String name;

        public Person(int id, String name) {
            this.id = id;
            this.name = name;
        }
    }

    /** Minimal implementation of the ID fetcher used by GraphComparator. */
    private static final GraphComparator.ID ID_FETCHER = new GraphComparator.ID() {
        @Override
        public Object getId(Object o) {
            return ((Person) o).id;
        }
    };

    @Test
    public void testCompare() throws Exception {
        // -----------------------------------------------------------------
        // 1) Same instance – no deltas expected.
        // -----------------------------------------------------------------
        Person alice = new Person(1, "Alice");
        List<Delta> sameInstance = GraphComparator.compare(alice, alice, ID_FETCHER);
        assertThat("Comparing the same instance should produce no deltas", sameInstance, hasSize(0));

        // -----------------------------------------------------------------
        // 2) Different IDs – at least one OBJECT_ASSIGN_FIELD delta is expected.
        // -----------------------------------------------------------------
        Person aliceV1 = new Person(1, "Alice");
        Person aliceV2 = new Person(2, "Alice"); // same logical data but different ID

        List<Delta> differentIds = GraphComparator.compare(aliceV1, aliceV2, ID_FETCHER);
        assertTrue("Objects with different IDs should generate at least one delta",
                differentIds.size() >= 1);

        boolean foundObjectAssignField = false;
        for (Delta delta : differentIds) {
            // Access the private 'cmd' field of Delta via reflection.
            Field cmdField = delta.getClass().getDeclaredField("cmd");
            cmdField.setAccessible(true);
            Object cmdValue = cmdField.get(delta);
            if (Command.OBJECT_ASSIGN_FIELD.equals(cmdValue)) {
                foundObjectAssignField = true;
                break;
            }
        }

        assertTrue("At least one delta should be OBJECT_ASSIGN_FIELD when IDs differ",
                foundObjectAssignField);
    }
}
