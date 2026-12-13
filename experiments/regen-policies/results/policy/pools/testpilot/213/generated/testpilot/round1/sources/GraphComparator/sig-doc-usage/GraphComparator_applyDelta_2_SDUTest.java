package com.cedarsoftware.util;

import com.cedarsoftware.util.GraphComparator.Delta;
import com.cedarsoftware.util.GraphComparator.DeltaError;
import com.cedarsoftware.util.GraphComparator.DeltaProcessor;
import com.cedarsoftware.util.GraphComparator.ID;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class GraphComparator_applyDelta_2_SDUTest {

    /** Simple POJO used for the test. */
    public static class MyClass {
        private final int id;
        private String name;

        public MyClass(int id, String name) {
            this.id = id;
            this.name = name;
        }

        public int getId() { return id; }

        public String getName() { return name; }

        public void setName(String name) { this.name = name; }
    }

    @Test
    public void testApplyDelta() {
        // ------------------------------------------------------------
        // Arrange – create source and target graphs that differ by one field
        // ------------------------------------------------------------
        MyClass source = new MyClass(1, "oldValue");
        MyClass target = new MyClass(1, "newValue");

        // ID fetcher – GraphComparator uses this to locate nodes in the graph
        ID idFetcher = obj -> {
            if (obj instanceof MyClass) {
                return ((MyClass) obj).getId();
            }
            throw new IllegalArgumentException("Unsupported type: " + obj.getClass());
        };

        // ------------------------------------------------------------
        // Act – generate the delta list using the compare API
        // ------------------------------------------------------------
        List<Delta> deltas = GraphComparator.compare(source, target, idFetcher);

        // Verify that a delta was indeed produced (the name field should change)
        assertThat("Delta list should not be empty", deltas, is(not(empty())));

        // ------------------------------------------------------------
        // Apply the delta to the source graph using the default Java processor
        // ------------------------------------------------------------
        DeltaProcessor processor = GraphComparator.getJavaDeltaProcessor();

        // Normal apply (failFast = false / omitted)
        List<DeltaError> errors = GraphComparator.applyDelta(source, deltas, idFetcher, processor);
        assertTrue("No errors should be reported when applying a valid delta", errors.isEmpty());

        // Verify that the source object was updated to match the target
        assertEquals("The name field should have been updated by applyDelta", "newValue", source.getName());

        // ------------------------------------------------------------
        // Apply the same delta again with failFast = true – should be a no‑op
        // ------------------------------------------------------------
        List<DeltaError> errorsFailFast = GraphComparator.applyDelta(source, deltas, idFetcher, processor, true);
        assertTrue("Applying an already‑applied delta with failFast should produce no errors", errorsFailFast.isEmpty());

        // The object should still hold the new value
        assertEquals("The name field should remain unchanged after re‑applying", "newValue", source.getName());
    }
}
