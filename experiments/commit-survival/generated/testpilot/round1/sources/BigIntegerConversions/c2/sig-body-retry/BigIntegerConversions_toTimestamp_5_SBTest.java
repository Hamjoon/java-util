package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.Instant;

/**
 * Tests for {@link BigIntegerConversions#toTimestamp(Object, Converter)}.
 */
public class BigIntegerConversions_toTimestamp_5_SBTest {

    @Test
    public void testToTimestamp() {
        // Arrange – create a mock Converter that will be used by the conversion routine.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Scenario 1: conversion from a BigInteger representing epoch‑millis (originally a Long value).
        Long epochMillisLong = 1_234_567_890L;
        BigInteger epochMillisBigIntFromLong = BigInteger.valueOf(epochMillisLong);
        Instant instantFromLong = Instant.ofEpochMilli(epochMillisLong);
        Mockito.when(mockConverter.convert(epochMillisBigIntFromLong, Instant.class)).thenReturn(instantFromLong);

        Timestamp tsFromLong = BigIntegerConversions.toTimestamp(epochMillisBigIntFromLong, mockConverter);
        assertEquals("Timestamp from Long‑derived BigInteger should match the supplied epoch millis",
                     new Timestamp(epochMillisLong), tsFromLong);

        // Scenario 2: conversion from a BigInteger representing epoch‑millis.
        BigInteger epochMillisBigInt = new BigInteger("987654321");
        Instant instantFromBigInt = Instant.ofEpochMilli(epochMillisBigInt.longValue());
        Mockito.when(mockConverter.convert(epochMillisBigInt, Instant.class)).thenReturn(instantFromBigInt);

        Timestamp tsFromBigInt = BigIntegerConversions.toTimestamp(epochMillisBigInt, mockConverter);
        assertEquals("Timestamp from BigInteger should match the supplied epoch millis",
                     new Timestamp(epochMillisBigInt.longValue()), tsFromBigInt);

        // Verify that the mock was called exactly as expected.
        Mockito.verify(mockConverter, Mockito.times(1)).convert(epochMillisBigIntFromLong, Instant.class);
        Mockito.verify(mockConverter, Mockito.times(1)).convert(epochMillisBigInt, Instant.class);
    }
}
