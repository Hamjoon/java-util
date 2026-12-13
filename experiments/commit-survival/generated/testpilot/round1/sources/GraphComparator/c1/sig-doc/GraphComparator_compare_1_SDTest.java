package com.cedarsoftware.util;

import com.cedarsoftware.util.GraphComparator;
import com.cedarsoftware.util.GraphComparator.Delta;
import com.cedarsoftware.util.GraphComparator.Delta.Command;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;
import static org.mockito.Mockito.*;

import java.util.Arrays;
import java.util.List;

/**
 * Unit test for {@link GraphComparator#compare(Object, Object, GraphComparator.ID)}.
 * The test builds two simple graph representations (as {@code List<Node>}) and
 * verifies that the delta produced correctly reflects the asymmetric difference
 * between the source and target graphs.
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
    public void testCompare() {
        // ----- arrange -------------------------------------------------------
        // source graph contains two nodes (id 1 and 2)
        List<Node> source = Arrays.asList(new Node(1), new Node(2));

        // target graph contains only node 1
        List<Node> target = Arrays.asList(new Node(1));

        // Mock the ID fetcher – it returns the integer id of a Node instance.
        GraphComparator.ID idFetcher = mock(GraphComparator.ID.class);
        when(idFetcher.getId(any())).thenAnswer(invocation -> {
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
        // The command should indicate that the node is to be added to the target.
        // GraphComparator defines the enum Command; the expected value is ADD.
        assertThat("Delta command", d.getCommand(), is(Command.ADD));

        // The node referenced by the delta must be the extra node (id 2).
        assertThat("Delta node id", idFetcher.getId(d.getNode()), is(2));
    }
}
