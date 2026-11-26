package org.firstinspires.ftc.teamcode.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Servo;

@TeleOp(name = "Stars_Telop2", group = "StarterBot")
public class Stars_Telop2 extends OpMode {

    // Declare OpMode members.
    private DcMotor leftFrontDrive = null;
    private DcMotor rightFrontDrive = null;
    private DcMotor leftBackDrive = null;
    private DcMotor rightBackDrive = null;
    private DcMotor intakeMotor = null;
    private DcMotor launcher = null;
    private DcMotor intakeMotor2 = null;
    private DcMotor launcher2 = null;
    private Servo stinger = null;
    private Servo stinger2 = null;
    private Servo blocker = null;
    private Servo launchHood = null;
    private Servo axonLeft = null;
    private Servo axonMiddle = null;
    private Servo axonRight = null;
    // Set up a variable for each drive wheel to save power level for telemetry.
    double leftFrontPower;
    double rightFrontPower;
    double leftBackPower;
    double rightBackPower;
    private static final double SERVO_FORWARD = 0.3;
    private static final double SERVO_BACKWARD = 0.6;
    private static final double SERVO_STOP = 0.6;
    private enum IntakeState {STOP, FORWARD, BACKWARD}

    private static final double BLOCK_FORWARD = 0.3;
    private static final double BLOCK_BACKWARD = 0.6;
    private static final double BLOCK_STOP = 0.6;
    private enum BlockerState {STOP, FORWARD, BACKWARD}

    private IntakeState intakeState = IntakeState.STOP;
    private BlockerState blockerState = BlockerState.STOP;
    double launcherPower = 0.0;

    @Override
    public void init() {

        /*
         * Initialize the hardware variables. Note that the strings used here as parameters
         * to 'get' must correspond to the names assigned during the robot configuration
         * step.
         */
        leftFrontDrive = hardwareMap.get(DcMotor.class, "left_front_drive");
        rightFrontDrive = hardwareMap.get(DcMotor.class, "right_front_drive");
        leftBackDrive = hardwareMap.get(DcMotor.class, "left_back_drive");
        rightBackDrive = hardwareMap.get(DcMotor.class, "right_back_drive");
        intakeMotor = hardwareMap.get(DcMotor.class, "intakeMotor");
        intakeMotor2 = hardwareMap.get(DcMotor.class, "intakeMotor2");
        launcher = hardwareMap.get(DcMotor.class, "launcher");
        launcher2 = hardwareMap.get(DcMotor.class, "launcher2");
        stinger = hardwareMap.get(Servo.class, "stinger");
        stinger2 = hardwareMap.get(Servo.class, "stinger2");
        axonLeft = hardwareMap.get(Servo.class, "axonLeft");
        axonMiddle = hardwareMap.get(Servo.class, "axonMiddle");
        axonRight = hardwareMap.get(Servo.class, "axonRight");
        blocker = hardwareMap.get(Servo.class, "blocker");
        launchHood = hardwareMap.get(Servo.class, "launchHood");

        // Drive directions set from the wheel test so positive power drives every wheel forward
        leftFrontDrive.setDirection(DcMotorSimple.Direction.FORWARD);
        rightFrontDrive.setDirection(DcMotorSimple.Direction.REVERSE);
        leftBackDrive.setDirection(DcMotorSimple.Direction.REVERSE);
        rightBackDrive.setDirection(DcMotorSimple.Direction.REVERSE);
        intakeMotor.setDirection(DcMotor.Direction.FORWARD);
        intakeMotor2.setDirection(DcMotor.Direction.REVERSE);
        launcher.setDirection(DcMotor.Direction.REVERSE);
        launcher2.setDirection(DcMotor.Direction.FORWARD);


        /*
         * Setting zeroPowerBehavior to BRAKE enables a "brake mode". This causes the motor to
         * slow down much faster when it is coasting.
         */
        leftFrontDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        rightFrontDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        leftBackDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        rightBackDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        intakeMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        intakeMotor2.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        launcher.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        launcher2.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        stinger.setPosition(SERVO_FORWARD);
        stinger2.setPosition(SERVO_FORWARD);
        blocker.setPosition(BLOCK_FORWARD);

        telemetry.addData("Status", "Initialized");
    }

    @Override
    public void init_loop() {
    }

    @Override
    public void start() {
    }

    @Override
    public void loop() {
        /*
         * Drive controls (gamepad1):
         *   Left stick up/down    -> forward/backward
         *   Left stick left/right -> strafe left/right
         *   Right stick left/right -> turn left/right
         */
        double forward = gamepad1.left_stick_y;
        double strafe = gamepad1.left_stick_x;
        double turn = -gamepad1.right_stick_x;

        mecanumDrive(turn, strafe, forward);

        // Intake motor (gamepad2): right trigger = in, left trigger = out
        double intakeMotorPower = 0.0;
        if (gamepad2.right_trigger > 0.5) {
            intakeMotorPower = 1.0; //Change this value to 1.0 for max power inward
        } else if (gamepad2.left_trigger > 0.5) {
            intakeMotorPower = -1.0; //Change this value to -1.0 for max power outward
        }
        intakeMotor.setPower(intakeMotorPower);
        intakeMotor2.setPower(intakeMotorPower);

        // Launcher (gamepad2): right bumper toggles on/off
        if (gamepad2.rightBumperWasPressed()) {
            launcherPower = (launcherPower == 0.0) ? 0.70 : 0.0; //Change *0.a* : 0.0 to change the power of launcher
        }
        launcher.setPower(launcherPower);
        launcher2.setPower(launcherPower);

        // Intake servo (gamepad2): left bumper toggles backward/forward
        if (gamepad2.leftBumperWasPressed()) {
            intakeState = (intakeState == IntakeState.BACKWARD) ? IntakeState.FORWARD : IntakeState.BACKWARD;
        }
        if (gamepad2.square) {
            blockerState = (blockerState == BlockerState.BACKWARD) ? BlockerState.FORWARD : BlockerState.BACKWARD;
        }

        switch (intakeState) {
            case FORWARD:
                stinger.setPosition(SERVO_FORWARD);
                stinger2.setPosition(SERVO_BACKWARD);
                break;
            case BACKWARD:
                stinger.setPosition(SERVO_BACKWARD);
                stinger2.setPosition(SERVO_FORWARD);
                break;
            case STOP:
            default:
                stinger.setPosition(SERVO_STOP);
                stinger2.setPosition(SERVO_STOP);
                break;
        }
        switch (blockerState) {
            case FORWARD:
                blocker.setPosition(BLOCK_FORWARD);
                break;
            case BACKWARD:
                blocker.setPosition(BLOCK_BACKWARD);
                break;
            case STOP:
            default:
                blocker.setPosition(BLOCK_STOP);
                break;
        }

        /*
         * Show motor powers on the Driver Station via telemetry.
         */
        telemetry.addData("Motors", "FL (%.2f), FR (%.2f), BL(%.2f), BR(%.2f)",
                leftFrontPower, rightFrontPower, leftBackPower, rightBackPower);
        telemetry.addData("Intake Motor Power", "%.2f", intakeMotorPower);
    }

    @Override
    public void stop() {
    }

    void mecanumDrive(double turn, double strafe, double forward) {

        /* The denominator is the largest motor power (absolute value) or 1.
         * This ensures all the powers maintain the same ratio,
         * but only if at least one is out of the range [-1, 1].
         */
        double denominator = Math.max(Math.abs(forward) + Math.abs(strafe) + Math.abs(turn), 1);

        leftFrontPower = (forward - strafe + turn) / denominator;
        rightFrontPower = (forward + strafe - turn) / denominator;
        leftBackPower = (-forward - strafe - turn) / denominator;
        rightBackPower = (-forward + strafe + turn) / denominator;

        leftFrontDrive.setPower(leftFrontPower);
        rightFrontDrive.setPower(rightFrontPower);
        leftBackDrive.setPower(leftBackPower);
        rightBackDrive.setPower(rightBackPower);
    }
}