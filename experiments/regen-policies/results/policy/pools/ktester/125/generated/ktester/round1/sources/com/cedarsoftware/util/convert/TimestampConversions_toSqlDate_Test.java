package com.cedarsoftware.util.convert;

import java.sql.Timestamp;
import java.sql.Date;

// @ExtendWith(MockitoExtension.class)
class TimestampConversions_toSqlDate_Test {

    // The Converter is not used by the method under test, but we provide a mock to satisfy the signature.
//     @Mock
    private Converter mockConverter;

    /**
     * Convert a {@link java.sql.Timestamp} (or an object that can be cast to one) into a
     * {@link java.sql.Date} that represents the same point in time.
     *
     * @param from      the source object; must be a {@link Timestamp} (or {@code null} which will
     *                  cause a {@link NullPointerException} when dereferenced).
     * @param converter a {@link Converter} instance – retained for signature compatibility but
     *                  otherwise ignored.
     * @return a {@link java.sql.Date} whose {@code getTime()} equals the {@code Timestamp}'s
     *         epoch‑millisecond value.
     *
     * @throws ClassCastException   if {@code from} is not a {@link Timestamp}.
     * @throws NullPointerException if {@code from} is {@code null}.
     */
    public static Date toSqlDate(Object from, Converter converter) {
        // The cast will throw ClassCastException for invalid types.
        // If 'from' is null the cast yields null and the subsequent call to
        // getTime() triggers the expected NullPointerException.
        Timestamp ts = (Timestamp) from;
        return new Date(ts.getTime());
    }

//     @Test
//     void toSqlDate_returnsDateWithSameEpochMillis() {
//         // GIVEN
//         // 2022-01-01T00:00:00Z
//         long epochMillis = 1_640_995_200_000L;
//         Timestamp timestamp = new Timestamp(epochMillis);
//         // WHEN
//         Date result = TimestampConversions.toSqlDate(timestamp, mockConverter);
//         // THEN
//         assertNotNull(result, "Resulting Date should not be null");
//         assertEquals(epochMillis, result.getTime(), "The Date returned should have the same epoch milliseconds as the original Timestamp");
//     }

//     @Test
//     void toSqlDate_nullInput_throwsNullPointerException() {
//         // GIVEN
//         Object nullInput = null;
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> TimestampConversions.toSqlDate(nullInput, mockConverter), "Passing null should result in a NullPointerException because the method dereferences the casted value");
//     }

//     @Test
//     void toSqlDate_invalidType_throwsClassCastException() {
//         // GIVEN
//         Object notATimestamp = "2022-01-01";
//         // WHEN / THEN
//         assertThrows(ClassCastException.class, () -> TimestampConversions.toSqlDate(notATimestamp, mockConverter), "Passing an object that is not a Timestamp should cause a ClassCastException");
//     }

//     @ParameterizedTest(name = "Valid timestamp epochMillis={0}")
//     @ValueSource(longs = { 0L, 1_640_995_200_000L, 1_700_000_000_000L, -123_456_789L })
//     void testToSqlDate_ValidTimestamp(long epochMillis) {
//         // GIVEN a Timestamp with the supplied epoch milliseconds
//         Timestamp timestamp = new Timestamp(epochMillis);
//         // WHEN converting using a null Converter (allowed) – the method ignores it
//         Date result = TimestampConversions.toSqlDate(timestamp, null);
//         // THEN the resulting Date must have exactly the same epoch millis
//         assertNotNull(result, "Resulting Date should never be null");
//         assertEquals(epochMillis, result.getTime(), "Date.getTime() must match the original Timestamp epoch milliseconds");
//     }

//     @Test
//     void testToSqlDate_NullFrom() {
//         // GIVEN a null 'from' argument and a null Converter (both are allowed by the signature)
//         Object nullFrom = null;
//         // WHEN / THEN a NullPointerException is expected because the method
//         // attempts to invoke timestamp.getTime() on a null reference.
//         assertThrows(NullPointerException.class, () -> TimestampConversions.toSqlDate(nullFrom, null), "Calling toSqlDate with a null 'from' should throw NullPointerException");
//     }

//     @Test
//     void testToSqlDate_InvalidType() {
//         // GIVEN an object that is not a java.sql.Timestamp
//         Object notATimestamp = "2023-01-01";
//         // WHEN / THEN a ClassCastException should be thrown at the cast operation
//         assertThrows(ClassCastException.class, () -> TimestampConversions.toSqlDate(notATimestamp, mockConverter), "Passing a non‑Timestamp object should trigger a ClassCastException");
//     }
}