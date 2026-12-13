package com.cedarsoftware.util;

import com.cedarsoftware.util.GraphComparator;
import com.cedarsoftware.util.GraphComparator.Delta;
import com.cedarsoftware.util.GraphComparator.DeltaProcessor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@code GraphComparator#getJavaDeltaProcessor()} method.
 */
public class GraphComparator_getJavaDeltaProcessor_3_SDUTest {

    @Test
    public void testGetJavaDeltaProcessor() {
        // Obtain the processor
        DeltaProcessor processor = GraphComparator.getJavaDeltaProcessor();

        // Basic sanity checks
        assertNotNull("The JavaDeltaProcessor should not be null", processor);
        assertTrue("The returned object must implement DeltaProcessor",
                processor instanceof DeltaProcessor);

        // Verify that the processor can be invoked without throwing an exception.
        // We do not depend on the concrete implementation details – we only
        // ensure that a method named \"process\" that accepts (Object,Delta) exists
        // and can be called with a mock Delta.
        Delta mockDelta = Mockito.mock(Delta.class);
        Object dummyTarget = new Object();

        try {
            // Use reflection to avoid compile‑time coupling to a specific method name.
            java.lang.reflect.Method processMethod = processor.getClass()
                    .getMethod("process", Object.class, Delta.class);
            // Invoke the method – any exception means the processor is not usable.
            processMethod.invoke(processor, dummyTarget, mockDelta);
        } catch (NoSuchMethodException e) {
            fail("JavaDeltaProcessor does not have a 'process(Object,Delta)' method");
        } catch (Exception e) {
            fail("Invoking JavaDeltaProcessor.process threw an exception: " + e);
        }
    }
}
