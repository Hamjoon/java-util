package com.cedarsoftware.util;

import com.cedarsoftware.util.GraphComparator;
import com.cedarsoftware.util.GraphComparator.Delta;
import com.cedarsoftware.util.GraphComparator.DeltaError;
import com.cedarsoftware.util.GraphComparator.DeltaProcessor;
import com.cedarsoftware.util.GraphComparator.ID;
import com.cedarsoftware.util.GraphComparator.Delta.Command;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

public class GraphComparator_applyDelta_2_SBUTest {

    // Simple POJO used as source graph object
    public static class MyClass {
        public final int id;
        public String name;

        public MyClass(int id, String name) {
            this.id = id;
            this.name = name;
        }
    }

    @Test
    public void testApplyDelta() {
        // -----------------------------------------------------------------
        // Setup common fixtures
        // -----------------------------------------------------------------
        MyClass source = new MyClass(1, "old");

        // ID fetcher – returns the id field of MyClass as a String (matches Delta ctor)
        ID idFetcher = obj -> {
            if (obj instanceof MyClass) {
                return String.valueOf(((MyClass) obj).id);
            }
            throw new IllegalArgumentException("Not a MyClass instance");
        };

        // Mock DeltaProcessor – we will verify interactions and also
        // force an exception for one of the scenarios.
        DeltaProcessor processor = Mockito.mock(DeltaProcessor.class);

        // -----------------------------------------------------------------
        // 1) Successful OBJECT_ASSIGN_FIELD processing
        // -----------------------------------------------------------------
        Delta assignDelta = new Delta(
                Command.OBJECT_ASSIGN_FIELD,   // cmd
                "1",                           // sourceId (as String)
                "name",                        // field name
                "new",                         // new value
                null,                          // old value (not used here)
                null);                         // extra (not used here)

        List<Delta> assignList = Collections.singletonList(assignDelta);

        List<DeltaError> assignErrors = GraphComparator.applyDelta(source, assignList, idFetcher, processor, false);
        assertTrue("No errors expected for successful assignment", assignErrors.isEmpty());

        // Verify that the processor was called with the correct arguments
        verify(processor, times(1)).processObjectAssignField(eq(source), any(Field.class), eq(assignDelta));

        // Reset mock for next scenario
        reset(processor);

        // -----------------------------------------------------------------
        // 2) Source object not found (id does not exist in source graph)
        // -----------------------------------------------------------------
        Delta missingSourceDelta = new Delta(
                Command.OBJECT_ASSIGN_FIELD,
                "99",          // non‑existent id
                "name",
                "new",
                null,
                null);

        List<Delta> missingSourceList = Collections.singletonList(missingSourceDelta);

        List<DeltaError> missingSourceErrors = GraphComparator.applyDelta(source, missingSourceList, idFetcher, processor, false);
        assertEquals("Exactly one error expected when source object is missing", 1, missingSourceErrors.size());
        DeltaError err1 = missingSourceErrors.get(0);
        assertTrue("Error message should mention source object not found",
                err1.getError().toLowerCase().contains("source object not found"));
        assertEquals("Delta attached to error should be the one we supplied",
                missingSourceDelta, err1.getCmd());

        // Processor must not be invoked
        verifyNoInteractions(processor);

        // -----------------------------------------------------------------
        // 3) Field name missing on the source object
        // -----------------------------------------------------------------
        Delta missingFieldDelta = new Delta(
                Command.OBJECT_ASSIGN_FIELD,
                "1",
                "nonExistentField",
                "new",
                null,
                null);

        List<Delta> missingFieldList = Collections.singletonList(missingFieldDelta);

        List<DeltaError> missingFieldErrors = GraphComparator.applyDelta(source, missingFieldList, idFetcher, processor, false);
        assertEquals("Exactly one error expected when field name is missing", 1, missingFieldErrors.size());
        DeltaError err2 = missingFieldErrors.get(0);
        assertTrue("Error message should mention field name missing",
                err2.getError().toLowerCase().contains("field name missing"));
        assertEquals("Delta attached to error should be the one we supplied",
                missingFieldDelta, err2.getCmd());

        // Processor must not be invoked
        verifyNoInteractions(processor);

        // -----------------------------------------------------------------
        // 4) Exception thrown by the processor – should be captured as DeltaError
        // -----------------------------------------------------------------
        // Configure the mock to throw when processing this specific delta
        Delta exceptionDelta = new Delta(
                Command.OBJECT_ASSIGN_FIELD,
                "1",
                "name",
                "boom",
                null,
                null);

        doThrow(new RuntimeException("boom"))
                .when(processor)
                .processObjectAssignField(eq(source), any(Field.class), eq(exceptionDelta));

        List<Delta> exceptionList = Collections.singletonList(exceptionDelta);
        List<DeltaError> exceptionErrors = GraphComparator.applyDelta(source, exceptionList, idFetcher, processor, false);
        assertEquals("Exactly one error expected when processor throws", 1, exceptionErrors.size());
        DeltaError err3 = exceptionErrors.get(0);
        assertTrue("Error message should contain the exception message",
                err3.getError().contains("boom"));
        assertEquals("Delta attached to error should be the one we supplied",
                exceptionDelta, err3.getCmd());

        // Verify that the processor was indeed called (and threw)
        verify(processor, times(1)).processObjectAssignField(eq(source), any(Field.class), eq(exceptionDelta));
    }
}
