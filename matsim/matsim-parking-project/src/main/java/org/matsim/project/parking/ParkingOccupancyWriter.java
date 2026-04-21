package org.matsim.project.parking;

import org.matsim.core.controler.events.IterationEndsEvent;
import org.matsim.core.controler.listener.IterationEndsListener;
import org.matsim.core.utils.io.IOUtils;

import java.io.BufferedWriter;
import java.io.IOException;
import java.util.Map;

public class ParkingOccupancyWriter implements IterationEndsListener {
    private final ParkingManager parkingManager;

    public ParkingOccupancyWriter(ParkingManager parkingManager) {
        this.parkingManager = parkingManager;
    }

    @Override
    public void notifyIterationEnds(IterationEndsEvent event) {
        int iteration = event.getIteration();

        String filename = event.getServices().getControlerIO().getIterationFilename(iteration, "parking_occupancy.csv");

        try (BufferedWriter writer = IOUtils.getBufferedWriter(filename)) {

            // 1. Zápis hlavičky CSV
            writer.write("time,occupancy\n");

            // 2. Zápis samotných dat z TreeMapy
            for (Map.Entry<Double, Integer> entry : parkingManager.getOccupancyOverTime().entrySet()) {
                writer.write(entry.getKey() + "," + entry.getValue() + "\n");
            }

        } catch (IOException e) {
            throw new RuntimeException("Chyba při zápisu obsazenosti parkoviště do souboru!", e);
        }

        parkingManager.reset(iteration);
    }
}
