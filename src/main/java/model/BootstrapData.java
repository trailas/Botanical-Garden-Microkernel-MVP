package model;

import java.util.List;

public final class BootstrapData {
    private BootstrapData() {
    }

    public static void seed() {
        PlantTypeRepository plantTypeRepository = new PlantTypeRepository();
        ZoneRepository zoneRepository = new ZoneRepository();
        PlantRepository plantRepository = new PlantRepository();
        PlantInstanceRepository plantInstanceRepository = new PlantInstanceRepository();

        if (plantTypeRepository.findAll().isEmpty()) {
            plantTypeRepository.save("Arbori");
            plantTypeRepository.save("Flori");
            plantTypeRepository.save("Suculente");
            plantTypeRepository.save("Plante tropicale");
        }

        if (zoneRepository.findAll().isEmpty()) {
            zoneRepository.save("Sera Tropicală", "Zonă cu temperatură și umiditate ridicate.");
            zoneRepository.save("Grădina de Rocă", "Zonă pentru plante rezistente și alpine.");
            zoneRepository.save("Colecția Carnivore", "Zonă specială pentru plante carnivore.");
        }

        if (plantRepository.findAll().isEmpty()) {
            PlantType carnivoreType = plantTypeRepository.findByName("Plante tropicale");
            PlantType succulentType = plantTypeRepository.findByName("Suculente");
            Plant p1 = new Plant("Nepenthes", "Nepenthes rajah", true, "Plantă carnivoră cu urne mari.", carnivoreType);
            p1.setImages(List.of(new PlantImage(0, "samples/nepenthes.jpg")));
            p1 = plantRepository.save(p1);

            Plant p2 = new Plant("Aloe Vera", "Aloe barbadensis miller", false, "Plantă medicinală suculentă.", succulentType);
            p2.setImages(List.of(new PlantImage(0, "samples/aloe.jpg")));
            p2 = plantRepository.save(p2);

            Zone z1 = zoneRepository.findByName("Colecția Carnivore");
            Zone z2 = zoneRepository.findByName("Grădina de Rocă");
            plantInstanceRepository.save(new PlantInstance(p1, z1, 4, 65.0, "Bună", "samples/nepenthes-instance.jpg"));
            plantInstanceRepository.save(new PlantInstance(p2, z2, 2, 32.5, "Excelentă", "samples/aloe-instance.jpg"));
        }
    }
}
