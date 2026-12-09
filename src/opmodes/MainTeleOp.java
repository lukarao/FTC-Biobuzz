package org.firstinspires.ftc.teamcode.opmodes;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import org.firstinspires.ftc.teamcode.subsystems.Drivetrain;
import org.firstinspires.ftc.teamcode.subsystems.FlowerIntake;
import org.firstinspires.ftc.teamcode.subsystems.Intake;
import org.firstinspires.ftc.teamcode.subsystems.Shooter;

@TeleOp
public class MainTeleOp extends LinearOpMode {
    @Override
    public void runOpMode() throws InterruptedException {
        Drivetrain drivetrain = new Drivetrain(hardwareMap, this::opModeIsActive);
        FlowerIntake flowerIntake = new FlowerIntake(hardwareMap);
        Intake intake = new Intake(hardwareMap);
        Shooter shooter = new Shooter(hardwareMap);

        waitForStart();

        if (isStopRequested()) return;

        while (opModeIsActive()) {
            drivetrain.drive(-gamepad1.left_stick_y, gamepad1.left_stick_x, gamepad1.right_stick_x);

            if (gamepad2.a) {
                flowerIntake.up();
            } else if (gamepad2.b) {
                flowerIntake.down();
            }

            if (gamepad2.left_bumper) {
                intake.intake();
            } else if (gamepad2.right_bumper) {
                intake.outtake();
            } else {
                intake.stop();
            }

            if (gamepad2.right_trigger >= 0.5) {
                shooter.shoot();
            } else {
                shooter.idle();
            }
        }
    }
}
