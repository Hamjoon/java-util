package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import com.cedarsoftware.util.convert.PeriodConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import com.cedarsoftware.util.convert.MapConversions;
import java.time.Period;
import java.util.Iterator;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class PeriodConversionsTest {

    /** Helper to create a minimal Converter – the implementation of Converter is not exercised
     *  by PeriodConversions, it is only passed through. */
    private static Converter dummyConverter() {
        // ConverterOptions is assumed to have a public no‑arg constructor.
        return new Converter(new ConverterOptions());
    }

    @Test
    public void toMap_returnsMapWithCorrectKeysAndValues() {
        // Arrange
        Period period = Period.of(5, 3, 12); // 5 years, 3 months, 12 days
        Converter converter = dummyConverter();

        // Act
        Map<String, Object> result = PeriodConversions.toMap(period, converter);

        // Assert – map contains the three expected entries with correct values
        assertThat(result, aMapWithSize(3));
        assertEquals(5, result.get(MapConversions.YEARS));
        assertEquals(3, result.get(MapConversions.MONTHS));
        assertEquals(12, result.get(MapConversions.DAYS));
    }

    @Test
    public void toMap_preservesInsertionOrder() {
        // Arrange
        Period period = Period.of(-2, 0, 7); // negative years, zero months, positive days
        Converter converter = dummyConverter();

        // Act
        Map<String, Object> result = PeriodConversions.toMap(period, converter);

        // Assert – the iteration order of the map matches the insertion order defined in
        // PeriodConversions (years, months, days).  CompactMap.Builder().insertionOrder()
        // guarantees this, but we verify it explicitly.
        Iterator<String> keyIter = result.keySet().iterator();

        assertTrue("First key should be YEARS", keyIter.hasNext());
        assertEquals(MapConversions.YEARS, keyIter.next());

        assertTrue("Second key should be MONTHS", keyIter.hasNext());
        assertEquals(MapConversions.MONTHS, keyIter.next());

        assertTrue("Third key should be DAYS", keyIter.hasNext());
        assertEquals(MapConversions.DAYS, keyIter.next());

        assertFalse("No more keys expected", keyIter.hasNext());
    }

    @Test
    public void toMap_nullInput_throwsNullPointerException() {
        // Arrange
        Converter converter = dummyConverter();

        // Act & Assert
        try {
            PeriodConversions.toMap(null, converter);
            fail("Expected NullPointerException when 'from' argument is null");
        } catch (NullPointerException expected) {
            // expected – the cast to Period yields null and the subsequent call to getYears() NPEs
        }
    }

    @Test
    public void toMap_invalidType_throwsClassCastException() {
        // Arrange
        String notAPeriod = "I am not a Period";
        Converter converter = dummyConverter();

        // Act & Assert
        try {
            PeriodConversions.toMap(notAPeriod, converter);
            fail("Expected ClassCastException when 'from' is not a Period");
        } catch (ClassCastException expected) {
            // expected – the method casts the object to Period without checking
        }
    }
}
