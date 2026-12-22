package com.conduct.interview._1_bases.java_versions.java8._9_date_time;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.Month;
import java.time.Period;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;

public class DateTimeDemo {

    public static void main(String[] args) {
        LocalDate date = LocalDate.of(2026, Month.DECEMBER, 22);
        LocalDate next = date.plusDays(10);        // a NEW object, date is unchanged
        System.out.println(date + " -> " + next);  // 2026-12-22 -> 2027-01-01
        System.out.println(date.getDayOfWeek());   // TUESDAY
        System.out.println(date.isLeapYear());     // false
        System.out.println(date.with(TemporalAdjusters.next(DayOfWeek.FRIDAY))); // 2026-12-25
        System.out.println(date.with(TemporalAdjusters.lastDayOfMonth()));       // 2026-12-31

        LocalTime time = LocalTime.of(9, 30);
        System.out.println(time.plusHours(10));    // 19:30

        LocalDateTime meeting = LocalDateTime.of(date, time);
        ZonedDateTime kyiv = meeting.atZone(ZoneId.of("Europe/Kyiv"));
        ZonedDateTime newYork = kyiv.withZoneSameInstant(ZoneId.of("America/New_York"));
        System.out.println(kyiv);                  // 2026-12-22T09:30+02:00[Europe/Kyiv]
        System.out.println(newYork);               // 2026-12-22T02:30-05:00[America/New_York]
        Instant instant = kyiv.toInstant();
        System.out.println(instant);               // 2026-12-22T07:30:00Z (UTC)

        // Period (dates) vs Duration (time)
        LocalDate birthday = LocalDate.of(1990, 5, 15);
        Period age = Period.between(birthday, date);
        System.out.println("age: " + age.getYears() + " years " + age.getMonths() + " months"); // 36 years 7 months
        System.out.println("days: " + ChronoUnit.DAYS.between(birthday, date));
        Duration workDay = Duration.between(LocalTime.of(9, 0), LocalTime.of(17, 30));
        System.out.println("work day: " + workDay + " = " + workDay.toMinutes() + " min"); // PT8H30M = 510 min

        // formatting and parsing (DateTimeFormatter is thread-safe)
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
        System.out.println(meeting.format(fmt));                                  // 22.12.2026 09:30
        System.out.println(LocalDateTime.parse("01.01.2027 00:00", fmt));          // 2027-01-01T00:00
    }
}
