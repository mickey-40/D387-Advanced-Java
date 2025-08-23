package edu.wgu.d387_sample_code;

import org.springframework.context.MessageSource;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class InfoController {

    private final MessageSource messageSource;

    public InfoController(MessageSource messageSource) {
        this.messageSource = messageSource;
    }

    // B1b: return welcome in EN and FR
    @GetMapping("/welcome")
    public Map<String, String> welcome() {
        Map<String, String> out = new LinkedHashMap<>();
        out.put("en", messageSource.getMessage("welcome.message", null, Locale.ENGLISH));
        out.put("fr", messageSource.getMessage("welcome.message", null, Locale.FRENCH));
        return out;
    }

    // B3a: reusable time zone conversion method
    public static ZonedDateTime convert(ZonedDateTime when, ZoneId targetZone) {
        return when.withZoneSameInstant(targetZone);
    }

    // B3b: show presentation time across zones.
    // Uses "America/Denver" as the hotel’s zone; tweak if your hotel zone is different.
    @GetMapping("/presentation-times")
    public Map<String, String> presentationTimes(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime localDateTime
    ) {
        ZoneId hotelZone = ZoneId.of("America/Denver"); // Hotel time zone (Mountain Time)

        // If no date/time is provided, pick tonight at 7:00 PM hotel time.
        ZonedDateTime base = ZonedDateTime.of(
                (localDateTime != null ? localDateTime.toLocalDate() : LocalDate.now()),
                (localDateTime != null ? localDateTime.toLocalTime() : LocalTime.of(19, 0)),
                hotelZone
        );

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("EEE, MMM d yyyy h:mm a z");

        Map<String, String> out = new LinkedHashMap<>();
        out.put("Hotel (MT)", base.format(fmt));
        out.put("New York (ET)", convert(base, ZoneId.of("America/New_York")).format(fmt));
        out.put("Paris (CET/CEST)", convert(base, ZoneId.of("Europe/Paris")).format(fmt));
        out.put("UTC", convert(base, ZoneId.of("UTC")).format(fmt));
        return out;
    }
}

