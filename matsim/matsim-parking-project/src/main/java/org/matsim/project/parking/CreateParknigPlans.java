package org.matsim.project.parking;

import org.matsim.api.core.v01.Id;
import org.matsim.api.core.v01.Scenario;
import org.matsim.api.core.v01.population.*;
import org.matsim.core.config.ConfigUtils;
import org.matsim.core.scenario.ScenarioUtils;

import java.util.Random;

//Vytvoří plány agentů pod
public class CreateParknigPlans {
    public static void main(String[] args) {
        Scenario scenario = ScenarioUtils.createScenario(ConfigUtils.createConfig());
        Population population = scenario.getPopulation();
        PopulationFactory factory = population.getFactory();
        Random random = new Random();

        int plan_count = 100;
        int informed_count = 30;
        String output_path = "scenarios/parking/plans-test.xml";

        for (int i = 1; i <= plan_count; i++) {
            Person person = factory.createPerson(Id.createPersonId("agent_" + i));
            Plan plan = factory.createPlan();

            Activity home = factory.createActivityFromLinkId("home", Id.createLinkId("1-2"));


            double departureTime = 28800 + (random.nextDouble() * 7200);
            home.setEndTime(departureTime);
            plan.addActivity(home);

            Leg leg = factory.createLeg("car");
            plan.addLeg(leg);

            Activity parking = factory.createActivityFromLinkId("parking", Id.createLinkId("3-4"));
            plan.addActivity(parking);

            person.addPlan(plan);
            population.addPerson(person);


            if (i <= informed_count) {
                person.getAttributes().putAttribute("isInformed", "true");
                person.getAttributes().putAttribute("subpopulation", "informed");
                int freeAvailable = random.nextInt(10, 30);
                person.getAttributes().putAttribute("minAvailableSpaces", freeAvailable);
                person.getAttributes().putAttribute("latestDepartureTime", departureTime);
                home.setEndTime(36000.0);
            } else {
                person.getAttributes().putAttribute("isInformed", "false");
                person.getAttributes().putAttribute("subpopulation", "uninformed");
            }

        }

        // Zápis do souboru
        new PopulationWriter(population).write(output_path);
        System.out.println("Soubor plans.xml byl úspěšně vygenerován.");
    }
}
