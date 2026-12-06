/* Arnav Jaiswal
 * 4-22-2026
 * Game.java
 * This is the game portion of the game. It manages the 3d renderer
 * and all objects in the game.
 * DONE
 */

import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.AWTException;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Image;
import java.awt.Point;
import java.awt.Robot;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;

public class Game extends JPanel implements MouseListener,
        MouseMotionListener, KeyListener, ActionListener
{
    private Timer gameTimer, paintTimer, fpsTimer; // timers to
    // update screen
    private Timer regenTimer; // used to heal the player over time
    private Timer startGameTimerTimer; // when switching to the game
    // panel, the game
    private boolean isPainting; // the program should only render one
    // at a time
    private long preTime; // To make sure physics is consistent with
    // time, not how often frames are rendered
    private double framecounter; // used to dynamically update
    // resolution
    private boolean wkey, akey, skey, dkey, spacekey; // to check
    // which keys are being pressed for player movement
    private double xvel, yvel, zvel; // velocities in different
    // directions for the player
    private int jumps; // how many jumps the player has left. After
    // jumping it goes down by 1. when touching the ground, it resets 
    // to 1.

    private int px, py, pz; // position of the player in 3d space
    private double yaw, pitch; // rotation of the camera
    private int resolution; // how pixelated the screen looks. the more
    // pixilated the faster the game runs. higher value => more
    // pixilated/larger pixel size.
    private Renderer tdpanel; // extends ThreeDPanel
    private ArrayList<ArrayList<Face>> faceGroups; // Instead of just
    // dumping all the faces into one ArrayList, group objects into 
    // their own ArrayList and add those ArrayList to the final object 
    // that gets sent to the renderer.
    private ArrayList<Face> playerFaces; // This is the group of faces 
    // that represent the player.
    ArrayList<Face> groundFaces; // This is the group of faces that
    // represent the map(the floor and the walls)
    private ArrayList<Face> tungFaces; // This is a list of the faces 
    // that represent all the Tung Tung Tung Sahur's (will be said as 
    // Tung or Tung from now onwards). A Tung is a viral
    // Brainrot Character, it also has a simple body shape.
    private ArrayList<Face> tungModel; // This is a model of a single
    // Tung. This model will be copied and rotated to create
    // multiple Tungs chasing the player.
    private ArrayList<Face> tungArmModel; // This is a model of a
    // Tung's hand along with a bat. There is a separate model for
    // this because this should rotate independently of the rest of the 
    // model while the bat is swinging
    private ArrayList<Tung> tungs; // a 'Tung' represents a single
    // Tung.
    private Information info; // information about the player's current
    // status in the game.
    private ArrayList<Bullet> bullets; // All the bullets that the
    // player has shot AND MISSED
    private ArrayList<Face> bulletFaces; // the faces of all the
    // bullets(even the ones that didn't miss).

    private int floorSize; // how large the map is.
    private int floorHalf; // the player as well as Tungs cannot
    // go this distance close to the walls
    private GameCards gameCards; // upon death, the program asks
    // GameCards to tell BrainrotDefender to go to the leaderBoard
    // panel, where the user can see where they placed in the high 
    // scores and their match stats.
    private Robot robot; // This object is used to control the mouse
    // cursor. it is a field variable because you can't keep creating a
    // new one of these potentially hundreds of times per second so the 
    // same one is used
    private Cursor blankCursor; // this cursor is applied each time
    // the mouse is moved (because sometimes the cursor gets reset) so
    // instead of creating a new cursor each time, which is inefficient,
    // the same cursor is used.
    private boolean isPractice; // this is the class used to play the
    // game, but also used to help the user get a hang of the game.
    // this boolean helps the class know the difference.

    public Game(Information infoIn, GameCards gameCardsIn,
                boolean isPracticeIn)
    {
        initializeVars(infoIn, gameCardsIn, isPracticeIn);

        createTungModel();

        createMap();

        faceGroups.add(playerFaces);
        faceGroups.add(groundFaces);
        tdpanel.setFaceGroups(faceGroups);

        setLayout(new BorderLayout());
        add(tdpanel, BorderLayout.CENTER);

        addMouseListener(this);
        addMouseMotionListener(this);

        addKeyListener(this);
        setFocusable(true);
        requestFocusInWindow();

        if (isPractice)
        {
            refreshValues();
        }
    }

    /* creates the map that the player will play in. */
    private void createMap()
    {
        {
            int tileSize = 100;
            int gridSize = floorSize / tileSize;

            int[][] heights = new int[gridSize + 1][gridSize + 1];

            for (int x = 0; x <= gridSize; x++)
            {
                for (int z = 0; z <= gridSize; z++)
                {
                    heights[x][z] = (int) (Math.random() * 21) - 10;
                }
            }

            for (int x = 0; x < gridSize; x++)
            {
                for (int z = 0; z < gridSize; z++)
                {
                    int worldX = -floorSize / 2 + x * tileSize;
                    int worldZ = -floorSize / 2 + z * tileSize;

                    Point3d p00 = makePoint3d(worldX, heights[x][z],
                            worldZ);
                    Point3d p01 = makePoint3d(worldX + tileSize,
                            heights[x + 1][z], worldZ);
                    Point3d p10 = makePoint3d(worldX,
                            heights[x][z + 1], worldZ + tileSize);
                    Point3d p11 = makePoint3d(worldX + tileSize,
                            heights[x + 1][z + 1], worldZ + tileSize);

                    groundFaces.add(new Face(p01, p11, p00,
                            new Color(46, 133, 0)));
                    groundFaces.add(new Face(p00, p11, p10,
                            new Color(46, 133, 0)));
                }
            }
        }
        {
            int wallHeight = 1200;
            int wallHalf = 65;
            for (int i = -1; i < 2; i += 2)
            {
                for (int y = wallHalf - 1; y < wallHeight; y += 4 * wallHalf)
                {
                    Point3d point0 = new Point3d(-floorSize / 2,
                            y + wallHalf, i * floorSize / 2);
                    Point3d point1 =
                            new Point3d(floorSize / 2 + wallHalf,
                                    y - wallHalf,
                                    i * (floorSize / 2 + 100));

                    Face[] barFaces = makeRectPrsm(Color.GRAY, point0
                            , point1);
                    for (Face f : barFaces)
                    {
                        groundFaces.add(f);
                    }
                }
            }
            for (int i = -1; i < 2; i += 2)
            {
                for (int y = wallHalf - 1; y < wallHeight; y += 4 * wallHalf)
                {
                    Point3d point0 = new Point3d(i * floorSize / 2,
                            y + wallHalf, -floorSize / 2);
                    Point3d point1 =
                            new Point3d(i * (floorSize / 2 + 100),
                                    y - wallHalf,
                                    floorSize / 2 + wallHalf);

                    Face[] barFaces = makeRectPrsm(Color.GRAY, point0
                            , point1);
                    for (Face f : barFaces)
                    {
                        groundFaces.add(f);
                    }
                }
            }
        }
    }

    /* initialize all the variables, called only in the constructor.
     * there is a separate method for this because of the huge amount
     * of field variables
     */
    private void initializeVars(Information infoIn,
                                GameCards gameCardsIn,
                                boolean isPracticeIn)
    {
        isPractice = isPracticeIn;

        floorSize = 2000;
        floorHalf = 50;

        try
        {
            robot = new Robot();
        }
        catch (AWTException e)
        {
            System.err.println("Error creating Robot");
        }

        if (isPractice) info = new Information(isPractice);
        else info = infoIn;
        gameCards = gameCardsIn;
        preTime = Instant.now().toEpochMilli();
        tdpanel = new Renderer(info); // extends ThreeDPanel
        tdpanel.setBackground(Color.BLACK);

        setFocusable(true);
        requestFocusInWindow();

        framecounter = 0;
        resolution = 2;
        tdpanel.setResolution(resolution);
        isPainting = false;

        px = py = pz = 0;
        yaw = pitch = 0;
        jumps = 0;

        wkey = akey = skey = dkey = spacekey = false;
        xvel = yvel = zvel = 0;


        faceGroups = new ArrayList<>();

        playerFaces = new ArrayList<>();
        groundFaces = new ArrayList<>();


        gameTimer = new Timer(16, this);

        paintTimer = new Timer(16, this);

        fpsTimer = new Timer(500, this);

        regenTimer = new Timer(1000, this);

        startGameTimerTimer = new Timer(700, this);

        // Source - https://stackoverflow.com/a/1984117
        // Posted by coobird, modified by community. See post
        // 'Timeline' for change history
        // Retrieved 2026-05-13, License - CC BY-SA 2.5
        // Edited by Arnav Jaiswal
        Image cursor = IOStuff.getImage("cursor.png");

        blankCursor =
                Toolkit.getDefaultToolkit().createCustomCursor(cursor
                        , new Point(0, 0), "blank");

        setCursor(blankCursor);
        tdpanel.setCursor(blankCursor);
    }

    /* Each wave, the user can buy upgrades. the upgrades they buy
     * should be reflected in their game.
     */
    public void refreshValues()
    {
        if (!isPractice)
        {
            info.nextWave();
        }
        else
        {
            if (info.getWave() == 0)
            {
                info.nextWave();
                info.resetAmmo();
            }
        }
        framecounter = 0;
        setFocusable(true);
        requestFocusInWindow();
        isPainting = false;
        int wave = info.getWave();
        resolution = 5;
        tdpanel.setResolution(resolution);
        px = py = pz = 0;
        yaw = pitch = 0;
        jumps = 0;
        info.addHealth(info.getMaxHealth());

        wkey = akey = skey = dkey = spacekey = false;
        xvel = yvel = zvel = 0;
        if (!isPractice)
        {
            for (int i = 0; i < wave; i++)
            {
                addTung();
            }
        }
        else if (tungs.size() == 0)
        {
            addTung();
        }
        floorSize = (int) info.getMapSize().getValue();
        groundFaces.clear();

        createMap();
    }

    /* creates the 3d model of the enemy. I did this by hand. It was
     * painful */
    public void createTungModel()
    {
        tungModel = new ArrayList<>();
        tungArmModel = new ArrayList<>();
        Color tungColor = new Color(255, 146, 56);

        int legHeight = 200;
        int legSpacing = 20;
        int legWidth = 20;
        int halfLegLength = 10;

        int halfWidth = 40;
        int halfHeight = 60;
        int halfLength = 30;
        int halfWidthHead = 50;
        int halfLengthHead = 40;
        int halfHeightHead = 50;

        int eyeSpacing = 20;
        int eyeHalfWidth = 10;
        int eyeHalfHeight = 10;
        int eyeLength = 8;
        int pupilHalfHeight = 5;
        int pupilHalfWidth = 5;
        int pupilLength = 14;

        int footHeight = 20;
        int footLength = 50;

        int armSpacing = 20;
        int armHeight = 2 * halfHeight - armSpacing;
        int armHalfLength = 10;
        int armWidth = 20;
        int armHalfWidth = armWidth / 2;
        int handCubeSize = 40;
        int handCubeHalfSize = handCubeSize / 2;

        int batBuffer = 40;
        int batTipHalfWidth = 20;
        int batTipHalfHeight = 20;
        int batTipLength = 20;
        int batWidth = 30;
        int batHalfWidth = batWidth / 2;
        int batHeight = 30;
        int batHalfHeight = batHeight / 2;
        int batLength = 400;

        Point3d topBatTip =
                makePoint3d(halfWidth + armHalfWidth - batTipHalfWidth, legHeight + 2 * halfHeight - armSpacing - armHeight - handCubeHalfSize + batTipHalfHeight, -batBuffer - batTipLength);
        Point3d bottomBatTip =
                makePoint3d(halfWidth + armHalfWidth + batTipHalfWidth, legHeight + 2 * halfHeight - armSpacing - armHeight - handCubeHalfSize - batTipHalfHeight, -batBuffer);
        Face[] batTip = makeRectPrsm(tungColor, topBatTip,
                bottomBatTip);

        Point3d topBat =
                makePoint3d(halfWidth + armHalfWidth - batHalfWidth,
                        legHeight + 2 * halfHeight - armSpacing - armHeight - handCubeHalfSize + batHalfHeight, -batBuffer);
        Point3d bottomBat =
                makePoint3d(halfWidth + armHalfWidth + batHalfWidth,
                        legHeight + 2 * halfHeight - armSpacing - armHeight - handCubeHalfSize - batHalfHeight, -batBuffer + batLength);
        Face[] bat = makeRectPrsm(tungColor, topBat, bottomBat);

        Point3d topLeftArm = makePoint3d(-halfWidth - armWidth,
                legHeight + 2 * halfHeight - armSpacing,
                -armHalfLength);
        Point3d bottomLeftArm = makePoint3d(-halfWidth,
                legHeight + 2 * halfHeight - armSpacing - armHeight,
                armHalfLength);
        Face[] leftArm = makeRectPrsm(tungColor, topLeftArm,
                bottomLeftArm);

        Point3d topRightArm = makePoint3d(halfWidth + armWidth,
                legHeight + 2 * halfHeight - armSpacing,
                -armHalfLength);
        Point3d bottomRightArm = makePoint3d(halfWidth,
                legHeight + 2 * halfHeight - armSpacing - armHeight,
                armHalfLength);
        Face[] rightArm = makeRectPrsm(tungColor, topRightArm,
                bottomRightArm);

        Point3d topLeftHand =
                makePoint3d(-halfWidth - armHalfWidth - handCubeHalfSize, legHeight + 2 * halfHeight - armSpacing - armHeight, -handCubeHalfSize);
        Point3d bottomLeftHand =
                makePoint3d(-halfWidth - armHalfWidth + handCubeHalfSize, legHeight + 2 * halfHeight - armSpacing - armHeight - handCubeSize, handCubeHalfSize);
        Face[] leftHand = makeRectPrsm(tungColor, topLeftHand,
                bottomLeftHand);

        Point3d topRightHand =
                makePoint3d(halfWidth + armHalfWidth + handCubeHalfSize, legHeight + 2 * halfHeight - armSpacing - armHeight, -handCubeHalfSize);
        Point3d bottomRightHand =
                makePoint3d(halfWidth + armHalfWidth - handCubeHalfSize, legHeight + 2 * halfHeight - armSpacing - armHeight - handCubeSize, handCubeHalfSize);
        Face[] rightHand = makeRectPrsm(tungColor, topRightHand,
                bottomRightHand);

        Point3d topBody = makePoint3d(-halfWidth,
                2 * halfHeight + legHeight, -halfLength);
        Point3d bottomBody = makePoint3d(halfWidth,
                -halfHeight + legHeight, halfLength);

        Face[] body = makeRectPrsm(tungColor, topBody, bottomBody);

        Point3d topHead = makePoint3d(-halfWidthHead,
                legHeight + 2 * halfHeight + 2 * halfHeightHead,
                -halfLengthHead);
        Point3d bottomHead = makePoint3d(halfWidthHead,
                legHeight + 2 * halfHeight, halfLengthHead);
        Face[] head = makeRectPrsm(tungColor, topHead, bottomHead);

        Point3d topLeftEye =
                makePoint3d(-eyeSpacing - 2 * eyeHalfWidth,
                        legHeight + 2 * halfHeight + halfHeightHead + eyeHalfHeight, eyeLength + halfLengthHead);
        Point3d bottomLeftEye = makePoint3d(-eyeSpacing,
                legHeight + 2 * halfHeight + halfHeightHead - eyeHalfHeight, halfLengthHead);
        Face[] leftEye = makeRectPrsm(Color.WHITE, topLeftEye,
                bottomLeftEye);

        Point3d topRightEye =
                makePoint3d(eyeSpacing + 2 * eyeHalfWidth,
                        legHeight + 2 * halfHeight + halfHeightHead + eyeHalfHeight, eyeLength + halfLengthHead);
        Point3d bottomRightEye = makePoint3d(eyeSpacing,
                legHeight + 2 * halfHeight + halfHeightHead - eyeHalfHeight, halfLengthHead);
        Face[] rightEye = makeRectPrsm(Color.WHITE, topRightEye,
                bottomRightEye);

        Point3d topLeftPupil =
                makePoint3d(-eyeSpacing - eyeHalfWidth - pupilHalfWidth, legHeight + 2 * halfHeight + halfHeightHead + pupilHalfHeight, pupilLength + halfLengthHead);
        Point3d bottomLeftPupil =
                makePoint3d(-eyeSpacing - eyeHalfWidth + pupilHalfWidth, legHeight + 2 * halfHeight + halfHeightHead - pupilHalfHeight, halfLengthHead);
        Face[] leftPupil = makeRectPrsm(Color.BLACK, topLeftPupil,
                bottomLeftPupil);

        Point3d topRightPupil =
                makePoint3d(eyeSpacing + eyeHalfWidth + pupilHalfWidth, legHeight + 2 * halfHeight + halfHeightHead + pupilHalfHeight, pupilLength + halfLengthHead);
        Point3d bottomRightPupil =
                makePoint3d(eyeSpacing + eyeHalfWidth - pupilHalfWidth, legHeight + 2 * halfHeight + halfHeightHead - pupilHalfHeight, halfLengthHead);
        Face[] rightPupil = makeRectPrsm(Color.BLACK, topRightPupil,
                bottomRightPupil);

        Point3d topRightLeg = makePoint3d(-legSpacing - legWidth,
                legHeight, -halfLegLength);
        Point3d bottomRightLeg = makePoint3d(-legSpacing, 0,
                halfLegLength);
        Face[] rightLeg = makeRectPrsm(tungColor, topRightLeg,
                bottomRightLeg);

        Point3d topLeftLeg = makePoint3d(legSpacing + legWidth,
                legHeight, halfLegLength);
        Point3d bottomLeftLeg = makePoint3d(legSpacing, 0,
                -halfLegLength);
        Face[] leftLeg = makeRectPrsm(tungColor, topLeftLeg,
                bottomLeftLeg);

        Point3d topLeftFoot = makePoint3d(legSpacing + legWidth,
                footHeight, -halfLegLength);
        Point3d bottomLeftFoot = makePoint3d(legSpacing, 0, footLength);
        Face[] leftFoot = makeRectPrsm(tungColor, topLeftFoot,
                bottomLeftFoot);

        Point3d topRightFoot = makePoint3d(-legSpacing - legWidth,
                footHeight, -halfLegLength);
        Point3d bottomRightFoot = makePoint3d(-legSpacing, 0,
                footLength);
        Face[] rightFoot = makeRectPrsm(tungColor, topRightFoot,
                bottomRightFoot);

        for (Face f : rightArm)
        {
            tungArmModel.add(f);
        }
        for (Face f : rightHand)
        {
            tungArmModel.add(f);
        }
        for (Face f : batTip)
        {
            tungArmModel.add(f);
        }
        for (Face f : bat)
        {
            tungArmModel.add(f);
        }

        for (Face f : leftHand)
        {
            tungModel.add(f);
        }
        for (Face f : leftArm)
        {
            tungModel.add(f);
        }
        for (Face f : rightPupil)
        {
            tungModel.add(f);
        }
        for (Face f : leftPupil)
        {
            tungModel.add(f);
        }
        for (Face f : rightEye)
        {
            tungModel.add(f);
        }
        for (Face f : leftEye)
        {
            tungModel.add(f);
        }
        for (Face f : rightFoot)
        {
            tungModel.add(f);
        }
        for (Face f : leftFoot)
        {
            tungModel.add(f);
        }
        for (Face f : leftLeg)
        {
            tungModel.add(f);
        }
        for (Face f : rightLeg)
        {
            tungModel.add(f);
        }
        for (Face f : body)
        {
            tungModel.add(f);
        }
        for (Face f : head)
        {
            tungModel.add(f);
        }


        tungFaces = new ArrayList<>();
        bullets = new ArrayList<>();
        bulletFaces = new ArrayList<>();
        faceGroups.add(tungFaces);
        faceGroups.add(bulletFaces);
        tungs = new ArrayList<>();
    }

    /* starts the timer when the game portion of the program starts
     * after the upgrades there is a timer to start the game timer
     * because the game shouldn't immediately start, the user should
     * get a second to process what they see
     */
    public void startTimers()
    {
        preTime = Instant.now().toEpochMilli();
        ActionEvent oneFrameEvent = new ActionEvent(gameTimer,
                ActionEvent.ACTION_PERFORMED, "start");
        actionPerformed(oneFrameEvent); // just render one frame of
        // the game
        startGameTimerTimer.start();
        paintTimer.start();
        fpsTimer.start();
        regenTimer.start();
    }

    /* stops the timer when the game ends
     */
    public void stopTimers()
    {
        gameTimer.stop();
        paintTimer.stop();
        fpsTimer.stop();
        regenTimer.stop();
    }

    /* makes a rectangular prism given 2 Point3d objects and the
     * color */
    public Face[] makeRectPrsm(Color colr, Point3d p1, Point3d p2)
    {
        double x1 = p1.getX(), y1 = p1.getY(), z1 = p1.getZ();
        double x2 = p2.getX(), y2 = p2.getY(), z2 = p2.getZ();

        Point3d p000 = new Point3d(x1, y1, z1);
        Point3d p001 = new Point3d(x1, y1, z2);
        Point3d p010 = new Point3d(x1, y2, z1);
        Point3d p011 = new Point3d(x1, y2, z2);
        Point3d p100 = new Point3d(x2, y1, z1);
        Point3d p101 = new Point3d(x2, y1, z2);
        Point3d p110 = new Point3d(x2, y2, z1);
        Point3d p111 = new Point3d(x2, y2, z2);

        Face[] faces = new Face[12];
        int i = 0;

        // Front (+Z)
        faces[i++] = new Face(p001, p101, p111, colr);
        faces[i++] = new Face(p001, p111, p011, colr);

        // Back (-Z)
        faces[i++] = new Face(p000, p110, p100, colr);
        faces[i++] = new Face(p000, p010, p110, colr);

        // Left (-X)
        faces[i++] = new Face(p000, p001, p011, colr);
        faces[i++] = new Face(p000, p011, p010, colr);

        // Right (+X)
        faces[i++] = new Face(p100, p110, p111, colr);
        faces[i++] = new Face(p100, p111, p101, colr);

        // Top (+Y)
        faces[i++] = new Face(p010, p011, p111, colr);
        faces[i++] = new Face(p010, p111, p110, colr);

        // Bottom (-Y)
        faces[i++] = new Face(p000, p100, p101, colr);
        faces[i++] = new Face(p000, p101, p001, colr);

        return faces;
    }

    /* make a cube given the center, color, yaw and pitch rotation
     * values, and the center point to rotate the cube about.
     */
    public Face[] makeCube(Color color, double cx, double cy,
                           double cz, double h, double rx, double ry,
                           double rz, double ryaw, double rpitch)
    {
        Point3d p000 = new Point3d(cx - h, cy - h, cz - h);
        Point3d p001 = new Point3d(cx - h, cy - h, cz + h);
        Point3d p010 = new Point3d(cx - h, cy + h, cz - h);
        Point3d p011 = new Point3d(cx - h, cy + h, cz + h);
        Point3d p100 = new Point3d(cx + h, cy - h, cz - h);
        Point3d p101 = new Point3d(cx + h, cy - h, cz + h);
        Point3d p110 = new Point3d(cx + h, cy + h, cz - h);
        Point3d p111 = new Point3d(cx + h, cy + h, cz + h);

        rotatePoint(p000, rx, ry, rz, ryaw, rpitch);
        rotatePoint(p001, rx, ry, rz, ryaw, rpitch);
        rotatePoint(p010, rx, ry, rz, ryaw, rpitch);
        rotatePoint(p011, rx, ry, rz, ryaw, rpitch);
        rotatePoint(p100, rx, ry, rz, ryaw, rpitch);
        rotatePoint(p101, rx, ry, rz, ryaw, rpitch);
        rotatePoint(p110, rx, ry, rz, ryaw, rpitch);
        rotatePoint(p111, rx, ry, rz, ryaw, rpitch);


        Face[] faces = new Face[12];
        int i = 0;

        // Front (+Z)
        faces[i++] = new Face(p001, p101, p111, color);
        faces[i++] = new Face(p001, p111, p011, color);

        // Back (-Z)
        faces[i++] = new Face(p000, p110, p100, color);
        faces[i++] = new Face(p000, p010, p110, color);

        // Left (-X)
        faces[i++] = new Face(p000, p001, p011, color);
        faces[i++] = new Face(p000, p011, p010, color);

        // Right (+X)
        faces[i++] = new Face(p100, p110, p111, color);
        faces[i++] = new Face(p100, p111, p101, color);

        // Top (+Y)
        faces[i++] = new Face(p010, p011, p111, color);
        faces[i++] = new Face(p010, p111, p110, color);

        // Bottom (-Y)
        faces[i++] = new Face(p000, p100, p101, color);
        faces[i++] = new Face(p000, p101, p001, color);

        return faces;
    }


    public void mouseClicked(MouseEvent evt)
    {
    }

    /* when the user presses their mouse, they mean to shoot. however
     * they could have good aim or poor aim. If they hit their shot,
     * then the enemy they are looking at will be given a bullet that
     * will follow them (since this game uses hitscan logic for
     * bullets). If the player misses their shot then there will be a
     * bullet that goes in the direction they are facing.
     */
    public void mousePressed(MouseEvent evt)
    {
        Tung tungInView = tdpanel.getTungInView();
        int shoot = info.shoot();
        if (shoot != Information.NO_AMMO)
        {
            if (tungInView != null && tungInView.isNotPlayingDeathAnimation())
            {
                tungInView.addBullet(px, py, pz);
            }
            else
            {
                bullets.add(new Bullet(px, py, pz,
                        -Math.toRadians(pitch),
                        -Math.toRadians(yaw) + Math.PI / 2));
                info.missShot();
            }
        }
    }

    public void mouseReleased(MouseEvent evt)
    {

    }

    public void mouseEntered(MouseEvent evt)
    {
    }

    public void mouseExited(MouseEvent evt)
    {

    }

    /* When the player moves the mouse the 3D renderers camera's yaw and
     * pitch change accordingly. then the mouse is recentered
     */
    public void mouseMoved(MouseEvent evt)
    {
        int centerX = getWidth() / 2;
        int centerY = getHeight() / 2;
        int dx = evt.getX() - centerX;
        int dy = evt.getY() - centerY;
        if (!(Math.abs(dx) < 2 && Math.abs(dy) < 2))
        {
            double sensitivity = 0.3;
            yaw += dx * sensitivity;
            pitch += dy * sensitivity;
            if (pitch > 89) pitch = 89;
            if (pitch < -89) pitch = -89;
            tdpanel.setView(yaw, pitch, 0);
            Point point = getLocationOnScreen();
            robot.mouseMove(point.x + centerX, point.y + centerY);
        }
        setCursor(blankCursor);
    }

    public void mouseDragged(MouseEvent evt)
    {
    }

    public void keyTyped(KeyEvent evt)
    {

    }

    /* instead of moving the player here, the player movement is
     * updated in the gameTimer. This way the movement is smoother.
     */
    public void keyPressed(KeyEvent evt)
    {
        int key = evt.getKeyCode();
        if (key == KeyEvent.VK_W || key == KeyEvent.VK_UP) wkey = true;
        if (key == KeyEvent.VK_S || key == KeyEvent.VK_DOWN)
            skey = true;
        if (key == KeyEvent.VK_A || key == KeyEvent.VK_LEFT)
            akey = true;
        if (key == KeyEvent.VK_D || key == KeyEvent.VK_RIGHT)
            dkey = true;
        if (key == KeyEvent.VK_SPACE) spacekey = true;
        if (key == KeyEvent.VK_R) info.startReload();
        if (key == KeyEvent.VK_Q && isPractice) endGame();
        // testing only
        if (key == KeyEvent.VK_L)
        {
            for (Tung tung : tungs)
            {
                info.tungKilled();
            }
            tungs.clear();
            for (int i = 0; i < 100; i++)
            {
                info.nextWave();
            }
            info.addCoins(1000000000);
        }
    }

    /* to keep movement smooth. */
    public void keyReleased(KeyEvent evt)
    {
        int key = evt.getKeyCode();
        if (key == KeyEvent.VK_W || key == KeyEvent.VK_UP) wkey = false;
        if (key == KeyEvent.VK_S || key == KeyEvent.VK_DOWN)
            skey = false;
        if (key == KeyEvent.VK_A || key == KeyEvent.VK_LEFT)
            akey = false;
        if (key == KeyEvent.VK_D || key == KeyEvent.VK_RIGHT)
            dkey = false;
        if (key == KeyEvent.VK_SPACE) spacekey = false;
    }

    public void endGame()
    {
        stopTimers();
        if (!isPractice) info.saveRecap();
        gameCards.exit();
    }

    /* actionPerformed handles all the timers that have to do with
     * the game. comments will be put separately with and within each
     * timer
     */
    public void actionPerformed(ActionEvent evt)
    {
        /* this is the timer that will update all the stuff that
         * happens in the game. like the physics etc.
         */
        if (evt.getSource() == gameTimer)
        {
            // we get the deltatime because if for some reason the
            // game timer laggs or skips we have to do this twice.
            long currTime = Instant.now().toEpochMilli();
            double deltaTime = (int) (currTime - preTime);
            double speed = info.getSpeed().getValue() + 0.5;
            double friction = 0;
            if (wkey || akey || skey || dkey)
                friction = 0.96; // makes it
                // look like the player is speeding up when they
                // start moving
            else friction = 0.91; // has the player come to an abrupt
            // stop when they aren't moveing
            requestFocusInWindow();
            info.updateReload();
            // The Math class deals with radians. and radians are
            // also better.
            double ryaw = Math.toRadians(yaw);
            double sinyaw = Math.sin(ryaw);
            double cosyaw = Math.cos(ryaw);

            // update player position
            for (int i = 0; i < Math.ceil(deltaTime / 60); i++)
            {
                // if - if, NOT if - else
                // velocity is used instead of directly effecting the
                // player's xvalues. this is awesome because the
                // player can
                // speed up and slow down instead of suddenly moving.
                double xComponent = 0;
                double zComponent = 0;
                if (wkey) zComponent++;
                if (skey) zComponent--;
                if (akey) xComponent--;
                if (dkey) xComponent++;
                if (spacekey && jumps > 0)
                {
                    yvel = 30;
                    jumps--;
                }
                double hypo =
                        Math.sqrt(zComponent * zComponent + xComponent * xComponent);
                if (hypo != 0)
                {
                    zComponent /= hypo;
                    xComponent /= hypo;
                    xvel += zComponent * sinyaw * speed;
                    zvel += zComponent * cosyaw * speed;
                    xvel += xComponent * cosyaw * speed;
                    zvel -= xComponent * sinyaw * speed;
                }

                // necessary because otherwise the player will never
                // slow
                // down, only infinitely speed up.
                xvel *= friction;
                zvel *= friction;

                // gravity
                yvel -= 1;

                // floor detection
                if (py < 100)
                {
                    yvel = 0;
                    py = 100;
                    jumps = 1;
                }

                px += (int) xvel;
                py += (int) yvel;
                pz += (int) zvel;

                // this is for the stats. There is a game stat called
                // "distance traveled"
                info.addDistance(Math.sqrt(xvel * xvel + zvel * zvel));

                // bounding the player inside the map so they don't
                // cross the walls
                px = Math.min(px, floorSize / 2 - floorHalf);
                px = Math.max(px, -floorSize / 2 + floorHalf);
                pz = Math.min(pz, floorSize / 2 - 3 * floorHalf);
                pz = Math.max(pz, -floorSize / 2 - floorHalf);

                updateTungs();
                updateBullets();
            }

            preTime = Instant.now().toEpochMilli();

            // calculating the position of the camera. it's pretty
            // wonky but its still kinda cool
            double ryawCam = Math.toRadians(yaw);
            double rpitchCam = Math.toRadians(pitch);

            double sinYawCam = Math.sin(ryawCam);
            double cosYawCam = Math.cos(ryawCam);
            double sinPitchCam = Math.sin(rpitchCam);
            double cosPitchCam = Math.cos(rpitchCam);

            double fxCam = sinYawCam * cosPitchCam;
            double fyCam = -sinPitchCam;
            double fzCam = cosYawCam * cosPitchCam;

            int distance = 500;

            int newx = (int) (px - fxCam * distance);
            int newy = (int) (py - fyCam * distance + 40);
            int newz = (int) (pz - fzCam * distance);

            newx = Math.min(newx, floorSize / 2 - floorHalf);
            newx = Math.max(newx, -floorSize / 2 + floorHalf);
            newz = Math.min(newz, floorSize / 2 - floorHalf);
            newz = Math.max(newz, -floorSize / 2 + floorHalf);
            newy = Math.max(newy, 40);

            // move position of the camera
            tdpanel.setLocation(newx, newy, newz);

            if (tungs.size() == 0 && !isPractice)
            {
                info.addHealth(info.getMaxHealth());
                gameCards.showQuiz();
                stopTimers();
            }
            if (!isPractice && info.getHealth() <= 0)
            {
                endGame();
            }

        }
        // if the player is not getting many frames per second, degrade
        // the quality. but if they are geting a substantial amount of
        // frames then make the quality etter.
        else if (evt.getSource() == fpsTimer)
        {
            framecounter /= (double) fpsTimer.getDelay() / 1000;
            int targetFPS = 14;
            if (framecounter > targetFPS && tdpanel.getResolution() > 1)
                tdpanel.setResolution(Math.max(tdpanel.getResolution() - (((int) framecounter - targetFPS) / 12), 1));
            else if (framecounter < targetFPS)
                tdpanel.setResolution(tdpanel.getResolution() + ((targetFPS - (int) framecounter) / 3));
            if (tdpanel.getResolution() < 1) tdpanel.setResolution(1);
            framecounter = 0;
            tdpanel.setResolution(Math.max(3, tdpanel.getResolution()));
        }
        // renders and then repaints the screen.
        else if (evt.getSource() == paintTimer)
        {
            if (isPainting) return;
            isPainting = true;
            updatePlayer();
            tdpanel.fillScreen();
            framecounter++;
            repaint();
            isPainting = false;
        }
        // regenerates the user's health. their regeneration can be
        // upgraded in the upgrades panel.
        else if (evt.getSource() == regenTimer)
        {
            info.addHealth(info.getRegeneration().getValue());
        }
        // at the start of the game portion after the upgrades panel,
        // the player gets a portion of a second to process what they
        // are seeing
        else if (evt.getSource() == startGameTimerTimer)
        {
            preTime = Instant.now().toEpochMilli();
            gameTimer.start();
            info.addHealth(info.getMaxHealth());
            startGameTimerTimer.stop();
        }
    }

    /* updateTungs goes through all the enemies and updates their
     * position, their faces, and whatever else the tung does when it
     * updates. It also updates the bullets that are targeted towards
     * the tung, and deletes all the dead tungs. if there are 0 bullets
     * and the player has no ammo left, then set the player's health to
     * 0 because there is no way for them to win.
     */
    public void updateTungs()
    {
        tungFaces.clear();
        bulletFaces.clear();
        int numBullets = 0;
        boolean[] markedForDelete = new boolean[tungs.size()];
        for (int i = 0; i < tungs.size(); i++)
        {
            Tung tung = tungs.get(i);
            tung.update(px, pz, floorSize, floorHalf, isPractice);
            numBullets += tung.updateBullets(info, px, pz, isPractice);
            if (tung.isDead()) markedForDelete[i] = true;
            else
            {
                tungFaces.addAll(tung.getModel());
                bulletFaces.addAll(tung.getBulletFaces());
                if (tung.canAttack())
                {
                    info.doDamage(1);
                }
            }
        }
        for (int i = tungs.size() - 1; i >= 0; i--)
        {
            if (markedForDelete[i])
            {
                tungs.remove(i);
                if (isPractice) addTung();
            }
        }

        if (numBullets == 0 && info.getAmmo() == 0 && info.getMagAmmo() == 0)
            info.doDamage(info.getMaxHealth());
    }

    /* adds a Tung(aka Tung if there was any confusion) to the
     * game */
    private void addTung()
    {
        tungs.add(new Tung(floorSize, tungModel, tungArmModel));
    }

    /* updates all the bullets that the player missed and adds their
     * faces to the game.
     */
    public void updateBullets()
    {
        int attackRange = (int) info.getAttackRange().getValue();
        for (int i = bullets.size() - 1; i >= 0; i--)
        {
            Bullet bullet = bullets.get(i);
            bullet.update(attackRange, floorSize);
            if (bullet.isInvalid()) bullets.remove(i);
            else
            {
                bulletFaces.addAll(Arrays.asList(bullet.getFaces()));
            }
        }
    }

    /* updates the faces that have to do with the player. It creates the
     * cubes and rotates/translates them.
     */
    public void updatePlayer()
    {
        playerFaces.clear();

        ArrayList<Face[]> cubes = new ArrayList<>();

        double ryaw = Math.toRadians(yaw);

        double leftX = -Math.sin(ryaw);
        double leftZ = Math.cos(ryaw);

        double offset = 100;
        double offsetX = leftX * offset;
        double offsetZ = leftZ * offset;

        cubes.add(makeCube(Color.BLUE, px + offsetX, py - 25,
                pz + offsetZ, 25, px, py - 100, pz, -ryaw, 0));
        cubes.add(makeCube(Color.RED, px + offsetX, py - 75,
                pz + offsetZ, 25, px, py - 100, pz, -ryaw, 0));
        for (int y = -40; y >= -70; y -= 10)
        {
            // the renderer doesn't apply shading to colors that are
            // 0, 255, 0 because thats the color of the health bar.
            // and we want shading for these cubes(wich are the arms)
            // so they are 0, 254, 0 instead
            cubes.add(makeCube(new Color(0, 254, 0),
                    px - 30 + offsetX, py + y, pz + offsetZ, 10, px,
                    py - 100, pz, -ryaw, 0));
            cubes.add(makeCube(new Color(0, 254, 0),
                    px + 30 + offsetX, py + y, pz + offsetZ, 10, px,
                    py - 100, pz, -ryaw, 0));
        }

        for (Face[] cube : cubes)
        {
            playerFaces.addAll(Arrays.asList(cube));
        }
    }

    /* rotates a point about another point */
    private void rotatePoint(Point3d p, double cx, double cy,
                             double cz, double ryaw, double rpitch)
    {
        double x = p.x - cx;
        double y = p.y - cy;
        double z = p.z - cz;

        // Yaw (Y-axis rotation)
        double cosy = Math.cos(ryaw);
        double siny = Math.sin(ryaw);
        double x1 = x * cosy - z * siny;
        double z1 = x * siny + z * cosy;

        // Pitch (X-axis rotation)
        double cosp = Math.cos(rpitch);
        double sinp = Math.sin(rpitch);
        double y1 = y * cosp - z1 * sinp;
        double z2 = y * sinp + z1 * cosp;

        p.x = x1 + cx;
        p.y = y1 + cy;
        p.z = z2 + cz;
    }

    /* makes a 3d point. nothing else. it doesn't mine bitcoin or
     * anything */
    public static Point3d makePoint3d(int x, int y, int z)
    {
        return new Point3d(x, y, z);
    }
}
