package com.cedarsoftware.util;

import com.cedarsoftware.util.GraphComparator.Delta;
import com.cedarsoftware.util.GraphComparator.DeltaError;
import com.cedarsoftware.util.GraphComparator.DeltaProcessor;
import com.cedarsoftware.util.GraphComparator.ID;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class GraphComparator_getJavaDeltaProcessor_3_SUTest {

    /** Simple POJO used for graph comparison. */
    public static class MyNode {
        private final String id;
        private String value;

        public MyNode(String id, String value) {
            this.id = id;
            this.value = value;
        }

        public String getId() {
            return id;
        }

        public String getValue() {
            return value;
        }

        public void setValue(String value) {
            this.value = value;
        }

        // equals / hashCode are not required for the test – GraphComparator uses the ID fetcher.
    }

    @Test
    public void testGetJavaDeltaProcessor() {
        // ------------------------------------------------------------
        // 1. Build source and target graphs (simple lists of MyNode)
        // ------------------------------------------------------------
        MyNode sourceNode = new MyNode("node-1", "oldValue");
        List<MyNode> sourceGraph = new ArrayList<>();
        sourceGraph.add(sourceNode);

        MyNode targetNode = new MyNode("node-1", "newValue");
        List<MyNode> targetGraph = new ArrayList<>();
        targetGraph.add(targetNode);

        // ------------------------------------------------------------
        // 2. Define an ID fetcher that extracts the id from MyNode
        // ------------------------------------------------------------
        ID idFetcher = obj -> {
            if (obj instanceof MyNode) {
                return ((MyNode) obj).getId();
            }
            throw new IllegalArgumentException("Unsupported type: " + obj.getClass());
        };

        // ------------------------------------------------------------
        // 3. Compute the deltas between source and target
        // ------------------------------------------------------------
        List<Delta> deltas = GraphComparator.compare(sourceGraph, targetGraph, idFetcher);
        assertNotNull("Deltas list must not be null", deltas);
        assertEquals("Exactly one delta (value change) is expected", 1, deltas.size());

        // ------------------------------------------------------------
        // 4. Retrieve the Java DeltaProcessor
        // ------------------------------------------------------------
        DeltaProcessor processor = GraphComparator.getJavaDeltaProcessor();
        assertNotNull("DeltaProcessor must not be null", processor);

        // ------------------------------------------------------------
        // 5. Apply the deltas to the source graph
        // ------------------------------------------------------------
        List<DeltaError> errors = GraphComparator.applyDelta(sourceGraph, deltas, idFetcher, processor);
        assertNotNull("Errors list must not be null", errors);
        assertTrue("No errors should be reported when applying a valid delta", errors.isEmpty());

        // ------------------------------------------------------------
        // 6. Verify that the source graph now matches the target graph
        // ------------------------------------------------------------
        assertEquals("Source graph should still contain exactly one element", 1, sourceGraph.size());
        MyNode updatedNode = sourceGraph.get(0);
        assertEquals("Node ID must be unchanged", "node-1", updatedNode.getId());
        assertEquals("Node value must have been updated by the delta processor", "newValue", updatedNode.getValue());
    }
}
