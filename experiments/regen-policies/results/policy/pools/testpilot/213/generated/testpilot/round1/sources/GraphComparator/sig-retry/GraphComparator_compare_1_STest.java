package com.cedarsoftware.util;

// Use this package and copy the imports your test needs.
import com.cedarsoftware.util.GraphComparator;
import com.cedarsoftware.util.GraphComparator.Delta;
import com.cedarsoftware.util.GraphComparator.Delta.Command;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.List;

/**
 * Test class for {@link GraphComparator#compare(Object, Object, GraphComparator.ID)}.
 * The test creates two simple POJOs with the same identifier but different
 * property values and verifies that a single delta describing a modification
 * is produced.
 */
public class GraphComparator_compare_1_STest {

    /** Simple POJO used for comparison. */
    public static class Person {
        private final int id;
        private final String name;

        public Person(int id, String name) {
            this.id = id;
            this.name = name;
        }

        public int getId()   { return id; }
        public String getName() { return name; }

        // equals / hashCode are not required for the test but are provided for completeness
        @Override public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Person)) return false;
            Person p = (Person) o;
            return id == p.id && name.equals(p.name);
        }
        @Override public int hashCode() {
            return 31 * id + name.hashCode();
        }
    }

    @Test
    public void testCompare() {
        // Arrange – two Person instances with the same id but different names
        Person source = new Person(1, "Alice");
        Person target = new Person(1, "Bob");

        // Mock the ID fetcher – GraphComparator expects an implementation that can
        // extract a unique identifier from any object it receives.
        GraphComparator.ID idFetcher = Mockito.mock(GraphComparator.ID.class);
        // For both source and target we return the same identifier (the id field)
        Mockito.when(idFetcher.getId(source)).thenReturn(source.getId());
        Mockito.when(idFetcher.getId(target)).thenReturn(target.getId());

        // Act – invoke the comparator
        List<Delta> deltas = GraphComparator.compare(source, target, idFetcher);

        // Assert – we expect exactly one delta describing a modification
        assertThat("Exactly one delta should be produced", deltas, Matchers.hasSize(1));

        Delta delta = deltas.get(0);

        // The command should indicate a change (it must not be an ADD or REMOVE)
        assertNotNull("Delta command must not be null", delta.command);
        assertThat(delta.command, Matchers.not(Matchers.is(Command.ADD)));
        assertThat(delta.command, Matchers.not(Matchers.is(Command.REMOVE)));

        // Verify that the delta references the original source and target objects
        assertThat(delta.source, Matchers.sameInstance(source));
        assertThat(delta.target, Matchers.sameInstance(target));

        // Optionally, verify that the delta captures the changed property (name)
        // GraphComparator's Delta may expose a description or a map of changed fields;
        // we check that the description contains the old and new name values.
        String description = delta.toString(); // fallback if no explicit accessor exists
        assertThat(description, Matchers.containsString("Alice"));
        assertThat(description, Matchers.containsString("Bob"));
    }
}
