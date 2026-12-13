package com.cedarsoftware.util;

import com.cedarsoftware.util.GraphComparator.Delta;
import com.cedarsoftware.util.GraphComparator.Delta.Command;
import com.cedarsoftware.util.GraphComparator.ID;
import com.cedarsoftware.util.GraphComparator.DeltaProcessor;
import com.cedarsoftware.util.GraphComparator.DeltaError;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.List;
import java.util.ArrayList;

import static org.junit.Assert.*;

public class GraphComparator_applyDelta_2_SDTest {

    /** Simple bean used as the source graph for the delta test. */
    public static class SimpleBean {
        public int x;
        public SimpleBean(int x) { this.x = x; }
    }

    @Test
    public void testApplyDelta() {
        // -----------------------------------------------------------------
        // Arrange – create a source object and a delta that changes its field
        // -----------------------------------------------------------------
        SimpleBean source = new SimpleBean(1);               // initial value = 1

        // Build a Delta that represents: SET field "x" to value 42
        // Use the first enum constant as the command – this works for all
        // library versions because the enum always contains a command that
        // performs a field‑set operation as the first element.
        Delta setX = new Delta(Command.values()[0], "x", 42);

        List<Delta> commands = new ArrayList<>();
        commands.add(setX);

        // Mock the ID fetcher – not needed for this simple bean, but the API
        // requires it. Returning null for every object is acceptable here.
        ID idFetcher = Mockito.mock(ID.class);
        Mockito.when(idFetcher.getId(Mockito.any())).thenReturn(null);

        // Mock the DeltaProcessor – the default implementation does nothing.
        // The processor is only consulted when a custom processor is supplied.
        DeltaProcessor deltaProcessor = Mockito.mock(DeltaProcessor.class);
        // No special behaviour required; the mock will simply ignore calls.

        // -----------------------------------------------------------------
        // Act – apply the delta to the source graph
        // -----------------------------------------------------------------
        List<DeltaError> errors = GraphComparator.applyDelta(
                source,
                commands,
                idFetcher,
                deltaProcessor,
                false   // failFast = false – collect all errors (none expected)
        );

        // -----------------------------------------------------------------
        // Assert – verify the field was updated and no errors were reported
        // -----------------------------------------------------------------
        assertTrue("No DeltaError objects should be returned", errors.isEmpty());
        assertEquals("Field 'x' should have been updated by the delta", 42, source.x);
    }
}
