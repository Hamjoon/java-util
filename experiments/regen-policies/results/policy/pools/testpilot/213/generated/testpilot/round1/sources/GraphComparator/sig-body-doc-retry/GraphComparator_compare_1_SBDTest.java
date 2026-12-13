package com.cedarsoftware.util;

import com.cedarsoftware.util.GraphComparator;
import com.cedarsoftware.util.GraphComparator.Delta;
import com.cedarsoftware.util.GraphComparator.Delta.Command;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class GraphComparator_compare_1_SBDTest {

    /** Simple POJO used as graph nodes. */
    public static class Node {
        public Integer id;
        public String name;

        public Node(Integer id, String name) {
            this.id = id;
            this.name = name;
        }
    }

    @Test
    public void testCompare() throws Exception {
        // ----- build source graph (contains an extra node) -----
        Node aSrc = new Node(1, "Alice");
        Node bSrc = new Node(2, "Bob");
        Node cSrc = new Node(3, "Charlie");          // will become an orphan
        List<Node> source = new ArrayList<>();
        source.add(aSrc);
        source.add(bSrc);
        source.add(cSrc);

        // ----- build target graph (Bob's name changed) -----
        Node aTgt = new Node(1, "Alice");
        Node bTgt = new Node(2, "Robert");           // name differs from source
        List<Node> target = new ArrayList<>();
        target.add(aTgt);
        target.add(bTgt);

        // ----- ID fetcher – GraphComparator expects an implementation that returns a unique id -----
        GraphComparator.ID idFetcher = o -> ((Node) o).id;

        // ----- invoke the method under test -----
        List<Delta> deltas = GraphComparator.compare(source, target, idFetcher);

        // ----- basic sanity checks -----
        assertThat(deltas, notNullValue());
        // The exact number of deltas may vary depending on implementation details;
        // we only require that the expected deltas are present.
        assertThat(deltas, not(empty()));

        // ----- helper to read private fields from Delta -----
        java.util.function.Function<Delta, Command> getCmd = d -> {
            try {
                Field f = Delta.class.getDeclaredField("cmd");
                f.setAccessible(true);
                return (Command) f.get(d);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        };
        java.util.function.Function<Delta, Object> getId = d -> {
            try {
                Field f = Delta.class.getDeclaredField("id");
                f.setAccessible(true);
                return f.get(d);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        };
        java.util.function.Function<Delta, String> getFieldName = d -> {
            try {
                Field f = Delta.class.getDeclaredField("fieldName");
                f.setAccessible(true);
                return (String) f.get(d);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        };

        // ----- locate the OBJECT_ASSIGN_FIELD delta (name change on node id=2) -----
        Delta assignDelta = deltas.stream()
                .filter(d -> getCmd.apply(d) == Command.OBJECT_ASSIGN_FIELD)
                .filter(d -> getId.apply(d).equals(2))
                .filter(d -> "name".equals(getFieldName.apply(d)))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Missing OBJECT_ASSIGN_FIELD delta for id=2 field 'name'"));
        assertThat(getId.apply(assignDelta), is((Object) 2));
        assertThat(getFieldName.apply(assignDelta), is("name"));

        // ----- locate the OBJECT_ORPHAN delta (node id=3) -----
        Delta orphanDelta = deltas.stream()
                .filter(d -> getCmd.apply(d) == Command.OBJECT_ORPHAN)
                .filter(d -> getId.apply(d).equals(3))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Missing OBJECT_ORPHAN delta for id=3"));
        assertThat(getId.apply(orphanDelta), is((Object) 3));
    }
}
