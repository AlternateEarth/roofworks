package net.alternateearth.roofworks.registry;

/*? if <26.2 {*/
import net.minecraft.util.math.Direction;
/*?} else {*/
/*import net.minecraft.core.Direction;*/
/*?}*/

import java.util.ArrayList;
import java.util.List;

/**
 * Mapping-independent geometry for {@link ModRoofSlopeBlock}: its collision/outline staircase and
 * its stairs-style corner detection rules, kept out of the block class so the Yarn and Mojmap
 * copies of it can't drift apart.
 *
 * <p>Shapes are built in the frame of the models (facing east, {@code *_right} corners) and turned
 * with exactly the rotations the blockstates apply to the models ({@code generate_assets.py}'s
 * {@code slope_variants}, which match vanilla stairs), so the outline always matches the model.
 */
public final class SlopeShapes {

    /** Which model a slope uses: matches the order of vanilla's stair shape enum. */
    static final int STRAIGHT = 0, INNER_LEFT = 1, INNER_RIGHT = 2, OUTER_LEFT = 3, OUTER_RIGHT = 4;

    private SlopeShapes() { }

    /**
     * How many 90-degree clockwise turns (seen from above) the blockstate applies to the model for
     * this slope, after flipping it with x=180 when {@code top} - as in {@code slope_variants()} in
     * the generator, which uses vanilla's stairs rotations.
     */
    public static int quarterTurns(Direction facing, boolean top, int shape) {
        int yRotation = switch (facing) {
            case EAST -> 0;
            case SOUTH -> 90;
            case WEST -> 180;
            case NORTH -> 270;
            default -> throw new IllegalArgumentException("Slopes only face horizontally, got " + facing);
        };
        boolean left = shape == INNER_LEFT || shape == OUTER_LEFT;
        if (shape != STRAIGHT) {
            if (!top && left) yRotation -= 90;
            if (top && !left) yRotation += 90;
        }
        return Math.floorMod(yRotation, 360) / 90;
    }

    /**
     * The staircase boxes for one slope, in 0-16 block-model pixels, each
     * {@code {minX, minY, minZ, maxX, maxY, maxZ}}.
     *
     * @param facing the direction the slope rises towards
     * @param top    the upside-down half
     * @param shape  one of {@link #STRAIGHT} .. {@link #OUTER_RIGHT}
     * @param steps  how many steps the staircase has (2px each for 8)
     */
    static List<double[]> boxes(Direction facing, boolean top, int shape, int steps) {
        int quarterTurns = quarterTurns(facing, top, shape);

        List<double[]> boxes = new ArrayList<>();
        double size = 16.0 / steps;
        for (int step = 0; step < steps; step++) {
            double near = step * size;          // distance of this step from the low edge(s)
            double height = near + size;        // a 45-degree slope rises one unit per unit travelled
            // In the model frame the roof rises towards +X (and, for corners, +Z).
            if (shape == STRAIGHT) {
                boxes.add(new double[]{near, 0, 0, 16, height, 16});
            } else if (shape == OUTER_LEFT || shape == OUTER_RIGHT) {
                boxes.add(new double[]{near, 0, near, 16, height, 16});                 // min(x, z)
            } else {
                boxes.add(new double[]{near, 0, 0, 16, height, 16});                    // max(x, z)
                boxes.add(new double[]{0, 0, near, 16, height, 16});
            }
        }
        List<double[]> turned = new ArrayList<>(boxes.size());
        for (double[] b : boxes) {
            double[] t = b;
            if (top) {                          // x=180: (x, y, z) -> (x, 16 - y, 16 - z)
                t = new double[]{t[0], 16 - t[4], 16 - t[5], t[3], 16 - t[1], 16 - t[2]};
            }
            for (int i = 0; i < quarterTurns; i++) {    // y=90, clockwise from above: (x, z) -> (16 - z, x)
                t = new double[]{16 - t[5], t[1], t[0], 16 - t[2], t[4], t[3]};
            }
            turned.add(t);
        }
        return turned;
    }
}
