package org.example;

import java.io.*;
import java.util.*;

class Hotel implements Comparable<Hotel> {
    private String city;
    private String name;
    private int stars;

    public Hotel(String city, String name, int stars) {
        this.city = city;
        this.name = name;
        this.stars = stars;
    }

    public String getCity() { return city; }
    public String getName() { return name; }
    public int getStars() { return stars; }

    @Override
    public String toString() {
        return String.format("Город: %-15s Отель: %-20s Звёзды: %d", city, name, stars);
    }

    @Override
    public int compareTo(Hotel other) {
        int cityCompare = this.city.compareTo(other.city);
        if (cityCompare != 0) {
            return cityCompare;
        }
        return Integer.compare(other.stars, this.stars);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Hotel hotel = (Hotel) obj;
        return stars == hotel.stars &&
                Objects.equals(city, hotel.city) &&
                Objects.equals(name, hotel.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(city, name, stars);
    }
}

public class HotelManager {
    private List<Hotel> hotels;

    public HotelManager() {
        hotels = new ArrayList<>();
    }

    public void readFromFile(String filename) {
        try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {
            String line;
            String currentCity = null;

            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;

                if (!line.matches(".*\\d.*")) {
                    currentCity = line;
                } else {
                    String[] parts = line.split("\\s+");
                    if (parts.length >= 2 && currentCity != null) {
                        StringBuilder hotelName = new StringBuilder();
                        for (int i = 0; i < parts.length - 1; i++) {
                            if (i > 0) hotelName.append(" ");
                            hotelName.append(parts[i]);
                        }
                        int stars = Integer.parseInt(parts[parts.length - 1]);
                        hotels.add(new Hotel(currentCity, hotelName.toString(), stars));
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Ошибка чтения файла: " + e.getMessage());
        } catch (NumberFormatException e) {
            System.err.println("Ошибка формата данных: " + e.getMessage());
        }
    }

    public void displaySortedByCityAndStars() {
        System.out.println("1. Отели, отсортированные по городам и звёздности:");
        System.out.println("=" + "=".repeat(60));

        List<Hotel> sortedHotels = new ArrayList<>(hotels);
        Collections.sort(sortedHotels);

        Map<String, List<Hotel>> hotelsByCity = new TreeMap<>();
        for (Hotel hotel : sortedHotels) {
            hotelsByCity.computeIfAbsent(hotel.getCity(), k -> new ArrayList<>()).add(hotel);
        }

        for (Map.Entry<String, List<Hotel>> entry : hotelsByCity.entrySet()) {
            System.out.println("\nГород: " + entry.getKey());
            for (Hotel hotel : entry.getValue()) {
                System.out.println("  " + hotel);
            }
        }
        System.out.println();
    }

    public void findHotelsByCity(String cityName) {
        System.out.println("2. Отели в городе '" + cityName + "':");
        System.out.println("-".repeat(50));

        List<Hotel> cityHotels = hotels.stream()
                .filter(hotel -> hotel.getCity().equalsIgnoreCase(cityName))
                .sorted((h1, h2) -> Integer.compare(h2.getStars(), h1.getStars()))
                .toList();

        if (cityHotels.isEmpty()) {
            System.out.println("Отелей в городе '" + cityName + "' не найдено.");
        } else {
            cityHotels.forEach(System.out::println);
        }
        System.out.println();
    }

    public void findCitiesByHotelName(String hotelName) {
        System.out.println("3. Города с отелем '" + hotelName + "':");
        System.out.println("-".repeat(50));

        Set<String> cities = new TreeSet<>();
        for (Hotel hotel : hotels) {
            if (hotel.getName().equalsIgnoreCase(hotelName)) {
                cities.add(hotel.getCity());
            }
        }

        if (cities.isEmpty()) {
            System.out.println("Отель с названием '" + hotelName + "' не найден.");
        } else {
            cities.forEach(System.out::println);
        }
        System.out.println();
    }

    public static void main(String[] args) {
        HotelManager manager = new HotelManager();

        manager.readFromFile("hotel.txt");

        manager.displaySortedByCityAndStars();

        manager.findHotelsByCity("Москва");
        manager.findHotelsByCity("Санкт-Петербург");

        manager.findCitiesByHotelName("Ритц Карлтон");
        manager.findCitiesByHotelName("Хилтон Гарден Инн");
    }
}