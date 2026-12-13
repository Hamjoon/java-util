package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import org.junit.Test;
import java.util.concurrent.atomic.AtomicInteger;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

public class StringConversions_toAtomicInteger_9_SBTest {

    @Test
    public void testToAtomicInteger() {
        // Arrange: create a mock Converter that pretends to convert any input to an AtomicInteger holding 123
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.convert(anyString(), eq(AtomicInteger.class)))
                .thenReturn(new AtomicInteger(123));

        // Act: invoke the method under test
        AtomicInteger result = StringConversions.toAtomicInteger("ignored input", mockConverter);

        // Assert: the returned AtomicInteger should contain the value supplied by the mock
        assertNotNull("Resulting AtomicInteger must not be null", result);
        assertEquals("AtomicInteger should contain the mocked conversion value", 123, result.get());

        // Verify that the converter was called exactly once with the expected target type
        verify(mockConverter, times(1)).convert(anyString(), eq(AtomicInteger.class));
    }
}
