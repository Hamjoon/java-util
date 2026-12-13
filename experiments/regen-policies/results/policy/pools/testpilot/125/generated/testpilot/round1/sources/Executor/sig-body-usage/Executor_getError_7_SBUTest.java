package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;

public class Executor_getError_7_SBUTest {

    @Test
    public void testGetError() throws Exception {
        // Arrange: create an Executor instance and inject a known error string
        Executor exec = new Executor();
        java.lang.reflect.Field errorField = Executor.class.getDeclaredField("_error");
        errorField.setAccessible(true);
        String expectedError = "sample error message";
        errorField.set(exec, expectedError);

        // Act: retrieve the error via the public getter
        String actualError = exec.getError();

        // Assert: the getter returns the injected value
        assertEquals(expectedError, actualError);
    }
}
