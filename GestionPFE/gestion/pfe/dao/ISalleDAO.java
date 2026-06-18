package gestion.pfe.dao;

import gestion.pfe.modele.Salle;
import java.util.List;

public interface ISalleDAO {
    List<Salle> charger(String chemin) throws Exception;
}
