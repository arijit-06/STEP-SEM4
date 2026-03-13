import java.util.*;

/**
 * ============================================================
 * MAIN CLASS - SmartParkingLotApp
 * ============================================================
 *
 * Description:
 * This program simulates a Smart Parking Lot Management System
 * that assigns parking spots using hash-based indexing with
 * open addressing and linear probing.
 *
 * Vehicles are assigned parking spots based on the hash of
 * their license plate number. If the preferred spot is occupied,
 * the system uses linear probing to locate the next available
 * slot.
 *
 * Core Features Implemented:
 * - Hash-based parking spot assignment
 * - Collision handling using Linear Probing
 * - Entry and exit time tracking for billing
 * - Parking fee calculation based on duration
 * - Parking statistics generation
 * - Load factor monitoring for occupancy
 *
 * Architecture Concepts:
 * - Array-based hash table
 * - Open Addressing
 * - Linear probing collision resolution
 * - Custom hash function for license plates
 *
 * Spot Status Types:
 * - EMPTY     : Spot never used
 * - OCCUPIED  : Vehicle currently parked
 * - DELETED   : Vehicle exited but spot reusable
 *
 * Example Operations:
 * parkVehicle("ABC-1234")
 * → Assigned spot #127 (0 probes)
 *
 * parkVehicle("ABC-1235")
 * → Spot #127 occupied → Assigned spot #128 (1 probe)
 *
 * exitVehicle("ABC-1234")
 * → Spot #127 freed, Duration: 2h 15m, Fee: $12.50
 *
 * getStatistics()
 * → Occupancy: 78%, Avg Probes: 1.3, Peak Hour: 2-3 PM
 *
 * @author Oreoz
 */

class ParkingSpot {

    String licensePlate;
    long entryTime;
    Status status;

    enum Status {
        EMPTY,
        OCCUPIED,
        DELETED
    }

    ParkingSpot() {
        status = Status.EMPTY;
    }
}

class ParkingLot {

    private ParkingSpot[] table;
    private int capacity;
    private int occupied;
    private int totalProbes;

    private Map<Integer, Integer> hourlyTraffic;

    public ParkingLot(int size) {

        capacity = size;
        table = new ParkingSpot[size];

        for (int i = 0; i < size; i++) {
            table[i] = new ParkingSpot();
        }

        hourlyTraffic = new HashMap<>();
    }

    private int hash(String plate) {

        int hash = 0;

        for (char c : plate.toCharArray()) {
            hash = (hash * 31 + c) % capacity;
        }

        return hash;
    }

    public void parkVehicle(String plate) {

        int index = hash(plate);
        int probes = 0;

        while (table[index].status == ParkingSpot.Status.OCCUPIED) {

            index = (index + 1) % capacity;
            probes++;
        }

        table[index].licensePlate = plate;
        table[index].entryTime = System.currentTimeMillis();
        table[index].status = ParkingSpot.Status.OCCUPIED;

        occupied++;
        totalProbes += probes;

        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        hourlyTraffic.put(hour, hourlyTraffic.getOrDefault(hour, 0) + 1);

        System.out.println(
                "parkVehicle(\"" + plate + "\") → Assigned spot #" +
                index + " (" + probes + " probes)"
        );
    }

    public void exitVehicle(String plate) {

        int index = hash(plate);
        int probes = 0;

        while (table[index].status != ParkingSpot.Status.EMPTY) {

            if (table[index].status == ParkingSpot.Status.OCCUPIED &&
                table[index].licensePlate.equals(plate)) {

                long exitTime = System.currentTimeMillis();
                long durationMs = exitTime - table[index].entryTime;

                double hours = durationMs / (1000.0 * 60 * 60);

                double fee = hours * 5.0; // $5 per hour

                table[index].status = ParkingSpot.Status.DELETED;

                occupied--;

                System.out.println(
                        "exitVehicle(\"" + plate + "\") → Spot #" + index +
                        " freed, Duration: " +
                        String.format("%.2f", hours) +
                        "h, Fee: $" + String.format("%.2f", fee)
                );

                return;
            }

            index = (index + 1) % capacity;
            probes++;
        }

        System.out.println("Vehicle not found.");
    }

    public void getStatistics() {

        double occupancy = (occupied * 100.0) / capacity;

        double avgProbes = occupied == 0 ? 0 : (double) totalProbes / occupied;

        int peakHour = -1;
        int max = 0;

        for (Map.Entry<Integer, Integer> e : hourlyTraffic.entrySet()) {

            if (e.getValue() > max) {
                max = e.getValue();
                peakHour = e.getKey();
            }
        }

        System.out.println("Parking Statistics:");
        System.out.println("Occupancy: " + String.format("%.2f", occupancy) + "%");
        System.out.println("Average Probes: " + String.format("%.2f", avgProbes));

        if (peakHour != -1) {
            System.out.println("Peak Hour: " + peakHour + "-" + (peakHour + 1) + " PM");
        }
    }
}

public class SmartParkingLotApp {

    public static void main(String[] args) {

        ParkingLot lot = new ParkingLot(500);

        lot.parkVehicle("ABC-1234");
        lot.parkVehicle("ABC-1235");
        lot.parkVehicle("XYZ-9999");

        try { Thread.sleep(2000); } catch(Exception e) {}

        lot.exitVehicle("ABC-1234");

        lot.getStatistics();
    }
}