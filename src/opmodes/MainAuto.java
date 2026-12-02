package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import org.firstinspires.ftc.teamcode.subsystems.Drivetrain;

@Autonomous()
public class MainAuto extends LinearOpMode {
    @Override
    public void runOpMode() {
        Drivetrain drivetrain = new Drivetrain(hardwareMap);

        waitForStart();

        if (opModeIsActive()) {
            /*drivetrain.driveInches(Drivetrain.Direction.FORWARD, 24.0, 0.5, this::opModeIsActive);
            sleep(500);
            drivetrain.driveInches(Drivetrain.Direction.RIGHT, 24.0, 0.5, this::opModeIsActive);
            sleep(500);
            drivetrain.driveInches(Drivetrain.Direction.BACKWARD, 24.0, 0.5, this::opModeIsActive);
            sleep(500);
            drivetrain.driveInches(Drivetrain.Direction.LEFT, 24.0, 0.5, this::opModeIsActive);*/

            drivetrain.driveInches(Drivetrain.Direction.FORWARD, 50.0, 0.5, this::opModeIsActive);
        }
    }
}
