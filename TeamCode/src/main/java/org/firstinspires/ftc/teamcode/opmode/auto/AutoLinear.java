package org.firstinspires.ftc.teamcode.opmode.auto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.seattlesolvers.solverslib.hardware.motors.Motor;
import com.seattlesolvers.solverslib.hardware.motors.MotorEx;
import com.seattlesolvers.solverslib.hardware.motors.MotorGroup;

@Autonomous
public class AutoLinear extends LinearOpMode {
    @Override
    public void runOpMode() throws InterruptedException {
        MotorGroup drive = new MotorGroup(
                new MotorEx(hardwareMap, "fl").setInverted(true),
                new MotorEx(hardwareMap, "bl").setInverted(true),
                new MotorEx(hardwareMap, "fr").setInverted(false),
                new MotorEx(hardwareMap, "br").setInverted(false)
        );

        waitForStart();
        drive.setRunMode(Motor.RunMode.RawPower);
        while(opModeIsActive()) {
            drive.set(0.5);
        }
    }
}
