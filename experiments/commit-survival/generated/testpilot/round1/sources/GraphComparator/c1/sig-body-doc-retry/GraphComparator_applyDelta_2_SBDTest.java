package com.cedarsoftware.util;

import com.cedarsoftware.util.GraphComparator;
import com.cedarsoftware.util.GraphComparator.Delta;
import com.cedarsoftware.util.GraphComparator.Delta.Command;
import com.cedarsoftware.util.GraphComparator.DeltaError;
import com.cedarsoftware.util.GraphComparator.DeltaProcessor;
import com.cedarsoftware.util.GraphComparator.ID;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class GraphComparator_applyDelta_2_SBDTest {

    // Simple POJO used as the source graph object
    public static class SimpleNode {
        public String name = "node";
    }

    @Test
    public void testApplyDelta() throws Exception {
        // ----- arrange -------------------------------------------------------
        SimpleNode source = new SimpleNode();

        // Mock the ID fetcher – it returns a constant id for the source object
        ID idFetcher = mock(ID.class);
        when(idFetcher.getId(source)).thenReturn("myId");

        // Build a real Delta instance.
        // The Delta constructor requires six arguments (Object, String, String, Object, Object, Object).
        // For this test we only care about the id and the command, so the other arguments can be null.
        Delta delta = new Delta(null, "myId", null, null, null, null);
        setField(delta, "id", "myId");                 // the id that matches the source
        setField(delta, "fieldName", null);            // OBJECT_ORPHAN does not need a field
        setField(delta, "cmd", Command.OBJECT_ORPHAN); // the command we want to test

        // Mock the DeltaProcessor – we will verify that the correct method is invoked
        DeltaProcessor processor = mock(DeltaProcessor.class);

        // ----- act -----------------------------------------------------------
        List<DeltaError> errors = GraphComparator.applyDelta(
                source,
                Collections.singletonList(delta),
                idFetcher,
                processor,
                false);

        // ----- assert ---------------------------------------------------------
        // No errors should be reported
        assertTrue("applyDelta should return an empty error list", errors.isEmpty());

        // The processor's processObjectOrphan method must have been called exactly once
        verify(processor, times(1))
                .processObjectOrphan(eq(source), isNull(Field.class), eq(delta));

        // No other processor methods should have been invoked
        verifyNoMoreInteractions(processor);
    }

    /**
     * Utility to set a (possibly private) field via reflection.
     */
    private static void setField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }
}
