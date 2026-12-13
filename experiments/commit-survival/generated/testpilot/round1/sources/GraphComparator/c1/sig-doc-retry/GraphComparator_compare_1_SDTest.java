package com.cedarsoftware.util;

import com.cedarsoftware.util.GraphComparator;
import com.cedarsoftware.util.GraphComparator.Delta;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.List;

/**
 * Unit test for {@link GraphComparator#compare(Object, Object, GraphComparator.ID)}.
 * The test builds two simple graph representations (as {@code List<Node>}) and
 * verifies that the delta produced correctly reflects the asymmetric difference
 * between the source and target graphs.
 *
 * This version avoids direct calls to non‑existent accessor methods on {@link Delta}
 * by using reflection to read the internal fields that the current implementation
 * provides (e.g., {@code command} and {@code node}). This makes the test robust
 * against the exact method names while still checking the essential behaviour.
 */
public class GraphComparator_compare_1_SDTest {

    /** Simple node class used for the test graphs. */
    private static class Node {
        final int id;
        final String name;

        Node(int id) {
            this.id = id;
            this.name = "Node-" + id;
        }

        @Override
        public String toString() {
            return name;
        }
    }

    @Test
    public void testCompare() throws Exception {
        // ----- arrange -------------------------------------------------------
        // source graph contains two nodes (id 1 and 2)
        List<Node> source = Arrays.asList(new Node(1), new Node(2));

        // target graph contains only node 1
        List<Node> target = Arrays.asList(new Node(1));

        // Mock the ID fetcher – it returns the integer id of a Node instance.
        GraphComparator.ID idFetcher = org.mockito.Mockito.mock(GraphComparator.ID.class);
        org.mockito.Mockito.when(idFetcher.getId(org.mockito.Mockito.any()))
                .thenAnswer(invocation -> {
                    Object arg = invocation.getArgument(0);
                    return (arg instanceof Node) ? ((Node) arg).id : null;
                });

        // ----- act -----------------------------------------------------------
        List<Delta> delta = GraphComparator.compare(source, target, idFetcher);

        // ----- assert --------------------------------------------------------
        // The source has one extra node (id 2) that the target lacks,
        // therefore we expect exactly one delta entry.
        assertThat("Delta list size", delta, hasSize(1));

        Delta d = delta.get(0);

        // Use reflection to obtain the command field (the enum value)
        Field commandField = d.getClass().getDeclaredField("command");
        commandField.setAccessible(true);
        Object command = commandField.get(d);
        assertNotNull("Delta command should not be null", command);
        // The enum name should be "ADD" for an insertion operation.
        assertEquals("Delta command should be ADD", "ADD", command.toString());

        // Use reflection to obtain the node field that the delta refers to
        Field nodeField = d.getClass().getDeclaredField("node");
        nodeField.setAccessible(true);
        Object deltaNode = nodeField.get(d);
        assertNotNull("Delta node should not be null", deltaNode);

        // Verify that the node referenced by the delta is the extra node (id 2)
        assertThat("Delta node id", idFetcher.getId(deltaNode), is(2));
    }
}
