



package org.firstinspires.ftc.teamcode.opmodes;

// --=== IMPORTS ===---
// --- Op Mode Imports ---
import com.qualcomm.hardware.bosch.BNO055IMU; // Autonomous
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotor;

// Husky Lens imports
import com.qualcomm.hardware.dfrobot.HuskyLens;

// Helper imports
import org.firstinspires.ftc.teamcode.helpers.AprilTagHelper;
import org.firstinspires.ftc.teamcode.helpers.FTCMathHelper;

import com.qualcomm.robotcore.util.ElapsedTime;

// Java imports
import java.util.Arrays;
import java.util.List;
import java.util.ArrayList;


// === Autonomous Class ===
@Autonomous(name = "Red Autonomous", group = "Comp")
public class RedAutonomous extends LinearOpMode {


    // --- References ---
    private BNO055IMU imu;
    private ElapsedTime autonomousTimer = new ElapsedTime();
    private AprilTagHelper ath = new AprilTagHelper(this, hardwareMap, telemetry);
    private RobotHardware robot = new RobotHardware(); // IMU inititalized here.
    private FTCMathHelper robotMath = new FTCMathHelper();
    private HuskyLens huskyLens;


    // --- CONSTANTS / SUBMODES ---
    private static enum subMode {
        START,
        FIND,
        SHOOT,
        PARK
    };

    // Directions for drive methods
    private static enum driveDirection {
        FORWARD,
        BACKWARD,
        LEFT,
        RIGHT,
        DIAGUPLEFT,
        DIAGUPRIGHT,
        DIAGDOWNLEFT,
        DIAGDOWNRIGHT,
    }

    // Turn Directions :>
    private static enum turnDirection {
        LEFT,
        RIGHT
    }


    // === Initialize ===
    @Override
    public void runOpMode() {

        // ---=== INITIALIZATION FOR AUTONOMOUS ===---
        robot.init(hardwareMap); // Initialize Robot
        ath.initAprilTag(); // Initialize april tag
        ath.initHuskyLens();
        this.huskyLens = ath.getHuskyLens();


        // --- IMU Setup ---
        this.imu = hardwareMap.get(BNO055IMU.class, "imu");

        BNO055IMU.Parameters parameters = new BNO055IMU.Parameters();
        parameters.angleUnit = BNO055IMU.AngleUnit.DEGREES;   // or RADIANS
        parameters.accelUnit = BNO055IMU.AccelUnit.METERS_PERSEC_PERSEC;
        parameters.loggingEnabled = false;
        imu.initialize(parameters); // This needs time to inititalize


        // --- Give Time for the IMU to set up ---
        telemetry.addLine("IMU Calibrating...");
        while (!imu.isGyroCalibrated()) {
            sleep(50);
            idle();

        }


        // --- Set up Encoders ---
        this.resetMovementMotors();

        // NOTE: IMU SETUP IN RobotHardware.java
        // Tell the user that encders are finished intilializing :>
        telemetry.addLine("Autonomous: Op Mode Initialized, Waiting for start...");
        telemetry.update();
        waitForStart(); // WARNING: ALL CODE BELOW THIS LINE WILL RUN WHEN THE PLAY BUTTON IS PRESSED.



        // ---=== BOT BEHAVIOR STARTS HERE ===---
        subMode currentState = subMode.START; // If this is flagged as an error, ignore it. its a false positive...

        // Autonomous Loop
        while (opModeIsActive()) {
            telemetry.addLine("--- AUTONOMOUS ---");
            telemetry.update();

            // Enable Husky Lens Detection and return all detected blocks
            List<HuskyLens.Block> detectedBlocks = this.enableDetection();

            // Determine which mode autonomous is running.
            switch (currentState) {
                case START:
                    /*
                        * Plan:
                            1. Spin until the Obelisk is within sight
                            2. read the obelisk tag
                            3. Spin until you find the first color required
                     */
                    break;

                case FIND:
                    /*
                        * Plan:
                            1. Path towards ball with the april camera
                            2. Start intake mecanism and take in artifacts
                            3. Make a condition so if the robot takes in the ball,
                            it starts the 'SHOOT' state
                     */
                    break;

                case SHOOT:
                    /*
                        * Plan:
                            1. Path Towards a designated shooting position.
                            2. Spin the robot slowly until an obelisk tag is visible
                            3. if the id matches the color, align the robot with the obelisk and shoot
                     */
                    break;

                case PARK:
                    /*
                        * Plan:
                            1. Start this state during the last 10 seconds of autonomous
                            2. Locate and path towards the parking spot and idle.
                            BONUS: try to prematurely start teleOp (if allowed)
                     */
                    break;
            } // Switch statement


            // --- Telemetry Stuff / Updating Every Loop ---


        } // OpMode loop
    } // Intitialization



    // ---=== Helpers ===---

    // === Enable Husky Lens Detection ===
    public List<HuskyLens.Block> enableDetection()
    {
        // Constantly refresh the blocks in the husky lens
        List<HuskyLens.Block> allBlocks = new ArrayList<>(Arrays.asList(huskyLens.blocks()));
        if (allBlocks.isEmpty()) {
            telemetry.addLine("No Blocks Available!");
            telemetry.update();
        }
        else {
            for (HuskyLens.Block currentBlock : allBlocks) {
                telemetry.addData("Block ID", currentBlock.id);
                telemetry.update();
            }
        }
        return allBlocks;
    }


    // === Reset Movement Motor Encoders ===
    private void resetMovementMotors()
    {
        robot.stopMovementMotors();
        for (DcMotor m : robot.getMovementMotors()) {
            m.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
            m.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        }
    }


    // === Set Movement Motors to RUN TO POSITION ===
    private void setMovementRunToPosition(double inches)
    {
        robot.stopMovementMotors();
        int targetTicks = (int) (robotMath.getTICKS_PER_INCH() * inches);
        for (DcMotor motor : robot.getMovementMotors()) {
            motor.setTargetPosition(targetTicks);
            motor.setMode(DcMotor.RunMode.RUN_TO_POSITION);
        }
    }



    // ---=== Drive Methods ===---

    // === Drive Forward ===
    private void driveRobotInches(double inches, double[] powers)
    {
        this.resetMovementMotors();
        this.setMovementRunToPosition(inches);

        // Keep driving until target inches was met.
        robot.setMotorPowers(powers[0], powers[1], powers[2], powers[3]);
        while (robot.areMotorsBusy()) {
            telemetry.addLine("Status: Driving fixed distance...");
            telemetry.update();
        }
        robot.stopMovementMotors();
        this.resetMovementMotors();
    }


    // === Drive Diagonally (All 8 directions) ===
    public void driveInDirection(double inches, double power, driveDirection direction) // driveDirection is an enum.
    // NOTE: PLEASE MAKE SURE ALL VALUES ARE POSITIVE!!
    {

        // MOTOR ORDER: FL, FR, BL, BR
        switch (direction)
        {
            // Drive Forward :)
            case FORWARD:
                this.driveRobotInches(inches, new double[]
                        {power, power, power, power}
                );
                break;

                // Reverse robot :>
            case BACKWARD:
                this.driveRobotInches(inches, new double[]
                                {-power, -power, -power, -power} // same thing as writing "power * -1"
                );
                break;

                // Drive robot Left :3
            case LEFT:
                this.driveRobotInches(inches, new double[]
                        {power, -power, power, power}
                );
                break;

                // Drive robot Right :D
            case RIGHT:
                this.driveRobotInches(inches, new double[]
                        {-power, power, power, -power}
                );
                break;


            // --- DIAGONAL CODE ---
            case DIAGUPLEFT: // Up-Left T-T
                this.driveRobotInches(inches, new double[]
                        {power, 0, 0, power}
                );
                break;

            case DIAGUPRIGHT: // Up-Right :O)
                this.driveRobotInches(inches, new double[]
                        {0, power, power, 0}
                );
                break;

            case DIAGDOWNLEFT: // Down-Left :o
                this.driveRobotInches(inches, new double[]
                        {-power, 0, 0, -power}
                );
                break;

            case DIAGDOWNRIGHT: // Down-Right :3c
                this.driveRobotInches(inches, new double[]
                        {0, -power, -power, 0}
                );
                break;
        }
    }
}


















