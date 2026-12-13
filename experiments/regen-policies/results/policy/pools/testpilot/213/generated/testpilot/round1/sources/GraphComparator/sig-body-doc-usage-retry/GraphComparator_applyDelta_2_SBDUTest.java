package com.cedarsoftware.util;

import com.cedarsoftware.util.GraphComparator.Delta;
import com.cedarsoftware.util.GraphComparator.DeltaError;
import com.cedarsoftware.util.GraphComparator.DeltaProcessor;
import com.cedarsoftware.util.GraphComparator.ID;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Tests for {@link GraphComparator#applyDelta(Object, List, ID, DeltaProcessor, boolean[])}.
 */
public class GraphComparator_applyDelta_2_SBDUTest {

    /** Simple bean used as source graph element. */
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
    }

    @Test
    public void testApplyDelta() {
        // -----------------------------------------------------------------
        // 1. Successful delta application – OBJECT_ASSIGN_FIELD
        // -----------------------------------------------------------------
        MyClass source = new MyClass(1, "old");

        // ID fetcher – extracts the integer id from MyClass
        ID idFetcher = obj -> {
            if (obj instanceof MyClass) {
                return ((MyClass) obj).getId();
            }
            throw new IllegalArgumentException("Not a MyClass instance");
        };

        // Build a delta that changes the 'value' field to "new"
        Delta assignDelta = new Delta(
                1,                                 // id
                "value",                           // field name
                Delta.Command.OBJECT_ASSIGN_FIELD,// command
                "new",                             // new value (payload)
                null,                              // old value (unused in this test)
                null                               // extra data (unused)
        );

        // Mock the DeltaProcessor – we only care that the correct method is invoked
        DeltaProcessor processor = mock(DeltaProcessor.class);

        // Apply the delta
        List<DeltaError> errors = GraphComparator.applyDelta(
                source,
                Collections.singletonList(assignDelta),
                idFetcher,
                processor,
                false);

        // No errors expected
        assertTrue("No errors should be reported for a valid delta", errors.isEmpty());

        // Verify that the processor was called with the correct arguments
        ArgumentCaptor<Object> srcCaptor = ArgumentCaptor.forClass(Object.class);
        ArgumentCaptor<Field> fieldCaptor = ArgumentCaptor.forClass(Field.class);
        ArgumentCaptor<Delta> deltaCaptor = ArgumentCaptor.forClass(Delta.class);
        verify(processor, times(1))
                .processObjectAssignField(srcCaptor.capture(), fieldCaptor.capture(), deltaCaptor.capture());

        assertSame("Processor should receive the original source object", source, srcCaptor.getValue());
        assertEquals("Processor should receive the correct field", "value", fieldCaptor.getValue().getName());
        assertSame("Processor should receive the same delta instance", assignDelta, deltaCaptor.getValue());

        // -----------------------------------------------------------------
        // 2. Error handling – source object not found
        // -----------------------------------------------------------------
        // Create a delta that refers to a non‑existent id (99)
        Delta missingIdDelta = new Delta(
                99,
                "value",
                Delta.Command.OBJECT_ASSIGN_FIELD,
                "ignored",
                null,
                null
        );

        List<DeltaError> missingIdErrors = GraphComparator.applyDelta(
                source,
                Collections.singletonList(missingIdDelta),
                idFetcher,
                processor,
                false);

        assertEquals("Exactly one error should be reported when the source id is missing",
                1, missingIdErrors.size());

        DeltaError err = missingIdErrors.get(0);
        assertTrue("Error message should mention 'source object not found'",
                err.getError().contains("source object not found"));
        assertSame("Error should reference the original delta", missingIdDelta, err.getCmd());

        // -----------------------------------------------------------------
        // 3. Error handling – field name missing
        // -----------------------------------------------------------------
        // Delta with a valid id but an unknown field name
        Delta unknownFieldDelta = new Delta(
                1,
                "nonExistentField",
                Delta.Command.OBJECT_ASSIGN_FIELD,
                "ignored",
                null,
                null
        );

        List<DeltaError> unknownFieldErrors = GraphComparator.applyDelta(
                source,
                Collections.singletonList(unknownFieldDelta),
                idFetcher,
                processor,
                false);

        assertEquals("Exactly one error should be reported when the field name is missing",
                1, unknownFieldErrors.size());

        DeltaError fieldErr = unknownFieldErrors.get(0);
        assertTrue("Error message should mention 'field name missing'",
                fieldErr.getError().contains("field name missing"));
        assertSame("Error should reference the original delta", unknownFieldDelta, fieldErr.getCmd());

        // -----------------------------------------------------------------
        // 4. Fail‑fast behaviour – stop after first error
        // -----------------------------------------------------------------
        List<Delta> mixedDeltas = new ArrayList<>();
        mixedDeltas.add(missingIdDelta);   // will cause an error
        mixedDeltas.add(assignDelta);      // would be valid but should be ignored

        List<DeltaError> failFastErrors = GraphComparator.applyDelta(
                source,
                mixedDeltas,
                idFetcher,
                processor,
                true); // failFast = true

        assertEquals("Fail‑fast should stop after the first error", 1, failFastErrors.size());
        assertSame("The first error should be the missing‑id error", missingIdDelta, failFastErrors.get(0).getCmd());

        // Verify that the processor was **not** invoked for the second delta
        verifyNoMoreInteractions(processor);
    }
}
