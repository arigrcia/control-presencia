package software.ulpgc.attendance.buildingservice.architecture.model;

public record Building(BuildingId id, String name) {
    public Building {
        if (id == null) throw new IllegalArgumentException("Building requires an id");
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Building requires a name");
    }
}