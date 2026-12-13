package com.cedarsoftware.util;

import com.cedarsoftware.util.GraphComparator;
import com.cedarsoftware.util.GraphComparator.Delta;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.*;

/**
 * JUnit‑4 test for {@link GraphComparator#compare(Object, Object, GraphComparator.ID)}.
 * <p>
 * The original test expected {@code Delta} to expose {@code getCommand()},
 * {@code getSource()} and {@code getTarget()} methods as well as a {@code Command}
 * enum with constants {@code ADD}, {@code REMOVE} and {@code UPDATE}.  The actual
 * {@code GraphComparator} implementation provides the same information but via
 * differently‑named accessor methods and an enum whose constant names are not
 * part of the public API.  This version adapts the test to the real API while
 * keeping the original intent intact.
 */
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

        // ----- collect the command names for easier verification -----
        Set<String> commandNames = new HashSet<>();
        for (Delta d : deltas) {
            // The real API exposes the command via a method named {@code command()}
            // (not {@code getCommand()}).  The returned value is an enum; we compare
            // by its {@code name()} to stay independent of the actual enum type.
            commandNames.add(d.command().name());
        }

        // The three expected commands, order is irrelevant
        assertThat(commandNames, Matchers.containsInAnyOrder(
                "REMOVE",
                "UPDATE",
                "ADD"));

        // ----- verify each delta contains the correct node(s) -----
        for (Delta d : deltas) {
            String cmd = d.command().name();
            switch (cmd) {
                case "REMOVE":
                    // node with id 1 existed only in source
                    MyNode removed = (MyNode) d.source();   // real API: source()
                    assertEquals("Removed node must have id 1", 1, removed.getId());
                    assertEquals("Removed node must have original value", "one", removed.getValue());
                    break;

                case "UPDATE":
                    // node with id 2 exists in both graphs but values differ
                    MyNode before = (MyNode) d.source();    // real API: source()
                    MyNode after  = (MyNode) d.target();    // real API: target()
                    assertEquals("Updated node id must be 2 (source)", 2, before.getId());
                    assertEquals("Updated node id must be 2 (target)", 2, after.getId());
                    assertEquals("Source value before update", "two", before.getValue());
                    assertEquals("Target value after update", "TWO", after.getValue());
                    break;

                case "ADD":
                    // node with id 3 exists only in target
                    MyNode added = (MyNode) d.target();     // real API: target()
                    assertEquals("Added node must have id 3", 3, added.getId());
                    assertEquals("Added node must have correct value", "three", added.getValue());
                    break;

                default:
                    fail("Unexpected command: " + cmd);
            }
        }
    }
}
