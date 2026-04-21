package org.matsim.project.parking;

import org.matsim.api.core.v01.Scenario;
import org.matsim.api.core.v01.population.Person;
import org.matsim.api.core.v01.population.Population;
import org.matsim.core.config.Config;
import org.matsim.core.config.ConfigUtils;
import org.matsim.core.controler.AbstractModule;
import org.matsim.core.controler.Controler;
import org.matsim.core.controler.events.IterationEndsEvent;
import org.matsim.core.controler.listener.IterationEndsListener;
import org.matsim.core.population.io.PopulationWriter;
import org.matsim.core.scenario.ScenarioUtils;
import org.matsim.core.scoring.ScoringFunction;
import org.matsim.core.scoring.ScoringFunctionFactory;
import org.matsim.core.config.groups.QSimConfigGroup;

public class RunParkingGame {
    public static void main(String[] args) {
        Config config = ConfigUtils.loadConfig("scenarios/parking/config.xml");
        config.qsim().setStartTime(28800.0);
        config.qsim().setSimStarttimeInterpretation(QSimConfigGroup.StarttimeInterpretation.onlyUseStarttime);

        Scenario scenario = ScenarioUtils.loadScenario(config);
        Controler controler = new Controler(scenario);

        ParkingManager parkingManager = new ParkingManager();

        // Nastavení počtu iterací
        int iteration_count = 180;

        // Registrace sledování událostí
        controler.addOverridingModule(new AbstractModule() {
            @Override
            public void install() {
                // Registrujeme ParkingManager jako EventHandler
                addEventHandlerBinding().toInstance(parkingManager);

                addControlerListenerBinding().toInstance(new ParkingOccupancyWriter(parkingManager));

                // Registrujeme Factory, která pro každého agenta vytvoří tvou ParkingScoringFunction
                bindScoringFunctionFactory().toInstance(new ScoringFunctionFactory() {
                    @Override
                    public ScoringFunction createNewScoringFunction(Person person) {
                        return new ParkingScoringFunction(parkingManager, person);
                    }
                });

                // 1. Rozhodování v průběhu dne (Within-Day)
                addMobsimListenerBinding().toInstance(new InformedWithinDayController(parkingManager, scenario));

                // Registrace mutátoru strategií
                addControlerListenerBinding().toInstance(new ParkingStrategyMutator());
            }
        });

        controler.addControlerListener(new IterationEndsListener() {
            @Override
            public void notifyIterationEnds(IterationEndsEvent event) { // <--- Tady musí být 's' na konci
                Population population = event.getServices().getScenario().getPopulation();
                int iterace = event.getIteration();

                // Získání správné cesty k souboru
                String fileName = event.getServices().getControlerIO().getIterationFilename(iterace, "plans.xml.gz");

                // Vlastní zápis
                PopulationWriter pw = new PopulationWriter(population);
                pw.write(fileName);

            }
        });

        config.controller().setLastIteration(iteration_count);

        controler.run();
    }
}
