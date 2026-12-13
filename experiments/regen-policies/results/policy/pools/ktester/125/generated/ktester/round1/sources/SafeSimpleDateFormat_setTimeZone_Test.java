package com.cedarsoftware.util;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.TimeZone;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.Mockito;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link SafeSimpleDateFormat#setTimeZone(TimeZone)}.
 */
@ExtendWith(MockitoExtension.class)
class SafeSimpleDateFormat_setTimeZone_Test {

    private SafeSimpleDateFormat safeSimpleDateFormat;
    private MockedStatic<SafeSimpleDateFormat> mockedStatic;
    private SimpleDateFormat mockDelegate;

    @BeforeEach
    void setupBeforeEach() {
        mockDelegate = mock(SimpleDateFormat.class);
        mockedStatic = Mockito.mockStatic(SafeSimpleDateFormat.class);
        mockedStatic.when(() -> SafeSimpleDateFormat.getDateFormat(anyString()))
                    .thenReturn(mockDelegate);
        safeSimpleDateFormat = new SafeSimpleDateFormat("yyyy-MM-dd");
    }

    @AfterEach
    void teardownAfterEach() {
        if (mockedStatic != null) {
            mockedStatic.close();
        }
    }

    private static Stream<Arguments> basicTimeZoneProvider() {
        return Stream.of(
                Arguments.of(TimeZone.getTimeZone("UTC"), "UTC"),
                Arguments.of(TimeZone.getTimeZone("America/New_York"), "America/New_York")
        );
    }

    @Test
    void setTimeZone_delegatesToUnderlyingSimpleDateFormat() {
        TimeZone tz = TimeZone.getTimeZone("UTC");
        safeSimpleDateFormat.setTimeZone(tz);
        verify(mockDelegate, times(1)).setTimeZone(tz);
    }

    @Test
    void setTimeZone_withNullDelegatesNullToUnderlyingSimpleDateFormat() {
        TimeZone tz = null;
        safeSimpleDateFormat.setTimeZone(tz);
        verify(mockDelegate, times(1)).setTimeZone(null);
    }

    @ParameterizedTest(name = "setTimeZone should delegate to SimpleDateFormat for zone \"{1}\"")
    @MethodSource("basicTimeZoneProvider")
    void setTimeZone_delegatesCorrectly(TimeZone tz, String description) {
        safeSimpleDateFormat.setTimeZone(tz);
        verify(mockDelegate, times(1)).setTimeZone(tz);
    }

    @Test
    void setTimeZone_nullTimeZone_throwsNullPointerException() {
        SimpleDateFormat realDelegate = new SimpleDateFormat("yyyy-MM-dd");
        mockedStatic.when(() -> SafeSimpleDateFormat.getDateFormat(anyString()))
                    .thenReturn(realDelegate);
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yyyy-MM-dd");
        assertThrows(NullPointerException.class, () -> sdf.setTimeZone(null));
    }

    @Test
    void setTimeZone_unknownIdFallsBackToGMT() {
        TimeZone unknown = TimeZone.getTimeZone("Invalid/Zone");
        safeSimpleDateFormat.setTimeZone(unknown);
        verify(mockDelegate, times(1)).setTimeZone(TimeZone.getTimeZone("GMT"));
    }

    @Test
    void setTimeZone_differentFormatsAreIsolated() {
        SimpleDateFormat mockFirst = mock(SimpleDateFormat.class);
        SimpleDateFormat mockSecond = mock(SimpleDateFormat.class);

        mockedStatic.close();
        mockedStatic = Mockito.mockStatic(SafeSimpleDateFormat.class);
        mockedStatic.when(() -> SafeSimpleDateFormat.getDateFormat(eq("yyyy-MM-dd")))
                    .thenReturn(mockFirst);
        mockedStatic.when(() -> SafeSimpleDateFormat.getDateFormat(eq("MM/dd/yyyy")))
                    .thenReturn(mockSecond);

        SafeSimpleDateFormat first = new SafeSimpleDateFormat("yyyy-MM-dd");
        SafeSimpleDateFormat second = new SafeSimpleDateFormat("MM/dd/yyyy");

        TimeZone tzTokyo = TimeZone.getTimeZone("Asia/Tokyo");
        first.setTimeZone(tzTokyo);

        verify(mockFirst, times(1)).setTimeZone(tzTokyo);
        verifyNoInteractions(mockSecond);
    }

    @Test
    void setTimeZone_concurrentInvocationsDoNotCorruptState() throws Exception {
        SimpleDateFormat realDelegate = new SimpleDateFormat("yyyy-MM-dd");
        mockedStatic.when(() -> SafeSimpleDateFormat.getDateFormat(anyString()))
                    .thenReturn(realDelegate);
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yyyy-MM-dd");

        List<TimeZone> zones = List.of(
                TimeZone.getTimeZone("Europe/London"),
                TimeZone.getTimeZone("Europe/Paris"),
                TimeZone.getTimeZone("Europe/Moscow")
        );

        ExecutorService executor = Executors.newFixedThreadPool(zones.size());
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(zones.size());

        for (TimeZone tz : zones) {
            executor.submit(() -> {
                try {
                    startLatch.await();
                    sdf.setTimeZone(tz);
                } catch (InterruptedException ignored) {
                } finally {
                    doneLatch.countDown();
                }
            });
        }

        startLatch.countDown();
        assertTrue(doneLatch.await(5, TimeUnit.SECONDS), "Threads did not finish in time");

        TimeZone finalZone = realDelegate.getTimeZone();
        assertTrue(zones.contains(finalZone), "Final time zone should be one of the zones set concurrently");

        executor.shutdownNow();
    }

    @Test
    void setTimeZone_idempotentRepeatedCallsDoNotRecreateDelegate() {
        final AtomicInteger factoryCalls = new AtomicInteger(0);

        mockedStatic.close();
        mockedStatic = Mockito.mockStatic(SafeSimpleDateFormat.class);
        mockedStatic.when(() -> SafeSimpleDateFormat.getDateFormat(anyString()))
                    .thenAnswer(invocation -> {
                        factoryCalls.incrementAndGet();
                        return mockDelegate;
                    });

        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yyyy-MM-dd");
        TimeZone tz = TimeZone.getTimeZone("America/Los_Angeles");

        for (int i = 0; i < 5; i++) {
            sdf.setTimeZone(tz);
        }

        assertEquals(1, factoryCalls.get(),
                "SimpleDateFormat should be created only once and then cached");
        verify(mockDelegate, times(5)).setTimeZone(tz);
    }
}