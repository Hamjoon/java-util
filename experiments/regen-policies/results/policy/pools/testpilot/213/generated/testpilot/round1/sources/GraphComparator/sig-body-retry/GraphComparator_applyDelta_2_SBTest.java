package com.cedarsoftware.util;

import com.cedarsoftware.util.GraphComparator.Delta;
import com.cedarsoftware.util.GraphComparator.DeltaError;
import com.cedarsoftware.util.GraphComparator.DeltaProcessor;
import com.cedarsoftware.util.GraphComparator.ID;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class GraphComparator_applyDelta_2_SBTest {

    /** Simple POJO used as the source graph object. */
    public static class TestObj {
        public String field;
        public TestObj(String field) { this.field = field; }
    }

    @Test
    public void testApplyDelta() {
        // --------------------------------------------------------------------
        // Arrange – source object, ID fetcher, delta processor and deltas
        // --------------------------------------------------------------------
        TestObj source = new TestObj("original");

        // Mock ID – returns 1L for the source object, null for everything else
        ID idFetcher = mock(ID.class);
        when(idFetcher.getId(source)).thenReturn(1L);
        // any other object will return null (default behaviour of mock)

        // Mock DeltaProcessor – we only care that the correct method is invoked
        DeltaProcessor processor = mock(DeltaProcessor.class);

        // Build three deltas:
        // 1) valid – existing object, existing field
        Delta d1 = new Delta(
                1L,
                "field",
                Delta.Command.OBJECT_ASSIGN_FIELD.name(),
                null,
                null,
                null);

        // 2) source object not found (id 2 does not exist in the source graph)
        Delta d2 = new Delta(
                2L,
                "field",
                Delta.Command.OBJECT_ASSIGN_FIELD.name(),
                null,
                null,
                null);

        // 3) field missing on the source object
        Delta d3 = new Delta(
                1L,
                "missing",
                Delta.Command.OBJECT_ASSIGN_FIELD.name(),
                null,
                null,
                null);

        List<Delta> deltas = Arrays.asList(d1, d2, d3);

        // --------------------------------------------------------------------
        // Act – normal (non‑fail‑fast) execution
        // --------------------------------------------------------------------
        List<DeltaError> errors = GraphComparator.applyDelta(
                source, deltas, idFetcher, processor, false);

        // --------------------------------------------------------------------
        // Assert – verify processing and error collection
        // --------------------------------------------------------------------
        // Two errors expected: d2 (source not found) and d3 (field missing)
        assertThat(errors, hasSize(2));
        assertThat(errors.get(0).getMessage(), containsString("source object not found"));
        assertThat(errors.get(0).getDelta(), is(d2));
        assertThat(errors.get(1).getMessage(), containsString("field name missing"));
        assertThat(errors.get(1).getDelta(), is(d3));

        // The processor should have been called exactly once for the valid delta
        verify(processor, times(1))
                .processObjectAssignField(eq(source), any(Field.class), eq(d1));
        // No other processing methods should have been invoked
        verifyNoMoreInteractions(processor);

        // --------------------------------------------------------------------
        // Act – fail‑fast execution (should stop after the first error)
        // --------------------------------------------------------------------
        DeltaProcessor processorFast = mock(DeltaProcessor.class);
        List<DeltaError> fastErrors = GraphComparator.applyDelta(
                source, deltas, idFetcher, processorFast, true);

        // --------------------------------------------------------------------
        // Assert – only the first error (d2) is returned and no processing occurs
        // --------------------------------------------------------------------
        assertThat(fastErrors, hasSize(1));
        assertThat(fastErrors.get(0).getDelta(), is(d2));
        // In fail‑fast mode the processor must not be called at all
        verifyZeroInteractions(processorFast);
    }
}
