package com.cedarsoftware.util;

import java.text.DateFormatSymbols;
import java.text.SimpleDateFormat;
import java.text.FieldPosition;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.Objects;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SafeSimpleDateFormat_setDateFormatSymbols_Test {

    private static final String FORMAT = "MMM dd, yyyy";

    private SafeSimpleDateFormat safeSdf;

    private Calendar calendar;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test
        safeSdf = new SafeSimpleDateFormat(FORMAT);
        calendar = Calendar.getInstance();
        // 15 Mar 2023
        calendar.set(2023, Calendar.MARCH, 15);
    }

    private static Stream<Arguments> validSymbolProvider() {
        // Case 1 – custom month names (short)
        String[] customShort = {
                "Foo", "Bar", "Baz", "Qux", "Quux", "Corge",
                "Grault", "Garply", "Waldo", "Fred", "Plugh", "Xyzzy"
        };
        DateFormatSymbols custom = new DateFormatSymbols();
        custom.setShortMonths(customShort);
        // Case 2 – default US symbols (no change)
        DateFormatSymbols usDefault = new DateFormatSymbols(Locale.US);
        return Stream.of(
                Arguments.of(custom, "Baz"),
                Arguments.of(usDefault, "Mar")
        );
    }

    @Test
    void setDateFormatSymbols_updatesUnderlyingSimpleDateFormat() {
        // Given – custom month symbols (abbreviations)
        String[] customMonths = {
                "Janu", "Febr", "Marc", "Apri", "May", "Jun",
                "Jul", "Augu", "Sept", "Octo", "Nove", "Dece"
        };
        DateFormatSymbols symbols = new DateFormatSymbols();
        symbols.setShortMonths(customMonths);
        // When – set the symbols on the SafeSimpleDateFormat
        safeSdf.setDateFormatSymbols(symbols);
        // Then – formatting a date should use the custom month abbreviation
        Date date = calendar.getTime();
        String result = safeSdf.format(date);
        // Expected month abbreviation for March is "Marc"
        assertTrue(result.startsWith("Marc"), "Month abbreviation should reflect custom symbols");
    }

    @Test
    void setDateFormatSymbols_nullArgument_throwsNullPointerException() {
        // Given a null symbols reference
        DateFormatSymbols nullSymbols = null;
        // When/Then – invoking the method should propagate the NPE from SimpleDateFormat
        assertThrows(NullPointerException.class, () -> safeSdf.setDateFormatSymbols(nullSymbols));
    }

    @ParameterizedTest(name = "Valid Symbol Setting – expects month token \"{1}\"")
    @MethodSource("validSymbolProvider")
    void setDateFormatSymbols_validSymbols(DateFormatSymbols symbols, String expectedMonthToken) {
        safeSdf.setDateFormatSymbols(symbols);
        Date date = calendar.getTime();
        String formatted = safeSdf.format(date);
        assertTrue(formatted.contains(expectedMonthToken),
                "Formatted string should contain the expected month token: " + expectedMonthToken);
    }

    @Test
    void setDateFormatSymbols_multipleUpdates() {
        // First update – Greek‑like names
        String[] first = {
                "Alpha", "Beta", "Gamma", "Delta", "Epsilon", "Zeta",
                "Eta", "Theta", "Iota", "Kappa", "Lambda", "Mu"
        };
        DateFormatSymbols firstSymbols = new DateFormatSymbols();
        firstSymbols.setShortMonths(first);
        safeSdf.setDateFormatSymbols(firstSymbols);
        String firstResult = safeSdf.format(calendar.getTime());
        assertTrue(firstResult.contains("Gamma"), "First update should produce \"Gamma\" for March");

        // Second update – numeric names
        String[] second = {
                "One", "Two", "Three", "Four", "Five", "Six",
                "Seven", "Eight", "Nine", "Ten", "Eleven", "Twelve"
        };
        DateFormatSymbols secondSymbols = new DateFormatSymbols();
        secondSymbols.setShortMonths(second);
        safeSdf.setDateFormatSymbols(secondSymbols);
        String secondResult = safeSdf.format(calendar.getTime());
        assertTrue(secondResult.contains("Three"), "Second update should produce \"Three\" for March");
    }

    @Test
    void setDateFormatSymbols_localeFrench() {
        DateFormatSymbols french = new DateFormatSymbols(Locale.FRENCH);
        safeSdf.setDateFormatSymbols(french);
        String result = safeSdf.format(calendar.getTime());
        // In French, short month for March is "mars"
        assertTrue(result.toLowerCase(Locale.ROOT).contains("mars"),
                "Result should contain French month name \"mars\"");
    }

    @Test
    void setDateFormatSymbols_concurrentUpdates() throws Exception {
        // Symbol set A
        String[] aMonths = {
                "ThreadA1", "ThreadA2", "ThreadA3", "ThreadA4", "ThreadA5", "ThreadA6",
                "ThreadA7", "ThreadA8", "ThreadA9", "ThreadA10", "ThreadA11", "ThreadA12"
        };
        DateFormatSymbols symbolsA = new DateFormatSymbols();
        symbolsA.setShortMonths(aMonths);
        // Symbol set B
        String[] bMonths = {
                "ThreadB1", "ThreadB2", "ThreadB3", "ThreadB4", "ThreadB5", "ThreadB6",
                "ThreadB7", "ThreadB8", "ThreadB9", "ThreadB10", "ThreadB11", "ThreadB12"
        };
        DateFormatSymbols symbolsB = new DateFormatSymbols();
        symbolsB.setShortMonths(bMonths);

        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(2);
        ExecutorService exec = Executors.newFixedThreadPool(2);

        Runnable taskA = () -> {
            try {
                startLatch.await();
                safeSdf.setDateFormatSymbols(symbolsA);
            } catch (Exception ignored) {
            } finally {
                doneLatch.countDown();
            }
        };
        Runnable taskB = () -> {
            try {
                startLatch.await();
                safeSdf.setDateFormatSymbols(symbolsB);
            } catch (Exception ignored) {
            } finally {
                doneLatch.countDown();
            }
        };

        exec.submit(taskA);
        exec.submit(taskB);
        // Release both threads simultaneously
        startLatch.countDown();
        // Wait for both to finish
        assertTrue(doneLatch.await(2, TimeUnit.SECONDS), "Both threads should finish quickly");

        // Formatting after concurrent updates should not throw and must reflect one of the two sets
        String formatted = safeSdf.format(calendar.getTime());
        boolean matchesA = formatted.contains("ThreadA3");
        boolean matchesB = formatted.contains("ThreadB3");
        assertTrue(matchesA ^ matchesB,
                "Result must contain either ThreadA3 or ThreadB3, but not both");
        exec.shutdownNow();
    }

    @Test
    void setDateFormatSymbols_emptyMonthArray_throwsIllegalArgumentException() {
        DateFormatSymbols symbols = new DateFormatSymbols();
        // empty full month array
        symbols.setMonths(new String[0]);
        assertThrows(IllegalArgumentException.class,
                () -> safeSdf.setDateFormatSymbols(symbols),
                "Empty month array should cause IllegalArgumentException");
    }

    @Test
    void setDateFormatSymbols_invalidMonthArrayLength_throwsIllegalArgumentException() {
        DateFormatSymbols symbols = new DateFormatSymbols();
        // Only 5 entries – SimpleDateFormat expects 12
        symbols.setMonths(new String[]{"Jan", "Feb", "Mar", "Apr", "May"});
        assertThrows(IllegalArgumentException.class,
                () -> safeSdf.setDateFormatSymbols(symbols),
                "Month array with length != 12 should cause IllegalArgumentException");
    }

    @Test
    void setDateFormatSymbols_monthArrayWithNullEntry_throwsException() {
        DateFormatSymbols symbols = new DateFormatSymbols();
        String[] months = {
                "Jan", "Feb", null, "Apr", "May", "Jun",
                "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
        };
        symbols.setMonths(months);
        // SimpleDateFormat validates the array and throws either NPE or IAE
        assertThrows(RuntimeException.class,
                () -> safeSdf.setDateFormatSymbols(symbols),
                "Null entry in month array should cause an exception");
    }

    @Test
    void setDateFormatSymbols_erasArrayWithNullEntry_throwsException() {
        DateFormatSymbols symbols = new DateFormatSymbols();
        // second entry null
        String[] eras = {"BC", null};
        symbols.setEras(eras);
        assertThrows(RuntimeException.class,
                () -> safeSdf.setDateFormatSymbols(symbols),
                "Null entry in eras array should cause an exception");
    }

    @Test
    void setDateFormatSymbols_invalidFormatPattern_throwsIllegalArgumentException() {
        // Create a formatter with an illegal pattern
        SafeSimpleDateFormat badFormat = new SafeSimpleDateFormat("yyyy-MM-dd-@@");
        DateFormatSymbols symbols = new DateFormatSymbols(Locale.US);
        // The constructor of SimpleDateFormat will throw when getDateFormat is invoked
        assertThrows(IllegalArgumentException.class,
                () -> badFormat.setDateFormatSymbols(symbols),
                "Invalid pattern should propagate IllegalArgumentException");
    }

    @Test
    void setDateFormatSymbols_emptyFormatString_throwsIllegalArgumentException() {
        SafeSimpleDateFormat emptyFormat = new SafeSimpleDateFormat("");
        DateFormatSymbols symbols = new DateFormatSymbols(Locale.US);
        assertThrows(IllegalArgumentException.class,
                () -> emptyFormat.setDateFormatSymbols(symbols),
                "Empty format string should cause IllegalArgumentException");
    }
}