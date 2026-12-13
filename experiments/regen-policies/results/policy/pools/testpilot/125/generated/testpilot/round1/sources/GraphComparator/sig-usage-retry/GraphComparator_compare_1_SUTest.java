package com.cedarsoftware.util;

import com.cedarsoftware.util.GraphComparator;
import com.cedarsoftware.util.GraphComparator.Delta;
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

        // The command field is an enum; we compare its name to "UPDATE"
        assertEquals("The delta should be an UPDATE command",
                "UPDATE", delta.command.name());

        // The path field is a List (or similar) that should contain the child id (2)
        assertTrue("Delta path should contain the child id",
                delta.path != null && delta.path.contains(2));

        // The old and new values are stored directly in the delta fields
        assertEquals("Old value should be the source child name",
                "alpha", delta.oldValue);
        assertEquals("New value should be the target child name",
                "beta", delta.newValue);
    }
}
