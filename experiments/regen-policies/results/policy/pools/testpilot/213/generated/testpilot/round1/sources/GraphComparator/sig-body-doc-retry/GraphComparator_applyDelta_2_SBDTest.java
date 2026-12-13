package com.cedarsoftware.util;

// Use GraphComparator.Delta and its Command enum.
import com.cedarsoftware.util.GraphComparator.Delta;
import com.cedarsoftware.util.GraphComparator.Delta.Command;
import com.cedarsoftware.util.GraphComparator.DeltaProcessor;
import com.cedarsoftware.util.GraphComparator.ID;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.List;

/**
 * Tests for {@link GraphComparator#applyDelta(Object, List, ID, DeltaProcessor, boolean[])}.
 */
public class GraphComparator_applyDelta_2_SBDTest {

    /** Simple bean used as the source graph object. */
    public static class TestBean {
        public int id;
        public String name;

        public TestBean(int id, String name) {
            this.id = id;
            this.name = name;
        }
    }

    @Test
    public void testApplyDelta() throws Exception {
        // --------------------------------------------------------------------
        // Arrange – a source object graph with a single identifiable bean.
        // --------------------------------------------------------------------
        TestBean source = new TestBean(1, "old");

        // Mock the ID fetcher – it returns the bean's public 'id' field.
        ID idFetcher = Mockito.mock(ID.class);
        Mockito.when(idFetcher.getId(Mockito.any()))
               .thenAnswer(invocation -> ((TestBean) invocation.getArgument(0)).id);

        // Mock the DeltaProcessor – we will verify which method is invoked.
        DeltaProcessor processor = Mockito.mock(DeltaProcessor.class);

        // --------------------------------------------------------------------
        // 1️⃣  Positive path – a valid OBJECT_ASSIGN_FIELD delta.
        // --------------------------------------------------------------------
        Delta assignDelta = Mockito.mock(Delta.class);
        Mockito.when(assignDelta.getCmd()).thenReturn(Command.OBJECT_ASSIGN_FIELD);
        Mockito.when(assignDelta.getId()).thenReturn(1);               // matches source.id
        Mockito.when(assignDelta.getFieldName()).thenReturn("name"); // existing field
        Mockito.when(assignDelta.getValue()).thenReturn("new");       // new value to assign

        List<Delta> deltas = Arrays.asList(assignDelta);

        // Act
        List<GraphComparator.DeltaError> errors = GraphComparator.applyDelta(
                source, deltas, idFetcher, processor, false);

        // Assert – no errors and the correct processor method was called.
        assertThat(errors, is(empty()));
        ArgumentCaptor<Object> srcCaptor = ArgumentCaptor.forClass(Object.class);
        ArgumentCaptor<Field> fieldCaptor = ArgumentCaptor.forClass(Field.class);
        ArgumentCaptor<Delta> deltaCaptor = ArgumentCaptor.forClass(Delta.class);
        Mockito.verify(processor, Mockito.times(1))
               .processObjectAssignField(srcCaptor.capture(),
                                         fieldCaptor.capture(),
                                         deltaCaptor.capture());

        assertThat(srcCaptor.getValue(), sameInstance(source));
        assertThat(fieldCaptor.getValue().getName(), equalTo("name"));
        assertThat(deltaCaptor.getValue(), sameInstance(assignDelta));

        // --------------------------------------------------------------------
        // 2️⃣  Negative path – a delta whose id cannot be found in the source.
        // --------------------------------------------------------------------
        // Reset the processor mock so that previous interactions do not affect
        // the verification of the “missing” case.
        Mockito.reset(processor);

        Delta missingDelta = Mockito.mock(Delta.class);
        Mockito.when(missingDelta.getCmd()).thenReturn(Command.OBJECT_ASSIGN_FIELD);
        Mockito.when(missingDelta.getId()).thenReturn(99);               // no object with this id
        Mockito.when(missingDelta.getFieldName()).thenReturn("name");
        Mockito.when(missingDelta.getValue()).thenReturn("ignored");

        List<Delta> missingList = Arrays.asList(missingDelta);

        // Act
        List<GraphComparator.DeltaError> missingErrors = GraphComparator.applyDelta(
                source, missingList, idFetcher, processor, false);

        // Assert – one error describing the missing source object.
        assertThat(missingErrors, hasSize(1));
        GraphComparator.DeltaError err = missingErrors.get(0);
        // The exact message text is implementation‑specific; we only verify that
        // the error is associated with the delta we supplied.
        assertThat(err.getDelta(), sameInstance(missingDelta));

        // Verify that the processor was **not** invoked for the missing delta.
        Mockito.verifyNoInteractions(processor);
    }
}
