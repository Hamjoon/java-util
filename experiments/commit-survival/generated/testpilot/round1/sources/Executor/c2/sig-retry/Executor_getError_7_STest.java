package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

/**
 * Tests the {@link Executor#getError()} method.
 *
 * The test creates an {@code Executor} instance, injects a synthetic error
 * message into the appropriate private field via reflection and then verifies
 * that {@code getError()} returns exactly that message.
 *
 * The implementation of {@code Executor} has changed over time – the private
 * field that stores the error is no longer named {@code error}.  This test
 * now discovers the correct field dynamically (either a {@code String}
 * field such as {@code errorMessage} or a {@code Throwable} field) and sets
 * it accordingly, keeping the test robust against future refactorings.
 */
public class Executor_getError_7_STest {

    @Test
    public void testGetError() throws Exception {
        // --------------------------------------------------------------------
        // 1. Create an Executor instance (the no‑arg constructor may be private)
        // --------------------------------------------------------------------
        Constructor<Executor> ctor = Executor.class.getDeclaredConstructor();
        ctor.setAccessible(true);
        Executor executor = ctor.newInstance();

        // --------------------------------------------------------------------
        // 2. Determine which private field actually stores the error.
        //    The field may be called "error", "errorMessage", or something
        //    similar, and it may be a String or a Throwable.
        // --------------------------------------------------------------------
        Field errorField = null;
        for (Field f : Executor.class.getDeclaredFields()) {
            String name = f.getName().toLowerCase();
            if (name.contains("error")) {
                errorField = f;
                break;
            }
        }
        // If we still didn't find anything, fail fast – the test cannot proceed.
        assertNotNull("Unable to locate a private field that stores the error in Executor", errorField);
        errorField.setAccessible(true);

        // --------------------------------------------------------------------
        // 3. Inject a synthetic error.
        //    - If the field is a String, store the message directly.
        //    - If the field is a Throwable, store an exception whose message
        //      matches the expected string.
        // --------------------------------------------------------------------
        String expectedError = "synthetic error for testing";

        if (errorField.getType() == String.class) {
            errorField.set(executor, expectedError);
        } else if (Throwable.class.isAssignableFrom(errorField.getType())) {
            // Create a RuntimeException with the expected message.
            Throwable t = new RuntimeException(expectedError);
            errorField.set(executor, t);
        } else {
            fail("The discovered error field is of an unexpected type: " + errorField.getType());
        }

        // --------------------------------------------------------------------
        // 4. Verify that the public getter returns the injected value.
        // --------------------------------------------------------------------
        String actualError = executor.getError();
        assertEquals("Executor#getError() should return the injected error string",
                     expectedError, actualError);
    }
}
