import processing.core.PApplet;
import java.util.ArrayList;
public class Simulator extends PApplet{
    private int canvasWidth = 800;
    private int canvasHeight = 1000;
    private int numCars = 3;
    double timeScale = 0.005;
    double time = 0;
    int scenarioIndex = 0;
    private ArrayList<SimulatorCar> simulatorCars;
    private ArrayList<Scenario> scenarios;
    private FactorSet factorsNeeded;
    private ArrayList<ScenarioResult> simulationResults;
    private boolean laneChangeOccurred;
    private boolean collisionOccurred;

    public static void main(String[] args){
        PApplet.main("Simulator");
    }

    public void settings() {
        size(canvasWidth, canvasHeight);
    }

    public void setup() {
        drawLanes();

        scenarios = ScenarioBuilder.buildScenarios();

        scenarioIndex = 0;
        simulatorCars = scenarios.get(scenarioIndex).getSimulatorCars();

        drawCars();
    }

    public void draw() {
        if(simulatorCars.get(simulatorCars.size() - 1).getPosition().getY() > 1000 ) {
            if(scenarioIndex == 20) {
                displayResults();
            } else {
                ScenarioResult scenarioResult = new ScenarioResult(scenarioIndex, scenarios.get(scenarioIndex), laneChangOccurred);
                background(255);

                drawLanes();
                time = 0;
                scenarioIndex++;
                simulatorCars = scenarios.get(scenarioIndex).getSimulatorCars();
                drawCars();
            }
        } else {
            background(255);

            drawLanes();
            time++;

            double realTime = (time / 60.0);

            for(SimulatorCar car : simulatorCars) {
                if(car.equals(simulatorCars.get(0)) && Math.round(realTime * 100.0) / 100.0 == Math.round(100.0 * (scenarios.get(scenarioIndex).getTimeNeeded())) / 100.0) { //rounds timeNeeded and realTime to nearest integer
                    car.changeLanes();
                }

                if(car.equals(simulatorCars.get(0)) && realTime >= (scenarios.get(scenarioIndex).getTimeNeeded()) && car.getPosition().getX() >= 500) {
                    car.getVelocity().setX(0);
                }

                car.update(realTime * timeScale);
                drawCars();
            }
            displayStats();
        }

    }

    public void drawLanes () {
        line(200, 0, 200, 1000);
        line(600, 0, 600, 1000);
        for(int i = 0; i < 1000; i += 20) {
            line(400, i, 400, i + 10);
        }
    }

    public void drawCars() {
        for(SimulatorCar car : simulatorCars) {
            rect((float) (car.getPosition().getX() - (car.getWidth() / 2.0)), (float) (car.getPosition().getY()), (float) car.getWidth(), (float) car.getLength());
        }
    }

    public void displayStats() {
        textSize(20);
        fill(0, 0, 0);
        int y = 30;
        text("Time: " + time, 10, y);
        for(int i = 0; i < simulatorCars.size(); i++) {
            y += 40;
//            if (i == 0) {
//                text("Attempting Car" + ": ", 10, y);
//            } else if (i == 1) {
//                text("Preceding Car" + ": ", 10, y);
//            } else if (i == 2) {
//
//            }

            text("Car " + (i + 1) + ": ", 10, y);

            y += 20;
            text("Position: " + (int) simulatorCars.get(i).getPosition().getY() / 20, 10, y);
            y += 20;
            text("Velocity: " + (int) simulatorCars.get(i).getVelocity().getY() / 20, 10, y);
            y += 20;
            text("Acceleration: " + (int) simulatorCars.get(i).getAcceleration().getY() / 20, 10, y);

        }
    }

    public void displayResults() {
        //use simulationResults list to display full results of simulation!
    }
}


