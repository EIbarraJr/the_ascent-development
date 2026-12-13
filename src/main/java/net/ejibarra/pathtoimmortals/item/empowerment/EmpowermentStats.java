package net.ejibarra.pathtoimmortals.item.empowerment;

public record EmpowermentStats(double drainRate, double damagePercent, double critChance, double critDamage)
{
    public static final EmpowermentStats NONE =
            new EmpowermentStats(0.0, 0.0, 0.0, 0.0);
}
