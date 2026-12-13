package com.cedarsoftware.util;

import com.cedarsoftware.util.GraphComparator;
import com.cedarsoftware.util.GraphComparator.Delta;
import com.cedarsoftware.util.GraphComparator.Delta.Command;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class GraphComparator_compare_1_SBTest {

    /** Simple POJO used for the test – it is treated as an “ID object” by the supplied ID fetcher. */
    public static class Person {
        public final Integer id;
        public String name;

        public Person(Integer id, String name) {
            this.id = id;
            this.name = name;
        }
    }

    @Test
    public void testCompare() {
        // source and target have the same logical ID but a different value for the 'name' field.
        Person source = new Person(1, "Alice");
        Person target = new Person(1, "Bob");

        // ID fetcher that extracts the 'id' field from a Person instance.
        GraphComparator.ID idFetcher = new GraphComparator.ID() {
            @Override
            public Object getId(Object o) {
                return (o instanceof Person) ? ((Person) o).id : null;
            }
        };

        // Run the comparison.
        List<Delta> deltas = GraphComparator.compare(source, target, idFetcher);

        // We expect exactly one delta: the 'name' field changed.
        assertEquals("Exactly one delta should be produced", 1, deltas.size());

        Delta delta = deltas.get(0);

        // Verify that the delta represents an assignment of a new field value.
        assertEquals("Delta command should be OBJECT_ASSIGN_FIELD",
                Command.OBJECT_ASSIGN_FIELD, delta.getCmd());

        // The field that changed is 'name'.
        assertEquals("Field name should be 'name'", "name", delta.getFieldName());

        // The old and new values should be the original and updated names.
        assertEquals("Source value should be the original name", "Alice", delta.getSrcValue());
        assertEquals("Target value should be the updated name", "Bob", delta.getTargetValue());
    }
}
