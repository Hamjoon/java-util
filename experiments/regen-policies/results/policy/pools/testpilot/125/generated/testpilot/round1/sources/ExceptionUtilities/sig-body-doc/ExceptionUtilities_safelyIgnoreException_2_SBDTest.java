package com.cedarsoftware.util;

import com.cedarsoftware.util.ExceptionUtilities;
import org.junit.Test;
import java.util.concurrent.Callable;
import static org.junit.Assert.*;

public class ExceptionUtilities_safelyIgnoreException_2_SBDTest {

    @Test
    public void testSafelyIgnoreException() {
        // 1. Callable that succeeds – should return the callable's result
        Callable<String> success = () -> "success";
        String resultSuccess = ExceptionUtilities.safelyIgnoreException(success, "default");
        assertEquals("success", resultSuccess);

        // 2. Callable that throws an exception – should return the default value
        Callable<String> failure = () -> {
            throw new RuntimeException("forced failure");
        };
        String resultFailure = ExceptionUtilities.safelyIgnoreException(failure, "default");
        assertEquals("default", resultFailure);

        // 3. Null callable – should throw IllegalArgumentException
        try {
            ExceptionUtilities.safelyIgnoreException(null, "default");
            fail("Expected IllegalArgumentException when callable is null");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
