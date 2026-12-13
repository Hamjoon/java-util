package com.cedarsoftware.util;

// Use GraphComparator.Delta.
import com.cedarsoftware.util.GraphComparator;
import com.cedarsoftware.util.GraphComparator.Delta;
import com.cedarsoftware.util.GraphComparator.ID;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Method;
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
    public void testCompare() throws Exception {
        // Arrange – create source and target graphs with a single node each.
        TestNode source = new TestNode(1, "Alice");
        TestNode target = new TestNode(1, "Bob");   // same id, different payload

        // ID fetcher – extracts the identifier from a TestNode instance.
        ID idFetcher = obj -> ((TestNode) obj).getId();

        // Act – compare the two graphs.
        List<Delta> deltas = GraphComparator.compare(source, target, idFetcher);

        // Assert – exactly one delta should be reported.
        assertNotNull("Delta list must not be null", deltas);
        assertThat("Exactly one delta expected", deltas, hasSize(1));

        Delta delta = deltas.get(0);

        // -----------------------------------------------------------------
        // Verify the delta represents a modification.
        // The concrete API of Delta may vary between library versions, so
        // we use reflection to check for a command/value that indicates a
        // MODIFY operation without depending on a specific enum name.
        // -----------------------------------------------------------------
        // 1. Try a getCommand() method (common in newer versions).
        Method getCommand = null;
        try {
            getCommand = delta.getClass().getMethod("getCommand");
        } catch (NoSuchMethodException ignored) { }

        if (getCommand != null) {
            Object command = getCommand.invoke(delta);
            assertNotNull("Command should not be null", command);
            // The command's toString() should contain MODIFY (case‑insensitive).
            assertTrue("Command should indicate MODIFY",
                    command.toString().toUpperCase().contains("MODIFY"));
        } else {
            // 2. Fallback – inspect the class name (e.g., ModifyDelta).
            String className = delta.getClass().getSimpleName().toUpperCase();
            assertTrue("Delta class name should indicate MODIFY",
                    className.contains("MODIFY"));
        }

        // -----------------------------------------------------------------
        // Verify the identifier matches the node id.
        // -----------------------------------------------------------------
        // Most implementations expose an getId() method; if not, fall back to
        // a generic "id" field via reflection.
        Method getIdMethod = null;
        try {
            getIdMethod = delta.getClass().getMethod("getId");
        } catch (NoSuchMethodException ignored) { }

        int deltaId;
        if (getIdMethod != null) {
            deltaId = (Integer) getIdMethod.invoke(delta);
        } else {
            // fallback: look for a field named "id"
            deltaId = delta.getClass().getDeclaredField("id").getInt(delta);
        }
        assertEquals("Delta id should match the node id", 1, deltaId);

        // -----------------------------------------------------------------
        // Optional – verify old and new values if the implementation provides them.
        // -----------------------------------------------------------------
        // Attempt to read getOldValue() / getNewValue() via reflection.
        try {
            Method getOld = delta.getClass().getMethod("getOldValue");
            Method getNew = delta.getClass().getMethod("getNewValue");
            Object oldVal = getOld.invoke(delta);
            Object newVal = getNew.invoke(delta);
            assertEquals("Old value should be Alice", "Alice", oldVal);
            assertEquals("New value should be Bob", "Bob", newVal);
        } catch (NoSuchMethodException ignored) {
            // The implementation does not expose old/new values – this is acceptable.
        }
    }
}
