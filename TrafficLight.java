public class TrafficLight implements Runnable {
    public enum SignalColor {
        GREEN, YELLOW, RED
    }
    private int ID;
    private double positionMeters; 
    public SignalColor currentColor = SignalColor.GREEN;

    // control flags
    private volatile boolean running = false;
    private volatile boolean stopped = false;
    private Thread workerThread;

    public TrafficLight(int id, double positionMeters, SignalColor color)
    {
        this.ID = id;
        this.positionMeters = positionMeters;
        this.currentColor = color;
    }

    // control flags (running, stopped) and thread field

    // returns traffic light ID
    public int getId() 
    {
        return this.ID;
    }

    // returns Position in meters
    public double getPositionMeters()
    {
        return this.positionMeters;
    }

    // gets the current state for the traffic light (COLOR)
    public SignalColor getState()
    {
        return this.currentColor;
    }

    // starts the changing colors of the lights
    public void startLight()
    {
        stopped = false;
        running = true;
        if (workerThread == null || !workerThread.isAlive()) 
        {
            workerThread = new Thread(this, "TrafficLight-" + ID);
            workerThread.start();
        }
    }

    // pauses the color changing of the traffic light
    public void pauseLight()
    {
        running = false;
    }

    // continues the changing of color for the traffic light
    public void continueLight()
    {
        if (!stopped)
        {
            running = true;
        }
    }

    // stops the changing of color for the traffic light
    public void stopLight()
    {
        running = false;
        stopped = true;
        synchronized(this) {
            currentColor = SignalColor.GREEN;
        }
        if (workerThread != null)
        {
            workerThread.interrupt();
        }
    }

    public void run()
    {
        SignalColor[] colors = SignalColor.values();
        int idx = 0;

        while (!stopped && !Thread.currentThread().isInterrupted())
        {
            try {
                if (running)
                {
                    synchronized (this) {
                        currentColor = colors[idx];
                        idx = (idx + 1) % colors.length;
                    }
                    Thread.sleep(3000);
                }
                else 
                {
                    Thread.sleep(200); // wait but dont change color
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