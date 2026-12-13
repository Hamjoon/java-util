package com.cedarsoftware.util;

import com.cedarsoftware.util.GraphComparator.Delta;
import com.cedarsoftware.util.GraphComparator.DeltaError;
import com.cedarsoftware.util.GraphComparator.DeltaProcessor;
import com.cedarsoftware.util.GraphComparator.ID;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.mockito.Mockito.*;

public class GraphComparator_applyDelta_2_SBTest {

    // Simple POJO used as the source graph object
    public static class Person {
        public int id;
        public String name;

        public Person(int id, String name) {
            this.id = id;
            this.name = name;
        }
    }

    @Test
    public void testApplyDelta() throws Exception {
        // -----------------------------------------------------------------
        // Arrange
        // -----------------------------------------------------------------
        // source graph containing a single Person instance
        Person source = new Person(1, "Alice");

        // ID fetcher that extracts the 'id' field from a Person
        ID idFetcher = obj -> ((Person) obj).id;

        // Mock DeltaProcessor – we will verify that the correct method is invoked
        DeltaProcessor processor = mock(DeltaProcessor.class);

        // -----------------------------------------------------------------
        // Helper: create a Delta instance via reflection (the public ctor requires many args)
        // -----------------------------------------------------------------
        Constructor<Delta> deltaCtor = Delta.class.getDeclaredConstructor(
                Object.class, String.class, String.class, Object.class, Object.class, Object.class);
        deltaCtor.setAccessible(true);

        // -----------------------------------------------------------------
        // Create a Delta that refers to a non‑existent source object (id 999)
        // -----------------------------------------------------------------
        Delta missingSourceDelta = deltaCtor.newInstance(null, null, null, null, null, null);
        // use reflection to set the public fields of the inner static class
        Field cmdField = Delta.class.getDeclaredField("cmd");
        Field idField = Delta.class.getDeclaredField("id");
        Field fieldNameField = Delta.class.getDeclaredField("fieldName");
        cmdField.set(missingSourceDelta, Delta.Command.OBJECT_ASSIGN_FIELD);
        idField.set(missingSourceDelta, 999L);               // id that does NOT exist in source
        fieldNameField.set(missingSourceDelta, "name");

        // -----------------------------------------------------------------
        // Create a Delta that correctly targets the existing Person instance
        // -----------------------------------------------------------------
        Delta validDelta = deltaCtor.newInstance(null, null, null, null, null, null);
        cmdField.set(validDelta, Delta.Command.OBJECT_ASSIGN_FIELD);
        idField.set(validDelta, 1L);                         // id that exists
        fieldNameField.set(validDelta, "name");

        // List of deltas – the missing‑source delta first to ensure processing continues
        List<Delta> deltas = new ArrayList<>(Arrays.asList(missingSourceDelta, validDelta));

        // -----------------------------------------------------------------
        // Act
        // -----------------------------------------------------------------
        List<DeltaError> errors = GraphComparator.applyDelta(
                source,
                deltas,
                idFetcher,
                processor,
                false   // failFast = false
        );

        // -----------------------------------------------------------------
        // Assert – error handling for missing source object
        // -----------------------------------------------------------------
        assertThat("Exactly one error should be reported for the missing source object",
                errors, hasSize(1));
        DeltaError error = errors.get(0);
        // DeltaError does not expose a getMessage() method; use toString() for verification
        assertThat(error.toString(),
                containsString("OBJECT_ASSIGN_FIELD failed, source object not found"));
        assertThat(error.toString(),
                containsString("obj id: 999"));

        // -----------------------------------------------------------------
        // Assert – processor method was invoked for the valid delta
        // -----------------------------------------------------------------
        // Capture arguments passed to the processor
        ArgumentCaptor<Object> srcCaptor = ArgumentCaptor.forClass(Object.class);
        ArgumentCaptor<Field> fieldCaptor = ArgumentCaptor.forClass(Field.class);
        ArgumentCaptor<Delta> deltaCaptor = ArgumentCaptor.forClass(Delta.class);

        verify(processor, times(1))
                .processObjectAssignField(srcCaptor.capture(),
                                          fieldCaptor.capture(),
                                          deltaCaptor.capture());

        // Verify that the source object passed is the original Person instance
        assertSame("Processor should receive the original source object", source, srcCaptor.getValue());

        // Verify that the reflected field is the 'name' field of Person
        Field capturedField = fieldCaptor.getValue();
        assertNotNull("Field captured by processor must not be null", capturedField);
        assertEquals("Captured field should be 'name'", "name", capturedField.getName());

        // Verify that the delta passed to the processor is the valid one we created
        assertSame("Processor should receive the valid delta", validDelta, deltaCaptor.getValue());
    }
}
