



package org.firstinspires.ftc.teamcode.opmodes;

// Imports
import com.qualcomm.hardware.bosch.BNO055IMU;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.util.ElapsedTime;

// Custom imports
import org.firstinspires.ftc.teamcode.helpers.DriveHelper;
import org.firstinspires.ftc.teamcode.helpers.ServoHelper;

@TeleOp(name="TeleOp", group="LinearOpmode")
public class ServoScriptzTeleOp extends LinearOpMode {


    // --- References ---
    private RobotHardware robot = new RobotHardware();


    // --- Helpers ----
    private DriveHelper driveHelper = new DriveHelper();
    private ServoHelper servoHelper = new ServoHelper();


    // === Robot Run Mode ===
    public void runOpMode() {
        robot.init(hardwareMap); // Initialize
        servoHelper.init(hardwareMap);

        // Wait for game to start
        waitForStart();

        // ---=== BOT BEHAVIOR STARTS HERE ===---
        while (opModeIsActive()) {
            boolean lastB = false;
            boolean lastY = false;
            boolean lastX = false;

            // Assigning gamepad presses
            char buttonPressed = 'N';
            /*
                A = None
                B = toggle servo
                X = Intake
                Y = defense mode
             */
            if (gamepad1.b && !lastB) {
                buttonPressed = 'B';
                lastB = true;
            }
            /*
            else if (gamepad1.x && !lastX) {
                buttonPressed = 'X';
                lastX = true;
            }

            else if (gamepad1.y && !lastY) {
                buttonPressed = 'Y';z
                lastY = true;
            }
             */
            checkButtonPressed(buttonPressed);


            // --- Read Movement Inputs & Apply mecanum drive ---
            final double drive = -gamepad1.left_stick_y; // drive
            final double strafe = gamepad1.left_stick_x; // strafe
            final double turn = -gamepad1.right_stick_x; // turn
            applyMecanumDrive(drive, strafe, turn); // drive, strafe, turn


            // --- Update things at the end of each loop. ---
            servoHelper.updateLaunchServo(1); // Update Helper Methods at the end of each loop.
        } // OP MODE LOOP
    } // RUN OP MODE



    // ---=== Helper Methods=== ---

    // === Assign Movement Motor Inputs ===
    void applyMecanumDrive(double drive, double strafe, double rotate) {

        double powers[] = driveHelper.calculateMecanum(drive, strafe, rotate);
        robot.setMotorPowers(powers[0], powers[1], powers[2], powers[3]);
    }


    // === Check for which button was pressed ===
    private void checkButtonPressed(char button)
    {
        // Determine which button was pressed.
        switch (button) {

            // Pressing B will trigger the servo and launch the ball.
            case 'B':
                servoHelper.startLaunchServoSequence(false); // false = forward | true = reverse
                break;

            // Intake Key Bind
            case 'X':
                break;

            // Defense Mode Toggle
            case 'Y':
                driveHelper.toggleDefenseMode(3);
                break;
        }
    }
}


























































































