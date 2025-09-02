package org.example.util;

import org.example.entity.Ticket;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;

public class Calculate {

    private static final DateTimeFormatter dateFormat = DateTimeFormatter.ofPattern("dd.MM.yy");
    private static final DateTimeFormatter timeFormat = DateTimeFormatter.ofPattern("H:mm");

    public static long calculateFlightDurationMinutes(Ticket ticket) {
        try {
            var departure = LocalDateTime.of(
                    java.time.LocalDate.parse(ticket.getDepartureDate(), dateFormat),
                    java.time.LocalTime.parse(ticket.getDepartureTime(), timeFormat)
            );

            var arrival = LocalDateTime.of(
                    java.time.LocalDate.parse(ticket.getArrivalDate(), dateFormat),
                    java.time.LocalTime.parse(ticket.getArrivalTime(), timeFormat)
            );

            return ChronoUnit.MINUTES.between(departure, arrival);
        } catch (Exception e) {
            System.err.println("Ошибка при расчете времени полета для билета: " + e.getMessage());
            return 0;
        }
    }

    public static double calculateMedian(List<Integer> sortedPrices) {
        int size = sortedPrices.size();
        if (size == 0) return 0.0;

        if (size % 2 == 1) {
            return sortedPrices.get(size / 2);
        } else {
            return (sortedPrices.get(size / 2 - 1) + sortedPrices.get(size / 2)) / 2.0;
        }
    }

    public static double calculateAverage(List<Integer> prices) {
        return prices.stream()
                .mapToInt(Integer::intValue)
                .average()
                .orElse(0.0);
    }
}
