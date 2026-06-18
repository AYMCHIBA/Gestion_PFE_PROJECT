package gestion.pfe.dao;

import gestion.pfe.modele.Creneau;
import java.util.List;
import java.util.Properties;

public interface ICreneauDAO {
    List<Creneau> charger(String chemin, Properties config) throws Exception;
    List<Creneau> genererParDefaut(Properties config);
}
