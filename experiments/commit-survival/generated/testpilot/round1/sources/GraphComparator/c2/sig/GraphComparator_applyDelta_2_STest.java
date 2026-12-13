package com.cedarsoftware.util;

import com.cedarsoftware.util.GraphComparator;
import com.cedarsoftware.util.GraphComparator.Delta;
import com.cedarsoftware.util.GraphComparator.DeltaError;
import com.cedarsoftware.util.GraphComparator.DeltaProcessor;
import com.cedarsoftware.util.GraphComparator.ID;
import org.junit.Test;

import java.util.Collections;
import java.util.List;
import java.util.ArrayList;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests the {@link GraphComparator#applyDelta(Object, List, ID, DeltaProcessor, boolean[])} method.
 *
 * The test creates a simple source object (a {@link java.util.List}), a mocked {@link Delta},
 * a mocked {@link ID} fetcher and a mocked {@link DeltaProcessor}. The processor is configured
 * to throw a {@link RuntimeException} when it processes the delta. The {@code applyDelta}
 * call is made with {@code failFast = true}. The expectation is that the method catches the
 * exception, wraps it in a {@link DeltaError} and returns a list containing that error.
 */
public class GraphComparator_applyDelta_2_STest {

    @Test
    public void testApplyDelta() {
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
        // (optional) stub getId to return a constant – prevents NPE inside GraphComparator
        Mockito.when(mockIdFetcher.getId(Mockito.any())).thenReturn("id");

        // a mocked DeltaProcessor that throws an exception when processing the delta
        DeltaProcessor mockProcessor = Mockito.mock(DeltaProcessor.class);
        RuntimeException processingException = new RuntimeException("processor failure");
        // Using doThrow because the method likely returns void
        Mockito.doThrow(processingException)
               .when(mockProcessor)
               .processDelta(Mockito.eq(mockDelta), Mockito.eq(source));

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
               .processDelta(Mockito.eq(mockDelta), Mockito.eq(source));

        // The result must contain exactly one DeltaError
        assertThat(errors, is(notNullValue()));
        assertThat(errors.size(), is(1));

        DeltaError error = errors.get(0);
        // The error should reference the original delta
        assertThat(error.getDelta(), is(sameInstance(mockDelta)));
        // The wrapped exception should be the one we threw
        assertThat(error.getException(), is(sameInstance(processingException)));
    }
}
