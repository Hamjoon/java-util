package com.cedarsoftware.util;

import com.cedarsoftware.util.GraphComparator;
import com.cedarsoftware.util.GraphComparator.Delta;
import com.cedarsoftware.util.GraphComparator.Delta.Command;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.List;

import static org.junit.Assert.*;

public class GraphComparator_compare_1_SBTest {

    /** Simple POJO used for the test. */
    public static class Person {
        public int id;
        public String name;
        public int age;

        public Person(int id, String name, int age) {
            this.id = id;
            this.name = name;
            this.age = age;
        }
    }

    @Test
    public void testCompare() {
        // Two Person objects with the same logical ID but a differing field (age).
        Person source = new Person(1, "Alice", 30);
        Person target = new Person(1, "Alice", 31);

        // Mock the ID fetcher – it returns the 'id' field of a Person.
        GraphComparator.ID idFetcher = Mockito.mock(GraphComparator.ID.class);
        Mockito.when(idFetcher.getId(Mockito.any()))
                .thenAnswer(invocation -> ((Person) invocation.getArgument(0)).id);

        // Perform the comparison.
        List<Delta> deltas = GraphComparator.compare(source, target, idFetcher);

        // Expect exactly one delta: the differing 'age' field should be reported as an assignment.
        assertEquals("Exactly one delta should be produced", 1, deltas.size());

        Delta delta = deltas.get(0);
        assertEquals("Delta command should indicate a field assignment",
                Command.OBJECT_ASSIGN_FIELD, delta.getCmd());

        // Verify that the delta points to the correct field and values.
        assertEquals("Field name should be 'age'", "age", delta.getFieldName());
        assertEquals("Source value should be 30", 30, delta.getSrcValue());
        assertEquals("Target value should be 31", 31, delta.getTargetValue());
    }
}
