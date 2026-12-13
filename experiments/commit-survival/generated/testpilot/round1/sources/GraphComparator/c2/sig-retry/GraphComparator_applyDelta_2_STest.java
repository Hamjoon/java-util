package com.cedarsoftware.util;

import com.cedarsoftware.util.GraphComparator.Delta;
import com.cedarsoftware.util.GraphComparator.DeltaError;
import com.cedarsoftware.util.GraphComparator.DeltaProcessor;
import com.cedarsoftware.util.GraphComparator.ID;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.assertSame;

/**
 * Tests the {@link GraphComparator#applyDelta(Object, List, ID, DeltaProcessor, boolean)} method.
 *
 * The test creates a simple source object (a {@link java.util.List}), a mocked {@link Delta},
 * a mocked {@link ID} fetcher and a mocked {@link DeltaProcessor}. The processor is configured
 * to throw a {@link RuntimeException} when it processes the delta. The {@code applyDelta}
 * call is made with {@code failFast = true}. The expectation is that the method catches the
 * exception, wraps it in a {@link DeltaError} and returns a list containing that error.
 */
public class GraphComparator_applyDelta_2_STest {

    @Test
    public void testApplyDelta() throws Exception {
        // ----- arrange -------------------------------------------------------
        // a simple mutable source object
        List<String> source = new ArrayList<>();
        source.add("original");

        // a mocked Delta – the concrete fields are not inspected by this test,
        // only that the processor receives the same instance.
        Delta mockDelta = Mockito.mock(Delta.class);

        // a list containing the single mocked delta
        List<Delta> deltas = Collections.singletonList(mockDelta);

        // a mocked ID fetcher – not used by the processor in this test
        ID mockIdFetcher = Mockito.mock(ID.class);
        // stub getId to return a constant – prevents NPE inside GraphComparator
        Mockito.when(mockIdFetcher.getId(Mockito.any())).thenReturn("id");

        // a mocked DeltaProcessor that throws an exception when processing the delta
        DeltaProcessor mockProcessor = Mockito.mock(DeltaProcessor.class);
        RuntimeException processingException = new RuntimeException("processor failure");

        // The actual method name in the current GraphComparator API is {@code applyDelta}.
        // If the API changes, adjust the method name accordingly.
        Mockito.doThrow(processingException)
               .when(mockProcessor)
               .applyDelta(Mockito.eq(mockDelta), Mockito.eq(source));

        // ----- act -----------------------------------------------------------
        // invoke applyDelta with failFast = true (single boolean argument)
        List<DeltaError> errors = GraphComparator.applyDelta(
                source,
                deltas,
                mockIdFetcher,
                mockProcessor,
                true   // failFast flag
        );

        // ----- assert ---------------------------------------------------------
        // The processor should have been invoked exactly once
        Mockito.verify(mockProcessor, Mockito.times(1))
               .applyDelta(Mockito.eq(mockDelta), Mockito.eq(source));

        // The result must contain exactly one DeltaError
        assertThat(errors, is(notNullValue()));
        assertThat(errors, hasSize(1));

        DeltaError error = errors.get(0);

        // Use reflection to obtain the private fields of DeltaError (delta & exception)
        Field deltaField = DeltaError.class.getDeclaredField("delta");
        deltaField.setAccessible(true);
        Object deltaValue = deltaField.get(error);
        assertSame("DeltaError should reference the original delta", mockDelta, deltaValue);

        Field exceptionField = DeltaError.class.getDeclaredField("exception");
        exceptionField.setAccessible(true);
        Object exceptionValue = exceptionField.get(error);
        assertSame("DeltaError should wrap the original exception", processingException, exceptionValue);
    }
}
