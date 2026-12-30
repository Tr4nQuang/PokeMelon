/**
 * Project: PokeMelon
 * Date: December 2026
 * Description: The window of the 2D game, and the loop that updates and draws the game 60 times a second

 * Every screen is drawn on a small picture (320 x 240) first. Then this picture is made bigger, so that the pixels stay sharp
 * F3 shows how smoothly the game is running (see SpeedMeter)

 * Method Descriptions:
 * open: Shows the window and starts the loop
 * runLoop: Waits for the right moment, then does one update and draws the result. If the computer was late, it does the missing updates first and only draws once
 * paintComponent: Draws the small picture as big as possible in the middle of the window
 **/


package Screen;

import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.util.concurrent.locks.LockSupport;

import javax.swing.*;


public class GameWindow extends JPanel
{

    // -------------------- FIELDS -------------------- //


    private static final int UPDATES_PER_SECOND = 60;
    private static final long UPDATE_TIME = 1000000000L / UPDATES_PER_SECOND; // in nanoseconds
    private static final int MAX_LATE_UPDATES = 5;                            // skip time if the computer is too slow
    private static final long WAKE_EARLY = 1500000L;                           // 1.5 milliseconds
    private static final int START_SCALE = 3;

    private final GameContext game;
    private final Keys keys = new Keys();
    private final SpeedMeter speedMeter = new SpeedMeter();
    private final BufferedImage picture = new BufferedImage(GameScreen.WIDTH, GameScreen.HEIGHT, BufferedImage.TYPE_INT_RGB);


    // -------------------- CONSTRUCTORS -------------------- //


    public GameWindow (GameContext inputGame)
    {

        this.game = inputGame;

        // use a smaller window if the monitor is too small for 3x
        Rectangle monitor = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        int scale = START_SCALE;
        while (scale > 1 && (GameScreen.WIDTH * scale > monitor.width || GameScreen.HEIGHT * scale + 40 > monitor.height)) scale--;

        setPreferredSize(new Dimension(GameScreen.WIDTH * scale, GameScreen.HEIGHT * scale));
        setBackground(Color.BLACK);
        setFocusable(true);
        setFocusTraversalKeysEnabled(false); // so that Tab reaches the game
        enableInputMethods(false);           // so that holding a letter does not open the accent menu of macOS
        addKeyListener(this.keys);
        addKeyListener(new KeyAdapter()
        {
            @Override
            public void keyPressed (KeyEvent event)
            {
                if (event.getKeyCode() == KeyEvent.VK_F3) speedMeter.isVisible = !speedMeter.isVisible;
            }
        });

        // a key that is released while another window is open is never reported => let go of everything
        addFocusListener(new FocusAdapter()
        {
            @Override
            public void focusLost (FocusEvent event)
            {
                keys.releaseAll();
            }
        });

    }


    // -------------------- OPERATIONS -------------------- //


    public void open ()
    {

        JFrame frame = new JFrame("PokeMelon");
        frame.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        frame.addWindowListener(new WindowAdapter()
        {
            @Override
            public void windowClosing (WindowEvent event)
            {
                game.requestExit();
            }
        });

        // Cmd + Q on macOS closes the game without asking => ask first
        if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.APP_QUIT_HANDLER))
        {
            Desktop.getDesktop().setQuitHandler((event, response) ->
            {
                response.cancelQuit();
                game.requestExit();
            });
        }

        frame.add(this);
        frame.pack();
        frame.setMinimumSize(new Dimension(GameScreen.WIDTH + 20, GameScreen.HEIGHT + 40));
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
        requestFocusInWindow();

        Thread loop = new Thread(this::runLoop, "game loop");
        loop.setDaemon(true);
        loop.start();

    }

    private void runLoop ()
    {

        long nextUpdate = System.nanoTime();

        while (true)
        {

            long wait = nextUpdate - System.nanoTime();
            if (wait > WAKE_EARLY) LockSupport.parkNanos(wait - WAKE_EARLY);

            // a sleeping program is often woken up a bit too late => sleep shorter, and stay awake for the last moment
            while (System.nanoTime() < nextUpdate) Thread.onSpinWait();

            // the computer was asleep or too slow => do not try to catch up everything
            if (System.nanoTime() - nextUpdate > MAX_LATE_UPDATES * UPDATE_TIME) nextUpdate = System.nanoTime();

            // drawing takes much longer than an update. So a late game catches up faster if it does not draw every step
            int updates = 0;

            while (nextUpdate <= System.nanoTime())
            {
                nextUpdate += UPDATE_TIME;
                updates++;
            }

            int dueUpdates = updates;

            try
            {
                // Swing wants all changes on its own thread. invokeAndWait runs the update there and waits until it is done
                SwingUtilities.invokeAndWait(() -> updateAndDraw(dueUpdates));
            }

            catch (InterruptedException e)
            {
                return;
            }

            catch (java.lang.reflect.InvocationTargetException e)
            {
                e.getCause().printStackTrace(); // show the bug in the terminal, but keep the game running
            }

        }

    }

    private void updateAndDraw (int updates)
    {

        long start = System.nanoTime();

        for (int i = 0; i < updates; i++)
        {
            try
            {
                this.game.screens.update(this.keys);
            }

            finally
            {
                this.keys.endUpdate();
            }
        }

        Graphics2D g = this.picture.createGraphics();
        this.game.screens.draw(g);
        this.speedMeter.draw(g);
        g.dispose();

        paintImmediately(0, 0, getWidth(), getHeight());
        Toolkit.getDefaultToolkit().sync();
        this.speedMeter.count(start, System.nanoTime());

    }

    @Override
    protected void paintComponent (Graphics graphics)
    {

        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics;

        // sharp monitors have 2 real pixels for each pixel => half steps (for example 3.5x) are still sharp there
        double density = g.getTransform().getScaleX();
        double scale = Math.min((double) getWidth() / GameScreen.WIDTH, (double) getHeight() / GameScreen.HEIGHT);
        scale = Math.max(1.0, Math.floor(scale * density) / density);

        int width = (int) (GameScreen.WIDTH * scale);
        int height = (int) (GameScreen.HEIGHT * scale);

        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        g.drawImage(this.picture, (getWidth() - width) / 2, (getHeight() - height) / 2, width, height, null);

    }

}
