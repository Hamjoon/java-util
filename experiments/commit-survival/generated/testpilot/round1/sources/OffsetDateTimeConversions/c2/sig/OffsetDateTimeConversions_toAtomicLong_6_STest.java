package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;

public class OffsetDateTimeConversions_toAtomicLong_6_STest {

    @Test
    public void testToAtomicLong() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1) Convert an OffsetDateTime – expect epoch‑millis wrapped in an AtomicLong
        OffsetDateTime odt = OffsetDateTime.of(2020, 1, 2, 3, 4, 5, 0, ZoneOffset.UTC);
        long expectedMillis = odt.toInstant().toEpochMilli();

        // Act
        AtomicLong fromOffsetDateTime = OffsetDateTimeConversions.toAtomicLong(odt, mockConverter);

        // Assert
        assertNotNull("Result should not be null for OffsetDateTime input", fromOffsetDateTime);
        assertEquals("AtomicLong value should match epoch‑millis of the OffsetDateTime",
                expectedMillis, fromOffsetDateTime.get());

        // 2) Convert a plain Number (Long) – expect the same value wrapped in an AtomicLong
        Long plainLong = 123_456L;
        AtomicLong fromLong = OffsetDateTimeConversions.toAtomicLong(plainLong, mockConverter);
        assertNotNull("Result should not be null for Long input", fromLong);
        assertEquals("AtomicLong value should match the original Long value",
                plainLong.longValue(), fromLong.get());

        // 3) Convert a numeric String – expect the parsed value wrapped in an AtomicLong
        String numericString = "987654321";
        AtomicLong fromString = OffsetDateTimeConversions.toAtomicLong(numericString, mockConverter);
        assertNotNull("Result should not be null for String input", fromString);
        assertEquals("AtomicLong value should match the parsed long from the string",
                Long.parseLong(numericString), fromString.get());
    }
}
