package test.common.sys;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.Month;
import java.util.GregorianCalendar;
import java.util.TimeZone;
import org.xdef.XDConstants;
import org.xdef.component.XComponentUtil;
import org.xdef.sys.SDatetime;
import static org.xdef.sys.STester.runTest;
import test.XDTester;

/**
 * @author trojan
 */
public class TestLocalDatetimeUtils extends XDTester {
    public TestLocalDatetimeUtils() {super();}

    /** Run test and display error information. */
    @Override
    public void test() {
       System.setProperty(XDConstants.XDPROPERTY_DEFAULTZONE, "CET");
        try {
            LocalDate ld;
            LocalTime lt;
            LocalDateTime ldt;
            TimeZone zone;
            SDatetime sdt;
            ld = LocalDate.of(2026, Month.DECEMBER, 7);
            lt = LocalTime.of(17, 50, 31, 325000000);
            // Example LocalDateTime
            ldt = LocalDateTime.of(ld, lt);
            zone = null; // Example Zonedefault ("CET" from XDPROPERTY_DEFAULTZONE)
            sdt = XComponentUtil.datetimeFromLocal(ldt, zone);
            assertEq("2026-12-07T17:50:31.325+01:00", sdt.toISO8601());
            assertEq("2026-11-07T05:50:31.000000325", XComponentUtil.localFromDatetime(sdt, zone).toString());
            zone = TimeZone.getTimeZone("UTC");
            assertEq("2026-11-07T04:50:31.000000325", XComponentUtil.localFromDatetime(sdt, zone).toString());
            sdt = XComponentUtil.datetimeFromLocal(ldt, zone);
            assertEq("2026-12-07T17:50:31.325Z", sdt.toISO8601());
            assertEq("2026-11-07T05:50:31.000000325", XComponentUtil.localFromDatetime(sdt, zone).toString());

            zone = TimeZone.getTimeZone("UTC");
            ldt = ((GregorianCalendar) sdt.getCalendar()).toZonedDateTime().toLocalDateTime();
            assertEq("2026-12-07T17:50:31.325", ldt.toString());
        } catch (Exception ex) {fail(ex);}
        System.getProperties().remove(XDConstants.XDPROPERTY_DEFAULTZONE);
    }

    /** Run test
     * @param args the command line arguments
     */
    public static void main(String... args) {
        XDTester.setFulltestMode(true);
        if (runTest(args) > 0) {
            System.exit(1);
        }
    }
}
