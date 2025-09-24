package com.ebt.ebt_backendd.infrastructure.util;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;

@Slf4j
@Component
public class TimeWindowValidator {

    private static final ZoneId TURKEY_ZONE = ZoneId.of("Europe/Istanbul");
    private static final LocalTime CAPACITY_REQUEST_START_TIME = LocalTime.of(8, 0);
    private static final LocalTime CAPACITY_REQUEST_END_TIME = LocalTime.of(17, 30);
    private static final LocalTime ALLOCATION_START_TIME = LocalTime.of(10, 0);
    private static final LocalTime ALLOCATION_END_TIME = LocalTime.of(12, 30);

  
    public boolean isWithinCapacityRequestWindow() {
        LocalDateTime now = LocalDateTime.now(TURKEY_ZONE);
        LocalTime currentTime = now.toLocalTime();
        
        boolean isWithinWindow = currentTime.isAfter(CAPACITY_REQUEST_START_TIME) && 
                                currentTime.isBefore(CAPACITY_REQUEST_END_TIME);

        if (!isWithinWindow) {
            log.warn("Capacity request attempt outside of allowed time window. Current time: {}", currentTime);
        }

        return isWithinWindow;
    }

    /**
     * Gets the current date-time in Turkey timezone
     */
    /**
     * Checks if the current time is within the allocation processing window (10:00-12:30)
     * @return true if within window, false otherwise
     */
    public boolean isWithinAllocationWindow() {
        LocalDateTime now = LocalDateTime.now(TURKEY_ZONE);
        LocalTime currentTime = now.toLocalTime();
        
        boolean isWithinWindow = currentTime.isAfter(ALLOCATION_START_TIME) && 
                                currentTime.isBefore(ALLOCATION_END_TIME);

        if (!isWithinWindow) {
            log.warn("Allocation process attempt outside of allowed time window. Current time: {}", currentTime);
        }

        return isWithinWindow;
    }

    public LocalDateTime getCurrentDateTime() {
        return LocalDateTime.now(TURKEY_ZONE);
    }
}
