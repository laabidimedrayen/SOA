package com.example;

import java.io.File;
import java.io.IOException;
import java.util.Scanner;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import javax.xml.validation.Validator;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathExpression;
import javax.xml.xpath.XPathFactory;

import org.w3c.dom.Document;
import org.xml.sax.SAXException;

public class Main {
    public static void main(String[] args) {
        String xmlFile = "src/main/resources/films.xml";
        String xsdFile = "src/main/resources/films.xsd";
        Scanner scanner = new Scanner(System.in);

        //  Validation XML / XSD
        if (!validateXMLSchema(xsdFile, xmlFile)) {
            System.out.println("❌ Le fichier XML n'est pas valide !");
            scanner.close();
            return;
        }
        System.out.println("✅ Le fichier XML est valide !");

        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.parse(new File(xmlFile));
            XPathFactory xPathFactory = XPathFactory.newInstance();
            XPath xpath = xPathFactory.newXPath();

            while (true) {
                System.out.println("\n🎬 Menu des films :");
                System.out.println("1. Rechercher un film par titre");
                System.out.println("2. Afficher tous les films");
                System.out.println("3. Afficher les films de Christopher Nolan");
                System.out.println("4. Quitter");
                System.out.print("\nChoisissez une option (1-4) : ");

                String choix = scanner.nextLine();
                switch (choix) {
                    case "1":
                        System.out.print("Entrez le titre du film à rechercher : ");
                        String titre = scanner.nextLine();
                        XPathExpression exprSearch = xpath.compile(
                           String.format("//film[contains(translate(titre, 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', " +
                           "'abcdefghijklmnopqrstuvwxyz'), '%s')]/titre/text()",
                           titre.toLowerCase().replace("'", "''").replace("\"", "&quot;")));
                        org.w3c.dom.NodeList resultats = (org.w3c.dom.NodeList) exprSearch.evaluate(doc, XPathConstants.NODESET);
                        if (resultats.getLength() > 0) {
                            System.out.println("\nFilms trouvés :");
                            for (int i = 0; i < resultats.getLength(); i++) {
                                System.out.println("- " + resultats.item(i).getNodeValue());
                            }
                        } else {
                            System.out.println(" Aucun film trouvé avec ce titre.");
                        }
                        break;

                    case "2":
                        XPathExpression expr1 = xpath.compile("//film/titre/text()");
                        System.out.println("\n📋 Liste de tous les films :");
                        org.w3c.dom.NodeList allFilms = (org.w3c.dom.NodeList) expr1.evaluate(doc, XPathConstants.NODESET);
                        for (int i = 0; i < allFilms.getLength(); i++) {
                            System.out.println("- " + allFilms.item(i).getNodeValue());
                        }
                        break;

                    case "3":
                        XPathExpression expr2 = xpath.compile("//film[realisateur='Christopher Nolan']/titre/text()");
                        System.out.println("\n🎥 Films réalisés par Christopher Nolan :");
                        org.w3c.dom.NodeList nolanFilms = (org.w3c.dom.NodeList) expr2.evaluate(doc, XPathConstants.NODESET);
                        for (int i = 0; i < nolanFilms.getLength(); i++) {
                            System.out.println("- " + nolanFilms.item(i).getNodeValue());
                        }
                        break;

                    case "4":
                        System.out.println("Au revoir ! 👋");
                        scanner.close();
                        return;

                    default:
                        System.out.println("❌ Option invalide. Veuillez choisir entre 1 et 4.");
                }
            }
        } catch (Exception e) {
            System.out.println("❌ Une erreur est survenue : " + e.getMessage());
            scanner.close();
        }
    }

    public static boolean validateXMLSchema(String xsdPath, String xmlPath) {
        try {
            SchemaFactory factory = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
            Schema schema = factory.newSchema(new File(xsdPath));
            Validator validator = schema.newValidator();
            validator.validate(new javax.xml.transform.stream.StreamSource(new File(xmlPath)));
            return true;
        } catch (IOException | SAXException e) {
            System.out.println("Erreur : " + e.getMessage());
            return false;
        }
    }
}