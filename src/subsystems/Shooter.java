package org.firstinspires.ftc.teamcode.subsystems;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;

public class Shooter {
    private static final double TICKS_PER_REV = 28.0; // REV UltraPlanetary HD Hex Motor
    private static final double MAX_RPM = 6000.0; // REV UltraPlanetary HD Hex Motor
    private static final double POWER = 0.5; // TODO: tune for proper shot
    private static final int TARGET_VELOCITY = (int) ((MAX_RPM / 60.0) * TICKS_PER_REV * POWER);

    private static final double ERROR_MARGIN = 10.0;

    private DcMotorEx flywheelLeft;
    private DcMotorEx flywheelRight;
    private DcMotor transfer;

    public Shooter(HardwareMap hardwareMap) {
        flywheelLeft = hardwareMap.get(DcMotorEx.class, "flywheelLeft");
        flywheelRight = hardwareMap.get(DcMotorEx.class, "flywheelRight");
        transfer = hardwareMap.dcMotor.get("transfer");

        flywheelLeft.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        flywheelRight.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        transfer.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        flywheelLeft.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        flywheelRight.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
    }

    public void shoot() {
        flywheelLeft.setVelocity(TARGET_VELOCITY);
        flywheelRight.setVelocity(TARGET_VELOCITY);

        double error = Math.abs(((flywheelLeft.getVelocity() + flywheelRight.getVelocity()) / 2.0) - TARGET_VELOCITY);

        if (error <= ERROR_MARGIN) {
            transfer.setPower(0.5);
        }
    }

    public void idle() {
        flywheelLeft.setVelocity(0.0);
        flywheelRight.setVelocity(0.0);
        transfer.setPower(0.0);
    }
}
