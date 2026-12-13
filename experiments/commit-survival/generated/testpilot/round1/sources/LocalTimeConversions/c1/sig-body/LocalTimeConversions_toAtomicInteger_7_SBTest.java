package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalTimeConversions;
import org.junit.Test;
import java.util.concurrent.atomic.AtomicInteger;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

public class LocalTimeConversions_toAtomicInteger_7_SBTest {

    @Test
    public void testToAtomicInteger() {
        // Arrange: create a mock Converter that returns a known Long value
        Converter mockConverter = mock(Converter.class);
        Object dummyInput = "dummy";
        Long expectedLong = 123L; // value that will be converted to AtomicInteger

        // Stub the converter to return the expected Long when asked to convert to Long.class
        when(mockConverter.convert(eq(dummyInput), eq(Long.class))).thenReturn(expectedLong);

        // Act: invoke the method under test
        AtomicInteger result = LocalTimeConversions.toAtomicInteger(dummyInput, mockConverter);

        // Assert: the AtomicInteger should contain the int value of the expected Long
        assertNotNull("Resulting AtomicInteger should not be null", result);
        assertEquals("AtomicInteger value should match the expected int conversion",
                     expectedLong.intValue(), result.get());

        // Verify that the converter was called exactly once with the correct arguments
        verify(mockConverter, times(1)).convert(eq(dummyInput), eq(Long.class));
        verifyNoMoreInteractions(mockConverter);
    }
}
