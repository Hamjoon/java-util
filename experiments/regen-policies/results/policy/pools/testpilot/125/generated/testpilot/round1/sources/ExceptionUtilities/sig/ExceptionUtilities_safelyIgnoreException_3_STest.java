package com.cedarsoftware.util;

import com.cedarsoftware.util.ExceptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import java.util.concurrent.atomic.AtomicBoolean;
import static org.mockito.Mockito.*;

public class ExceptionUtilities_safelyIgnoreException_3_STest {

    @Test
    public void testSafelyIgnoreException() {
        // Scenario 1: Runnable completes normally
        AtomicBoolean ran = new AtomicBoolean(false);
        Runnable normal = () -> ran.set(true);
        ExceptionUtilities.safelyIgnoreException(normal);
        assertTrue("Runnable should have been executed", ran.get());

        // Scenario 2: Runnable throws an exception which must be ignored
        Runnable throwing = mock(Runnable.class);
        doThrow(new RuntimeException("expected")).when(throwing).run();

        // The call must not propagate the exception
        ExceptionUtilities.safelyIgnoreException(throwing);

        // Verify that run() was indeed invoked despite the exception
        verify(throwing, times(1)).run();
    }
}
