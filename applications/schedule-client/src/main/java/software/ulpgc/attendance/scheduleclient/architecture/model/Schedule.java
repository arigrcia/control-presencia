package software.ulpgc.attendance.scheduleclient.architecture.model;

public sealed interface Schedule permits ContinuousSchedule, SplitSchedule, RotatingShiftSchedule, OnCallSchedule {
}