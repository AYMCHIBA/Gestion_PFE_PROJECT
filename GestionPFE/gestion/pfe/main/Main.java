package gestion.pfe.main;

import gestion.pfe.dao.*;
import gestion.pfe.modele.*;
import gestion.pfe.service.*;
import gestion.pfe.ui.MainFrame;
import javax.swing.SwingUtilities;
import java.io.FileInputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                Properties config = new Properties();
                try (FileInputStream in = new FileInputStream("config.properties")) {
                    config.load(in);
                } catch (Exception e) {
                    System.out.println("config.properties introuvable, utilisation de valeurs par défaut.");
                    config.setProperty("excel.dossier.defaut", "./");
                }

                String path = config.getProperty("excel.dossier.defaut", "./");
                if (!path.endsWith("/") && !path.endsWith("\\")) {
                    path += "/";
                }

                List<Etudiant> etudiants = new ArrayList<>();
                List<Professeur> professeurs = new ArrayList<>();
                List<Salle> salles = new ArrayList<>();
                List<Creneau> creneaux = new ArrayList<>();

                String inputUniquePath = path + "INPUT.xlsx";
                boolean checkUnique = new java.io.File(inputUniquePath).exists();

                IEtudiantDAO etudiantDAO = DAOFactory.createEtudiantDAO();
                IProfesseurDAO professeurDAO = DAOFactory.createProfesseurDAO();
                ISalleDAO salleDAO = DAOFactory.createSalleDAO();
                ICreneauDAO creneauDAO = DAOFactory.createCreneauDAO();

                try {
                    etudiants = etudiantDAO.charger(checkUnique ? inputUniquePath : path + "etudiant.xlsx");
                } catch (Exception e) {
                    System.out.println("Erreur chargement etudiants : " + e.getMessage());
                }

                try {
                    professeurs = professeurDAO.charger(checkUnique ? inputUniquePath : path + "Liste des Profs.xlsx");
                } catch (Exception e) {
                    System.out.println("Erreur chargement professeurs : " + e.getMessage());
                }

                try {
                    salles = salleDAO.charger(checkUnique ? inputUniquePath : path + "salles.xlsx");
                } catch (Exception e) {
                    System.out.println("Erreur chargement salles : " + e.getMessage());
                }

                try {
                    creneaux = creneauDAO.charger(checkUnique ? inputUniquePath : path + "créneaux horaires.xlsx", config);
                } catch (Exception e) {
                    System.out.println("Erreur chargement creneaux : " + e.getMessage());
                }

                IAffectationService affectationService = ServiceFactory.createAffectationService();
                IPlanningService planningService = ServiceFactory.createPlanningService();
                IHistoriqueService historiqueService = ServiceFactory.createHistoriqueService();

                MainFrame frame = new MainFrame(etudiants, professeurs, salles, creneaux, affectationService, planningService, config, historiqueService);
                frame.setVisible(true);

            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }
}
