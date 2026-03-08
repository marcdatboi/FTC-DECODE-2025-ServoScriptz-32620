



package org.firstinspires.ftc.teamcode.helpers;
// -----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------
public class DriveHelper {

    // --- Fields ---
    private static boolean defenseMode = false; // false = full speed, true = slower speed
    private static int cutAmount;


    // === Deadband for small mis-inputs ===
    public static double deadband(double value, double threshold) {
        return Math.abs(value) > threshold ? value : 0;
    }


    // === Toggle Defense Mode ===
    public static void toggleDefenseMode(int cutAmount) {

        defenseMode = (defenseMode) ? false : true;
        cutAmount = cutAmount;
    }


    // === Mecanum Calculations ===
    public static double[] calculateMecanum(double drive, double strafe, double rotate) {

        // Deadband (hardcode if needed cuz this class is final LOL)
        drive = deadband(drive, 0.1);
        strafe = deadband(strafe, 0.1);
        rotate = deadband(rotate, 0.1);


        // --- Assigning to variables ---
        double fl = drive + strafe + rotate; // front left. + +
        double fr = drive - strafe - rotate; // front right. - -
        double bl = drive - strafe + rotate; // back left. - +
        double br = drive + strafe - rotate; // back right. + -


        // Normalize powers so no value exceeds 1.0
        double max = Math.max(Math.abs(fl), Math.max(Math.abs(fr), Math.max(Math.abs(bl), Math.abs(br))));
        if (max > 1.0) {
            fl /= max;
            fr /= max;
            bl /= max;
            br /= max;
        }


        // Return regular motor powers if defenseMode = false.
        if (!defenseMode) {
            return new double[] {fl, fr, bl, br};
        }

        // Return a fraction of motor powers if defenseMode = true
        else {
            return new double[] {
                    fl / cutAmount,
                    fr / cutAmount,
                    bl / cutAmount,
                    br / cutAmount
            };
        }
    }
}