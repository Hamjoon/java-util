package com.cedarsoftware.util;

import com.cedarsoftware.util.GraphComparator;
import com.cedarsoftware.util.GraphComparator.Delta;
import com.cedarsoftware.util.GraphComparator.Delta.Command;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class GraphComparator_compare_1_SBTest {

    /** Simple POJO used for the tests. */
    public static class Person {
        public final int id;
        public String name;

        public Person(int id, String name) {
            this.id = id;
            this.name = name;
        }
    }

    @Test
    public void testCompare() {
        // -----------------------------------------------------------------
        // 1) Identical objects – expect no deltas.
        // -----------------------------------------------------------------
        Person p1a = new Person(1, "Alice");
        Person p1b = new Person(1, "Alice");

        GraphComparator.ID idFetcher = new GraphComparator.ID() {
            @Override
            public Object getId(Object o) {
                return ((Person) o).id;
            }
        };

        List<Delta> result = GraphComparator.compare(p1a, p1b, idFetcher);
        assertTrue("Identical objects should produce no deltas", result.isEmpty());

        // -----------------------------------------------------------------
        // 2) Same ID but different logical field – expect an OBJECT_ASSIGN_FIELD delta.
        // -----------------------------------------------------------------
        Person p2a = new Person(2, "Bob");
        Person p2b = new Person(2, "Robert"); // name changed

        result = GraphComparator.compare(p2a, p2b, idFetcher);
        assertEquals("One delta expected for changed field", 1, result.size());

        Delta delta = result.get(0);
        assertEquals("Delta command should be OBJECT_ASSIGN_FIELD",
                Command.OBJECT_ASSIGN_FIELD, delta.getCmd());

        // The delta should reference the same logical ID (2) and the field that changed.
        assertEquals("Delta ID must match the object's logical ID", Integer.valueOf(2), delta.getId());
        assertEquals("Field name should be 'name'", "name", delta.getFieldName());

        // -----------------------------------------------------------------
        // 3) Orphan detection – an object present in source but not in target.
        // -----------------------------------------------------------------
        Person p3a = new Person(3, "Charlie");
        Person p3b = new Person(4, "Diana");

        List<Person> sourceList = new ArrayList<>();
        sourceList.add(p3a);
        sourceList.add(p3b);          // <-- this will become an orphan

        List<Person> targetList = Collections.singletonList(p3a); // only Charlie remains

        result = GraphComparator.compare(sourceList, targetList, idFetcher);

        // We expect a single orphan delta for Diana (id = 4)
        boolean foundOrphan = false;
        for (Delta d : result) {
            if (d.getCmd() == Command.OBJECT_ORPHAN && Integer.valueOf(4).equals(d.getId())) {
                foundOrphan = true;
                break;
            }
        }
        assertTrue("Orphan delta for Diana (id=4) should be present", foundOrphan);
    }
}
