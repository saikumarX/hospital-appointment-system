package com.hospital.appointment.service;

import java.util.List;

/** The fixed 30-minute slots a doctor can be booked for. */
public final class TimeSlots {

    public static final List<String> ALL = List.of(
            "09:00", "09:30", "10:00", "10:30", "11:00", "11:30",
            "14:00", "14:30", "15:00", "15:30", "16:00", "16:30");

    private TimeSlots() {
    }
}
