package com.cedarsoftware.util;

import com.cedarsoftware.util.GraphComparator;
import com.cedarsoftware.util.GraphComparator.Delta;
import com.cedarsoftware.util.GraphComparator.Delta.Command;
import org.junit.Test;

import java.util.*;

import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link GraphComparator#compare(Object, Object, GraphComparator.ID)}.
 */
public class GraphComparator_compare_1_SBDUTest {

    /** Simple POJO used as graph nodes. */
    public static class Person {
        private final Integer id;
        private String name;

        public Person(Integer id, String name) {
            this.id = id;
            this.name = name;
        }

        public Integer getId() { return id; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
    }

    @Test
    public void testCompare() {
        // ----- build source graph -----
        Person p1 = new Person(1, "Alice");          // unchanged
        Person p2 = new Person(2, "Bob");            // name will change
        Person p3 = new Person(3, "Charlie");        // orphan (present only in source)

        List<Person> source = Arrays.asList(p1, p2, p3);

        // ----- build target graph -----
        Person p1t = p1; // same instance – no delta
        Person p2t = new Person(2, "Robert");        // same id, different name
        List<Person> target = Arrays.asList(p1t, p2t); // p3 missing → orphan

        // ----- ID fetcher -----
        GraphComparator.ID idFetcher = obj -> {
            if (obj instanceof Person) {
                return ((Person) obj).getId();
            }
            throw new IllegalArgumentException("Unsupported type");
        };

        // ----- invoke compare -----
        List<Delta> deltas = GraphComparator.compare(source, target, idFetcher);

        // ----- expectations -----
        // 1. A delta for the changed 'name' field of the object with id 2
        assertThat(deltas,
                hasItem(allOf(
                        hasProperty("id", is(2)),
                        hasProperty("fieldName", is("name")),
                        hasProperty("cmd", is(Command.OBJECT_ASSIGN_FIELD))
                )));

        // 2. A delta marking the orphaned object with id 3
        assertThat(deltas,
                hasItem(allOf(
                        hasProperty("id", is(3)),
                        hasProperty("cmd", is(Command.OBJECT_ORPHAN))
                )));

        // 3. No delta for the unchanged object with id 1
        assertThat(deltas,
                not(hasItem(hasProperty("id", is(1)))));
    }
}
