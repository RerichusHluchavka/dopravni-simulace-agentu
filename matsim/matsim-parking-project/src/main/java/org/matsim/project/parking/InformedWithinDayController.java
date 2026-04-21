package org.matsim.project.parking;

import org.matsim.api.core.v01.Scenario;
import org.matsim.api.core.v01.events.ActivityEndEvent;
import org.matsim.api.core.v01.events.PersonDepartureEvent;
import org.matsim.api.core.v01.population.*;
import org.matsim.core.api.experimental.events.EventsManager;
import org.matsim.core.mobsim.framework.MobsimAgent;
import org.matsim.core.mobsim.framework.events.MobsimAfterSimStepEvent;
import org.matsim.core.mobsim.framework.events.MobsimBeforeSimStepEvent; // Změna importu
import org.matsim.core.mobsim.framework.listeners.MobsimAfterSimStepListener;
import org.matsim.core.mobsim.framework.listeners.MobsimBeforeSimStepListener; // Změna importu
import org.matsim.core.mobsim.qsim.QSim;
import org.matsim.core.mobsim.qsim.agents.WithinDayAgentUtils;
import org.matsim.withinday.replanning.replanners.interfaces.WithinDayDuringActivityReplanner;
import org.matsim.withinday.utils.EditPlans;
import org.matsim.withinday.replanning.replanners.interfaces.WithinDayDuringActivityReplanner;

import java.util.List;

public class InformedWithinDayController implements MobsimBeforeSimStepListener {
    private final ParkingManager parkingManager;
    private final Scenario scenario;

    public InformedWithinDayController(ParkingManager parkingManager, Scenario scenario) {
        this.parkingManager = parkingManager;
        this.scenario = scenario;
    }

    @Override
    public void notifyMobsimBeforeSimStep(MobsimBeforeSimStepEvent event) {
        double now = event.getSimulationTime();
        QSim qSim = (QSim) event.getQueueSimulation();
        EventsManager eventsManager = qSim.getEventsManager();

        for (MobsimAgent agent : qSim.getAgents().values()) {

            Person person = scenario.getPopulation().getPersons().get(agent.getId());
            if (person == null) continue;

            if (!"true".equals(person.getAttributes().getAttribute("isInformed"))) continue;

            if (agent.getState() != MobsimAgent.State.ACTIVITY) continue;

            Plan plan = WithinDayAgentUtils.getModifiablePlan(agent);
            WithinDayAgentUtils.resetCaches(agent);

            PlanElement pe = WithinDayAgentUtils.getCurrentPlanElement(agent);
            if (!(pe instanceof Activity currentActivity)) continue;

            if (!"home".equals(currentActivity.getType())) continue;

            int currentFree = parkingManager.getCurrentFreeSpaces();
            int minRequired = (int) person.getAttributes().getAttribute("minAvailableSpaces");
            double latestDep = (double) person.getAttributes().getAttribute("latestDepartureTime");

            //podmínka kdy má agent předčasně vyjet
            if (currentFree < minRequired || now > latestDep) {

                double endTime = currentActivity.getEndTime().seconds();

                if (now < endTime) {
                    List<PlanElement> elements = plan.getPlanElements();
                    PlanElement firstElement = elements.getFirst();
                    WithinDayAgentUtils.resetCaches(agent);

                    currentActivity.setEndTime(now);
                    WithinDayAgentUtils.resetCaches(agent);

                    WithinDayAgentUtils.rescheduleActivityEnd(agent, qSim);
                }
            }
        }


    }
}