import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Graphics;
import java.util.List;

public class Road extends JPanel {
    private static final double MAX_METERS = 3500.0;
    private static final int PADDING = 50;
    private final List<TrafficLight> lights;
    private final List<Car> cars;

    public Road(List<TrafficLight> lights, List<Car> cars)
    {
        this.lights = lights;
        this.cars = cars;
        setBackground(Color.WHITE);
    }

    // helps convert meters to pixels
    private int meterstoX(double meters) {
        int usableWidth = Math.max(1, getWidth() - 2 * PADDING);
        double ratio = meters / MAX_METERS;
        return PADDING + (int) (ratio * usableWidth);
    }

    // paint the road and traffic lights
    protected void paintComponent(Graphics g)
    {
        super.paintComponent(g);

        // draws the road itself
        int roadY = getHeight() / 2 - 30;
        g.setColor(Color.BLACK);
        g.drawLine(meterstoX(0), roadY, meterstoX(MAX_METERS), roadY);
        g.drawString("0m", meterstoX(0), roadY + 20);
        g.drawString("3500m", meterstoX(MAX_METERS) - 25, roadY + 20);

        // draw the traffic lights at each intersection
        for (TrafficLight light : lights)
        {
            int lx = meterstoX(light.getPositionMeters());

            // vertical marker
            g.setColor(Color.BLACK);
            g.drawLine(lx, roadY - 8, lx, roadY + 8);

            // signal color is based on current state
            TrafficLight.SignalColor state = light.getState();
            Color SignalColor = Color.GREEN;
            if (state == TrafficLight.SignalColor.RED)
                SignalColor = Color.RED;
            else if (state == TrafficLight.SignalColor.YELLOW)
                SignalColor = Color.YELLOW;

            // draw circles for the traffic lights
            int d = 16;
            int circleX = lx - (d / 2);
            int circleY = roadY - 30;

            g.setColor(SignalColor);
            g.fillOval(circleX, circleY, d, d);

            g.setColor(Color.BLACK);
            g.drawOval(circleX, circleY, d, d);

            // label for the traffic light
            String label = "L " + light.getId() + " (" + (int) light.getPositionMeters() + "m)";
            g.drawString(label, lx - 24, circleY - 5);
        }

        // draw cars
        int statusStartY = roadY + 45;
        int idx = 0;

        for (Car car : cars)
        {
            double clampedX = Math.max(0.0, Math.min(car.getXPos(), MAX_METERS));
            int cx = meterstoX(clampedX);

            // shapes car
            int carWidth = 24;
            int carHeight = 12;
            int carX = cx - (carWidth / 2);
            int carY = roadY - (carHeight / 2);

            // fills the color for the car
            g.setColor(Color.ORANGE);
            g.fillRect(carX, carY, carWidth, carHeight);

            g.setColor(Color.BLACK);
            g.drawRect(carX, carY, carWidth, carHeight);
            g.drawString("C" + car.getID(), carX, carY - 4);

            String status = car.isMoving() ? "MOVING" : "STOPPED";
            String info = String.format(
                "Car %d | X: %.1fm | Y: %.1fm | Speed: %.1f m/s | %s",
                car.getID(),
                car.getXPos(),
                car.getYPos(),
                car.getSpeedMetersPerSec(),
                status
            );
            g.drawString(info, PADDING, statusStartY + (idx * 20));
            idx++;
        }
    }
}
