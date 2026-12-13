package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.time.LocalTime;
import java.time.ZonedDateTime;
import java.time.ZoneId;
import java.time.LocalDateTime;
import com.cedarsoftware.util.convert.Converter;

public class LocalDateTimeConversions_toLocalTime_8_SBTest {

    @Test
    public void testToLocalTime() {
        // Arrange: create a known ZonedDateTime and a mock Converter that returns it
        ZonedDateTime expectedZdt = ZonedDateTime.of(
                LocalDateTime.of(2023, 1, 1, 12, 34, 56),
                ZoneId.of("Europe/Paris"));
        LocalTime expectedLocalTime = expectedZdt.toLocalTime();

        @SuppressWarnings("unchecked")
        Converter mockConverter = Mockito.mock(Converter.class);
        // The toZonedDateTime implementation in LocalDateTimeConversions calls
        // converter.convert(from, ZonedDateTime.class). We stub that call.
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(ZonedDateTime.class)))
               .thenReturn(expectedZdt);

        // Act: invoke the method under test
        LocalTime actual = LocalDateTimeConversions.toLocalTime("ignored input", mockConverter);

        // Assert: the returned LocalTime matches the one from the stubbed ZonedDateTime
        assertThat(actual, Matchers.equalTo(expectedLocalTime));

        // Verify that the converter was called exactly once with the expected target type
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(Mockito.any(), Mockito.eq(ZonedDateTime.class));
    }
}
