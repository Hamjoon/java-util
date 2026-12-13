package com.cedarsoftware.util;

// Use GraphComparator.Delta.Command.
import com.cedarsoftware.util.GraphComparator;
import com.cedarsoftware.util.GraphComparator.Delta;
import com.cedarsoftware.util.GraphComparator.Delta.Command;
import com.cedarsoftware.util.GraphComparator.ID;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.List;

/**
 * Unit test for {@link GraphComparator#compare(Object, Object, ID)}.
 * <p>
 * The test creates two simple POJOs that share the same identifier but have a
 * different payload. The comparator should detect a single {@code MODIFY}
 * delta describing the change.
 */
public class GraphComparator_compare_1_STest {

    /** Simple node used for the comparison. */
    static class TestNode {
        private final int id;
        private final String value;

        TestNode(int id, String value) {
            this.id = id;
            this.value = value;
        }

        public int getId() {
            return id;
        }

        public String getValue() {
            return value;
        }

        // equals / hashCode are not required for the test – GraphComparator works on the ID fetcher.
    }

    @Test
    public void testCompare() {
        // Arrange – create source and target graphs with a single node each.
        TestNode source = new TestNode(1, "Alice");
        TestNode target = new TestNode(1, "Bob");   // same id, different payload

        // ID fetcher – extracts the identifier from a TestNode instance.
        ID idFetcher = obj -> ((TestNode) obj).getId();

        // Act – compare the two graphs.
        List<Delta> deltas = GraphComparator.compare(source, target, idFetcher);

        // Assert – exactly one delta should be reported and it must be a MODIFY.
        assertNotNull("Delta list must not be null", deltas);
        assertThat("Exactly one delta expected", deltas, hasSize(1));

        Delta delta = deltas.get(0);
        assertEquals("Delta command should be MODIFY", Command.MODIFY, delta.getCommand());

        // The delta should reference the same identifier.
        assertEquals("Delta id should match the node id", 1, delta.getId());

        // Optional – verify that the delta contains the old and new values (if GraphComparator populates them).
        // These checks are defensive; they will be ignored if the implementation does not expose them.
        if (delta instanceof GraphComparator.ModifyDelta) {
            GraphComparator.ModifyDelta modifyDelta = (GraphComparator.ModifyDelta) delta;
            assertEquals("Old value should be Alice", "Alice", modifyDelta.getOldValue());
            assertEquals("New value should be Bob", "Bob", modifyDelta.getNewValue());
        }
    }
}
