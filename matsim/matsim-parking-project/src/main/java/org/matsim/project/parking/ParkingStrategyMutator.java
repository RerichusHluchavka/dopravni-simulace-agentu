package org.matsim.project.parking;

import org.matsim.api.core.v01.population.Activity;
import org.matsim.api.core.v01.population.Person;
import org.matsim.api.core.v01.population.Plan;
import org.matsim.api.core.v01.population.PlanElement;
import org.matsim.core.controler.events.IterationEndsEvent;
import org.matsim.core.controler.listener.IterationEndsListener;
import org.matsim.core.utils.misc.OptionalTime;

import java.util.Random;

public class ParkingStrategyMutator implements IterationEndsListener {
    private final Random random = new Random();

    @Override
    public void notifyIterationEnds(IterationEndsEvent event) {
        double MIN_TIME = 28800.0; // 08:00:00
        double MAX_TIME = 36000.0; // 10:00:00

        for (Person person : event.getServices().getScenario().getPopulation().getPersons().values()) {
            Object informedAttr = person.getAttributes().getAttribute("isInformed");
            if (informedAttr != null && "true".equals(person.getAttributes().getAttribute("isInformed"))) {


                Plan selectedPlan = person.getSelectedPlan();
                if (selectedPlan == null || selectedPlan.getScore() == null) continue;

                double currentScore = selectedPlan.getScore();
                int currentMin = (int) person.getAttributes().getAttribute("minAvailableSpaces");
                double currentMax = (double) person.getAttributes().getAttribute("latestDepartureTime");

                Double lastScore = (Double) person.getAttributes().getAttribute("lastScore");

                //KONTROLA A AKTUALIZACE PAMĚTI
                Double bestScore = (Double) person.getAttributes().getAttribute("bestScore");
                Integer bestMinObj = (Integer) person.getAttributes().getAttribute("bestMinSpaces");
                Double bestDepObj = (Double) person.getAttributes().getAttribute("bestLatestDep");

                boolean usedBestParams = false;
                if (bestMinObj != null && bestDepObj != null) {
                    if (currentMin == bestMinObj && Math.abs(currentMax - bestDepObj) < 0.01) {
                        usedBestParams = true;
                    }
                }

                boolean twoNegativesInRow = (lastScore != null && lastScore < 0 && currentScore < 0);

                person.getAttributes().putAttribute("lastScore", currentScore);


                // Pokud agent ještě nemá záznam, nebo pokud aktuální skóre je lepší než historicky nejlepší
                //nebo pokud je dvakrát po sobě záporné nebo pokud byly využity best- atributy
                if (bestScore == null || currentScore > bestScore || twoNegativesInRow || usedBestParams) {
                    person.getAttributes().putAttribute("bestScore", currentScore);
                    person.getAttributes().putAttribute("bestMinSpaces", currentMin);
                    person.getAttributes().putAttribute("bestLatestDep", currentMax);

                    // Aktualizujeme proměnnou pro další logiku
                    bestScore = currentScore;
                }

                int bestMin = (int) person.getAttributes().getAttribute("bestMinSpaces");
                double bestDep = (double) person.getAttributes().getAttribute("bestLatestDep");

                int latestDepChange = 60 + random.nextInt(540);
                boolean isInNegativeScore = bestScore < 0;

                if (random.nextDouble() < 0.90 && !isInNegativeScore) {
                    person.getAttributes().putAttribute("minAvailableSpaces", bestMin);
                    person.getAttributes().putAttribute("latestDepartureTime", bestDep);
                }
                // 20% šance na mutaci - agent zkusí prozkoumat nové možnosti
                else {
                    // Mutujeme Z NEJLEPŠÍ ZNÁMÉ STRATEGIE
                    if (isInNegativeScore || random.nextBoolean()) {
                        // Opatrnější směr
                        person.getAttributes().putAttribute("minAvailableSpaces", Math.min(bestMin + (1 + random.nextInt(5)), 100));
                        person.getAttributes().putAttribute("latestDepartureTime", Math.max(MIN_TIME, bestDep - latestDepChange));
                    } else {
                        // Riskantnější směr
                        person.getAttributes().putAttribute("minAvailableSpaces", Math.max(bestMin - (1 + random.nextInt(5)), 0));
                        person.getAttributes().putAttribute("latestDepartureTime", Math.min(MAX_TIME, bestDep + latestDepChange));
                    }
                }

            }
        }
    }
}
