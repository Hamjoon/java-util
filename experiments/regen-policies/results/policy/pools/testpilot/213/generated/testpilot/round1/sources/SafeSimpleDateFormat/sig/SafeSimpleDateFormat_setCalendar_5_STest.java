package com.cedarsoftware.util;

import com.cedarsoftware.util.SafeSimpleDateFormat;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Calendar;
import java.util.TimeZone;
import java.util.Date;

// com.cedarsoftware.util.SafeSimpleDateFormat
// public void setCalendar(Calendar cal)
public class SafeSimpleDateFormat_setCalendar_5_STest {

    @Test
    public void testSetCalendar() {
        // Prepare a formatter with a pattern that includes the timezone offset.
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yyyy-MM-dd HH:mm:ss Z");

        // Use the epoch (1970‑01‑01 00:00:00 UTC) as a deterministic date.
        Date epoch = new Date(0L);

        // First calendar: UTC (offset +0000)
        Calendar utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        sdf.setCalendar(utcCal);
        String utcResult = sdf.format(epoch);
        // Verify that the formatted string reflects UTC.
        assertThat(utcResult, Matchers.endsWith(" +0000"));
        assertThat(utcResult, Matchers.containsString("00:00:00"));

        // Second calendar: GMT+02:00 (offset +0200)
        Calendar plusTwoCal = Calendar.getInstance(TimeZone.getTimeZone("GMT+02:00"));
        sdf.setCalendar(plusTwoCal);
        String plusTwoResult = sdf.format(epoch);
        // Verify that the formatted string now reflects the new timezone.
        assertThat(plusTwoResult, Matchers.endsWith(" +0200"));
        assertThat(plusTwoResult, Matchers.containsString("02:00:00"));
    }
}
