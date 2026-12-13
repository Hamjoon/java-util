package com.cedarsoftware.util;

import com.cedarsoftware.util.GraphComparator.Delta;
import com.cedarsoftware.util.GraphComparator.Delta.Command;
import com.cedarsoftware.util.GraphComparator.DeltaError;
import com.cedarsoftware.util.GraphComparator.DeltaProcessor;
import com.cedarsoftware.util.GraphComparator.ID;
import org.junit.Test;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

public class GraphComparator_applyDelta_2_SBDUTest {

    /** Simple POJO used as source graph node. */
    public static class MyClass {
        public final int id;
        public String value;

        public MyClass(int id, String value) {
            this.id = id;
            this.value = value;
        }
    }

    @Test
    public void testApplyDelta() {
        // ------------------------------------------------------------
        // Arrange – source graph, ID fetcher and deltas (one good, one bad)
        // ------------------------------------------------------------
        MyClass source = new MyClass(1, "old");

        ID idFetcher = obj -> {
            if (obj instanceof MyClass) {
                return ((MyClass) obj).id;
            }
            throw new IllegalArgumentException("Not a MyClass instance");
        };

        // a delta that should succeed – assign field "value" to "new"
        Delta goodDelta = new Delta(
                1,                                 // id of the object to modify
                "value",                           // field name
                Command.OBJECT_ASSIGN_FIELD.name(), // command as String (matches Delta ctor)
                null,                              // old value (not needed for this test)
                "new",                             // new value
                null                               // extra / context (not needed)
        );

        // a delta that will fail because the source graph does not contain an object with id 2
        Delta missingDelta = new Delta(
                2,
                "value",
                Command.OBJECT_ASSIGN_FIELD.name(),
                null,
                "new2",
                null
        );

        List<Delta> deltas = new ArrayList<>(Arrays.asList(goodDelta, missingDelta));

        // ------------------------------------------------------------
        // Arrange – mock DeltaProcessor that actually performs the assignment
        // ------------------------------------------------------------
        DeltaProcessor processor = mock(GraphComparator.DeltaProcessor.class);

        // When processObjectAssignField is invoked, set the field on the source object
        doAnswer(new Answer<Void>() {
            @Override
            public Void answer(InvocationOnMock invocation) throws Throwable {
                Object srcObj = invocation.getArgument(0);
                Field field = invocation.getArgument(1);
                Delta delta = invocation.getArgument(2);
                field.setAccessible(true);
                // Delta stores the new value in the fifth constructor argument,
                // which is exposed via the public field 'newValue' (as per GraphComparator.Delta implementation)
                field.set(srcObj, delta.newValue);
                return null;
            }
        }).when(processor).processObjectAssignField(any(), any(Field.class), any(Delta.class));

        // ------------------------------------------------------------
        // Act – apply the deltas
        // ------------------------------------------------------------
        List<DeltaError> errors = GraphComparator.applyDelta(
                source,
                deltas,
                idFetcher,
                processor,
                false   // failFast = false
        );

        // ------------------------------------------------------------
        // Assert – successful delta was applied, error was reported for missing id
        // ------------------------------------------------------------
        // 1. No unexpected errors besides the missing‑object case
        assertEquals("Exactly one error should be reported (missing source object)", 1, errors.size());
        assertTrue("Error message should mention 'source object not found'",
                errors.get(0).getError().contains("source object not found"));

        // 2. The good delta caused the field to be updated
        assertEquals("Field 'value' should have been updated by the processor", "new", source.value);

        // 3. Processor method was invoked exactly once (for the good delta)
        verify(processor, times(1)).processObjectAssignField(any(), any(Field.class), eq(goodDelta));
        // No other processor methods should have been called
        verifyNoMoreInteractions(processor);
    }
}
