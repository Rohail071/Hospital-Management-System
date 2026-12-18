package model;

public interface Recordable {

    boolean saveHospital(Hospital hospital);

    Hospital loadHospital();
}
