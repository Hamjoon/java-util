package com.cedarsoftware.util;

import org.junit.jupiter.api.*;

import java.util.Date;

import static com.cedarsoftware.util.UniqueIdGenerator.getDate;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class UniqueIdGenerator_getDate_Test{

    /* ----------------------------------------------------------------------
     *  No external resources or mutable state are required for these tests.
     *  The setup/teardown methods are therefore empty but kept for symmetry
     *  with the provided template.
     * ---------------------------------------------------------------------- */
    @BeforeAll
    static void setupBeforeAll() {
        // Nothing to initialise globally.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Nothing to initialise per‑test.
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per‑test.
    }

    @AfterAll
    static void teardownAfterAll() {
        // Nothing to clean up globally.
    }

    /* ----------------------------------------------------------------------
     *  Test that getDate correctly converts a generated unique id into a Date.
     *  The conversion rule is: new Date(uniqueId / 100_000)
     * ---------------------------------------------------------------------- */
    @Test
    void getDate_returnsCorrectDate_forGeneratedId() {
        // GIVEN – a unique id produced by the public generator
        long uniqueId = UniqueIdGenerator.getUniqueId();

        // WHEN – we ask the class to convert it to a Date
        Date actual = getDate(uniqueId);

        // THEN – the Date should represent uniqueId / 100_000 milliseconds since epoch
        Date expected = new Date(uniqueId / 100_000L);
        assertEquals(expected.getTime(), actual.getTime(),
                "Date returned by getDate() does not match expected conversion");
    }

    /* ----------------------------------------------------------------------
     *  Test the conversion with a hand‑crafted value to verify the division
     *  logic independently of the generator implementation.
     * ---------------------------------------------------------------------- */
    @Test
    void getDate_returnsCorrectDate_forManualValue() {
        // GIVEN – an arbitrary long value (including a value that is not a multiple of 100_000)
        long uniqueId = 1_234_567_890_123_456L; // arbitrary example

        // WHEN – conversion is performed
        Date actual = getDate(uniqueId);

        // THEN – the result must equal new Date(uniqueId / 100_000)
        Date expected = new Date(uniqueId / 100_000L);
        assertEquals(expected.getTime(), actual.getTime(),
                "Manual conversion failed – expected " + expected + " but got " + actual);
    }

    /* ----------------------------------------------------------------------
     *  Edge case: zero value – should yield epoch start (Date(0)).
     * ---------------------------------------------------------------------- */
    @Test
    void getDate_handlesZero() {
        // GIVEN
        long uniqueId = 0L;

        // WHEN
        Date actual = getDate(uniqueId);

        // THEN
        assertEquals(0L, actual.getTime(),
                "getDate(0) should return Date representing epoch start (time = 0)");
    }

    /* ----------------------------------------------------------------------
     *  Edge case: very large value – ensure no overflow and correct division.
     * ---------------------------------------------------------------------- */
    @Test
    void getDate_handlesLargeValue() {
        // GIVEN – a value close to Long.MAX_VALUE but still safely divisible
        long uniqueId = Long.MAX_VALUE - 1_000_000L;

        // WHEN
        Date actual = getDate(uniqueId);

        // THEN
        Date expected = new Date(uniqueId / 100_000L);
        assertEquals(expected.getTime(), actual.getTime(),
                "Large value conversion produced an unexpected Date");
    }
}