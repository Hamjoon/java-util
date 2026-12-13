package com.cedarsoftware.util;

import com.cedarsoftware.util.GraphComparator;
import com.cedarsoftware.util.GraphComparator.Delta;
import com.cedarsoftware.util.GraphComparator.Delta.Command;
import com.cedarsoftware.util.GraphComparator.ID;
import org.junit.Test;

import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class GraphComparator_compare_1_SBDTest {

    /** Simple POJO used for the test – the GraphComparator will treat the {@code id}
     *  field as the unique identifier when the supplied {@link ID} implementation
     *  returns it. */
    static class Person {
        public final int id;
        public String name;

        Person(int id, String name) {
            this.id = id;
            this.name = name;
        }
    }

    @Test
    public void testCompare() {
        // Arrange – two Person instances with the same logical ID but a different
        //          value for the 'name' field.
        Person source = new Person(1, "Alice");
        Person target = new Person(1, "Bob");

        // ID fetcher – tells GraphComparator how to obtain the unique identifier.
        ID idFetcher = o -> ((Person) o).id;

        // Act – compare the two graphs.
        List<Delta> deltas = GraphComparator.compare(source, target, idFetcher);

        // Assert – exactly one delta should be produced:
        //   * command OBJECT_ASSIGN_FIELD (field value changed)
        //   * the delta refers to the same logical ID (1)
        //   * the field that changed is "name"
        assertThat("Exactly one delta should be reported", deltas, hasSize(1));

        Delta delta = deltas.get(0);
        assertThat(delta.getCmd(), is(Command.OBJECT_ASSIGN_FIELD));
        assertThat(delta.getId(), is((Object) 1L));               // IDs are stored as Longs
        assertThat(delta.getFieldName(), is("name"));
        assertThat(delta.getSourceValue(), is((Object) "Alice"));
        assertThat(delta.getTargetValue(), is((Object) "Bob"));
    }
}
