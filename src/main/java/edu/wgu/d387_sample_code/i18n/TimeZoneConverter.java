package edu.wgu.d387_sample_code.i18n;

import java.time.*;
import java.time.format.DateTimeFormatter;

public class TimeZoneConverter {

    public static void main(String[] args) {
        // Sample time for presentation in ET (3:00 PM)
        LocalTime presentationTime = LocalTime.of(15, 0);
        convertAndDisplayTime(presentationTime);
    }

    public static void convertAndDisplayTime(LocalTime etTime) {
        // Define the ET time as a ZonedDateTime
        ZonedDateTime etZoned = ZonedDateTime.of(LocalDate.now(), etTime, ZoneId.of("America/New_York"));

        // Convert to MT and UTC
        ZonedDateTime mtZoned = etZoned.withZoneSameInstant(ZoneId.of("America/Denver"));
        ZonedDateTime utcZoned = etZoned.withZoneSameInstant(ZoneId.of("UTC"));

        // Format output
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("hh:mm a");

        System.out.println("The online presentation is at:");
        System.out.println("ET: " + etZoned.format(formatter));
        System.out.println("MT: " + mtZoned.format(formatter));
        System.out.println("UTC: " + utcZoned.format(formatter));
    }
}
