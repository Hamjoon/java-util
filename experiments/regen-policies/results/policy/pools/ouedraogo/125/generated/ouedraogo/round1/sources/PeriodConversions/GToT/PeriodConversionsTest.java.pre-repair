package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import java.time.Period;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link PeriodConversions}.
 *
 * The suite covers:
 * <ul>
 *   <li>Typical usage – positive period values.</li>
 *   <li>Zero values.</li>
 *   <li>Negative values (Period permits negative fields).</li>
 *   <li>Null source object (expected {@link NullPointerException}).</li>
 *   <li>Wrong source type (expected {@link ClassCastException}).</li>
 * </ul>
 *
 * The {@code Converter} argument is required by the method signature but is not used
 * by the implementation; a minimal, functional instance is supplied.
 */
public class PeriodConversionsTest {

    /** Helper to create a simple {@link Converter} instance. */
    private static Converter createConverter() {
        // {@code ConverterOptions} is part of the library; using the default constructor.
        return new Converter(new ConverterOptions());
    }

    @Test
    public void testToMapTypicalPositivePeriod() {
        Period period = Period.of(5, 7, 12);
        Converter converter = createConverter();

        Map<String, Object> result = PeriodConversions.toMap(period, converter);

        // Verify that the map contains the expected keys and values.
        assertEquals("Years entry mismatch", 5, result.get(MapConversions.YEARS));
        assertEquals("Months entry mismatch", 7, result.get(MapConversions.MONTHS));
        assertEquals("Days entry mismatch", 12, result.get(MapConversions.DAYS));

        // The map should be an instance of CompactMap (as built by the method).
        assertTrue("Result map should be a CompactMap", result instanceof CompactMap);
    }

    @Test
    public void testToMapZeroValues() {
        Period period = Period.of(0, 0, 0);
        Converter converter = createConverter();

        Map<String, Object> result = PeriodConversions.toMap(period, converter);

        assertEquals("Years should be zero", 0, result.get(MapConversions.YEARS));
        assertEquals("Months should be zero", 0, result.get(MapConversions.MONTHS));
        assertEquals("Days should be zero", 0, result.get(MapConversions.DAYS));
    }

    @Test
    public void testToMapNegativeValues() {
        // Period permits negative components; they should be preserved verbatim.
        Period period = Period.of(-3, -4, -15);
        Converter converter = createConverter();

        Map<String, Object> result = PeriodConversions.toMap(period, converter);

        assertEquals("Negative years mismatch", -3, result.get(MapConversions.YEARS));
        assertEquals("Negative months mismatch", -4, result.get(MapConversions.MONTHS));
        assertEquals("Negative days mismatch", -15, result.get(MapConversions.DAYS));
    }

    @Test(expected = NullPointerException.class)
    public void testToMapNullPeriod() {
        Converter converter = createConverter();
        // Passing null should cause a NPE when the method attempts to call getYears().
        PeriodConversions.toMap(null, converter);
    }

    @Test(expected = ClassCastException.class)
    public void testToMapInvalidSourceType() {
        Converter converter = createConverter();
        // Provide an object that is not a java.time.Period; cast inside the method should fail.
        String notAPeriod = "I am not a period";
        PeriodConversions.toMap(notAPeriod, converter);
    }
}
