package software.ulpgc.attendance.buildingservice.architecture.model;

public record BuildingId(String value) {
    public BuildingId {
        if (value == null || value.isBlank()) throw new IllegalArgumentException("Building id cannot be blank");
    }
}