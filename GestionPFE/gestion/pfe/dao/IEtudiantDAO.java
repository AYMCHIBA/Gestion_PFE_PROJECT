package gestion.pfe.dao;

import gestion.pfe.modele.Etudiant;
import java.util.List;

public interface IEtudiantDAO {
    List<Etudiant> charger(String chemin) throws Exception;
}
