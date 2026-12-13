package com.cedarsoftware.util;

import com.cedarsoftware.util.GraphComparator.Delta;
import com.cedarsoftware.util.GraphComparator.Delta.Command;
import com.cedarsoftware.util.GraphComparator.DeltaError;
import com.cedarsoftware.util.GraphComparator.DeltaProcessor;
import com.cedarsoftware.util.GraphComparator.ID;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class GraphComparator_applyDelta_2_SBTest {

    // Simple POJO used as the source graph object
    public static class Person {
        public final long id;
        public String name;

        public Person(long id, String name) {
            this.id = id;
            this.name = name;
        }
    }

    @Test
    public void testApplyDelta() throws Exception {
        // --------------------------------------------------------------------
        // Arrange
        // --------------------------------------------------------------------
        // 1. source object with id = 1
        Person source = new Person(1L, "Alice");

        // 2. mock ID fetcher – returns the value of the public field "id"
        ID idFetcher = mock(ID.class);
        when(idFetcher.getId(any())).thenAnswer(invocation -> {
            Object o = invocation.getArgument(0);
            Field f = o.getClass().getField("id");
            return f.get(o);
        });

        // 3. mock DeltaProcessor – we only care that the correct method is called
        DeltaProcessor deltaProcessor = mock(DeltaProcessor.class);

        // 4. build a Delta instance that represents: OBJECT_ASSIGN_FIELD on field "name"
        //    Use a Mockito mock for Delta to avoid dealing with its (non‑public) constructors.
        Delta delta = mock(Delta.class);

        // Populate the fields that GraphComparator.applyDelta inspects.
        // The fields are package‑private in the library, but we can set them via reflection.
        Field idField = Delta.class.getDeclaredField("id");
        idField.setAccessible(true);
        idField.set(delta, 1L);                     // id that matches source.id

        Field fieldNameField = Delta.class.getDeclaredField("fieldName");
        fieldNameField.setAccessible(true);
        fieldNameField.set(delta, "name");          // field to modify

        Field cmdField = Delta.class.getDeclaredField("cmd");
        cmdField.setAccessible(true);
        cmdField.set(delta, Command.OBJECT_ASSIGN_FIELD);

        // Optional: set a newValue field if it exists – not required for the test logic.
        try {
            Field newValueField = Delta.class.getDeclaredField("newValue");
            newValueField.setAccessible(true);
            newValueField.set(delta, "Bob");
        } catch (NoSuchFieldException ignored) {
            // library version may not have a newValue field – it's not required for this test
        }

        List<Delta> commands = Collections.singletonList(delta);

        // --------------------------------------------------------------------
        // Act
        // --------------------------------------------------------------------
        List<DeltaError> errors = GraphComparator.applyDelta(
                source,
                commands,
                idFetcher,
                deltaProcessor,
                false   // failFast = false
        );

        // --------------------------------------------------------------------
        // Assert
        // --------------------------------------------------------------------
        // No errors should be reported
        assertTrue("applyDelta should return an empty error list", errors.isEmpty());

        // The processor's processObjectAssignField method must have been invoked exactly once
        ArgumentCaptor<Object> srcCaptor = ArgumentCaptor.forClass(Object.class);
        ArgumentCaptor<Field> fieldCaptor = ArgumentCaptor.forClass(Field.class);
        ArgumentCaptor<Delta> deltaCaptor = ArgumentCaptor.forClass(Delta.class);

        verify(deltaProcessor, times(1))
                .processObjectAssignField(srcCaptor.capture(), fieldCaptor.capture(), deltaCaptor.capture());

        // Verify that the captured arguments are the expected ones
        assertSame("Source object passed to processor must be the original source", source, srcCaptor.getValue());

        Field capturedField = fieldCaptor.getValue();
        assertEquals("Processor must receive the correct Field object", "name", capturedField.getName());

        assertSame("Processor must receive the same Delta instance", delta, deltaCaptor.getValue());

        // Ensure no other processor methods were called
        verifyNoMoreInteractions(deltaProcessor);
    }
}
