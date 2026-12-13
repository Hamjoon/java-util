package com.cedarsoftware.util;

import com.cedarsoftware.util.GraphComparator;
import com.cedarsoftware.util.GraphComparator.Delta;
import com.cedarsoftware.util.GraphComparator.DeltaProcessor;
import com.cedarsoftware.util.GraphComparator.ID;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class GraphComparator_applyDelta_2_SDTest {

    /** Simple bean used for the test. */
    public static class SimpleBean {
        public int value;

        public SimpleBean(int value) {
            this.value = value;
        }
    }

    @Test
    public void testApplyDelta() {
        // Arrange – create source and target objects that differ by one field.
        SimpleBean source = new SimpleBean(1);
        SimpleBean target = new SimpleBean(42);

        // ID fetcher – use object identity as the unique identifier.
        ID idFetcher = new ID() {
            @Override
            public Object getId(Object o) {
                return System.identityHashCode(o);
            }
        };

        // Generate the delta list by comparing source to target.
        List<Delta> deltaList = GraphComparator.compare(source, target, idFetcher);

        // Sanity‑check that a delta was produced.
        assertNotNull("Delta list must not be null", deltaList);
        assertFalse("Delta list must contain at least one command", deltaList.isEmpty());

        // The delta processor – we do not need any custom processing for this test.
        DeltaProcessor noopProcessor = new DeltaProcessor() {
            @Override
            public void processDelta(Object src, Delta delta, ID id) {
                // No‑op: the default applyDelta logic will handle the delta.
            }

            @Override
            public void processListSetElement(Object src, Field field, Delta delta) {
                // No‑op: required for the abstract method in DeltaProcessor.
            }
        };

        // Act – apply the generated deltas back onto the original source object.
        List<GraphComparator.DeltaError> errors = GraphComparator.applyDelta(source, deltaList, idFetcher, noopProcessor, false);

        // Assert – no errors should have been reported.
        assertTrue("applyDelta should return an empty error list", errors == null || errors.isEmpty());

        // The source object should now reflect the target's state.
        assertEquals("Source object's field should have been updated by applyDelta", target.value, source.value);
    }
}
