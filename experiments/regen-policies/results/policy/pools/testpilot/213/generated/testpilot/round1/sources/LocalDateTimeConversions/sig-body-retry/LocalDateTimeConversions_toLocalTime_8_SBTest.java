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
        // Arrange: create a known ZonedDateTime and the corresponding LocalDateTime / LocalTime
        ZonedDateTime expectedZdt = ZonedDateTime.of(
                LocalDateTime.of(2023, 1, 1, 12, 34, 56),
                ZoneId.of("Europe/Paris"));
        LocalDateTime expectedLdt = expectedZdt.toLocalDateTime();
        LocalTime expectedLocalTime = expectedZdt.toLocalTime();

        @SuppressWarnings("unchecked")
        Converter mockConverter = Mockito.mock(Converter.class);

        // The toLocalTime implementation may request a conversion to LocalDateTime
        // and/or directly to ZonedDateTime. Stub both possibilities.
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(LocalDateTime.class)))
               .thenReturn(expectedLdt);
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(ZonedDateTime.class)))
               .thenReturn(expectedZdt);

        // Act: invoke the method under test
        // The actual input value is irrelevant because the mock will return the
        // stubbed ZonedDateTime regardless of the argument.
        LocalTime actual = LocalDateTimeConversions.toLocalTime("ignored input", mockConverter);

        // Assert: the returned LocalTime matches the one from the stubbed ZonedDateTime
        assertThat(actual, Matchers.equalTo(expectedLocalTime));

        // Verify that the converter was called at least once with the expected target type
        Mockito.verify(mockConverter, Mockito.atLeastOnce())
               .convert(Mockito.any(), Mockito.eq(ZonedDateTime.class));
    }
}
