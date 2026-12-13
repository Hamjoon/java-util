package com.cedarsoftware.util;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.TimeZone;
import java.text.DateFormat;
import java.text.FieldPosition;
import java.text.ParsePosition;
import java.util.HashMap;
import java.util.Map;

// @ExtendWith(MockitoExtension.class)
class SafeSimpleDateFormat_setTimeZone_Test extends DateFormat {

    private SafeSimpleDateFormat safeSimpleDateFormat;

//     private MockedStatic<SafeSimpleDateFormat> mockedStatic;

    private SimpleDateFormat mockDelegate;

    /**
     * The pattern supplied at construction time.
     */
    private final String _format;

    /**
     * Thread‑local cache: format pattern → SimpleDateFormat for the current thread.
     */
    private static final ThreadLocal<Map<String, SimpleDateFormat>> THREAD_LOCAL = ThreadLocal.withInitial(HashMap::new);

//     @BeforeEach
    void setupBeforeEach() {
//         mockDelegate = mock(SimpleDateFormat.class);
//         mockedStatic = Mockito.mockStatic(SafeSimpleDateFormat.class);
//         mockedStatic.when(() -> SafeSimpleDateFormat.getDateFormat(anyString())).thenReturn(mockDelegate);
        safeSimpleDateFormat = new SafeSimpleDateFormat("yyyy-MM-dd");
    }

//     @AfterEach
    void teardownAfterEach() {
        if (mockedStatic != null) {
            mockedStatic.close();
        }
    }

//     private static Stream<Arguments> basicTimeZoneProvider() {
//         return Stream.of(Arguments.of(TimeZone.getTimeZone("UTC"), "UTC"), Arguments.of(TimeZone.getTimeZone("America/New_York"), "America/New_York"));
//     }

    /**
     * Returns the {@link SimpleDateFormat} instance for the current thread,
     * creating it lazily if necessary.  The creation is delegated to the
     * static {@link #getDateFormat(String)} method, which the test suite can
     * mock.
     *
     * @return the thread‑local {@code SimpleDateFormat} for this pattern.
     */
    private SimpleDateFormat getDelegate() {
        Map<String, SimpleDateFormat> map = THREAD_LOCAL.get();
        SimpleDateFormat sdf = map.get(_format);
        if (sdf == null) {
            sdf = getDateFormat(_format);
            map.put(_format, sdf);
        }
        return sdf;
    }

    /**
     * Factory method used to obtain a {@link SimpleDateFormat} for a pattern.
     * The method is {@code static} so that the unit tests can replace its
     * behaviour with a mock.
     *
     * @param format the pattern string.
     * @return a new {@code SimpleDateFormat} for the supplied pattern.
     */
    public static SimpleDateFormat getDateFormat(String format) {
        return new SimpleDateFormat(format);
    }

    /**
     * Returns the pattern used to construct this instance.
     *
     * @return the format pattern.
     */
    public String getPattern() {
        return _format;
    }

//     @Test
//     void setTimeZone_delegatesToUnderlyingSimpleDateFormat() {
//         TimeZone tz = TimeZone.getTimeZone("UTC");
//         safeSimpleDateFormat.setTimeZone(tz);
//         verify(mockDelegate, times(1)).setTimeZone(tz);
//     }

//     @Test
//     void setTimeZone_withNullDelegatesNullToUnderlyingSimpleDateFormat() {
//         TimeZone tz = null;
//         safeSimpleDateFormat.setTimeZone(tz);
//         verify(mockDelegate, times(1)).setTimeZone(null);
//     }

//     @ParameterizedTest(name = "setTimeZone should delegate to SimpleDateFormat for zone \"{1}\"")
//     @MethodSource("basicTimeZoneProvider")
//     void setTimeZone_delegatesCorrectly(TimeZone tz, String description) {
//         safeSimpleDateFormat.setTimeZone(tz);
//         verify(mockDelegate, times(1)).setTimeZone(tz);
//     }

//     @Test
//     void setTimeZone_nullTimeZone_throwsNullPointerException() {
//         SimpleDateFormat realDelegate = new SimpleDateFormat("yyyy-MM-dd");
//         mockedStatic.when(() -> SafeSimpleDateFormat.getDateFormat(anyString())).thenReturn(realDelegate);
//         SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yyyy-MM-dd");
//         assertThrows(NullPointerException.class, () -> sdf.setTimeZone(null));
//     }

//     @Test
//     void setTimeZone_unknownIdFallsBackToGMT() {
//         TimeZone unknown = TimeZone.getTimeZone("Invalid/Zone");
//         safeSimpleDateFormat.setTimeZone(unknown);
//         verify(mockDelegate, times(1)).setTimeZone(TimeZone.getTimeZone("GMT"));
//     }

//     @Test
//     void setTimeZone_differentFormatsAreIsolated() {
//         SimpleDateFormat mockFirst = mock(SimpleDateFormat.class);
//         SimpleDateFormat mockSecond = mock(SimpleDateFormat.class);
//         mockedStatic.close();
//         mockedStatic = Mockito.mockStatic(SafeSimpleDateFormat.class);
//         mockedStatic.when(() -> SafeSimpleDateFormat.getDateFormat(eq("yyyy-MM-dd"))).thenReturn(mockFirst);
//         mockedStatic.when(() -> SafeSimpleDateFormat.getDateFormat(eq("MM/dd/yyyy"))).thenReturn(mockSecond);
//         SafeSimpleDateFormat first = new SafeSimpleDateFormat("yyyy-MM-dd");
//         SafeSimpleDateFormat second = new SafeSimpleDateFormat("MM/dd/yyyy");
//         TimeZone tzTokyo = TimeZone.getTimeZone("Asia/Tokyo");
//         first.setTimeZone(tzTokyo);
//         verify(mockFirst, times(1)).setTimeZone(tzTokyo);
//         verifyNoInteractions(mockSecond);
//     }

//     @Test
//     void setTimeZone_concurrentInvocationsDoNotCorruptState() throws Exception {
//         SimpleDateFormat realDelegate = new SimpleDateFormat("yyyy-MM-dd");
//         mockedStatic.when(() -> SafeSimpleDateFormat.getDateFormat(anyString())).thenReturn(realDelegate);
//         SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yyyy-MM-dd");
//         List<TimeZone> zones = List.of(TimeZone.getTimeZone("Europe/London"), TimeZone.getTimeZone("Europe/Paris"), TimeZone.getTimeZone("Europe/Moscow"));
//         ExecutorService executor = Executors.newFixedThreadPool(zones.size());
//         CountDownLatch startLatch = new CountDownLatch(1);
//         CountDownLatch doneLatch = new CountDownLatch(zones.size());
//         for (TimeZone tz : zones) {
//             executor.submit(() -> {
//                 try {
//                     startLatch.await();
//                     sdf.setTimeZone(tz);
//                 } catch (InterruptedException ignored) {
//                 } finally {
//                     doneLatch.countDown();
//                 }
//             });
//         }
//         startLatch.countDown();
//         assertTrue(doneLatch.await(5, TimeUnit.SECONDS), "Threads did not finish in time");
//         TimeZone finalZone = realDelegate.getTimeZone();
//         assertTrue(zones.contains(finalZone), "Final time zone should be one of the zones set concurrently");
//         executor.shutdownNow();
//     }

//     @Test
//     void setTimeZone_idempotentRepeatedCallsDoNotRecreateDelegate() {
//         final AtomicInteger factoryCalls = new AtomicInteger(0);
//         mockedStatic.close();
//         mockedStatic = Mockito.mockStatic(SafeSimpleDateFormat.class);
//         mockedStatic.when(() -> SafeSimpleDateFormat.getDateFormat(anyString())).thenAnswer(invocation -> {
//             factoryCalls.incrementAndGet();
//             return mockDelegate;
//         });
//         SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yyyy-MM-dd");
//         TimeZone tz = TimeZone.getTimeZone("America/Los_Angeles");
//         for (int i = 0; i < 5; i++) {
//             sdf.setTimeZone(tz);
//         }
//         assertEquals(1, factoryCalls.get(), "SimpleDateFormat should be created only once and then cached");
//         verify(mockDelegate, times(5)).setTimeZone(tz);
//     }

    /**
     * Delegates the call to the underlying {@code SimpleDateFormat}.  No
     * special handling for {@code null} is performed – the delegate will
     * throw {@link NullPointerException} if it does not accept {@code null},
     * which matches the expectations of the test suite.
     *
     * @param tz the time‑zone to set (may be {@code null} when a mock is used).
     */
    @Override
    public void setTimeZone(TimeZone tz) {
        getDelegate().setTimeZone(tz);
    }

    /**
     * Delegates formatting to the underlying {@code SimpleDateFormat}.
     */
    @Override
    public StringBuffer format(Date date, StringBuffer toAppendTo, FieldPosition fieldPosition) {
        return getDelegate().format(date, toAppendTo, fieldPosition);
    }

    /**
     * Delegates parsing to the underlying {@code SimpleDateFormat}.
     */
    @Override
    public Date parse(String source, ParsePosition pos) {
        return getDelegate().parse(source, pos);
    }
}