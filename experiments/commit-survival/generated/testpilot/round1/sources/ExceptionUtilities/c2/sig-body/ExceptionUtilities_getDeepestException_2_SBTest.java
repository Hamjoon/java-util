package com.cedarsoftware.util;

import com.cedarsoftware.util.ExceptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ExceptionUtilities_getDeepestException_2_SBTest {

    @Test
    public void testGetDeepestException() {
        // ----- Scenario 1: a normal exception chain -----
        IllegalArgumentException deepest = new IllegalArgumentException("deepest");
        RuntimeException middle = new RuntimeException("middle", deepest);
        Exception top = new Exception("top", middle);

        Throwable result = ExceptionUtilities.getDeepestException(top);
        assertSame("The deepest exception should be returned", deepest, result);

        // ----- Scenario 2: an exception with no cause -----
        NullPointerException single = new NullPointerException("single");
        assertSame("When there is no cause, the original exception should be returned",
                single, ExceptionUtilities.getDeepestException(single));

        // ----- Scenario 3: using Mockito to verify loop behavior -----
        // mockCause has no further cause
        Throwable mockCause = Mockito.mock(Throwable.class);
        Mockito.when(mockCause.getCause()).thenReturn(null);

        // mockMid's cause is mockCause
        Throwable mockMid = Mockito.mock(Throwable.class);
        Mockito.when(mockMid.getCause()).thenReturn(mockCause);

        // mockTop's cause is mockMid
        Throwable mockTop = Mockito.mock(Throwable.class);
        Mockito.when(mockTop.getCause()).thenReturn(mockMid);

        assertSame("Mockito chain should resolve to the deepest mock cause",
                mockCause, ExceptionUtilities.getDeepestException(mockTop));
    }
}
