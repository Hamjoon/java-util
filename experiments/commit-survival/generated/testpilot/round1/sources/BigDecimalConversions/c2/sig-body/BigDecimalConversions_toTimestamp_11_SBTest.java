package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import org.junit.Test;
import org.mockito.Mockito;

import java.sql.Timestamp;
import java.time.Instant;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class BigDecimalConversions_toTimestamp_11_SBTest {

    @Test
    public void testToTimestamp() {
        // Arrange
        String isoString = "2023-01-01T12:34:56Z";
        Instant expectedInstant = Instant.parse(isoString);
        Timestamp expectedTimestamp = Timestamp.from(expectedInstant);

        // Create a mock Converter that knows how to convert the ISO string to an Instant
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(isoString, Instant.class)).thenReturn(expectedInstant);

        // Act
        Timestamp actual = BigDecimalConversions.toTimestamp(isoString, mockConverter);

        // Assert
        assertThat("The returned Timestamp should match the expected value", actual, is(equalTo(expectedTimestamp)));
        // Verify that the converter was invoked exactly once with the correct arguments
        Mockito.verify(mockConverter, Mockito.times(1)).convert(isoString, Instant.class);
        Mockito.verifyNoMoreInteractions(mockConverter);
    }
}
