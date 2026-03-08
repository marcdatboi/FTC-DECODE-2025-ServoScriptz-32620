



/*
    ========================================================================================
    * This class helps simplify tag detection and pose estimation, making it easy to get
    the tag ID, position, and orientation for autonomous and descition-making.
    ========================================================================================
 */
package org.firstinspires.ftc.teamcode.helpers;

// --- April Tag Imports ---
import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.robotcore.external.hardware.camera.BuiltinCameraDirection;
import org.firstinspires.ftc.robotcore.external.hardware.camera.WebcamName;
import org.firstinspires.ftc.vision.VisionPortal;
import org.firstinspires.ftc.vision.apriltag.AprilTagDetection;
import org.firstinspires.ftc.vision.apriltag.AprilTagProcessor;


// --- Husky Lens Imports ---
import com.qualcomm.hardware.dfrobot.HuskyLens;
import com.qualcomm.robotcore.hardware.I2cDeviceSynch;
import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;

// --- Hardware Imports ---
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode; // For Linear OpMode
import com.qualcomm.robotcore.hardware.HardwareMap;
import java.util.List;


// ---=== April Tag / Husky Lens Helper Class ===---
public class AprilTagHelper {

    // --- Obj References ---
    private HuskyLens huskyLens; // Obj name in hardware :)
    private I2cDeviceSynch huskyLensDevice;
    private AprilTagProcessor aprilTag;
    private VisionPortal visionPortal;

    // --- CONST ---
    private static final boolean USE_WEBCAM = true;  // true for webcam, false for phone camera


    // --- Constructor Dependencies ---
    private LinearOpMode linOpMode;
    private Telemetry telemetry;
    private HardwareMap hwMap;

    // === Constructor ===
    public AprilTagHelper(LinearOpMode linOpMode, HardwareMap hwMap, Telemetry telemetry) {
        this.linOpMode = linOpMode;
        this.telemetry = telemetry;
        this.hwMap = hwMap;
    }

// hardwareMap

    // ---=== METHODS ===---

    // --- Getters ---
    public AprilTagProcessor getAprilTag() { return this.aprilTag; }

    public I2cDeviceSynch getHuskyLensDevice() { return this.huskyLensDevice; }

    public HuskyLens getHuskyLens() { return this.huskyLens; }


    // === Intitialize April Tag (Autonomous) ===
    public void initAprilTag() {

        // Create the AprilTag processor.
        aprilTag = new AprilTagProcessor.Builder().build();

        // Create the vision portal by using a builder.
        VisionPortal.Builder builder = new VisionPortal.Builder();

        // Set the camera (webcam vs. built-in RC phone camera).
        if (USE_WEBCAM) {
            builder.setCamera(hwMap.get(WebcamName.class, "AutoCam"));
        } else {
            builder.setCamera(BuiltinCameraDirection.BACK);
        }

        // Set and enable the processor.
        builder.addProcessor(aprilTag);

        // Build the Vision Portal, using the above settings.
        visionPortal = builder.build();

    } // initAprilTag()


    // === April Tag Telemetry ===
    private void telemetryAprilTag() {

        List<AprilTagDetection> currentDetections = aprilTag.getDetections();
        telemetry.addData("# AprilTags Detected", currentDetections.size());

        // Step through the list of detections and display info for each one.
        for (AprilTagDetection detection : currentDetections) {
            if (detection.metadata != null) {
                telemetry.addLine(String.format("\n==== (ID %d) %s", detection.id, detection.metadata.name));
                telemetry.addLine(String.format("XYZ %6.1f %6.1f %6.1f  (inch)", detection.ftcPose.x, detection.ftcPose.y, detection.ftcPose.z));
                telemetry.addLine(String.format("PRY %6.1f %6.1f %6.1f  (deg)", detection.ftcPose.pitch, detection.ftcPose.roll, detection.ftcPose.yaw));
                telemetry.addLine(String.format("RBE %6.1f %6.1f %6.1f  (inch, deg, deg)", detection.ftcPose.range, detection.ftcPose.bearing, detection.ftcPose.elevation));
            } else {
                telemetry.addLine(String.format("\n==== (ID %d) Unknown", detection.id));
                telemetry.addLine(String.format("Center %6.0f %6.0f   (pixels)", detection.center.x, detection.center.y));
            }
        }   // end for() loop

        // Add "key" information to telemetry
        telemetry.addLine("\nkey:\nXYZ = X (Right), Y (Forward), Z (Up) dist.");
        telemetry.addLine("PRY = Pitch, Roll & Yaw (XYZ Rotation)");
        telemetry.addLine("RBE = Range, Bearing & Elevation");

    } // telemetryAprilTag()


    // === Initialize Husky Lens ===
    public void initHuskyLens() {
        this.huskyLensDevice = hwMap.get(I2cDeviceSynch.class, "huskyLensDevice");
        this.huskyLens = new HuskyLens(huskyLensDevice);
        this.huskyLens.initialize();
    }
}
