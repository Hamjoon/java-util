package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import org.junit.Test;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.math.BigDecimal;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import static org.mockito.ArgumentMatchers.*;

public class BigDecimalConversions_toLocalDate_5_SBTest {

    @Test
    public void testToLocalDate() {
        // Arrange: a known ZonedDateTime that the mock Converter will return
        ZonedDateTime expectedZdt = ZonedDateTime.of(2021, 5, 20, 15, 30, 0, 0, ZoneOffset.UTC);
        LocalDate expectedDate = expectedZdt.toLocalDate();

        // Mock the Converter – it should return the expected ZonedDateTime for any input
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(any(), eq(ZonedDateTime.class)))
               .thenReturn(expectedZdt);

        // Act: invoke the method under test with a BigDecimal (the type expected by the method)
        BigDecimal dummyInput = new BigDecimal("12345");
        LocalDate actualDate = BigDecimalConversions.toLocalDate(dummyInput, mockConverter);

        // Assert: the result matches the LocalDate derived from the mocked ZonedDateTime
        assertThat(actualDate, is(equalTo(expectedDate)));

        // Verify that the converter was called exactly once with the supplied object and target type
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(eq(dummyInput), eq(ZonedDateTime.class));
    }
}
