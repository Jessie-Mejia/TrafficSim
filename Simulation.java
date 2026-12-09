import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.JButton;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import javax.swing.JLabel;
import java.util.ArrayList;
import java.util.List;

public class Simulation extends JPanel{
    private final List<TrafficLight> lights = new ArrayList<>();
    private final List<Car> cars = new ArrayList<>();
    private final Road road;
    private final JLabel clockLabel = new JLabel("Elapsed Time: 0.0s");
    private double elapsedSeconds = 0.0;
    private final Timer clockTimer; 
    private final Timer repaintTimer;


    public Simulation() 
    {
        setLayout(new BorderLayout());

        // creates and adds lights to List 
        lights.add(new TrafficLight(1, 1000.0, TrafficLight.SignalColor.GREEN));
        lights.add(new TrafficLight(2, 2000.0, TrafficLight.SignalColor.GREEN));
        lights.add(new TrafficLight(3, 3000.0, TrafficLight.SignalColor.GREEN));

        // creates and add cars to List
        cars.add(new Car(1, 0.0, 25.0, lights));
        cars.add(new Car(2, 0.0, 30.0, lights));
        cars.add(new Car(3, 0.0, 22.0, lights));

        // creates the road with the traffic lights and cars from their respective list
        road = new Road(lights, cars);
        add(road, BorderLayout.CENTER);

        // initializes the timer
        clockTimer = new Timer(100, e -> {
            elapsedSeconds += 0.1;
            clockLabel.setText(String.format("Elapsed Time: %.1fs", elapsedSeconds));
        });
        repaintTimer = new Timer(100, e -> road.repaint());

        // start color rotation of traffic lights
        for (TrafficLight light : lights)
        {
            light.startLight();
        }
        // start movement of cars
        for (Car car : cars)
        {
            car.startCar();
        }

        JPanel topPanel = new JPanel();
        JButton startButton = new JButton("Start");
        JButton pauseButton = new JButton("Pause");
        JButton continueButton = new JButton("Continue");
        JButton stopButton = new JButton("Stop");

        topPanel.add(startButton);
        topPanel.add(pauseButton);
        topPanel.add(continueButton);
        topPanel.add(stopButton);

        add(topPanel, BorderLayout.NORTH);

        startButton.addActionListener(e -> {
            for (TrafficLight light : lights) {
                light.startLight();
            }
            for (Car car : cars) {
                car.startCar();
            }
            elapsedSeconds = 0.0;
            clockLabel.setText("Elapsed Time: 0.0s");
            clockTimer.start();
            repaintTimer.start();
        });

        pauseButton.addActionListener(e -> {
            for (TrafficLight light : lights) {
                light.pauseLight();
            }
            for (Car car : cars) {
                car.pauseCar();
            }
            clockTimer.stop();
        });

        continueButton.addActionListener(e -> {
            for (TrafficLight light : lights) {
                light.continueLight();
            }
            for (Car car : cars) {
                car.continueCar();
            }
            clockTimer.start();
        });

        stopButton.addActionListener(e -> {
            for (TrafficLight light : lights) {
                light.stopLight();
            }
            for (Car car : cars) {
                car.stopCar();
            }
            clockTimer.stop();
            repaintTimer.stop();
            elapsedSeconds = 0.0;
            clockLabel.setText("Elapsed Time: 0.0s");
            road.repaint();
        });



    }
    public static void main(String[] args) {
        JFrame frame = new JFrame("CMSC 335 Traffic Simulation");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1000, 550);
        frame.setLocationRelativeTo(null);
        frame.add(new Simulation());
        frame.setVisible(true);
    }   
}
