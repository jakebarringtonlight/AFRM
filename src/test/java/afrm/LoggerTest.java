
package afrm;

import afrm.ui.Logger;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LoggerTest {

    @Test
    void timeFormatReturnsZeroForZeroHours() {
        assertEquals("00:00", Logger.timeFormat(0.0));
    }

    @Test
    void timeFormatFormatsHoursAndMinutes() {
        assertEquals("01:30", Logger.timeFormat(1.5));
        assertEquals("04:03", Logger.timeFormat(4.0555));
    }

    @Test
    void timeFormatTruncatesMinutesRatherThanRounding() {
        // 0.999 h is 59.94 minutes, displayed as 59.
        assertEquals("00:59", Logger.timeFormat(0.999));
    }

    @Test
    void logInfoAddsTimestampAndLevel() {
        Logger logger = new Logger();
        assertEquals("Elapsed Time: 01:30. INFO: hello", logger.logInfo("hello", 1.5));
    }

    @Test
    void logWarningAddsTimestampAndLevel() {
        Logger logger = new Logger();
        assertEquals("Elapsed Time: 00:00. WARNING: careful", logger.logWarning("careful", 0.0));
    }

    @Test
    void logCriticalAddsTimestampAndLevel() {
        Logger logger = new Logger();
        assertEquals("Elapsed Time: 02:00. CRITICAL: now", logger.logCritical("now", 2.0));
    }
}