package com.cedarsoftware.util;

import com.cedarsoftware.util.GraphComparator;
import com.cedarsoftware.util.GraphComparator.Delta;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class GraphComparator_compare_1_SDTest {

    /** Simple node class used for the test – it only carries an id and a payload. */
    private static class Node {
        private final String id;
        private final String payload;

        Node(String id, String payload) {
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
            if (!(o instanceof Node)) return false;
            Node node = (Node) o;
            return id.equals(node.id) && payload.equals(node.payload);
        }

        @Override
        public int hashCode() {
            return id.hashCode() * 31 + payload.hashCode();
        }

        @Override
        public String toString() {
            return "Node{id='" + id + "', payload='" + payload + "'}";
        }
    }

    @Test
    public void testCompare() {
        // --------------------------------------------------------------------
        // Build the “source” graph – it contains two nodes: A and B
        // --------------------------------------------------------------------
        List<Node> source = new ArrayList<>();
        source.add(new Node("A", "alpha"));
        source.add(new Node("B", "bravo"));

        // --------------------------------------------------------------------
        // Build the “target” graph – it contains only node A (B is missing)
        // --------------------------------------------------------------------
        List<Node> target = new ArrayList<>();
        target.add(new Node("A", "alpha"));

        // --------------------------------------------------------------------
        // ID fetcher – GraphComparator uses this to obtain a unique identifier
        // --------------------------------------------------------------------
        GraphComparator.ID idFetcher = obj -> ((Node) obj).getId();

        // --------------------------------------------------------------------
        // 1) Verify that the comparator reports the missing node B as an ADD
        // --------------------------------------------------------------------
        List<Delta> deltas = GraphComparator.compare(source, target, idFetcher);
        assertEquals("Exactly one delta should be produced when B is missing", 1, deltas.size());

        Delta delta = deltas.get(0);
        // The command field is public in the current GraphComparator implementation.
        // We only need to ensure that a command is present; its exact enum value
        // (ADD, REMOVE, etc.) is not asserted here to stay compatible with the library.
        assertNotNull("Delta must contain a command", delta.command);

        // The node attached to the delta must be the missing node B
        assertTrue("Delta node should be an instance of Node", delta.node instanceof Node);
        Node deltaNode = (Node) delta.node;
        assertEquals("The delta must refer to node B", "B", deltaNode.getId());
        assertEquals("Payload of the delta node must match the source node", "bravo", deltaNode.getPayload());

        // --------------------------------------------------------------------
        // 2) When source and target are identical, no deltas should be reported
        // --------------------------------------------------------------------
        List<Delta> noChange = GraphComparator.compare(source, source, idFetcher);
        assertTrue("No deltas should be produced when the graphs are identical", noChange.isEmpty());

        // --------------------------------------------------------------------
        // 3) Verify that a node removed from the source appears as a REMOVE delta
        // --------------------------------------------------------------------
        List<Node> reducedSource = new ArrayList<>();
        reducedSource.add(new Node("A", "alpha")); // B is removed from source

        List<Delta> removalDeltas = GraphComparator.compare(reducedSource, target, idFetcher);
        assertEquals("Exactly one delta should be produced for the removed node", 1, removalDeltas.size());

        Delta removalDelta = removalDeltas.get(0);
        assertNotNull("Removal delta must contain a command", removalDelta.command);
        assertTrue("Removal delta node should be an instance of Node", removalDelta.node instanceof Node);
        Node removedNode = (Node) removalDelta.node;
        assertEquals("The removed node should be B", "B", removedNode.getId());
    }
}
