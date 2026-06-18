package gestion.pfe.dao;

import gestion.pfe.modele.Professeur;
import java.util.List;

public interface IProfesseurDAO {
    List<Professeur> charger(String chemin) throws Exception;
}
