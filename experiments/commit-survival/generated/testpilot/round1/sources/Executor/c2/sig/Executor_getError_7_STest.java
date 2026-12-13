package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.lang.reflect.Constructor;

/**
 * Tests the {@link Executor#getError()} method.
 *
 * The test creates an {@code Executor} instance, injects a synthetic error
 * message into the private {@code error} field via reflection and then
 * verifies that {@code getError()} returns exactly that message.
 *
 * This approach works regardless of the public API of {@code Executor}
 * (constructors, factory methods, etc.) and therefore remains stable even
 * if the class evolves, as long as the private field name {@code error}
 * and the getter signature stay unchanged.
 */
public class Executor_getError_7_STest {

    @Test
    public void testGetError() throws Exception {
        // Obtain a no‑arg constructor (may be private) and instantiate the class.
        Constructor<Executor> ctor = Executor.class.getDeclaredConstructor();
        ctor.setAccessible(true);
        Executor executor = ctor.newInstance();

        // Prepare a synthetic error message.
        String expectedError = "synthetic error for testing";

        // Inject the error message directly into the private field named "error".
        Field errorField = Executor.class.getDeclaredField("error");
        errorField.setAccessible(true);
        errorField.set(executor, expectedError);

        // Verify that the getter returns the injected value.
        String actualError = executor.getError();
        assertEquals("Executor#getError() should return the injected error string",
                     expectedError, actualError);
    }
}
