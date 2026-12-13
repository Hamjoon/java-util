package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.Instant;
import java.math.BigDecimal;
import org.mockito.Mockito;

public class LocalDateConversions_toBigDecimal_13_SBTest {

    @Test
    public void testToBigDecimal() {
        // Arrange: a known LocalDate and a mock Converter (not used by the conversion logic)
        LocalDate date = LocalDate.of(2020, 5, 15);
        Converter converter = Mockito.mock(Converter.class);

        // Act: invoke the method under test
        BigDecimal actual = LocalDateConversions.toBigDecimal(date, converter);

        // Compute the expected BigDecimal using the same conversion rules
        Instant instant = date.atStartOfDay(ZoneOffset.UTC).toInstant();
        BigDecimal expected = BigDecimal.valueOf(instant.getEpochSecond())
                .add(BigDecimal.valueOf(instant.getNano(), 9)); // scale 9 for nanoseconds

        // Assert: the result matches the expected value (compareTo == 0 for equality)
        assertEquals(0, expected.compareTo(actual));
    }
}
