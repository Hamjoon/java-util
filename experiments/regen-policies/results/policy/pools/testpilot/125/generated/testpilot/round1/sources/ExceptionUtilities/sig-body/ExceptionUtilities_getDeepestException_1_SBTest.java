package com.cedarsoftware.util;

import com.cedarsoftware.util.ExceptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ExceptionUtilities_getDeepestException_1_SBTest {

    @Test
    public void testGetDeepestException() {
        // Build a real exception chain: top -> mid -> root
        IllegalArgumentException root = new IllegalArgumentException("root");
        RuntimeException mid = new RuntimeException("mid", root);
        Exception top = new Exception("top", mid);

        // The deepest exception should be the root
        Throwable deepest = ExceptionUtilities.getDeepestException(top);
        assertSame("The deepest exception should be the root cause", root, deepest);

        // When there is no cause, the same exception should be returned
        Exception single = new Exception("single");
        assertSame("A single exception with no cause should be returned unchanged",
                single, ExceptionUtilities.getDeepestException(single));

        // Use Mockito to create a synthetic chain
        Throwable mock1 = Mockito.mock(Throwable.class);
        Throwable mock2 = Mockito.mock(Throwable.class);
        Throwable mock3 = Mockito.mock(Throwable.class);

        Mockito.when(mock1.getCause()).thenReturn(mock2);
        Mockito.when(mock2.getCause()).thenReturn(mock3);
        Mockito.when(mock3.getCause()).thenReturn(null);

        // The deepest exception should be mock3
        assertSame("Mockito chain should resolve to the deepest mock",
                mock3, ExceptionUtilities.getDeepestException(mock1));
    }
}
