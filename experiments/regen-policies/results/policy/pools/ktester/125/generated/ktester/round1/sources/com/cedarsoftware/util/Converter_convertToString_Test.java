import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.*;
import java.util.*;
import java.util.concurrent.atomic.*;
import java.nio.*;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import java.io.File;

@ExtendWith(MockitoExtension.class)
class Converter_convertToString_Test {

    /* ----------------------------------------------------------------------
     * Helper classes used in some tests
     * ---------------------------------------------------------------------- */
    class UnsupportedConversion {
    }

    class ThrowingToString {

        @Override
        public String toString() {
            throw new RuntimeException("boom");
        }
    }
}
