package com.cedarsoftware.util;

import com.cedarsoftware.util.GraphComparator;
import com.cedarsoftware.util.GraphComparator.Delta;
import com.cedarsoftware.util.GraphComparator.Delta.Command;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class GraphComparator_compare_1_SBDTest {

    /** Simple POJO used as graph node – it has an identifiable “id” field and a regular data field. */
    public static class Node {
        public final int id;
        public String name;

        public Node(int id, String name) {
            this.id = id;
            this.name = name;
        }
    }

    @Test
    public void testCompare() {
        // source graph – a single node with name "Alice"
        Node source = new Node(1, "Alice");
        // target graph – same logical node (same id) but name changed to "Bob"
        Node target = new Node(1, "Bob");

        // ID fetcher – tells GraphComparator how to obtain the unique identifier for a node
        GraphComparator.ID idFetcher = obj -> ((Node) obj).id;

        // Run the comparison
        List<Delta> deltas = GraphComparator.compare(source, target, idFetcher);

        // There should be exactly one delta: the changed “name” field
        assertEquals("Expected exactly one delta for the changed field", 1, deltas.size());

        Delta delta = deltas.get(0);

        // The command must be OBJECT_ASSIGN_FIELD (field value replacement)
        assertEquals("Delta command should indicate a field assignment",
                Command.OBJECT_ASSIGN_FIELD, delta.getCmd());

        // The field that changed is “name”
        assertEquals("Field name should be 'name'", "name", delta.getFieldName());

        // Verify the old and new values are as expected
        // GraphComparator.Delta exposes the original and new values via getSrc() and getTarget()
        assertEquals("Old value should be 'Alice'", "Alice", delta.getSrc());
        assertEquals("New value should be 'Bob'", "Bob", delta.getTarget());
    }
}
