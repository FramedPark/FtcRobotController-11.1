package org.firstinspires.ftc.teamcode;

import com.qualcomm.hardware.rev.RevBlinkinLedDriver;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.util.ElapsedTime;

@Autonomous(name="closeshootRED")
public class SixBallRapidFire extends LinearOpMode {

    // Define all motors
    private DcMotorEx fl, bl, fr, br;
    private DcMotorEx intake;
    private DcMotorEx shooterL, shooterR;
    private DcMotorEx turret;


    // PID Constants for Shooter
    public static double Kp = 0.01, Ki = 0.0, Kd = 0.0001, Kf = 0.00045;
    public static double maxAcceleration = 800;

    @Override
    public void runOpMode() {
        // --- 1. INITIALIZATION ---
        fl = hardwareMap.get(DcMotorEx.class, "frontleft");
        bl = hardwareMap.get(DcMotorEx.class, "backleft");
        fr = hardwareMap.get(DcMotorEx.class, "frontright");
        br = hardwareMap.get(DcMotorEx.class, "backright");

        intake = hardwareMap.get(DcMotorEx.class, "Intake");
        turret = hardwareMap.get(DcMotorEx.class, "Turntable");

        // Shooter Initialization
        shooterL = hardwareMap.get(DcMotorEx.class, "Shooter2");
        shooterR = hardwareMap.get(DcMotorEx.class, "Shooter");

        // Set directions
        fl.setDirection(DcMotorSimple.Direction.REVERSE);
        turret.setDirection(DcMotorSimple.Direction.REVERSE);
        bl.setDirection(DcMotorSimple.Direction.REVERSE);
        shooterR.setDirection(DcMotorSimple.Direction.REVERSE);

        // Brake behavior
        fl.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        turret.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        bl.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        fr.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        br.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        intake.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        // Reset Encoders
        fl.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        turret.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        bl.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        fr.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        br.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);

        fl.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        turret.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        bl.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        fr.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        br.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        turret.setTargetPosition(0);

        // Shooters run without internal PID so we can use our own
        shooterL.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        shooterR.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        turret.setMode(DcMotor.RunMode.RUN_TO_POSITION);

        telemetry.addLine("Ready to start encoder auto");
        telemetry.update();

        waitForStart();

        // starts shooter
        shooterL.setPower(0.9);
        shooterR.setPower(0.9);

        // moves back to score
        moveEncoders(1, 1150, 1150, 1150, 1150);

        // shoots
        intake.setPower(1.0);
        // waits while it shoots
        sleep(2000);

        // Turns
        moveEncoders(1, 450, 450, -450, -450);

        // stops intake and shooter
        intake.setPower(0);
        shooterL.setPower(0);
        shooterR.setPower(0);

        // turn turret
        turret.setTargetPosition(150);
        turret.setPower(0.5);

        // moves to first line
        // Strafe left
        moveEncoders(1, 1050, -1050, -1050, 1050);

        // intakes
        intake.setPower(-1.0);

        // Move forward for balls
        moveEncoders(0.5, -900, -900, -900, -900);
        intake.setPower(-1);

        // backs away from line
        moveEncoders(1, 900, 900, 900, 900);
        intake.setPower(0);

        // shooter starts for second shot
        shooterL.setPower(0.9);
        shooterR.setPower(0.9);

        // back to goal
        moveEncoders( 1, -1200, 1200, 1200, -1200);

        // shoots balls
        intake.setPower(1);
        sleep(2000);

        // stops shooter and intake
        shooterL.setPower(0);
        shooterR.setPower(0);
        intake.setPower(0);
    }

    private void moveEncoders(double speed, int flT, int blT, int frT, int brT) {
        fl.setTargetPosition(fl.getCurrentPosition() + flT);
        bl.setTargetPosition(bl.getCurrentPosition() + blT);
        fr.setTargetPosition(fr.getCurrentPosition() + frT);
        br.setTargetPosition(br.getCurrentPosition() + brT);

        fl.setMode(DcMotor.RunMode.RUN_TO_POSITION);
        bl.setMode(DcMotor.RunMode.RUN_TO_POSITION);
        fr.setMode(DcMotor.RunMode.RUN_TO_POSITION);
        br.setMode(DcMotor.RunMode.RUN_TO_POSITION);

        fl.setPower(speed);
        bl.setPower(speed);
        fr.setPower(speed);
        br.setPower(speed);

        while (opModeIsActive() && (fl.isBusy() && fr.isBusy())) {
            telemetry.addData("Status", "Driving to Target...");
            telemetry.update();
        }

        fl.setPower(0);
        bl.setPower(0);
        fr.setPower(0);
        br.setPower(0);

        fl.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        bl.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        fr.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        br.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        sleep(100);


    }
}
