package org.matsim.project.parking;

import org.matsim.api.core.v01.events.Event;
import org.matsim.api.core.v01.population.Activity;
import org.matsim.api.core.v01.population.Leg;
import org.matsim.api.core.v01.population.Person;
import org.matsim.core.scoring.ScoringFunction;

public class ParkingScoringFunction implements ScoringFunction {

    //Funkce pro počítání bonusu za pozdější příjezd
    // Např. 0.01 bodu za každou sekundu po 8:00 (28800 s)
    public double calculateLateBonus(double arrivalTime){
        return (arrivalTime - 28800) * 0.01;
    }

    //Penalizace za příjezd ale když parkoviště je plné
     double parkingFullPenalty = -20.0;


    private final ParkingManager manager;
    private final Person person;
        private double score = 10.0;

    public ParkingScoringFunction(ParkingManager manager, Person person) {
        this.manager = manager;
        this.person = person;
    }

    @Override
    public void handleActivity(Activity activity) {
        // Zajímají nás pouze aktivity typu "parking"
        if (activity.getType().equals("parking")) {
            // Získáme čas příjezdu (start aktivity parking)
            double arrivalTime = activity.getStartTime().orElse(0);

            double lateArrivalBonus = calculateLateBonus(arrivalTime);

            if (manager.isFullAt(arrivalTime)) {
                this.score += parkingFullPenalty;
                this.score -= lateArrivalBonus;
            } else {
                this.score += lateArrivalBonus;
            }
        }
    }

    @Override
    public void addScore(double amount) {
        this.score += amount;
    }

    @Override
    public double getScore() {
        return this.score;
    }

    @Override
    public void handleLeg(Leg leg) {

    }

    @Override
    public void agentStuck(double v) {

    }

    @Override
    public void addMoney(double v) {

    }


    @Override
    public void finish() {
        // Na konci dne odečteme poplatek, pokud je agent informovaný
        String isInformed = (String) person.getAttributes().getAttribute("isInformed");

        if ("true".equals(isInformed)) {
            // Fixní cena za informaci (např. ekvivalent 5 bodů)
            this.score -= 0.0;
        }
    }

    @Override
    public void handleEvent(Event event) {

    }

}
