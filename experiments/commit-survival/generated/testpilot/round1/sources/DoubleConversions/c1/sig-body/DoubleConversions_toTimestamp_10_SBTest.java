package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DoubleConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.sql.Timestamp;
import java.time.Instant;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class DoubleConversions_toTimestamp_10_SBTest {

    @Test
    public void testToTimestamp() {
        // Arrange: create a dummy source object and a mock Converter
        Object source = new Object(); // the actual value is irrelevant for the mock
        Converter mockConverter = mock(Converter.class);

        // Define the Instant we expect the mock to return
        Instant expectedInstant = Instant.parse("2023-01-15T12:34:56.789Z");
        Timestamp expectedTimestamp = Timestamp.from(expectedInstant);

        // Configure the mock: when asked to convert the source to Instant, return expectedInstant
        when(mockConverter.convert(eq(source), eq(Instant.class))).thenReturn(expectedInstant);

        // Act: invoke the method under test
        Timestamp actualTimestamp = DoubleConversions.toTimestamp(source, mockConverter);

        // Assert: the returned Timestamp matches the one built from the expected Instant
        assertThat(actualTimestamp, is(equalTo(expectedTimestamp)));

        // Verify that the converter was called exactly once with the correct arguments
        verify(mockConverter, times(1)).convert(eq(source), eq(Instant.class));
        verifyNoMoreInteractions(mockConverter);
    }
}
