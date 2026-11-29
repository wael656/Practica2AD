package com.fisiofino;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Date;
import java.util.ArrayList;
import java.util.List;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

import com.fisiofino.model.MalaltiaPacient;
import com.fisiofino.model.Pacient;

public class LectorXML {
    static Pacient p;
    static MalaltiaPacient mp;

    public static List<Pacient> llegirPacients(Path entradaXML) throws IOException, ParserConfigurationException, SAXException {
        Document doc = obtenirDocument(entradaXML);
        Element arrel = doc.getDocumentElement();
        List<Pacient> pacients = new ArrayList<>();

        recorrer(arrel, 0, pacients, new ArrayList<>());
        return pacients;
    }

    public static List<MalaltiaPacient> llegirMalalties(Path entradaXML) throws IOException, ParserConfigurationException, SAXException {
        Document doc = obtenirDocument(entradaXML);
        Element arrel = doc.getDocumentElement();
        List<MalaltiaPacient> malalties = new ArrayList<>();

        recorrer(arrel, 0, new ArrayList<>(), malalties);
        return malalties;
    }

    public static Document obtenirDocument(Path entradaXML)
            throws IOException, ParserConfigurationException, SAXException {

        DocumentBuilder builder = DocumentBuilderFactory.newInstance().newDocumentBuilder();

        try (InputStream is = Files.newInputStream(entradaXML)) {
            Document doc = builder.parse(is);
            doc.getDocumentElement().normalize();
            return doc;
        }
    }

    public static void recorrer(Node node, int nivell, List<Pacient> pacients, List<MalaltiaPacient> malPacients) {
        
        // Cas base 1: només tractem elements
        if (node.getNodeType() != Node.ELEMENT_NODE) return;

        // Nota: Si l'XML té un sol pacient (<ClinicalDocument> és l'arrel), inicialitzem 'p' en entrar a <recordTarget>
        if (node.getNodeName().equals("recordTarget")) {
            p = new Pacient();
        }

        if (node.getNodeName().equals("problem")) {
            mp = new MalaltiaPacient();
            if (p != null) {
                mp.setDniPacient(p.getNif());
            }
        }

        // Extracció d'atributs
        NamedNodeMap atributs = node.getAttributes();
        for (int i = 0; i < atributs.getLength(); i++) {
            Node at = atributs.item(i);
            String nomAtribut = at.getNodeName();
            String valorAtribut = at.getNodeValue();

            if (node.getNodeName().equals("telecom") && nomAtribut.equals("value")) {
                if (valorAtribut.contains("tel:")) {
                    p.setTelephone(valorAtribut.substring(4));
                } else if (valorAtribut.contains("mailto:")) {
                    p.setEmail(valorAtribut.substring(7));
                }
            } else if (node.getNodeName().equals("administrativeGenderCode") && nomAtribut.equals("code")) {
                p.setGender(valorAtribut);
            } else if (node.getNodeName().equals("birthTime") && nomAtribut.equals("value")) {
                // Convertim "19721102" a "1972-11-02" per a java.sql.Date
                if (valorAtribut.length() == 8) {
                    String dataFormatejada = valorAtribut.substring(0, 4) + "-" + 
                                            valorAtribut.substring(4, 6) + "-" + 
                                            valorAtribut.substring(6, 8);
                    p.setBirthDate(Date.valueOf(dataFormatejada));
                }
            } else if (node.getNodeName().equals("code") && mp != null && nomAtribut.equals("code")) {
                mp.setSnomedCode(valorAtribut);
            } else if (node.getNodeName().equals("dose") && mp != null) {
                // Afegim la dosi al tractament
                String actual = mp.getTreatment() != null ? mp.getTreatment() : "";
                if (nomAtribut.equals("value")) {
                    mp.setTreatment(actual + " (" + valorAtribut);
                } else if (nomAtribut.equals("unit")) {
                    mp.setTreatment(actual + " " + valorAtribut + ")");
                }
            }
        }

        // Cas base 2: element fulla
        if (esFulla(node)) {
            String text = node.getTextContent().trim();
            switch (node.getNodeName()) {
                case "given":
                    if (p != null) p.setGivenName(text);
                    break;
                case "family":
                    if (p != null) p.setFamilyName(text);
                    break;
                case "dni":
                    if (p != null) p.setNif(text);
                    break;
                case "streetAddressLine":
                    if (p != null) p.setAddress(text);
                    break;
                case "city":
                    if (p != null) p.setCity(text);
                    break;
                case "postalCode":
                    if (p != null) p.setPostalCode(text);
                    break;
                case "country":
                    if (p != null) p.setCountry(text);
                    break;
                case "code":
                    if (mp != null) mp.setNameDisease(text);
                    break;
                case "status":
                    if (mp != null) mp.setStatus(text);
                    break;
                case "medication":
                    if (mp != null) mp.setTreatment(text);
                    break;
                case "frequency":
                    if (mp != null && mp.getTreatment() != null) {
                        mp.setTreatment(mp.getTreatment() + " - " + text);
                    }
                    break;
            }
            return;
        }

        // Cas recursiu: explorem els fills
        NodeList fills = node.getChildNodes();
        for (int i = 0; i < fills.getLength(); i++) {
            recorrer(fills.item(i), nivell + 1, pacients, malPacients);
        }

        // En tancar l'etiqueta </problem> o </ClinicalDocument>, guardem els objectes a les llistes
        if (node.getNodeName().equals("problem") && mp != null) {
            malPacients.add(mp);
            mp = null;
        }
        if (node.getNodeName().equals("ClinicalDocument") && p != null) {
            pacients.add(p);
            p = null;
        }
    }

    static boolean esFulla(Node node) {
        NodeList fills = node.getChildNodes();
        for (int i = 0; i < fills.getLength(); i++) {
            if (fills.item(i).getNodeType() == Node.ELEMENT_NODE) return false;
        }
        return true;
    }
}