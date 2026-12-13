package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Date;
import java.util.concurrent.atomic.AtomicLong;
import java.time.Instant;

import static org.junit.Assert.*;

public class InstantConversions_toAtomicLong_6_STest {

    @Test
    public void testToAtomicLong() {
        // Direct conversion from a Number
        AtomicLong fromLong = InstantConversions.toAtomicLong(42L, null);
        assertNotNull("Conversion from Long should not be null", fromLong);
        assertEquals("AtomicLong value should match the Long input", 42L, fromLong.get());

        // Direct conversion from a numeric String
        AtomicLong fromString = InstantConversions.toAtomicLong("100", null);
        assertNotNull("Conversion from String should not be null", fromString);
        assertEquals("AtomicLong value should match the parsed String", 100L, fromString.get());

        // Direct conversion from an Instant (epoch milli)
        Instant now = Instant.now();
        AtomicLong fromInstant = InstantConversions.toAtomicLong(now, null);
        assertNotNull("Conversion from Instant should not be null", fromInstant);
        assertEquals("AtomicLong value should be the epoch milli of the Instant", now.toEpochMilli(), fromInstant.get());

        // Direct conversion from a java.util.Date
        Date date = new Date(123456789L);
        AtomicLong fromDate = InstantConversions.toAtomicLong(date, null);
        assertNotNull("Conversion from Date should not be null", fromDate);
        assertEquals("AtomicLong value should be the time of the Date", date.getTime(), fromDate.get());

        // When the source is already an AtomicLong, the same instance should be returned
        AtomicLong original = new AtomicLong(777L);
        AtomicLong fromAtomic = InstantConversions.toAtomicLong(original, null);
        assertSame("When source is AtomicLong, the same instance should be returned", original, fromAtomic);

        // Fallback to the provided Converter for an unsupported type
        Object unsupported = new Object();
        Converter mockConverter = Mockito.mock(Converter.class);
        AtomicLong expected = new AtomicLong(999L);
        Mockito.when(mockConverter.convert(unsupported, AtomicLong.class)).thenReturn(expected);

        AtomicLong fromUnsupported = InstantConversions.toAtomicLong(unsupported, mockConverter);
        assertSame("Converter result should be returned for unsupported types", expected, fromUnsupported);
        Mockito.verify(mockConverter).convert(unsupported, AtomicLong.class);
    }
}
