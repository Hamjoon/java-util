package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.time.ZoneId;

/**
 * Tests for {@link NumberConversions#toLocalDate(Object, Converter)}.
 */
public class NumberConversions_toLocalDate_33_SBTest {

    @Test
    public void testToLocalDate() {
        // Arrange: a known ZonedDateTime that will be returned by the mocked Converter
        ZonedDateTime expectedZdt = ZonedDateTime.of(2023, 5, 15, 10, 20, 30, 0, ZoneId.of("UTC"));
        LocalDate expectedDate = expectedZdt.toLocalDate();

        // Mock a Converter that simply returns the expected ZonedDateTime for any input
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(ZonedDateTime.class)))
               .thenReturn(expectedZdt);

        // Act: invoke the method under test with a Number (to avoid the internal Number cast)
        Number dummyInput = 123L;   // any numeric value – the mock will ignore the actual value
        LocalDate actualDate = NumberConversions.toLocalDate(dummyInput, mockConverter);

        // Assert: the returned LocalDate matches the date part of the mocked ZonedDateTime
        assertThat(actualDate, is(expectedDate));

        // Verify that the converter was asked to convert the input to a ZonedDateTime
        Mockito.verify(mockConverter).convert(dummyInput, ZonedDateTime.class);
    }
}
