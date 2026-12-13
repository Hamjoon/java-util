package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.Options;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import java.math.BigInteger;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.sql.Date;

public class BigIntegerConversions_toSqlDate_4_SBTest {

    @Test
    public void testToSqlDate() {
        // Arrange ------------------------------------------------------------
        // Choose a known UTC date
        LocalDate expectedLocalDate = LocalDate.of(2023, 1, 2);
        // Instant at start of that day in UTC
        Instant instant = expectedLocalDate.atStartOfDay(ZoneId.of("UTC")).toInstant();
        long epochMilli = instant.toEpochMilli();

        // The method expects nanoseconds, so multiply by 1_000_000
        BigInteger nanos = BigInteger.valueOf(epochMilli).multiply(BigInteger.valueOf(1_000_000L));

        // Mock the Converter hierarchy to return UTC zone
        Converter converter = Mockito.mock(Converter.class);
        Options options = Mockito.mock(Options.class);
        Mockito.when(converter.getOptions()).thenReturn(options);
        Mockito.when(options.getZoneId()).thenReturn(ZoneId.of("UTC"));

        // Act ----------------------------------------------------------------
        Date actualDate = BigIntegerConversions.toSqlDate(nanos, converter);

        // Assert -------------------------------------------------------------
        Date expectedDate = Date.valueOf(expectedLocalDate);
        assertThat(actualDate, is(equalTo(expectedDate)));
    }
}
