package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;
import com.qualcomm.robotcore.util.ElapsedTime;
@TeleOp(name="coded_by_cameron")
public class MyFIRSTOpMode extends LinearOpMode {

    private DcMotorEx fl, bl, fr, br, intake, shooterL, shooterR, turntable;

    // timer
    private ElapsedTime shootTimer = new ElapsedTime();
    private boolean isShooting = false;
    // shooter pid
    private final double SHOOT_VELOCITY = 3000;

    // 1. Define your Custom PIDF Numbers
    //  These numbers are just starting guesses. You will need to change them!
    //Order is: P, I, D, F
    public static PIDFCoefficients shooterPIDF = new PIDFCoefficients(10.0, 0.0, 0.0, 10.0);

    @Override
    public void runOpMode() {
        // motors
        fl = hardwareMap.get(DcMotorEx.class, "frontleft");
        bl = hardwareMap.get(DcMotorEx.class, "backleft");
        fr = hardwareMap.get(DcMotorEx.class, "frontright");
        br = hardwareMap.get(DcMotorEx.class, "backright");
        intake = hardwareMap.get(DcMotorEx.class, "Intake");
        shooterL = hardwareMap.get(DcMotorEx.class, "Shooter2");
        shooterR = hardwareMap.get(DcMotorEx.class, "Shooter");
        turntable = hardwareMap.get(DcMotorEx.class, "Turntable");

        //motors brakes
        fl.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        bl.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        fr.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        br.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        turntable.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        // directions
        fr.setDirection(DcMotorSimple.Direction.FORWARD);
        br.setDirection(DcMotorSimple.Direction.FORWARD);
        fl.setDirection(DcMotorSimple.Direction.REVERSE);
        bl.setDirection(DcMotorSimple.Direction.REVERSE);
        shooterR.setDirection(DcMotorSimple.Direction.FORWARD  );
        shooterL.setDirection(DcMotorSimple.Direction.REVERSE);
        intake.setDirection(DcMotorSimple.Direction.REVERSE);
        turntable.setDirection(DcMotorSimple.Direction.FORWARD);

        shooterL.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        shooterR.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        // 3. Apply your custom PIDF numbers to the motors
        shooterL.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, shooterPIDF);
        shooterR.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, shooterPIDF);
        turntable.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        telemetry.addData("Status", " PIDF Ready");
        telemetry.update();

        // set velocity
        shooterL.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        shooterR.setMode(DcMotor.RunMode.RUN_USING_ENCODER);


        waitForStart();

        while (opModeIsActive()) {

            double velL = Math.abs(shooterL.getVelocity());
            double velR = Math.abs(shooterR.getVelocity());
            double avgVel = (velL + velR) / 2;


            double currentTime = getRuntime();
            // seivw train math
            double y = -gamepad1.left_stick_y;
            double x = gamepad1.left_stick_x;
            double rx = gamepad1.right_stick_x;
            double den = Math.max(Math.abs(y) + Math.abs(x) + Math.abs(rx), 1.0);
            fl.setPower((y - x - rx) / den);
            bl.setPower((y + x - rx) / den);
            fr.setPower((y + x + rx) / den);
            br.setPower((y - x + rx) / den);

            if (gamepad1.right_bumper) {

                // Reset
                if (!isShooting) {
                    shootTimer.reset();
                    isShooting = true;
                }

                // ALWAYS spin the shooters while the button is held
                shooterL.setVelocity(SHOOT_VELOCITY);
                shooterR.setVelocity(SHOOT_VELOCITY);
                //  DELAY
                if (shootTimer.seconds() >= 3.0) {
                    intake.setPower(-1.0);
                    telemetry.addData("Shooter Status", "FULL POWER - INTAKE ACTIVE");
                } else {
                    intake.setPower(0);
                    // Show a countdown
                    double timeLeft = 2.0 - shootTimer.seconds();
                }

            } else if (gamepad1.left_trigger > 0.1) {
                intake.setPower(1); // intaking

            } else if (gamepad1.right_trigger > 0.1) {
                intake.setPower(-1); // Outtaking


            }
            else {
                //  RESET
                isShooting = false;
                shooterL.setVelocity(0);
                shooterR.setVelocity(0);
                intake.setPower(0);
                telemetry.addData("Running", "Idle");
            }
            // Define your target RPM and your motor's Ticks Per Revolution
            double targetRPM = 100.0; // Change this to your desired RPM
            double turntableTPR = 537.7; // Replace with your specific motor's TPR value

// Calculate Ticks Per Second (TPS)
            double targetVelocity = (targetRPM / 60.0) * turntableTPR;

            if (gamepad1.a) {
                turntable.setVelocity(targetVelocity);  // Turn Left at target RPM
            } else if (gamepad1.b) {
                turntable.setVelocity(-targetVelocity); // Turn Right at target RPM
            } else {
                turntable.setVelocity(0);               // Safely stop and hold
            }
            telemetry.update();

        }
    }
}

