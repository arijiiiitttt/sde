package com.sd.lld.cases;

import com.sd.common.T;
import java.util.*;

/** LLD: Meeting rooms. (1) min rooms needed = max overlap via sweep/heap, (2) booking with capacity + conflict check. */
public class MeetingRoomScheduler {
    static int minRooms(int[][] meetings) {
        Arrays.sort(meetings, Comparator.comparingInt(a -> a[0])); PriorityQueue<Integer> ends = new PriorityQueue<>();
        for (int[] m : meetings) { if (!ends.isEmpty() && ends.peek() <= m[0]) ends.poll(); ends.add(m[1]); } return ends.size();
    }
    record Room(String name, int capacity) {}
    private final List<Room> rooms = new ArrayList<>(); private final Map<String, List<int[]>> booked = new HashMap<>();
    void addRoom(Room r) { rooms.add(r); booked.put(r.name(), new ArrayList<>()); }
    Optional<String> book(int people, int start, int end) {                                    // best fit: smallest room that fits & is free
        return rooms.stream().filter(r -> r.capacity() >= people).sorted(Comparator.comparingInt(Room::capacity))
            .filter(r -> booked.get(r.name()).stream().noneMatch(b -> start < b[1] && b[0] < end)).findFirst().map(r -> { booked.get(r.name()).add(new int[]{start, end}); return r.name(); });
    }
    public static void main(String[] args) {
        T.eq(2, minRooms(new int[][]{{0, 30}, {5, 10}, {15, 20}}), "classic"); T.eq(1, minRooms(new int[][]{{7, 10}, {2, 4}}), "no overlap");
        MeetingRoomScheduler s = new MeetingRoomScheduler(); s.addRoom(new Room("small", 4)); s.addRoom(new Room("big", 10));
        T.eq("small", s.book(3, 9, 10).get(), "best fit"); T.eq("big", s.book(3, 9, 10).get(), "small busy -> big"); T.check(s.book(3, 9, 10).isEmpty(), "none free");
    }
}
