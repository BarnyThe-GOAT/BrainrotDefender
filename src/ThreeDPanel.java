/* Arnav Jaiswal
 * 4-23-2026
 * ThreeDPanel.java
 * This class does all the rendering. give it faces, the x, y, z
 * coordinate of the player, resolution, FOV, yaw, pitch, and roll, and
 * it will display pixels to the screen.
 * DONE
 */

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Graphics;
import java.util.ArrayList;
import java.util.List;

public class ThreeDPanel extends JPanel
{
    private int camx, camy, camz; // position of the camera
    private double yaw, pitch, roll; // rotation of the camera
    private double FOV; // fov of the camera in degrees
    private int resolution; // width of each pixel
    private int frameResolution; // the resolution of the current frame
    private Color[][] zBufferColors; // colors of each pixel
    private double[][] zBufferDepth; // distance to each point/pixel
    public ArrayList<ArrayList<Face>> faceGroups; // groups of faces
    // to be rendered
    private Tung tungInView; // the Tung that the player is
    // looking at. It is null if the player isn't looking at one.
    private Color skyColor; // field variable because it isn't optimal
    // to create a new Color object 100s of times per second

    public ThreeDPanel()
    {
        camx = camy = camz = 0;
        yaw = pitch = roll = 0;
        FOV = 90;
        resolution = 1;
        zBufferColors = null;
        zBufferDepth = null;
        faceGroups = new ArrayList<>();
        tungInView = null;
        frameResolution = resolution;
        skyColor = new Color(105, 123, 158);
    }

    /* changes the location of the camera */
    public void setLocation(int x, int y, int z)
    {
        camx = x;
        camy = y;
        camz = z;
    }

    /* changes the orientation of the camera/the direction the camera
     * is facing
     */
    public void setView(double yawIn, double pitchIn, double rollIn)
    {
        yaw = yawIn;
        pitch = pitchIn;
        roll = rollIn;
    }

    /* returns the size of each pixel */
    public int getResolution()
    {
        return resolution;
    }

    /* changes how big each pixel is */
    public void setResolution(int resolutionIn)
    {
        resolution = resolutionIn;
    }

    /* gives the renderer a reference to an ArrayList containing all
     * the faces that need to be rendered.
     */
    public void setFaceGroups(ArrayList<ArrayList<Face>> faceGroupsIn)
    {
        faceGroups = faceGroupsIn;
    }

    /* Transforms a point in world space into camera space. Done by
     * translating the point so camera is at origin. Then it applies the
     * yaw, pitch, and roll rotations.
     */
    private Point3d rotatePoint(Point3d p)
    {
        double x = p.getX() - camx;
        double y = p.getY() - camy;
        double z = p.getZ() - camz;

        double yawRad = -Math.toRadians(yaw);
        double pitchRad = -Math.toRadians(pitch);
        double rollRad = -Math.toRadians(roll);

        double cosY = Math.cos(yawRad);
        double sinY = Math.sin(yawRad);
        double yawRotatedX = cosY * x + sinY * z;
        double yawRotatedZ = -sinY * x + cosY * z;

        double cosP = Math.cos(pitchRad);
        double sinP = Math.sin(pitchRad);
        double pitchRotatedY = cosP * y - sinP * yawRotatedZ;
        double pitchRotatedZ = sinP * y + cosP * yawRotatedZ;

        double cosR = Math.cos(rollRad);
        double sinR = Math.sin(rollRad);
        double rollRotatedX = cosR * yawRotatedX - sinR * pitchRotatedY;
        double rollRotatedY = sinR * yawRotatedX + cosR * pitchRotatedY;

        return new Point3d(rollRotatedX, rollRotatedY, pitchRotatedZ);
    }

    /* Renders the z-buffer to the screen, each item represents a
     * square with side length resolution.
     */
    protected void paintComponent(Graphics g)
    {
        super.paintComponent(g);

        if (zBufferColors != null)
        {
            int bufferWidth = zBufferColors.length;
            int bufferHeight = (bufferWidth > 0) ?
                    zBufferColors[0].length : 0;

            for (int x = 0; x < bufferWidth; x += frameResolution)
            {
                for (int y = 0; y < bufferHeight; y += frameResolution)
                {
                    Color pixelColor = zBufferColors[x][y];
                    if (pixelColor != null)
                    {
                        g.setColor(pixelColor);
                        g.fillRect(x, y, frameResolution,
                                frameResolution);
                    }
                }
            }
        }
    }

    /* makes a point in 3d space. it contains an x, y, and z
     * coordinate
     */
    public Point3d makePoint3d(int x, int y, int z)
    {
        return new Point3d(x, y, z);
    }

    /* Performs 3D rasterization. It initializes z-buffers, rotates
     * faces into camera space, clips triangles against plains, then
     * rasterize each triangle using barycentric coordinates.
     * then it does some simple shading based on the distance from the
     * camera.
     */
    public void fillScreen()
    {
        frameResolution = resolution;
        int width = getWidth();
        int height = getHeight();
        tungInView = null;

        // there are no pixels that need to be rendered
        if (width <= 0 || height <= 0) return;

        // initializing the zBuffer arrays for the first time or when
        // the screen is resized
        if (zBufferDepth == null || zBufferColors == null || zBufferDepth.length != width || zBufferDepth[0].length != height)
        {
            zBufferDepth = new double[width][height];
            zBufferColors = new Color[width][height];
        }

        // resetting the zBuffer arrays to their default values
        for (int x = 0; x < width; x++)
        {
            for (int y = 0; y < height; y++)
            {
                zBufferDepth[x][y] = Double.NEGATIVE_INFINITY;
                zBufferColors[x][y] = skyColor;
            }
        }

        // case when there is no faces to render, just fill with a
        // blank screen
        if (faceGroups.isEmpty())
        {
            for (int x = 0; x < width; x++)
            {
                for (int y = 0; y < height; y++)
                {
                    zBufferColors[x][y] = skyColor;
                    zBufferDepth[x][y] = 0;
                }
            }
            return;
        }

        // Fixed world-space directional light
        // basically, for each face shading is calculated based on the
        // direction the face is facing towards. so lightX, lightY,
        // lightZ represent a vector. Face brightness is determined by
        // the dot product between the normal of the face and this
        // vector
        double lightX = 0.15;
        double lightY = -1;
        double lightZ = 0.15;

        // the 'light vector' should only be 1 unit long.
        double lightLength =
                Math.sqrt(lightX * lightX + lightY * lightY + lightZ * lightZ);

        lightX /= lightLength;
        lightY /= lightLength;
        lightZ /= lightLength;

        double small = 1e-6;
        // after translating and rotating all the faces so that the
        // camera is at the center, 'near' is the z distance from the
        // camera to the closest point on the near plane
        // btw: z is back-front, x is left-right, y is down-up
        double near = 50.0;
        double halfW = width / (2.0 * FOV);
        double halfH = height / (2.0 * FOV);
        // there are groups of faces in the faceGroups ArrayList so that
        // each group(for example the player group) can be managed
        // individually in the game class(since the game class has
        // references to each of these groups)
        for (ArrayList<Face> group : faceGroups)
        {
            if (!group.isEmpty())
            {
                // looping through each face
                for (Face face : group)
                {
                    Point3d p1 = face.getP1();
                    Point3d p2 = face.getP2();
                    Point3d p3 = face.getP3();
                    // moves the point from world space to 'camera
                    // space'
                    Point3d r1 = rotatePoint(p1);
                    Point3d r2 = rotatePoint(p2);
                    Point3d r3 = rotatePoint(p3);

                    // you know what a frustum is, this checks if the
                    // triangle is outside of that frustum.
                    if (!isTriangleOutsideFrustum(r1, r2, r3, near,
                            halfW, halfH))
                    {
                        // sometimes, some portion of the triangle is
                        // outside the frustum. if it is, then it
                        // gets split into multiple triangles.
                        List<Point3d[]> triangles =
                                clipTriangleNear(r1, r2, r3, near);
                        if (triangles.isEmpty()) continue;

                        triangles = clipAgainstLeftPlane(triangles,
                                halfW);
                        triangles = clipAgainstRightPlane(triangles,
                                halfW);
                        triangles = clipAgainstBottomPlane(triangles,
                                halfH);
                        triangles = clipAgainstTopPlane(triangles,
                                halfH);

                        if (triangles.isEmpty()) continue;

                        // now I loop through all the new triangles
                        // that have potentially been created. there
                        // could be one or more.
                        for (Point3d[] tri : triangles)
                        {
                            // convert the 3 points that technically
                            // represent a triangle into a Face(which
                            // is always a triangle)
                            Face clippedFace = new Face(tri[0],
                                    tri[1], tri[2], face.getColor(),
                                    face.isTung(), face.getTung());
                            // these are the individual points of the
                            // face
                            Point3d cr1 = tri[0];
                            Point3d cr2 = tri[1];
                            Point3d cr3 = tri[2];

                            // Once I have the 3 points of the face,
                            // it is possible to calculate the exact
                            // point of where it will be visible on the
                            // screen. This outputs a 2d Point
                            Point2d p2d1 = cr1.renderPoint(FOV, 0, 0,
                                    0, width, height);
                            Point2d p2d2 = cr2.renderPoint(FOV, 0, 0,
                                    0, width, height);
                            Point2d p2d3 = cr3.renderPoint(FOV, 0, 0,
                                    0, width, height);
                            if (p2d1 == null || p2d2 == null || p2d3 == null)
                                continue;

                            double x1 = p2d1.getX();
                            double y1 = p2d1.getY();
                            double x2 = p2d2.getX();
                            double y2 = p2d2.getY();
                            double x3 = p2d3.getX();
                            double y3 = p2d3.getY();
                            // once I have the 3 points of the 2d
                            // triangle, the bounding box of where all
                            // the points inside the triangle can be
                            // calculated. inside the bounding box,
                            // half the points are inside the triangle
                            // and half of them are outside the triangle
                            int minX = Math.max(0,
                                    (int) Math.floor(Math.min(x1,
                                            Math.min(x2, x3))));
                            int maxX = Math.min(width - 1,
                                    (int) Math.ceil(Math.max(x1,
                                            Math.max(x2, x3))));
                            int minY = Math.max(0,
                                    (int) Math.floor(Math.min(y1,
                                            Math.min(y2, y3))));
                            int maxY = Math.min(height - 1,
                                    (int) Math.ceil(Math.max(y1,
                                            Math.max(y2, y3))));

                            double darkness = 1.0;

                            // On top of each Tung(the enemy), there is
                            // a health bar that changes size based on
                            // how much health they have. the color of
                            // this health bar is (R: 0, G: 255, B: 0)
                            // and I don't want to add shaders to that
                            // health bar, so if the faces color is the
                            // same color as the health bar, skip adding
                            // shaders
                            // It is also like that with the bullets.
                            // Bullets color is Color.YELLOW, and I
                            // don't want shading on them to make them
                            // more visible
                            if (!face.getColor().equals(new Color(0,
                                    255, 0)) && !face.getColor().equals(Color.YELLOW))
                            {
                                // Compute normals of the face in world
                                // space, NOT CAMERA SPACE
                                double ax = p2.getX() - p1.getX();
                                double ay = p2.getY() - p1.getY();
                                double az = p2.getZ() - p1.getZ();

                                double bx = p3.getX() - p1.getX();
                                double by = p3.getY() - p1.getY();
                                double bz = p3.getZ() - p1.getZ();

                                double nx = ay * bz - az * by;
                                double ny = az * bx - ax * bz;
                                double nz = ax * by - ay * bx;

                                double normalLength =
                                        Math.sqrt(nx * nx + ny * ny + nz * nz);

                                if (normalLength != 0)
                                {
                                    nx /= normalLength;
                                    ny /= normalLength;
                                    nz /= normalLength;
                                }

                                // The normal of the face is basically
                                // the direction it is facing it.
                                // However, when creating models by
                                // hand, you can use the exact same
                                // points and sometimes the normal
                                // is facing up or down. (a face using
                                // Points A, B, C vs a face using
                                // points A, C, B) So if it is facing
                                // downwards, I'll treat it the same as
                                // if it was facing upwards. that way
                                // it doesn't look weird that some faces
                                // aren't visible cause they have no
                                // light.
                                if (ny > 0)
                                {
                                    nx *= -1;
                                    ny *= -1;
                                    nz *= -1;
                                }


                                darkness =
                                        nx * lightX + ny * lightY + nz * lightZ;

                                // Ambient lighting
                                darkness = 0.25 + darkness * 0.75;

                                // Makes sure that it doesn't get too
                                // dark or too bright
                                if (darkness < 0.3)
                                {
                                    darkness = 0.3;
                                }

                                if (darkness > 1.0)
                                {
                                    darkness = 1.0;
                                }
                            }

                            // What just happened was per-face shading,
                            // the same shading is applied to the entire
                            // face. Now, I will loop through each pixel
                            // in the bounding box created before and
                            // see if it is inside the triangle. If it
                            // is, then I will do stuff.
                            for (int pxScreen =
                                 minX - (minX % frameResolution); pxScreen <= maxX; pxScreen += frameResolution)
                            {
                                for (int pyScreen =
                                     minY - (minY % frameResolution); pyScreen <= maxY; pyScreen += frameResolution)
                                {
                                    // this gets the center of the
                                    // current pixel that is being
                                    // rasterized
                                    double pxCenter =
                                            pxScreen + frameResolution / 2.0;
                                    double pyCenter =
                                            pyScreen + frameResolution / 2.0;
                                    // this computes the barycentric
                                    // coordinates of that pixel in
                                    // in relation to the 3 points of
                                    // the triangle being rasterized
                                    double[] bary =
                                            computeBarycentric(pxCenter, pyCenter, x1, y1, x2, y2, x3, y3);
                                    double alpha = bary[0];
                                    double beta = bary[1];
                                    double gamma = bary[2];
                                    // checks if the point is inside the
                                    // triangle
                                    if (alpha >= -small && beta >= -small && gamma >= -small)
                                    {
                                        double invZ1 = 1.0 / cr1.getZ();
                                        double invZ2 = 1.0 / cr2.getZ();
                                        double invZ3 = 1.0 / cr3.getZ();

                                        // used for checking the
                                        // distance the point is from
                                        // the camera
                                        double invZInterp =
                                                alpha * invZ1 + beta * invZ2 + gamma * invZ3;

                                        int clampX = Math.max(0,
                                                Math.min(width - 1,
                                                        pxScreen));
                                        int clampY = Math.max(0,
                                                Math.min(height - 1,
                                                        pyScreen));

                                        // checks if it is the closest
                                        // point to the camera at that
                                        // pixel of the screen
                                        if (invZInterp > zBufferDepth[clampX][clampY])
                                        {
                                            zBufferDepth[clampX][clampY] = invZInterp;

                                            double zInterp =
                                                    1.0 / invZInterp;
                                            double xInterp =
                                                    alpha * cr1.getX() + beta * cr2.getX() + gamma * cr3.getX();
                                            double yInterp =
                                                    alpha * cr1.getY() + beta * cr2.getY() + gamma * cr3.getY();

                                            Color color =
                                                    clippedFace.getColor();

                                            // adds shaders to the color
                                            int red =
                                                    (int) (color.getRed() * darkness);
                                            int green =
                                                    (int) (color.getGreen() * darkness);
                                            int blue =
                                                    (int) (color.getBlue() * darkness);
                                            if (red < 0) red = 0;
                                            if (green < 0) green = 0;
                                            if (blue < 0) blue = 0;
                                            if (red > 255) red = 255;
                                            if (green > 255)
                                                green = 255;
                                            if (blue > 255) blue = 255;
                                            zBufferColors[clampX][clampY] = new Color(red, green, blue);

                                            // basically aim assist
                                            // so if you are close,
                                            // you make your shot.
                                            // its for people who are
                                            // bad at shooting
                                            double screenCenterX =
                                                    width / 2.0;
                                            double screenCenterY =
                                                    height / 2.0;

                                            double toleranceX =
                                                    width * 0.08;
                                            double toleranceY =
                                                    height * 0.08;

                                            boolean insideTargetArea
                                                    =
                                                    pxCenter >= screenCenterX - toleranceX && pxCenter <= screenCenterX + toleranceX && pyCenter >= screenCenterY - toleranceY && pyCenter <= screenCenterY + toleranceY;

                                            if (insideTargetArea && clippedFace.isTung() && clippedFace.getTung().isNotPlayingDeathAnimation())
                                            {
                                                // this is where the
                                                // program
                                                // understands what
                                                // enemy you are
                                                // looking at
                                                tungInView =
                                                        clippedFace.getTung();
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    /* the TungInView is the enemy object that the player is looking at
     * the game class needs it to know what Tung to shoot */
    public Tung getTungInView()
    {
        return tungInView;
    }

    /* Checks if a triangle is completely outside the view frustum.
     */
    private boolean isTriangleOutsideFrustum(Point3d a, Point3d b,
                                             Point3d c, double near,
                                             double halfW, double halfH)
    {
        // Checking if the triangle is closer than the near plane
        // This only checks through the z direction, if it is closer
        // than the
        // near plane, then it is outside the frustum.
        if (a.getZ() < near && b.getZ() < near && c.getZ() < near)
            return true;

        // similar for the Left plane
        if (a.getX() < -a.getZ() * halfW && b.getX() < -b.getZ() * halfW && c.getX() < -c.getZ() * halfW)
            return true;

        // same for the Right plane
        if (a.getX() > a.getZ() * halfW && b.getX() > b.getZ() * halfW && c.getX() > c.getZ() * halfW)
            return true;

        // Bottom plane
        if (a.getY() < -a.getZ() * halfH && b.getY() < -b.getZ() * halfH && c.getY() < -c.getZ() * halfH)
            return true;

        // Top plane
        if (a.getY() > a.getZ() * halfH && b.getY() > b.getZ() * halfH && c.getY() > c.getZ() * halfH)
            return true;


        return false;
    }

    /* Computes the barycentric coordinates of a point
     */
    private double[] computeBarycentric(double px, double py,
                                        double x1, double y1,
                                        double x2, double y2,
                                        double x3, double y3)
    {
        double denom = (y2 - y3) * (x1 - x3) + (x3 - x2) * (y1 - y3);
        if (denom == 0) return new double[]{-1, -1, -1};
        double alpha =
                ((y2 - y3) * (px - x3) + (x3 - x2) * (py - y3)) / denom;
        double beta =
                ((y3 - y1) * (px - x3) + (x1 - x3) * (py - y3)) / denom;
        double gamma = 1.0 - alpha - beta;
        return new double[]{alpha, beta, gamma};
    }

    /* Clips a triangle against the near clipping plane, and returns
     * a number of triangles based on the clipping.
     */
    private List<Point3d[]> clipTriangleNear(Point3d a, Point3d b,
                                             Point3d c, double near)
    {
        List<Point3d[]> result = new ArrayList<>();

        List<Point3d> inside = new ArrayList<>();
        List<Point3d> outside = new ArrayList<>();

        Point3d[] pts = new Point3d[]{a, b, c};
        for (Point3d p : pts)
        {
            if (p.getZ() >= near) inside.add(p);
            else outside.add(p);
        }

        if (inside.size() == 0)
        {
            return result;
        }

        if (inside.size() == 3)
        {
            result.add(new Point3d[]{a, b, c});
            return result;
        }

        if (inside.size() == 1 && outside.size() == 2)
        {
            Point3d i0 = inside.get(0);
            Point3d o0 = outside.get(0);
            Point3d o1 = outside.get(1);

            Point3d i1 = intersectNear(i0, o0, near);
            Point3d i2 = intersectNear(i0, o1, near);

            result.add(new Point3d[]{i0, i1, i2});
            return result;
        }

        if (inside.size() == 2 && outside.size() == 1)
        {
            Point3d i0 = inside.get(0);
            Point3d i1 = inside.get(1);
            Point3d o0 = outside.get(0);

            Point3d i2 = intersectNear(i0, o0, near);
            Point3d i3 = intersectNear(i1, o0, near);

            result.add(new Point3d[]{i0, i1, i2});
            result.add(new Point3d[]{i1, i3, i2});
            return result;
        }

        return result;
    }

    /* returns the intersection point of line segment AB and the near
     * plane
     */
    private Point3d intersectNear(Point3d a, Point3d b, double near)
    {
        double t = (near - a.getZ()) / (b.getZ() - a.getZ());
        double x = a.getX() + t * (b.getX() - a.getX());
        double y = a.getY() + t * (b.getY() - a.getY());
        return new Point3d(x, y, near);
    }

    /* Clips a triangle against the left clipping plane, and returns
     * a number of triangles based on the clipping.
     */
    private List<Point3d[]> clipAgainstLeftPlane(List<Point3d[]> triangles, double halfW)
    {
        List<Point3d[]> result = new ArrayList<>();
        for (Point3d[] tri : triangles)
        {
            List<Point3d> inside = new ArrayList<>();
            List<Point3d> outside = new ArrayList<>();
            for (Point3d p : tri)
            {
                if (p.getX() >= -p.getZ() * halfW) inside.add(p);
                else outside.add(p);
            }
            if (inside.size() == 0) continue;
            if (inside.size() == 3)
            {
                result.add(tri);
                continue;
            }
            if (inside.size() == 1)
            {
                Point3d i0 = inside.get(0), o0 = outside.get(0), o1 =
                        outside.get(1);
                double da0 = i0.getX() + i0.getZ() * halfW;
                double db0 = o0.getX() + o0.getZ() * halfW;
                double db1 = o1.getX() + o1.getZ() * halfW;
                result.add(new Point3d[]{i0, intersectPlane(i0, o0,
                        da0, db0), intersectPlane(i0, o1, da0, db1)});
            }
            if (inside.size() == 2)
            {
                Point3d i0 = inside.get(0), i1 = inside.get(1), o0 =
                        outside.get(0);
                double da0 = i0.getX() + i0.getZ() * halfW;
                double da1 = i1.getX() + i1.getZ() * halfW;
                double db0 = o0.getX() + o0.getZ() * halfW;
                Point3d i2 = intersectPlane(i0, o0, da0, db0);
                Point3d i3 = intersectPlane(i1, o0, da1, db0);
                result.add(new Point3d[]{i0, i1, i2});
                result.add(new Point3d[]{i1, i3, i2});
            }
        }
        return result;
    }

    /* Clips a triangle against the right clipping plane, and returns
     * a number of triangles based on the clipping.
     */
    private List<Point3d[]> clipAgainstRightPlane(List<Point3d[]> triangles, double halfW)
    {
        List<Point3d[]> result = new ArrayList<>();
        for (Point3d[] tri : triangles)
        {
            List<Point3d> inside = new ArrayList<>();
            List<Point3d> outside = new ArrayList<>();
            for (Point3d p : tri)
            {
                if (p.getX() <= p.getZ() * halfW) inside.add(p);
                else outside.add(p);
            }
            if (inside.size() == 0) continue;
            if (inside.size() == 3)
            {
                result.add(tri);
                continue;
            }
            if (inside.size() == 1)
            {
                Point3d i0 = inside.get(0), o0 = outside.get(0), o1 =
                        outside.get(1);
                double da0 = i0.getZ() * halfW - i0.getX();
                double db0 = o0.getZ() * halfW - o0.getX();
                double db1 = o1.getZ() * halfW - o1.getX();
                result.add(new Point3d[]{i0, intersectPlane(i0, o0,
                        da0, db0), intersectPlane(i0, o1, da0, db1)});
            }
            if (inside.size() == 2)
            {
                Point3d i0 = inside.get(0), i1 = inside.get(1), o0 =
                        outside.get(0);
                double da0 = i0.getZ() * halfW - i0.getX();
                double da1 = i1.getZ() * halfW - i1.getX();
                double db0 = o0.getZ() * halfW - o0.getX();
                Point3d i2 = intersectPlane(i0, o0, da0, db0);
                Point3d i3 = intersectPlane(i1, o0, da1, db0);
                result.add(new Point3d[]{i0, i1, i2});
                result.add(new Point3d[]{i1, i3, i2});
            }
        }
        return result;
    }

    /* Clips a triangle against the bottom clipping plane, and returns
     * a number of triangles based on the clipping.
     */
    private List<Point3d[]> clipAgainstBottomPlane(List<Point3d[]> triangles, double halfH)
    {
        List<Point3d[]> result = new ArrayList<>();
        for (Point3d[] tri : triangles)
        {
            List<Point3d> inside = new ArrayList<>();
            List<Point3d> outside = new ArrayList<>();
            for (Point3d p : tri)
            {
                if (p.getY() >= -p.getZ() * halfH) inside.add(p);
                else outside.add(p);
            }
            if (inside.size() == 0) continue;
            if (inside.size() == 3)
            {
                result.add(tri);
                continue;
            }
            if (inside.size() == 1)
            {
                Point3d i0 = inside.get(0), o0 = outside.get(0), o1 =
                        outside.get(1);
                double da0 = i0.getY() + i0.getZ() * halfH;
                double db0 = o0.getY() + o0.getZ() * halfH;
                double db1 = o1.getY() + o1.getZ() * halfH;
                result.add(new Point3d[]{i0, intersectPlane(i0, o0,
                        da0, db0), intersectPlane(i0, o1, da0, db1)});
            }
            if (inside.size() == 2)
            {
                Point3d i0 = inside.get(0), i1 = inside.get(1), o0 =
                        outside.get(0);
                double da0 = i0.getY() + i0.getZ() * halfH;
                double da1 = i1.getY() + i1.getZ() * halfH;
                double db0 = o0.getY() + o0.getZ() * halfH;
                Point3d i2 = intersectPlane(i0, o0, da0, db0);
                Point3d i3 = intersectPlane(i1, o0, da1, db0);
                result.add(new Point3d[]{i0, i1, i2});
                result.add(new Point3d[]{i1, i3, i2});
            }
        }
        return result;
    }

    /* Clips a triangle against the top clipping plane, and returns
     * a number of triangles based on the clipping.
     */
    private List<Point3d[]> clipAgainstTopPlane(List<Point3d[]> triangles, double halfH)
    {
        List<Point3d[]> result = new ArrayList<>();
        for (Point3d[] tri : triangles)
        {
            List<Point3d> inside = new ArrayList<>();
            List<Point3d> outside = new ArrayList<>();
            for (Point3d p : tri)
            {
                if (p.getY() <= p.getZ() * halfH) inside.add(p);
                else outside.add(p);
            }
            if (inside.size() == 0) continue;
            if (inside.size() == 3)
            {
                result.add(tri);
                continue;
            }
            if (inside.size() == 1)
            {
                Point3d i0 = inside.get(0), o0 = outside.get(0), o1 =
                        outside.get(1);
                double da0 = i0.getZ() * halfH - i0.getY();
                double db0 = o0.getZ() * halfH - o0.getY();
                double db1 = o1.getZ() * halfH - o1.getY();
                result.add(new Point3d[]{i0, intersectPlane(i0, o0,
                        da0, db0), intersectPlane(i0, o1, da0, db1)});
            }
            if (inside.size() == 2)
            {
                Point3d i0 = inside.get(0), i1 = inside.get(1), o0 =
                        outside.get(0);
                double da0 = i0.getZ() * halfH - i0.getY();
                double da1 = i1.getZ() * halfH - i1.getY();
                double db0 = o0.getZ() * halfH - o0.getY();
                Point3d i2 = intersectPlane(i0, o0, da0, db0);
                Point3d i3 = intersectPlane(i1, o0, da1, db0);
                result.add(new Point3d[]{i0, i1, i2});
                result.add(new Point3d[]{i1, i3, i2});
            }
        }
        return result;
    }

    /* returns the point of intersection between line segment AB and any
     * plane */
    private Point3d intersectPlane(Point3d a, Point3d b, double da,
                                   double db)
    {
        double t = da / (da - db);
        double x = a.getX() + t * (b.getX() - a.getX());
        double y = a.getY() + t * (b.getY() - a.getY());
        double z = a.getZ() + t * (b.getZ() - a.getZ());
        return new Point3d(x, y, z);
    }
}
