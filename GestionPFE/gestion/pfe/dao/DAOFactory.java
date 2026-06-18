package gestion.pfe.dao;

public class DAOFactory {
    public static IEtudiantDAO createEtudiantDAO() {
        return new EtudiantDAO();
    }

    public static IProfesseurDAO createProfesseurDAO() {
        return new ProfesseurDAO();
    }

    public static ISalleDAO createSalleDAO() {
        return new SalleDAO();
    }

    public static ICreneauDAO createCreneauDAO() {
        return new CreneauDAO();
    }
}
