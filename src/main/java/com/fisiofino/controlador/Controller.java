package com.fisiofino.controlador;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;
import java.util.List;

import com.fisiofino.LectorXML;
import com.fisiofino.database.GestioPacients;
import com.fisiofino.model.MalaltiaPacient;
import com.fisiofino.model.Pacient;
import com.fisiofino.vista.MenuView;

public class Controller {

    private final MenuView vista;
    private final GestioPacients gestiopacients;

    public Controller(MenuView vista, GestioPacients gestiopacients) {
        this.vista = vista;
        this.gestiopacients = gestiopacients;
    }

    public void inicia() {
        vista.mostraBenvinguda();
        boolean sortir = false;

        while (!sortir) {
            vista.MenuOpcions();
            try {
                String opcio = vista.demanaOpcio();
                if (opcio == null) break;

                switch (opcio.toUpperCase()) {
                    case "1":
                        carregarXml();
                        break;
                    case "2":
                        consultarInfoPersonal();
                        break;
                    case "3":
                        consultarInfoMedica();
                        break;
                    case "4":
                        consultarTots();
                        break;
                    case "5":
                        modificarEstat();
                        break;
                    case "X":
                        sortir = true;
                        break;
                    default:  
                        vista.mostraError("Opció no vàlida");
                }
            } catch (IOException e) {
                vista.mostraError("Error de lectura: " + e.getMessage());
                sortir = true;
            } catch (Exception e) {
                vista.mostraError(e.toString());
            }
        }
        
        vista.mostraMissatge("Fins aviat!");
    }

    // OPCIÓ 1: Carregar informació del XML
    private void carregarXml() throws Exception {
        Path rutaXml = Path.of("pacientes_bluebutton.xml");
        
        if (Files.notExists(rutaXml)) {
            vista.mostraError("No s'ha trobat el fitxer XML a: " + rutaXml.toAbsolutePath());
            return;
        }

        // 1. Llegir i inserir pacients sense duplicats
        List<Pacient> pacients = LectorXML.llegirPacients(rutaXml);
        for (Pacient p : pacients) {
            if (gestiopacients.findBydniNie(p.getNif()) == null) {
                gestiopacients.CreatePatient(p);
            }
        }

        // 2. Llegir i inserir malalties i relacions pacient-malaltia
        List<MalaltiaPacient> malalties = LectorXML.llegirMalalties(rutaXml);
        for (MalaltiaPacient mp : malalties) {
            if (!gestiopacients.findMalaltia(mp.getSnomedCode())) {
                gestiopacients.CreateMalaltia(mp);
            }
            if (!gestiopacients.findMalaltiaPacient(mp.getDniPacient(), mp.getSnomedCode(), mp.getStatus())) {
                gestiopacients.CreateMalaltiaPacient(mp);
            }
        }
        vista.mostraMissatge("Dades del XML carregades correctament.");
    }

    // OPCIÓ 2: Consultar informació personal d'un pacient
    private void consultarInfoPersonal() throws IOException, SQLException {
        String dni = vista.demana("Introdueix el DNI/NIE del pacient:");
        Pacient p = gestiopacients.findBydniNie(dni);
        if (p != null) {
            vista.mostraPacient(p);
        } else {
            vista.mostraError("No s'ha trobat cap pacient amb aquest DNI/NIE.");
        }
    }

    // OPCIÓ 3: Consultar informació mèdica d'un pacient
    private void consultarInfoMedica() throws IOException, SQLException {
        String dni = vista.demana("Introdueix el DNI/NIE del pacient:");
        List<MalaltiaPacient> historial = gestiopacients.findDiseaseBydniNie(dni);
        if (historial != null && !historial.isEmpty()) {
            vista.mostraMalaltiesPacient(historial);
        } else {
            vista.mostraError("Aquest pacient no té malalties registrades o no existeix.");
        }
    }

    // OPCIÓ 4: Consultar tots els pacients
    private void consultarTots() throws SQLException {
        List<Pacient> tots = gestiopacients.findAllPacients();
        for (Pacient p : tots) {
            vista.mostraPacient(p);
        }
    }

    // OPCIÓ 5: Modificar l'estat de la malaltia d'un pacient
    private void modificarEstat() throws IOException, SQLException {
        String dni = vista.demana("Introdueix el DNI/NIE del pacient:");
        Pacient p = gestiopacients.findBydniNie(dni);
        
        if (p != null) {
            String snomed = vista.demana("Introdueix el codi SNOMED de la malaltia:");
            String nouEstat = vista.demana("Introdueix el nou estat (ex. Activa, Curada):");
            
            boolean actualitzat = gestiopacients.updateStatus(p.getIdPatient(), snomed, nouEstat);
            if (actualitzat) {
                vista.mostraMissatge("Estat actualitzat correctament.");
            } else {
                vista.mostraError("No s'ha pogut actualitzar (revisa el codi SNOMED).");
            }
        } else {
            vista.mostraError("No existeix cap pacient amb aquest DNI/NIE.");
        }
    }
}