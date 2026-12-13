package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

import java.time.LocalDate;

/**
 * Tests for {@link LocalDateConversions#toLong(Object, Converter)}.
 */
public class LocalDateConversions_toLong_2_STest {

    @Test
    public void testToLong() {
        // Use a real Converter instance – it provides a non‑null ConverterOptions
        // which prevents the NullPointerException that occurs with a plain mock.
        Converter converter = new Converter();

        // 1) Direct LocalDate conversion – epoch day should be 0 for 1970‑01‑01
        LocalDate epochDate = LocalDate.of(1970, 1, 1);
        long epochResult = LocalDateConversions.toLong(epochDate, converter);
        assertEquals("Epoch date should convert to 0", 0L, epochResult);

        // 2) String representation of a LocalDate – should be parsed and converted to epoch day
        String dateString = "2020-01-02";
        long expectedEpochDay = LocalDate.of(2020, 1, 2).toEpochDay();
        long stringResult = LocalDateConversions.toLong(dateString, converter);
        assertEquals("String date should be parsed to correct epoch day", expectedEpochDay, stringResult);
    }
}
