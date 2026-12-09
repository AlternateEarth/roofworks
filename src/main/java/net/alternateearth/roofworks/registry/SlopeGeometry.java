package net.alternateearth.roofworks.registry;

import java.util.ArrayList;
import java.util.List;

/**
 * The true geometry of every slope shape - a real sloped face with real triangles at its sides - as
 * mapping-free polygons, turned into each Minecraft version's quads by the client's slope models
 * ({@code client/SlopeBakedModel}, {@code client/SlopeBlockStateModel}).
 *
 * <p>A model file can only hold boxes, so the JSON slope models fake the triangles with a staircase
 * of 1px layers under a thin rotated pane, which shows as a stepped, lipped edge at the gable ends.
 * These polygons replace that at render time. The JSON models stay as the fallback, for items,
 * and as the source of the texture.
 *
 * <p>Shapes are built in the frame of the models (rising towards +X like vanilla's east-facing
 * stairs; corners also towards +Z, as vanilla's {@code *_right} stair corners) and turned with the
 * blockstate's rotation ({@link SlopeShapes#quarterTurns}). Texture coordinates follow the JSON
 * models', so textures still meet straight slopes, corners and full blocks the same way.
 */
public final class SlopeGeometry {

    /** Face directions, in the order of Minecraft's {@code Direction} enum (the same in every mapping). */
    public static final int DOWN = 0, UP = 1, NORTH = 2, SOUTH = 3, WEST = 4, EAST = 5;

    /**
     * One quad. {@code pos} is 4 vertices x (x, y, z) in block units (0-1); {@code uv} is 4 x (u, v)
     * in texture pixels (0-16); {@code face} is the direction it is shaded as (sloped faces count as
     * up, or down when upside down); {@code cull} is the side whose full neighbour hides it, or -1;
     * {@code normal} is its true unit normal. A triangle repeats its last vertex.
     */
    public record Quad(float[] pos, float[] uv, int face, int cull, float[] normal) { }

    private interface Uv {
        float[] at(float x, float y, float z);
    }

    // The JSON models' texture projections: the sloped faces as in slope_template() and
    // slope_corner_template() (face A rises towards +X, face B towards +Z), flat faces as vanilla's
    // default per-face UVs.
    private static final Uv SLOPE_A = (x, y, z) -> new float[]{z, 16 - x};
    private static final Uv SLOPE_B = (x, y, z) -> new float[]{16 - x, 16 - z};
    private static final Uv[] FLAT = {
            (x, y, z) -> new float[]{x, 16 - z},        // down
            (x, y, z) -> new float[]{x, z},             // up
            (x, y, z) -> new float[]{16 - x, 16 - y},   // north
            (x, y, z) -> new float[]{x, 16 - y},        // south
            (x, y, z) -> new float[]{z, 16 - y},        // west
            (x, y, z) -> new float[]{16 - z, 16 - y},   // east
    };
    private static final float[][] NORMALS = {{0, -1, 0}, {0, 1, 0}, {0, 0, -1}, {0, 0, 1}, {-1, 0, 0}, {1, 0, 0}};
    private static final float R = (float) Math.sqrt(0.5);

    private SlopeGeometry() { }

    /**
     * All quads of one slope.
     *
     * @param shape        {@link SlopeShapes#STRAIGHT} .. {@link SlopeShapes#OUTER_RIGHT}
     * @param top          the upside-down half
     * @param quarterTurns from {@link SlopeShapes#quarterTurns}
     */
    public static List<Quad> quads(int shape, boolean top, int quarterTurns) {
        List<Quad> out = new ArrayList<>();
        boolean outer = shape == SlopeShapes.OUTER_LEFT || shape == SlopeShapes.OUTER_RIGHT;
        boolean inner = shape == SlopeShapes.INNER_LEFT || shape == SlopeShapes.INNER_RIGHT;
        float[] slopeA = {-R, R, 0};   // rising towards +X
        float[] slopeB = {0, R, -R};   // rising towards +Z

        // The bottom is always a full square.
        flat(out, DOWN, 0, 0, 0, 16, 0, 0, 16, 0, 16, 0, 0, 16);
        if (outer) {
            // height = min(x, z): a hip
            sloped(out, slopeA, SLOPE_A, 0, 0, 0, 0, 0, 16, 16, 16, 16);              // where z >= x
            sloped(out, slopeB, SLOPE_B, 0, 0, 0, 16, 16, 16, 16, 0, 0);              // where x >= z
            flat(out, EAST, 16, 0, 0, 16, 0, 16, 16, 16, 16);                         // triangle: height = z
            flat(out, SOUTH, 0, 0, 16, 16, 0, 16, 16, 16, 16);                        // triangle: height = x
        } else if (inner) {
            // height = max(x, z): a valley
            sloped(out, slopeA, SLOPE_A, 0, 0, 0, 16, 16, 0, 16, 16, 16);             // where x >= z
            sloped(out, slopeB, SLOPE_B, 0, 0, 0, 16, 16, 16, 0, 16, 16);             // where z >= x
            flat(out, EAST, 16, 0, 0, 16, 0, 16, 16, 16, 16, 16, 16, 0);              // full
            flat(out, SOUTH, 0, 0, 16, 16, 0, 16, 16, 16, 16, 0, 16, 16);             // full
            flat(out, NORTH, 0, 0, 0, 16, 0, 0, 16, 16, 0);                           // triangle: height = x
            flat(out, WEST, 0, 0, 0, 0, 0, 16, 0, 16, 16);                            // triangle: height = z
        } else {
            // height = x: a straight slope
            sloped(out, slopeA, SLOPE_A, 0, 0, 0, 0, 0, 16, 16, 16, 16, 16, 16, 0);
            flat(out, EAST, 16, 0, 0, 16, 0, 16, 16, 16, 16, 16, 16, 0);              // the tall back
            flat(out, NORTH, 0, 0, 0, 16, 0, 0, 16, 16, 0);                           // gable triangle
            flat(out, SOUTH, 0, 0, 16, 16, 0, 16, 16, 16, 16);                        // gable triangle
        }

        List<Quad> turned = new ArrayList<>(out.size());
        for (Quad q : out) {
            turned.add(transform(q, top, quarterTurns));
        }
        return turned;
    }

    /** Bit mask of a face's four corners: a full square face. */
    public static final int FULL = 15;

    /**
     * The corners of the block-side square (a {@code Direction} ordinal) that this slope's flat
     * face on that side touches, as a 4-bit mask: {@link #FULL} for a full square, 3 bits for a
     * triangle, 0 for no face. Bit {@code a + 2b}, where a and b are the two axes in the face's
     * plane, in x, y, z order, each 0 or 1. Faces on the two sides of a block boundary use the
     * same axes, so one face covers the other exactly when its mask contains the other's.
     */
    public static int faceCorners(int shape, boolean top, int quarterTurns, int dir) {
        return FACE_CORNERS[shape][top ? 1 : 0][quarterTurns][dir];
    }

    // [shape][half][quarter turns][direction], computed once: asked for every face while chunks mesh.
    private static final int[][][][] FACE_CORNERS = new int[5][2][4][6];

    static {
        for (int shape = 0; shape < 5; shape++) {
            for (int half = 0; half < 2; half++) {
                for (int turns = 0; turns < 4; turns++) {
                    for (Quad q : quads(shape, half == 1, turns)) {
                        if (q.cull() < 0) continue;
                        int normalAxis = q.cull() / 2 == 0 ? 1 : q.cull() / 2 == 1 ? 2 : 0;   // y, z, x
                        int mask = 0;
                        for (int i = 0; i < 4; i++) {
                            int bit = 0, shift = 0;
                            for (int axis = 0; axis < 3; axis++) {
                                if (axis == normalAxis) continue;
                                if (q.pos()[i * 3 + axis] > 0.5f) bit |= 1 << shift;
                                shift++;
                            }
                            mask |= 1 << bit;
                        }
                        FACE_CORNERS[shape][half][turns][q.cull()] |= mask;
                    }
                }
            }
        }
    }

    /** A flat face (3 or 4 vertices, in 0-16 pixels), culled by a full neighbour on that side. */
    private static void flat(List<Quad> out, int face, float... v) {
        add(out, v, FLAT[face], face, face, NORMALS[face]);
    }

    /** A sloped face: never culled, shaded as an upward face. */
    private static void sloped(List<Quad> out, float[] normal, Uv uv, float... v) {
        add(out, v, uv, UP, -1, normal);
    }

    private static void add(List<Quad> out, float[] v, Uv uv, int face, int cull, float[] normal) {
        int n = v.length / 3;
        float[][] verts = new float[4][];
        for (int i = 0; i < 4; i++) {
            int k = Math.min(i, n - 1);                    // a triangle repeats its last vertex
            verts[i] = new float[]{v[k * 3], v[k * 3 + 1], v[k * 3 + 2]};
        }
        // Minecraft expects counter-clockwise vertices seen from outside: cross(v1 - v0, v2 - v0)
        // must point along the face's outward normal. Reverse the order if it doesn't.
        float[] a = sub(verts[1], verts[0]), b = sub(verts[2], verts[0]);
        float[] c = {a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0]};
        if (c[0] * normal[0] + c[1] * normal[1] + c[2] * normal[2] < 0) {
            verts = n == 3 ? new float[][]{verts[0], verts[2], verts[1], verts[1]}
                           : new float[][]{verts[0], verts[3], verts[2], verts[1]};
        }
        float[] pos = new float[12], uvs = new float[8];
        for (int i = 0; i < 4; i++) {
            float[] t = uv.at(verts[i][0], verts[i][1], verts[i][2]);
            pos[i * 3] = verts[i][0];
            pos[i * 3 + 1] = verts[i][1];
            pos[i * 3 + 2] = verts[i][2];
            uvs[i * 2] = t[0];
            uvs[i * 2 + 1] = t[1];
        }
        out.add(new Quad(pos, uvs, face, cull, normal.clone()));
    }

    private static float[] sub(float[] p, float[] q) {
        return new float[]{p[0] - q[0], p[1] - q[1], p[2] - q[2]};
    }

    /** x=180 for the top half ((x, y, z) -> (x, 16 - y, 16 - z)), then clockwise quarter turns ((x, z) -> (16 - z, x)). */
    private static Quad transform(Quad q, boolean top, int quarterTurns) {
        float[] pos = new float[12];
        for (int i = 0; i < 4; i++) {
            float x = q.pos()[i * 3], y = q.pos()[i * 3 + 1], z = q.pos()[i * 3 + 2];
            if (top) {
                y = 16 - y;
                z = 16 - z;
            }
            for (int t = 0; t < quarterTurns; t++) {
                float nx = 16 - z;
                z = x;
                x = nx;
            }
            pos[i * 3] = x / 16f;
            pos[i * 3 + 1] = y / 16f;
            pos[i * 3 + 2] = z / 16f;
        }
        float[] n = q.normal().clone();
        if (top) {
            n[1] = -n[1];
            n[2] = -n[2];
        }
        for (int t = 0; t < quarterTurns; t++) {
            float nx = -n[2];
            n[2] = n[0];
            n[0] = nx;
        }
        return new Quad(pos, q.uv(), turn(q.face(), top, quarterTurns), q.cull() < 0 ? -1 : turn(q.cull(), top, quarterTurns), n);
    }

    private static int turn(int dir, boolean top, int quarterTurns) {
        if (top) {
            dir = switch (dir) {
                case DOWN -> UP;
                case UP -> DOWN;
                case NORTH -> SOUTH;
                case SOUTH -> NORTH;
                default -> dir;
            };
        }
        for (int t = 0; t < quarterTurns; t++) {
            dir = switch (dir) {                 // clockwise seen from above
                case NORTH -> EAST;
                case EAST -> SOUTH;
                case SOUTH -> WEST;
                case WEST -> NORTH;
                default -> dir;
            };
        }
        return dir;
    }
}
