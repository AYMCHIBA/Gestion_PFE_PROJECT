package gestion.pfe.service;

public class StrategyFactory {
    public static IStrategieAffectation createAffectationEquitable() {
        return new AffectationEquitable();
    }
}
