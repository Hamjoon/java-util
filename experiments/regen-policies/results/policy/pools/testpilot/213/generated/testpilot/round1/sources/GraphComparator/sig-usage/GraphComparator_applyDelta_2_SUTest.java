package com.cedarsoftware.util;

import com.cedarsoftware.util.GraphComparator;
import com.cedarsoftware.util.GraphComparator.Delta;
import com.cedarsoftware.util.GraphComparator.ID;
import com.cedarsoftware.util.GraphComparator.DeltaProcessor;
import com.cedarsoftware.util.GraphComparator.DeltaError;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class GraphComparator_applyDelta_2_SUTest {

    /** Simple POJO used for the test – it has an ID field and a mutable value field. */
    public static class MyClass {
        private final int id;
        private String value;

        public MyClass(int id, String value) {
            this.id = id;
            this.value = value;
        }

        public int getId() {
            return id;
        }

        public String getValue() {
            return value;
        }

        public void setValue(String value) {
            this.value = value;
        }
    }

    @Test
    public void testApplyDelta() {
        // Arrange – two objects that differ only in the mutable 'value' field.
        MyClass source = new MyClass(1, "alpha");
        MyClass target = new MyClass(1, "beta");

        // ID fetcher required by GraphComparator.
        ID idFetcher = obj -> {
            if (obj instanceof MyClass) {
                return ((MyClass) obj).getId();
            }
            throw new IllegalArgumentException("Unsupported type");
        };

        // Produce the delta list that would transform source into target.
        List<Delta> deltas = GraphComparator.compare(source, target, idFetcher);
        assertFalse("Delta list should not be empty when objects differ", deltas.isEmpty());

        // Use the built‑in Java delta processor.
        DeltaProcessor processor = GraphComparator.getJavaDeltaProcessor();

        // Act – apply the deltas to the source object.
        List<DeltaError> errors = GraphComparator.applyDelta(source, deltas, idFetcher, processor);

        // Assert – no errors and the source now matches the target.
        assertTrue("Applying deltas should produce no errors", errors.isEmpty());
        assertEquals("After applying deltas, the value should be updated", target.getValue(), source.getValue());
    }
}
