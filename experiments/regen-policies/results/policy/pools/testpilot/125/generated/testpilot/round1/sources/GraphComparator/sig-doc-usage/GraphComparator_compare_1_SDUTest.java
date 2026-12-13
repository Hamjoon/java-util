package com.cedarsoftware.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.util.GraphComparator;
import com.cedarsoftware.util.GraphComparator.Delta;
import com.cedarsoftware.util.GraphComparator.Delta.Command;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.ArrayList;
import java.util.List;

/**
 * Unit test for {@link GraphComparator#compare(Object, Object, GraphComparator.ID)}.
 * The test builds two simple graphs (lists of {@code MyNode}) that differ by a
 * single node's payload. The {@code ID} fetcher extracts the {@code id} field from
 * {@code MyNode}. The expectation is that the comparator produces exactly one
 * {@code UPDATE} delta describing the change.
 */
public class GraphComparator_compare_1_SDUTest {

    /** Simple POJO used as graph node for the test. */
    static class MyNode {
        private final String id;
        private final String payload;

        MyNode(String id, String payload) {
            this.id = id;
            this.payload = payload;
        }

        String getId() {
            return id;
        }

        String getPayload() {
            return payload;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof MyNode)) return false;
            MyNode other = (MyNode) o;
            return id.equals(other.id) && payload.equals(other.payload);
        }

        @Override
        public int hashCode() {
            return id.hashCode() * 31 + payload.hashCode();
        }

        @Override
        public String toString() {
            return "MyNode{id='" + id + "', payload='" + payload + "'}";
        }
    }

    @Test
    public void testCompare() {
        // Build source graph: two nodes, payloads "A" and "B"
        List<MyNode> source = new ArrayList<>();
        source.add(new MyNode("1", "A"));
        source.add(new MyNode("2", "B"));

        // Build target graph: same first node, second node has different payload "C"
        List<MyNode> target = new ArrayList<>();
        target.add(new MyNode("1", "A"));
        target.add(new MyNode("2", "C"));

        // ID fetcher – extracts the unique identifier from a MyNode instance
        GraphComparator.ID idFetcher = obj -> {
            if (obj instanceof MyNode) {
                return ((MyNode) obj).getId();
            }
            throw new IllegalArgumentException("Unsupported type: " + obj.getClass());
        };

        // Perform the comparison
        List<Delta> deltas = GraphComparator.compare(source, target, idFetcher);

        // Verify that exactly one delta is produced
        assertThat("Exactly one delta should be generated", deltas, Matchers.hasSize(1));

        Delta delta = deltas.get(0);

        // The command should be UPDATE (source differs from target for the same ID)
        assertEquals("Delta command should be UPDATE", Command.UPDATE, delta.getCommand());

        // The delta should reference the node with id "2"
        assertEquals("Delta source should be the node from the source graph",
                source.get(1), delta.getSource());
        assertEquals("Delta target should be the node from the target graph",
                target.get(1), delta.getTarget());
    }
}
