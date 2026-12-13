import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.verifyNoInteractions;
import java.util.Collections;
import java.util.Optional;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.TestInstance;

@ExtendWith(MockitoExtension.class)
// allows non‑static @MethodSource methods to use @Mock fields
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class VoidConversions_toNull_Test {

    /**
     * Mocked Converter – the implementation is irrelevant because the method does not use it.
     */
    @Mock
//     private Converter mockConverter;

    /**
     * A dummy {@link Converter} implementation that will never be called.
     */
//     private static final class PlaceholderConverter implements Converter {

//         @Override
//         public Object convert(Object src, Class<?> target) {
//             throw new AssertionError("PlaceholderConverter should never be invoked");
//         }
    }

    /**
     * Helper class whose {@code toString()} throws – used to ensure the method never calls {@code toString}.
     */
    private static class ThrowingToStringObject {

        @Override
        public String toString() {
            throw new RuntimeException("toString failure");
        }
    }

//     private static Stream<Arguments> basicNullHandlingProvider() {
//         // The mockConverter is injected by Mockito; we can use it directly here.
//         return Stream.of(Arguments.of(null, null), Arguments.of("someString", null), Arguments.of(null, mockConverter), Arguments.of(12345, mockConverter));
//     }

//     private static Stream<Arguments> robustnessProvider() {
//         return Stream.of(Arguments.of("Object whose toString throws", new ThrowingToStringObject(), null), Arguments.of("Non‑null Converter that would throw if invoked", Integer.valueOf(42), mockConverter), Arguments.of("Large collection (nCopies) – method must not iterate", Collections.nCopies(1000, "element"), null), Arguments.of("Primitive int array with a dummy converter", new int[] { 1, 2, 3, 4, 5 }, mockConverter), Arguments.of("Optional.empty() as source", Optional.empty(), null));
//     }

//     @Test
//     @DisplayName("toNull returns null when source is null")
//     void toNullReturnsNullWhenSourceIsNull() {
//         // GIVEN
//         Object source = null;
//         // WHEN
//         Object result = VoidConversions.toNull(source, mockConverter);
//         // THEN
//         assertNull(result, "VoidConversions.toNull should return null when the source argument is null");
//     }

//     @Test
//     @DisplayName("toNull returns null when source is a non‑null object")
//     void toNullReturnsNullWhenSourceIsNonNull() {
//         // GIVEN
//         Object source = new Object();
//         // WHEN
//         Object result = VoidConversions.toNull(source, mockConverter);
//         // THEN
//         assertNull(result, "VoidConversions.toNull should always return null, even for non‑null source values");
//     }

//     @Test
//     @DisplayName("toNull does not interact with the Converter")
//     void toNullDoesNotInteractWithConverter() {
//         // GIVEN
//         Object source = "any value";
//         // WHEN
//         VoidConversions.toNull(source, mockConverter);
//         // THEN
//         verifyNoInteractions(mockConverter);
//     }

    /* -------------------------------------------------------------
     Parameterised tests – basic null handling
    -------------------------------------------------------------
     */
//     @ParameterizedTest(name = "{index}: from={0}, converter={1}")
//     @MethodSource("basicNullHandlingProvider")
//     @DisplayName("VoidConversions.toNull - basic null handling")
//     void toNullBasicNullHandling(Object from, Converter converter) {
//         // WHEN
//         Object result = VoidConversions.toNull(from, converter);
//         // THEN
//         assertNull(result, "toNull should always return null");
//         // If the supplied converter is the mock, verify that it was not used.
//         if (converter == mockConverter) {
//             verifyNoInteractions(mockConverter);
//         }
//     }

    /* -------------------------------------------------------------
     Parameterised tests – robustness with exceptional inputs
    -------------------------------------------------------------
     */
//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("robustnessProvider")
//     @DisplayName("VoidConversions.toNull - robustness with exceptional inputs")
//     void toNullRobustness(String description, Object from, Converter converter) {
//         // WHEN
//         Object result = VoidConversions.toNull(from, converter);
//         // THEN
//         assertNull(result, "toNull must return null even for: " + description);
//         // Verify that the mockConverter (if used) was never interacted with.
//         if (converter == mockConverter) {
//             verifyNoInteractions(mockConverter);
//         }
//     }
}