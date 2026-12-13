package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.math.BigDecimal;

/**
 * Tests the {@code OffsetDateTimeConversions.toBigDecimal(Object, Converter)} method.
 */
public class OffsetDateTimeConversions_toBigDecimal_13_SBTest {

    @Test
    public void testToBigDecimal() {
        // ----- Arrange -------------------------------------------------------
        // Create a deterministic OffsetDateTime instance.
        OffsetDateTime offsetDateTime = OffsetDateTime.of(
                2023, 5, 10,               // year, month, day
                12, 34, 56, 0,            // hour, minute, second, nano
                ZoneOffset.UTC);          // UTC offset

        // The method under test will convert this to an Instant and then delegate
        // to the supplied Converter.  We capture that Instant so we can stub the
        // Converter correctly.
        java.time.Instant expectedInstant = offsetDateTime.toInstant();

        // Mock the Converter that will be passed to the conversion routine.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Define the BigDecimal we expect the conversion chain to finally return.
        BigDecimal expectedBigDecimal = new BigDecimal("12345.6789");

        // Stub the mock so that when it receives the exact Instant and a request
        // for a BigDecimal, it returns the predefined value.
        Mockito.when(
                mockConverter.convert(
                        Mockito.eq(expectedInstant),
                        Mockito.eq(BigDecimal.class)
                )
        ).thenReturn(expectedBigDecimal);

        // ----- Act -----------------------------------------------------------
        BigDecimal actual = OffsetDateTimeConversions.toBigDecimal(offsetDateTime, mockConverter);

        // ----- Assert --------------------------------------------------------
        // Verify that the result matches the stubbed value.
        assertEquals("The conversion should return the stubbed BigDecimal", expectedBigDecimal, actual);

        // Ensure the mock was invoked exactly once with the correct arguments.
        Mockito.verify(mockConverter, Mockito.times(1))
                .convert(Mockito.eq(expectedInstant), Mockito.eq(BigDecimal.class));
    }
}
