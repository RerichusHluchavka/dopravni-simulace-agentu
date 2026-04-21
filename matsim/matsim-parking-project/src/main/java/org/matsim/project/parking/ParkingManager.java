package org.matsim.project.parking;

import org.matsim.api.core.v01.events.ActivityStartEvent;
import org.matsim.api.core.v01.events.handler.ActivityStartEventHandler;

import java.util.Map;
import java.util.TreeMap;

public class ParkingManager implements ActivityStartEventHandler {
    private final int capacity = 80;
    private final Map<Double, Integer> occupancyOverTime = new TreeMap<>();
    private int currentOccupancy = 0;


    @Override
    public void handleEvent(ActivityStartEvent event) {
        if (event.getActType().equals("parking")) {
            currentOccupancy++;
            occupancyOverTime.put(event.getTime(), currentOccupancy);
        }
    }

    public boolean isFullAt(double time) {
        return occupancyOverTime.getOrDefault(time, -1) > capacity;
    }

    public Map<Double, Integer> getOccupancyOverTime() {
        return occupancyOverTime;
    }

    @Override public void reset(int iteration) {
        currentOccupancy = 0;
        occupancyOverTime.clear();
    }
    public int getCurrentFreeSpaces(){
        return capacity - currentOccupancy;
    }

    public int getOccupancy() {
        return this.currentOccupancy;
    }
    public int getOccupancyAtTime(double time) {
        return occupancyOverTime.getOrDefault(time, -1);
    }
}
