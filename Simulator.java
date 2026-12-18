import processing.core.PApplet;
import java.util.ArrayList;
import javax.swing.JButton;
public class Simulator extends PApplet{
    private int canvasWidth = 800;
    private int canvasHeight = 1000;
    private int numCars = 3;
    double timeScale = .1;
    double time = 0;
    int scenarioIndex = 0;
    int numScenarios = 20;
    private ArrayList<SimulatorCar> simulatorCars;
    private ArrayList<Scenario> scenarios;
    private FactorSet factorsNeeded;
    private ArrayList<ScenarioResult> simulationResults = new ArrayList<ScenarioResult>();
    private boolean laneChangeOccurred;
    private boolean collisionOccurred;
    private boolean displayingResults = false;
    private int selectedScenario = -1;

    public static void main(String[] args){
        PApplet.main("Simulator");
    }

    public void settings() {
        size(canvasWidth, canvasHeight);
    }

    public void setup() {
        drawLanes();

        scenarios = ScenarioBuilder.buildScenarios(numScenarios);

        scenarioIndex = 0;
        simulatorCars = scenarios.get(scenarioIndex).getSimulatorCars();

        drawCars();
    }

    public void draw() {
        if (scenarioIndex >= numScenarios) {
            displayResults();
        } else if(simulatorCars.get(simulatorCars.size() - 1).getPosition().getY() > 1000 ) {
            if(displayingResults && selectedScenario != scenarioIndex) {
                scenarioIndex = 30;
            } else {
                if(!displayingResults) {
                    ScenarioResult scenarioResult = new ScenarioResult(scenarioIndex, scenarios.get(scenarioIndex), laneChangeOccurred, collisionOccurred);
                    simulationResults.add(scenarioResult);
                }
                scenarioIndex++;
                if (scenarioIndex > numScenarios - 1) {
                    displayResults();
                } else {
                    background(255);
                    drawLanes();
                    time = 0;
                    laneChangeOccurred = false;
                    collisionOccurred = false;
                    simulatorCars = scenarios.get(scenarioIndex).getSimulatorCars();
                    drawCars();
                }
            }
        } else {
            background(255);

            drawLanes();
            time++;

            double realTime = (time / 60.0); // the frame rate on PApplet is 60 fps; in the simulator world, we count each frame as one second

            for(SimulatorCar car : simulatorCars) {
                int roundedTimeNeeded = (int) scenarios.get(scenarioIndex).getTimeNeeded();

                if(car.equals(simulatorCars.get(0)) && time== roundedTimeNeeded) { //rounds timeNeeded to nearest integer
                    car.changeLanes();
                    laneChangeOccurred = true;
                }

                if(car.equals(simulatorCars.get(0)) && time >= (scenarios.get(scenarioIndex).getTimeNeeded()) && car.getPosition().getX() >= 500) {
                    car.getVelocity().setX(0);
                    car.getAcceleration().setY(0);

                    double attemptingCarBackPosition = simulatorCars.get(0).getPosition().getY();
                    double attemptingCarFrontPosition = attemptingCarBackPosition + 100;

                    for(int i = 1; i < simulatorCars.size(); i++) {
                        double otherCarBackPosition = simulatorCars.get(i).getPosition().getY();
                        double otherCarFrontPosition = otherCarBackPosition + 100;
                        if((attemptingCarBackPosition <= otherCarBackPosition && otherCarBackPosition <= attemptingCarFrontPosition) || (attemptingCarBackPosition <= otherCarFrontPosition && otherCarFrontPosition <= attemptingCarFrontPosition)) {
                            collisionOccurred = true;
                        }
                    }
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
        text("Scenario: " + (scenarioIndex + 1) + "/" + numScenarios, 10, y);
        y += 40;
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
        displayingResults = true;
        timeScale = .01;

        background(255);
        textSize(20);
        fill(0, 0, 0);
        int y = 30;
        int x = 10;

        for (int i = 0; i < simulationResults.size(); i++) {
            if(y >= 980) {
                x += 300;
                y = 30;
            }

            noFill();
            rect(x- 5, y - 20, 275, 85);

            fill(0, 0, 0);
            text("Scenario " + (i + 1) + ": ", x, y);

            y += 20;
            text("Number of cars in target lane: " + scenarios.get(i).getTargetLaneNumCars(), x, y);

            y += 20;
            if(simulationResults.get(i).didLaneChangeOccurred()) {
                fill(23, 191, 73);
            } else {
                fill(194, 35, 51);
            }
            text("Lane change occurred: " + simulationResults.get(i).didLaneChangeOccurred(), x + 10, y);

            y += 20;
            if(simulationResults.get(i).didCollisionOccur()) {
                fill(194, 35, 51);
            } else {
                fill(23, 191, 73);
            }
            text("Collision occurred: " + simulationResults.get(i).didCollisionOccur(), x + 10, y);

            fill(0, 0, 0);
            y += 40;
        }
    }

    public void mousePressed() {
        if (displayingResults) {
            if(mouseX >= 10 && mouseX <= 280) {
                if(mouseY >= 10) {
                    scenarioIndex = ((mouseY - 10) / 80) - 1;
                    selectedScenario = scenarioIndex;
//                    displayScenario(scenarioIndex);
                }
            } else if (mouseX >= 300 && mouseX <= 575) {
                if(10 <= mouseY && mouseY <= 980) {
                    scenarioIndex = (12 + ((mouseY - 10) / 80)) - 1;
                    selectedScenario = scenarioIndex;
//                    displayScenario(scenarioIndex);
                }
            }
        }
    }

//    public void displayScenario(int scenarioIndex) {
//        Scenario scenario = scenarios.get(scenarioIndex);
//    }
}


