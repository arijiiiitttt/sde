package com.sd.lld.cases;

import com.sd.common.T;
import java.util.*;

/** LLD: Hotel reservation. Core algorithm: half-open interval overlap [checkIn, checkOut) per room using a TreeMap. */
public class HotelBooking {
    enum RoomType { STANDARD, DELUXE }
    static class Room { final int no; final RoomType type; final TreeMap<Integer, Integer> bookings = new TreeMap<>(); Room(int no, RoomType t) { this.no = no; type = t; }
        boolean free(int in, int out) { var lo = bookings.floorEntry(in); var hi = bookings.ceilingEntry(in);
            return (lo == null || lo.getValue() <= in) && (hi == null || hi.getKey() >= out); } }
    record Booking(String id, int room, int in, int out) {}
    private final List<Room> rooms = new ArrayList<>(); private final Map<String, Booking> all = new HashMap<>(); private int seq;
    void addRoom(int no, RoomType t) { rooms.add(new Room(no, t)); }
    synchronized Optional<Booking> book(RoomType t, int in, int out) {
        if (in >= out) throw new IllegalArgumentException("bad dates");
        for (Room r : rooms) if (r.type == t && r.free(in, out)) { r.bookings.put(in, out); Booking b = new Booking("B" + (++seq), r.no, in, out); all.put(b.id(), b); return Optional.of(b); }
        return Optional.empty();
    }
    synchronized void cancel(String id) { Booking b = all.remove(id); rooms.stream().filter(r -> r.no == b.room()).findFirst().orElseThrow().bookings.remove(b.in()); }
    public static void main(String[] args) {
        HotelBooking h = new HotelBooking(); h.addRoom(101, RoomType.STANDARD); h.addRoom(102, RoomType.STANDARD);
        var a = h.book(RoomType.STANDARD, 1, 5).get(); var b = h.book(RoomType.STANDARD, 3, 7).get(); T.check(a.room() != b.room(), "overlap -> other room");
        T.check(h.book(RoomType.STANDARD, 4, 6).isEmpty(), "both rooms busy"); T.check(h.book(RoomType.STANDARD, 5, 8).isPresent(), "checkout day reusable (half-open)");
        h.cancel(a.id()); T.check(h.book(RoomType.STANDARD, 1, 3).isPresent(), "cancel frees room");
    }
}
