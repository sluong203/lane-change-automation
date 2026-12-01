public class ScenarioResult {
    private int scenarioIndex;
    private Scenario scenario;
    private boolean laneChangeOccurred;
    private boolean collisionOccurred;

    public ScenarioResult(int scenarioIndex, Scenario scenario, boolean laneChangeOccurred, boolean collisionOccurred) {
        this.scenarioIndex = scenarioIndex;
        this.scenario = scenario;
        this.laneChangeOccurred = laneChangeOccurred;
        this.collisionOccurred = collisionOccurred;
    }

    public int getScenarioIndex() {
        return scenarioIndex;
    }

    public Scenario getScenario() {
        return scenario;
    }

    public boolean didLaneChangeOccurred() {
        return laneChangeOccurred;
    }

    public boolean didCollisionOccur() {
        return collisionOccurred;
    }
}
