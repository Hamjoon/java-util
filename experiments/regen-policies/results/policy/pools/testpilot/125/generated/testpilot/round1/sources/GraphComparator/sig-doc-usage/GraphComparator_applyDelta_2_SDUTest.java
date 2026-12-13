package com.cedarsoftware.util;

import com.cedarsoftware.util.GraphComparator;
import com.cedarsoftware.util.GraphComparator.Delta;
import com.cedarsoftware.util.GraphComparator.DeltaError;
import com.cedarsoftware.util.GraphComparator.DeltaProcessor;
import com.cedarsoftware.util.GraphComparator.ID;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class GraphComparator_applyDelta_2_SDUTest {

    /** Simple POJO used for the comparison test. */
    public static class MyClass {
        private final int id;
        private String name;

        public MyClass(int id, String name) {
            this.id = id;
            this.name = name;
        }

        public int getId() {
            return id;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }
    }

    @Test
    public void testApplyDelta() {
        // -----------------------------------------------------------------
        // Arrange – create two graphs that differ only in the 'name' field.
        // -----------------------------------------------------------------
        MyClass source = new MyClass(1, "oldValue");
        MyClass target = new MyClass(1, "newValue");

        // ID fetcher – GraphComparator uses this to locate objects by logical ID.
        ID idFetcher = obj -> {
            if (obj instanceof MyClass) {
                return ((MyClass) obj).getId();
            }
            throw new IllegalArgumentException("Unsupported type: " + obj);
        };

        // Generate the delta list that would transform 'source' into 'target'.
        List<Delta> deltas = GraphComparator.compare(source, target, idFetcher);
        assertNotNull("Delta list must not be null", deltas);
        assertFalse("There should be at least one delta (the name change)", deltas.isEmpty());

        // Obtain the default Java delta processor.
        DeltaProcessor processor = GraphComparator.getJavaDeltaProcessor();

        // -----------------------------------------------------------------
        // Act – apply the deltas to the source graph.
        // -----------------------------------------------------------------
        List<DeltaError> errors = GraphComparator.applyDelta(source, deltas, idFetcher, processor);
        // Also test the overload with failFast = true (should behave the same here).
        List<DeltaError> errorsFailFast = GraphComparator.applyDelta(source, deltas, idFetcher, processor, true);

        // -----------------------------------------------------------------
        // Assert – no errors and the source object reflects the target state.
        // -----------------------------------------------------------------
        assertTrue("Applying deltas should produce no errors", errors.isEmpty());
        assertTrue("Applying deltas with failFast should also produce no errors", errorsFailFast.isEmpty());

        assertEquals("After applying deltas, the name field must be updated",
                "newValue", source.getName());
    }
}
