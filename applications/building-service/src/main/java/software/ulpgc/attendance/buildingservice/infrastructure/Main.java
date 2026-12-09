package software.ulpgc.attendance.buildingservice.infrastructure;

import software.ulpgc.attendance.buildingservice.architecture.ports.out.BuildingRepository;
import software.ulpgc.attendance.buildingservice.architecture.usecases.GetBuildingUseCase;
import software.ulpgc.attendance.buildingservice.architecture.usecases.ListBuildingsUseCase;
import software.ulpgc.attendance.buildingservice.architecture.usecases.RegisterBuildingUseCase;
import software.ulpgc.attendance.buildingservice.infrastructure.adapters.file.FileBuildingRepository;
import software.ulpgc.attendance.buildingservice.infrastructure.adapters.json.BuildingSerializer;
import software.ulpgc.attendance.buildingservice.infrastructure.adapters.spark.BuildingApi;
import software.ulpgc.attendance.buildingservice.infrastructure.adapters.spark.HttpStatusMapper;

public final class Main {

    static void main() {
        Configuration configuration = Configuration.load("configuration.json");
        BuildingSerializer serializer = new BuildingSerializer();
        BuildingRepository buildings = new FileBuildingRepository(configuration.dataFile(), serializer);
        new BuildingApi(configuration.apiPort(),
                new RegisterBuildingUseCase(buildings),
                new GetBuildingUseCase(buildings),
                new ListBuildingsUseCase(buildings),
                serializer,
                new HttpStatusMapper()).start();
    }
}