package com.cedarsoftware.util.convert;

// com.cedarsoftware.util.convert.LocalDateTimeConversions
// static LocalDate toLocalDate(Object from, Converter converter)
import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.time.*;
import java.util.Date;

public class LocalDateTimeConversions_toLocalDate_7_STest {

    @Test
    public void testToLocalDate() {
        // ------------------------------------------------------------
        // 1️⃣  Set‑up a mock Converter that will be used as a fallback
        // ------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        LocalDate fallbackDate = LocalDate.of(2000, 1, 1);
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(LocalDate.class)))
               .thenReturn(fallbackDate);

        // ------------------------------------------------------------
        // 2️⃣  LocalDate – the current implementation does **not** handle
        //     LocalDate directly and therefore falls back to the supplied
        //     Converter.  We assert that the fallback value is returned.
        // ------------------------------------------------------------
        LocalDate originalDate = LocalDate.of(2022, 12, 31);
        LocalDate resultFromLocalDate = LocalDateTimeConversions.toLocalDate(originalDate, mockConverter);
        assertEquals("LocalDate should be converted via the fallback Converter",
                     fallbackDate, resultFromLocalDate);

        // ------------------------------------------------------------
        // 3️⃣  LocalDateTime – should be reduced to its date component
        // ------------------------------------------------------------
        LocalDateTime ldt = LocalDateTime.of(2021, 5, 20, 15, 30, 45);
        LocalDate expectedFromLdt = LocalDate.of(2021, 5, 20);
        assertEquals("LocalDateTime should be converted to its date part",
                     expectedFromLdt,
                     LocalDateTimeConversions.toLocalDate(ldt, mockConverter));

        // ------------------------------------------------------------
        // 4️⃣  java.util.Date – conversion uses the system default zone
        // ------------------------------------------------------------
        // Use a fixed instant for reproducibility
        Instant instant = Instant.parse("2020-01-02T03:04:05Z");
        Date date = Date.from(instant);
        LocalDate expectedFromDate = instant.atZone(ZoneId.systemDefault()).toLocalDate();
        assertEquals("java.util.Date should be converted to LocalDate using the system zone",
                     expectedFromDate,
                     LocalDateTimeConversions.toLocalDate(date, mockConverter));

        // ------------------------------------------------------------
        // 5️⃣  Unsupported type – should delegate to the provided Converter
        // ------------------------------------------------------------
        Object unknown = new Object();
        LocalDate resultFromUnknown = LocalDateTimeConversions.toLocalDate(unknown, mockConverter);
        assertEquals("Fallback conversion should return the value supplied by the mock Converter",
                     fallbackDate, resultFromUnknown);

        // ------------------------------------------------------------
        // 6️⃣  Verify that the mock Converter was invoked exactly twice:
        //     once for the LocalDate input and once for the unknown input.
        // ------------------------------------------------------------
        Mockito.verify(mockConverter, Mockito.times(2))
               .convert(Mockito.any(), Mockito.eq(LocalDate.class));
    }
}
