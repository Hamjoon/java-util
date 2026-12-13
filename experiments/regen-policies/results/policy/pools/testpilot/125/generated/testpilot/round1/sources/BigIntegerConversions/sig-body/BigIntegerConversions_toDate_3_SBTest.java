package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.math.BigInteger;
import java.time.Instant;
import java.util.Date;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

public class BigIntegerConversions_toDate_3_SBTest {

    @Test
    public void testToDate() {
        // ------------------------------------------------------------
        // Scenario 1 – non‑BigInteger input, conversion delegated to Converter
        // ------------------------------------------------------------
        Converter mockConverter = mock(Converter.class);
        Instant expectedInstant = Instant.ofEpochSecond(12_345L);
        // stub the converter to return the expected Instant when asked
        when(mockConverter.convert(eq("anyString"), eq(Instant.class))).thenReturn(expectedInstant);

        Date resultFromString = BigIntegerConversions.toDate("anyString", mockConverter);
        Date expectedDate = Date.from(expectedInstant);

        assertEquals("Date returned from non‑BigInteger input should match the Instant supplied by the Converter",
                     expectedDate, resultFromString);
        // verify that the converter was actually used
        verify(mockConverter, times(1)).convert(eq("anyString"), eq(Instant.class));

        // ------------------------------------------------------------
        // Scenario 2 – BigInteger input, conversion performed directly,
        //               no interaction with the Converter should occur
        // ------------------------------------------------------------
        reset(mockConverter); // clear previous interactions
        BigInteger epochMillis = BigInteger.valueOf(1_622_548_800_000L); // 2021‑06‑01T00:00:00Z
        Date expectedFromBigInt = new Date(epochMillis.longValue());

        Date resultFromBigInt = BigIntegerConversions.toDate(epochMillis, mockConverter);

        assertEquals("Date returned from BigInteger input should represent the same epoch milliseconds",
                     expectedFromBigInt, resultFromBigInt);
        // ensure the converter was not consulted for a BigInteger value
        verifyNoInteractions(mockConverter);
    }
}
