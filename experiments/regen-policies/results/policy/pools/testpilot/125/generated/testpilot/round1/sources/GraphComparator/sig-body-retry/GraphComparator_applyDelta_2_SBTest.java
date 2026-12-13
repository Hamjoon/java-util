package com.cedarsoftware.util;

import com.cedarsoftware.util.GraphComparator.Delta;
import com.cedarsoftware.util.GraphComparator.Delta.Command;
import com.cedarsoftware.util.GraphComparator.DeltaError;
import com.cedarsoftware.util.GraphComparator.DeltaProcessor;
import com.cedarsoftware.util.GraphComparator.ID;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class GraphComparator_applyDelta_2_SBTest {

    /** Simple POJO used as the source graph. */
    public static class Person {
        public Long id;
        public String name;
        public Person(Long id, String name) {
            this.id = id;
            this.name = name;
        }
    }

    @Test
    public void testApplyDelta() {
        /* -------------------------------------------------------------
         * 1. Prepare source graph (a single Person instance) and an ID
         *    fetcher that returns the value of the public field `id`.
         * ------------------------------------------------------------- */
        Person source = new Person(1L, "Alice");
        ID idFetcher = o -> ((Person) o).id;

        /* -------------------------------------------------------------
         * 2. Mock a DeltaProcessor – we will verify that the correct
         *    processing methods are invoked and also force an exception
         *    for one of the commands to test error handling.
         * ------------------------------------------------------------- */
        DeltaProcessor processor = mock(DeltaProcessor.class);
        // Force an exception for OBJECT_ASSIGN_FIELD on the existing object.
        doThrow(new RuntimeException("processor failure"))
                .when(processor).processObjectAssignField(eq(source), any(), any());

        /* -------------------------------------------------------------
         * 3. Build a list of Delta commands covering several branches:
         *
         *    a) OBJECT_ASSIGN_FIELD – should invoke the processor and
         *       generate an error because we forced an exception.
         *
         *    b) OBJECT_ASSIGN_FIELD with a non‑existent field – should
         *       produce a DeltaError (field missing).
         *
         *    c) OBJECT_ORPHAN – valid command, should invoke the processor.
         *
         *    d) A command whose target object does not exist – should
         *       produce a DeltaError (source object not found).
         * ------------------------------------------------------------- */
        List<Delta> deltas = new ArrayList<>();

        // a) valid command but processor throws
        Delta assignName = mock(Delta.class);
        when(assignName.getCmd()).thenReturn(Command.OBJECT_ASSIGN_FIELD);
        when(assignName.getId()).thenReturn(1L);
        when(assignName.getFieldName()).thenReturn("name");
        when(assignName.getValue()).thenReturn("Bob");
        deltas.add(assignName);

        // b) missing field on existing object
        Delta missingField = mock(Delta.class);
        when(missingField.getCmd()).thenReturn(Command.OBJECT_ASSIGN_FIELD);
        when(missingField.getId()).thenReturn(1L);
        when(missingField.getFieldName()).thenReturn("nonExistent");
        when(missingField.getValue()).thenReturn("X");
        deltas.add(missingField);

        // c) OBJECT_ORPHAN – field may be null for orphan handling
        Delta orphan = mock(Delta.class);
        when(orphan.getCmd()).thenReturn(Command.OBJECT_ORPHAN);
        when(orphan.getId()).thenReturn(1L);
        when(orphan.getFieldName()).thenReturn(null);
        when(orphan.getValue()).thenReturn(null);
        deltas.add(orphan);

        // d) object not present in source graph
        Delta unknownObject = mock(Delta.class);
        when(unknownObject.getCmd()).thenReturn(Command.OBJECT_ASSIGN_FIELD);
        when(unknownObject.getId()).thenReturn(999L);
        when(unknownObject.getFieldName()).thenReturn("name");
        when(unknownObject.getValue()).thenReturn("Ghost");
        deltas.add(unknownObject);

        /* -------------------------------------------------------------
         * 4. Execute the method under test.
         * ------------------------------------------------------------- */
        List<DeltaError> errors = GraphComparator.applyDelta(
                source,
                deltas,
                idFetcher,
                processor,
                false   // failFast = false
        );

        /* -------------------------------------------------------------
         * 5. Verify processor interactions.
         * ------------------------------------------------------------- */
        // OBJECT_ASSIGN_FIELD should have been called twice (first and second delta)
        verify(processor, times(2)).processObjectAssignField(eq(source), any(), any());

        // OBJECT_ORPHAN should have been called once
        verify(processor, times(1)).processObjectOrphan(eq(source), isNull(), eq(orphan));

        // No other processing methods should have been invoked
        verifyNoMoreInteractions(processor);

        /* -------------------------------------------------------------
         * 6. Validate the collected errors.
         *
         *    Expected errors:
         *      - processor exception for the first delta
         *      - missing field for the second delta
         *      - missing source object for the fourth delta
         * ------------------------------------------------------------- */
        assertThat(errors, hasSize(3));

        // Capture the Delta objects inside the errors for easier inspection
        List<Delta> errorDeltas = new ArrayList<>();
        for (DeltaError de : errors) {
            errorDeltas.add(de.getDelta());
        }

        // a) processor exception error should reference the first delta
        assertThat(errorDeltas, hasItem(assignName));
        // its message must contain the forced exception text
        assertThat(errors.stream()
                         .filter(e -> e.getDelta() == assignName)
                         .findFirst()
                         .get()
                         .getMessage(),
                   containsString("processor failure"));

        // b) missing field error should reference the second delta
        assertThat(errorDeltas, hasItem(missingField));
        assertThat(errors.stream()
                         .filter(e -> e.getDelta() == missingField)
                         .findFirst()
                         .get()
                         .getMessage(),
                   containsString("field name missing"));

        // c) missing source object error should reference the fourth delta
        assertThat(errorDeltas, hasItem(unknownObject));
        assertThat(errors.stream()
                         .filter(e -> e.getDelta() == unknownObject)
                         .findFirst()
                         .get()
                         .getMessage(),
                   containsString("source object not found"));
    }
}
