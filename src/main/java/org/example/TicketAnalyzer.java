package org.example;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.entity.Ticket;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import org.example.util.Calculate;

public class TicketAnalyzer{

    public static void main(String[] args) {
        if (args.length != 1) {
            System.err.println("Укажите: java TicketAnalyzer <путь_к_файлу_tickets.json>");
            System.exit(1);
        }
        String filePath = args[0];
        try {
            TicketAnalyzer analyzer = new TicketAnalyzer();
            List<Ticket> tickets = analyzer.readTickets(filePath);

            List<Ticket> vvoToTlvTickets = tickets.stream()
                    .filter(ticket -> "VVO".equals(ticket.getOrigin()) && "TLV".equals(ticket.getDestination()))
                    .toList();

            analyzer.printMinFlightTimeByCarrier(vvoToTlvTickets);

            System.out.println();

            analyzer.printPriceDifference(vvoToTlvTickets);

        } catch (IOException e) {
            System.err.println("Ошибка: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }

    }

    public List<Ticket> readTickets(String filePath) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        JsonNode root = mapper.readTree(new File(filePath));
        JsonNode ticketsArray = root.get("tickets");

        List<Ticket> tickets = new ArrayList<>();

        for (JsonNode ticketNode : ticketsArray) {
            Ticket ticket = new Ticket();
            ticket.setOrigin(ticketNode.get("origin").asText());
            ticket.setOriginName(ticketNode.get("origin_name").asText());
            ticket.setDestination(ticketNode.get("destination").asText());
            ticket.setDestinationName(ticketNode.get("destination_name").asText());
            ticket.setDepartureDate(ticketNode.get("departure_date").asText());
            ticket.setDepartureTime(ticketNode.get("departure_time").asText());
            ticket.setArrivalDate(ticketNode.get("arrival_date").asText());
            ticket.setArrivalTime(ticketNode.get("arrival_time").asText());
            ticket.setCarrier(ticketNode.get("carrier").asText());
            ticket.setStops(ticketNode.get("stops").asInt());
            ticket.setPrice(ticketNode.get("price").asInt());

            tickets.add(ticket);
        }
        return tickets;
    }

    public void printMinFlightTimeByCarrier(List<Ticket> tickets){
        System.out.println("Минимальное время полета между Владивостоком и Тель-Авивом по авиаперевозчикам:");
        var ticketsByCarrier = tickets.stream()
                .collect(Collectors.groupingBy(Ticket::getCarrier));

        for (var entry : ticketsByCarrier.entrySet()) {
            String carrier = entry.getKey();
            var carrierTickets = entry.getValue();

            long minFlightTime = carrierTickets.stream()
                    .mapToLong(Calculate::calculateFlightDurationMinutes)
                    .min()
                    .orElse(0);

            System.out.println(carrier + " : " + minFlightTime + " min");
        }
    }

    public void printPriceDifference(List<Ticket> tickets){
        System.out.println("Анализ цен на билеты Владивосток - Тель-Авив:");
        var prices = tickets.stream()
                .map(Ticket::getPrice)
                .sorted()
                .toList();

        double average = Calculate.calculateAverage(prices);
        double median = Calculate.calculateMedian(prices);
        double difference = average - median;

        System.out.println("Разница цены (средняя - медиана): " + difference);

    }




}