package com.cedarsoftware.util;

import com.cedarsoftware.util.GraphComparator;
import com.cedarsoftware.util.GraphComparator.Delta;
import com.cedarsoftware.util.GraphComparator.Delta.Command;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class GraphComparator_compare_1_SDTest {

    /** Simple graph node used for the test. */
    private static class Node {
        final String id;
        final List<Node> children = new ArrayList<>();

        Node(String id) {
            this.id = id;
        }

        void add(Node n) {
            children.add(n);
        }

        @Override
        public String toString() {
            return "Node(" + id + ")";
        }
    }

    @Test
    public void testCompare() {
        // Build source graph: A -> B
        Node sourceRoot = new Node("A");
        Node sourceChild = new Node("B");
        sourceRoot.add(sourceChild);

        // Build target graph: A (no children)
        Node targetRoot = new Node("A");

        // Compare source to target – we expect a CREATE delta for node B
        List<Delta> deltas = GraphComparator.compare(
                sourceRoot,
                targetRoot,
                new GraphComparator.ID() {
                    @Override
                    public Object getId(Object o) {
                        return ((Node) o).id;
                    }
                });

        // Exactly one delta should be produced
        assertEquals("Exactly one delta expected", 1, deltas.size());

        Delta delta = deltas.get(0);

        // The command must be CREATE (add B to the target graph)
        assertEquals("Delta command should be CREATE", Command.CREATE, delta.getCommand());

        // The node referenced by the delta must be the source child (B)
        assertEquals("Delta node should be the source child B", sourceChild, delta.getNode());

        // The parent of the delta should be the target root (A)
        assertEquals("Delta parent should be the target root A", targetRoot, delta.getParent());

        // The property name (the collection field) should be the name of the children list.
        // GraphComparator uses the field name that holds the collection; in our simple Node it is "children".
        assertEquals("Delta property name should be 'children'", "children", delta.getPropertyName());
    }
}
