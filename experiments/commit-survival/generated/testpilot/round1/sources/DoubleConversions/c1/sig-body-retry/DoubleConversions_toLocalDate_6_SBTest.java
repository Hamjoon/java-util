package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DoubleConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;

/**
 * Tests for {@link DoubleConversions#toLocalDate(Object, Converter)}.
 */
public class DoubleConversions_toLocalDate_6_SBTest {

    @Test
    public void testToLocalDate() {
        // Arrange: create a ZonedDateTime that we expect the converter to return.
        ZonedDateTime expectedZdt = ZonedDateTime.of(2022, 5, 10,
                                                    15, 30, 0, 0,
                                                    ZoneId.systemDefault());

        // Mock a Converter that simply returns the expected ZonedDateTime
        // when asked to convert a Double to ZonedDateTime.
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.any(),
                                           Mockito.eq(ZonedDateTime.class)))
               .thenReturn(expectedZdt);

        // Act: invoke the method under test with a Double (the method casts the source to Double).
        Double source = 12345.0; // the actual numeric value is irrelevant for this test
        LocalDate result = DoubleConversions.toLocalDate(source, mockConverter);

        // Assert: the result should be the date part of the mocked ZonedDateTime.
        LocalDate expectedDate = expectedZdt.toLocalDate();
        assertThat(result, is(equalTo(expectedDate)));

        // Verify that the converter was indeed asked to convert to ZonedDateTime.
        Mockito.verify(mockConverter).convert(Mockito.any(),
                                               Mockito.eq(ZonedDateTime.class));
    }
}
