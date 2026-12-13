package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicBooleanConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.atomic.AtomicBoolean;
import org.mockito.Mockito;
import com.cedarsoftware.util.convert.Converter;

public class AtomicBooleanConversions_toAtomicBoolean_8_SBTest {

    @Test
    public void testToAtomicBoolean() {
        // Arrange: create two source AtomicBooleans with different values
        AtomicBoolean sourceTrue = new AtomicBoolean(true);
        AtomicBoolean sourceFalse = new AtomicBoolean(false);

        // Use a mock Converter because the method does not actually use it
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: convert both sources
        AtomicBoolean resultTrue = AtomicBooleanConversions.toAtomicBoolean(sourceTrue, mockConverter);
        AtomicBoolean resultFalse = AtomicBooleanConversions.toAtomicBoolean(sourceFalse, mockConverter);

        // Assert: the returned objects are new instances (not the same as the source)
        assertNotSame("Result should be a new AtomicBoolean instance", sourceTrue, resultTrue);
        assertNotSame("Result should be a new AtomicBoolean instance", sourceFalse, resultFalse);

        // Assert: the boolean values are correctly copied
        assertTrue("Converted true value should be true", resultTrue.get());
        assertFalse("Converted false value should be false", resultFalse.get());

        // Additionally verify that the mock converter was never interacted with
        // Updated to the newer Mockito API method
        Mockito.verifyNoInteractions(mockConverter);
    }
}
