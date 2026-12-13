package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalTimeConversions;
import org.junit.Test;
import java.time.LocalTime;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

public class LocalTimeConversions_toString_9_SUTest {

    @Test
    public void testToString() {
        // Arrange: create a LocalTime instance and a mock Converter
        LocalTime time = LocalTime.of(13, 45, 30, 123_000_000); // 13:45:30.123
        Converter mockConverter = mock(Converter.class);

        // The expected string representation (the format used by LocalTimeConversions)
        // Assuming the conversion uses LocalTime.toString(), which yields "13:45:30.123"
        String expected = time.toString();

        // Stub the converter to return the expected string when asked to convert the LocalTime to String
        when(mockConverter.convert(time, String.class)).thenReturn(expected);

        // Act: invoke the method under test
        String result = LocalTimeConversions.toString(time, mockConverter);

        // Assert: the result should match the expected string
        assertThat(result, is(expected));

        // Verify that the converter was called exactly once with the correct arguments
        verify(mockConverter, times(1)).convert(time, String.class);
        verifyNoMoreInteractions(mockConverter);
    }
}
