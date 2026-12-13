package com.cedarsoftware.util;

import com.cedarsoftware.util.GraphComparator;
import com.cedarsoftware.util.GraphComparator.Delta;
import com.cedarsoftware.util.GraphComparator.Delta.Command;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class GraphComparator_compare_1_SUTest {

    @Test
    public void testCompare() {
        // Simple POJO used for the graph comparison
        class Node {
            private final int id;
            private String name;
            private Node child;

            Node(int id, String name) {
                this.id = id;
                this.name = name;
            }

            int getId() {
                return id;
            }

            String getName() {
                return name;
            }

            void setName(String name) {
                this.name = name;
            }

            Node getChild() {
                return child;
            }

            void setChild(Node child) {
                this.child = child;
            }
        }

        // Build source graph
        Node source = new Node(1, "root");
        Node sourceChild = new Node(2, "alpha");
        source.setChild(sourceChild);

        // Build target graph – same structure, but child name differs
        Node target = new Node(1, "root");
        Node targetChild = new Node(2, "beta");   // <-- name change
        target.setChild(targetChild);

        // ID fetcher that extracts the integer id from a Node
        GraphComparator.ID idFetcher = obj -> {
            if (obj instanceof Node) {
                return ((Node) obj).getId();
            }
            throw new IllegalArgumentException("Unsupported type: " + obj.getClass());
        };

        // Perform the comparison
        List<Delta> deltas = GraphComparator.compare(source, target, idFetcher);

        // Verify that a single UPDATE delta is produced for the changed child name
        assertNotNull("Delta list must not be null", deltas);
        assertEquals("Exactly one delta should be reported", 1, deltas.size());

        Delta delta = deltas.get(0);
        assertEquals("The delta should be an UPDATE command", Command.UPDATE, delta.getCommand());

        // Optional deeper checks – ensure the path points to the child node and the values differ
        assertThat("Delta path should contain the child id", delta.getPath(),
                org.hamcrest.Matchers.hasItem(2));
        assertEquals("Old value should be the source child name",
                "alpha", delta.getOldValue());
        assertEquals("New value should be the target child name",
                "beta", delta.getNewValue());
    }
}
