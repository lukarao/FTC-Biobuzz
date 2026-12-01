package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

@Autonomous
public class CometAuto extends LinearOpMode {
    private static final double LATCH_RELEASE_POSITION = -1.0;
    private static final double DRIVE_POWER = 0.5;
    private static final double DRIVE_FORWARD_TIME = 1.0;
    
    @Override
    public void runOpMode() throws InterruptedException {
        DcMotor frontLeft = hardwareMap.dcMotor.get("frontLeft");
        DcMotor frontRight = hardwareMap.dcMotor.get("frontRight");
        DcMotor backLeft = hardwareMap.dcMotor.get("backLeft");
        DcMotor backRight = hardwareMap.dcMotor.get("backRight");
        DcMotor intake = hardwareMap.dcMotor.get("intake");
        Servo latch = hardwareMap.servo.get("latch");

        backRight.setDirection(DcMotorSimple.Direction.REVERSE);
        latch.setDirection(Servo.Direction.REVERSE);

        waitForStart();

        if (isStopRequested()) return;

        //latch.setPosition(LATCH_RELEASE_POSITION);
        
        //sleep(3000);
        
        resetRuntime();

        while (opModeIsActive() && getRuntime() < DRIVE_FORWARD_TIME) {
            frontLeft.setPower(DRIVE_POWER);
            backLeft.setPower(DRIVE_POWER);
            frontRight.setPower(DRIVE_POWER);
            backRight.setPower(DRIVE_POWER);
        }
        
        frontLeft.setPower(0);
        backLeft.setPower(0);
        frontRight.setPower(0);
        backRight.setPower(0);
    }

}