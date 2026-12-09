import java.util.List;

public class Car implements Runnable {
    private int ID;
    private double startX; 
    private double xPos;
    private double yPos = 0.0;
    private double speedMetersPerSec;

    private volatile boolean moving = false;
    private volatile boolean running = false;
    private volatile boolean stopped = false;
    private Thread workerThread;

    private boolean blockedByRedLight(double currentX, double nextX)
    {
        if (lights == null)
        {
            return false;
        }

        for (TrafficLight light : lights)
        {
            double lightX = light.getPositionMeters();
            if (currentX <= lightX && nextX >= lightX && light.getState() == TrafficLight.SignalColor.RED)
            {
                return true;
            }
        }
        return false;
    }

    List<TrafficLight> lights;

    // car constructor
    public Car(int ID, double startX, double speedMetersPerSec, List<TrafficLight> lights)
    {
        this.ID = ID;
        this.startX = startX;
        this.xPos = startX;
        this.speedMetersPerSec = speedMetersPerSec;
        this.lights = lights;
    }

    // returns car ID
    public int getID()
    {
        return this.ID;
    }

    // returns the X position
    public double getXPos()
    {
        return this.xPos;
    }

    // returns the Y positon
    public double getYPos()
    {
        return this.yPos;
    }

    // returns the Speed in Meters per Sec
    public double getSpeedMetersPerSec()
    {
        return this.speedMetersPerSec;
    }

    // returns if the car is moving
    public boolean isMoving()
    {
        return moving;
    }

    // creates the instance of workerThread and starts it
    public void startCar()
    {
        running = true;
        stopped = false;
        xPos = startX;

        if (workerThread == null || !workerThread.isAlive()) 
        {
            workerThread = new Thread(this, "Car-" + ID);
            workerThread.start();
        }
    }

    // pauses car movement
    public void pauseCar()
    {
        running = false;
        moving = false;
    }

    // continues car movement
    public void continueCar()
    {
        running = true;
        stopped = false;
    }

    // stops car
    public void stopCar()
    {
        stopped = true;
        running = false;

        xPos = startX;
        moving = false;

        if (workerThread != null)
        {
            workerThread.interrupt();
        }
    }

    public void run()
    {
        double dt = 0.25;

        while (!stopped && !Thread.currentThread().isInterrupted())
        {
            try {
                if (running)
                {
                    synchronized (this) {
                        double distance = speedMetersPerSec * dt;
                        double nextX = xPos + distance;

                        if (blockedByRedLight(xPos, nextX))
                        {
                            moving = false;
                        }
                        else 
                        {
                            xPos = nextX;
                            moving = true;
                        }
                    }
                    Thread.sleep(250);
                }
                else 
                {
                    synchronized(this)
                    {
                        moving = false;
                    }
                    Thread.sleep(250);
                }  
            }
            catch (InterruptedException e)
            {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    
}
