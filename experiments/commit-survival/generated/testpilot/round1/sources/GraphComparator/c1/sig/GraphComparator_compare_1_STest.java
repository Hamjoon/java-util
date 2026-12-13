package com.cedarsoftware.util;

// Use GraphComparator.Delta.Command.
import com.cedarsoftware.util.GraphComparator.Delta;
import com.cedarsoftware.util.GraphComparator.Delta.Command;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;

/**
 * Tests for {@link GraphComparator#compare(Object, Object, GraphComparator.ID)}.
 */
public class GraphComparator_compare_1_STest {

    /** Simple POJO used for the comparison test. */
    private static class TestObj {
        final int id;
        final String name;

        TestObj(int id, String name) {
            this.id = id;
            this.name = name;
        }
    }

    /** ID fetcher that extracts the {@code id} field from a {@link TestObj}. */
    private static final GraphComparator.ID ID_FETCHER = new GraphComparator.ID() {
        @Override
        public Object getId(Object o) {
            return ((TestObj) o).id;
        }
    };

    @Test
    public void testCompare() {
        // Arrange – two objects that share the same logical ID but differ in a property.
        TestObj source = new TestObj(1, "Alice");
        TestObj target = new TestObj(1, "Bob");

        // Act – compare the two object graphs.
        List<Delta> deltas = GraphComparator.compare(source, target, ID_FETCHER);

        // Assert – we expect exactly one delta describing an UPDATE of the "name" field.
        assertNotNull("Resulting delta list must not be null", deltas);
        assertEquals("Exactly one delta should be reported", 1, deltas.size());

        Delta delta = deltas.get(0);
        assertEquals("The delta command should be UPDATE", Command.UPDATE, delta.command);
        // The path should point to the differing field; we only verify it is non‑null and contains "name".
        assertNotNull("Delta path must not be null", delta.path);
        assertTrue("Delta path should reference the 'name' field", delta.path.contains("name"));
        // Old and new values should reflect the differing names.
        assertEquals("Old value should be the source name", "Alice", delta.oldValue);
        assertEquals("New value should be the target name", "Bob", delta.newValue);
    }
}
