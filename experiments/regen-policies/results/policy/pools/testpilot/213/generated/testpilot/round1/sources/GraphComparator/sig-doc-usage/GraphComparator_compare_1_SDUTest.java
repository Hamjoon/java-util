package com.cedarsoftware.util;

import com.cedarsoftware.util.GraphComparator;
import com.cedarsoftware.util.GraphComparator.Delta;
import com.cedarsoftware.util.GraphComparator.Delta.Command;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.*;

// JUnit‑4 test for GraphComparator.compare(Object, Object, ID)
public class GraphComparator_compare_1_SDUTest {

    /** Simple POJO used as graph nodes. */
    private static final class MyNode {
        private final int id;
        private final String value;

        MyNode(int id, String value) {
            this.id = id;
            this.value = value;
        }

        int getId() {
            return id;
        }

        String getValue() {
            return value;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof MyNode)) return false;
            MyNode myNode = (MyNode) o;
            return id == myNode.id && Objects.equals(value, myNode.value);
        }

        @Override
        public int hashCode() {
            return Objects.hash(id, value);
        }

        @Override
        public String toString() {
            return "MyNode{id=" + id + ", value='" + value + '\'' + '}';
        }
    }

    @Test
    public void testCompare() {
        // ----- build source and target graphs (simple Lists) -----
        List<MyNode> source = Arrays.asList(
                new MyNode(1, "one"),
                new MyNode(2, "two")
        );

        List<MyNode> target = Arrays.asList(
                new MyNode(2, "TWO"),   // same id, different value → UPDATE
                new MyNode(3, "three") // new id → ADD
        );

        // ----- ID fetcher – tells GraphComparator how to obtain a unique id -----
        GraphComparator.ID idFetcher = obj -> {
            if (obj instanceof MyNode) {
                return ((MyNode) obj).getId();
            }
            throw new IllegalArgumentException("Unsupported type: " + obj);
        };

        // ----- perform the comparison -----
        List<Delta> deltas = GraphComparator.compare(source, target, idFetcher);

        // ----- basic sanity checks -----
        assertNotNull("Delta list must not be null", deltas);
        assertEquals("Exactly three deltas are expected (REMOVE, UPDATE, ADD)", 3, deltas.size());

        // ----- collect the commands for easier verification -----
        Set<Command> commands = new HashSet<>();
        for (Delta d : deltas) {
            commands.add(d.getCommand());
        }

        // The three expected commands, order is irrelevant
        assertThat(commands, Matchers.containsInAnyOrder(
                Command.REMOVE,
                Command.UPDATE,
                Command.ADD));

        // ----- verify each delta contains the correct node(s) -----
        for (Delta d : deltas) {
            switch (d.getCommand()) {
                case REMOVE:
                    // node with id 1 existed only in source
                    MyNode removed = (MyNode) d.getSource();
                    assertEquals("Removed node must have id 1", 1, removed.getId());
                    assertEquals("Removed node must have original value", "one", removed.getValue());
                    break;

                case UPDATE:
                    // node with id 2 exists in both graphs but values differ
                    MyNode before = (MyNode) d.getSource();
                    MyNode after  = (MyNode) d.getTarget();
                    assertEquals("Updated node id must be 2 (source)", 2, before.getId());
                    assertEquals("Updated node id must be 2 (target)", 2, after.getId());
                    assertEquals("Source value before update", "two", before.getValue());
                    assertEquals("Target value after update", "TWO", after.getValue());
                    break;

                case ADD:
                    // node with id 3 exists only in target
                    MyNode added = (MyNode) d.getTarget();
                    assertEquals("Added node must have id 3", 3, added.getId());
                    assertEquals("Added node must have correct value", "three", added.getValue());
                    break;

                default:
                    fail("Unexpected command: " + d.getCommand());
            }
        }
    }
}
