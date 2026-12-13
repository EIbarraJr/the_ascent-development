package net.ejibarra.pathtoimmortals.item.empowerment;

public interface EmpowerableWeapon {
    EmpowermentStats getEmpowermentStats();

    default boolean supportsEmpowerment() {
        return getEmpowermentStats().drainRate() > 0.0;
    }
}
