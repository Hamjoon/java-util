package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import static org.mockito.ArgumentMatchers.*;

public class InstantConversions_toLocalDate_14_SBTest {

    @Test
    public void testToLocalDate() {
        // Arrange: a known ZonedDateTime that the mock Converter will return
        ZonedDateTime expectedZdt = ZonedDateTime.of(
                LocalDate.of(2023, 5, 15),
                LocalTime.of(10, 20, 30),
                ZoneOffset.UTC);

        // Create a mock Converter
        Converter mockConverter = Mockito.mock(Converter.class);

        // Stub the convert method so that any request to convert to ZonedDateTime returns our known value
        Mockito.when(mockConverter.convert(any(), eq(ZonedDateTime.class)))
               .thenReturn(expectedZdt);

        // Act: invoke the method under test
        LocalDate result = InstantConversions.toLocalDate("any input", mockConverter);

        // Assert: the result should be the LocalDate part of the stubbed ZonedDateTime
        assertNotNull("Resulting LocalDate should not be null", result);
        assertEquals("LocalDate should match the date component of the stubbed ZonedDateTime",
                     LocalDate.of(2023, 5, 15), result);

        // Verify that the mock Converter was used exactly once for the conversion
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(any(), eq(ZonedDateTime.class));
    }
}
