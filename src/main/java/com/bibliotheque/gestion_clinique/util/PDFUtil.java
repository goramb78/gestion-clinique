package com.bibliotheque.gestion_clinique.util;
import com.itextpdf.text.pdf.draw.LineSeparator;
import com.bibliotheque.gestion_clinique.modele.Consultation;
import com.bibliotheque.gestion_clinique.modele.Facture;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import java.io.FileOutputStream;
import java.time.format.DateTimeFormatter;

public class PDFUtil {

    private static final Font TITRE      = new Font(Font.FontFamily.HELVETICA, 18, Font.BOLD);
    private static final Font SOUS_TITRE = new Font(Font.FontFamily.HELVETICA, 14, Font.BOLD);
    private static final Font NORMAL     = new Font(Font.FontFamily.HELVETICA, 12);
    private static final Font BOLD       = new Font(Font.FontFamily.HELVETICA, 12, Font.BOLD);
    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");

    // Empêcher l'instanciation
    private PDFUtil() {}

    // FACTURE PDF
    public static void genererFacture(Facture facture) throws Exception {
        String nomFichier = "Facture_" + facture.getId() + ".pdf";
        Document document = new Document();
        PdfWriter.getInstance(document, new FileOutputStream(nomFichier));
        document.open();

        ajouterEntete(document, "FACTURE MÉDICALE");

        document.add(new Paragraph(" "));
        LineSeparator ls = new LineSeparator();
        document.add(new Chunk(ls));
        document.add(new Paragraph(" "));

        document.add(creerParagraphe("N° Facture  : ", String.valueOf(facture.getId())));
        document.add(creerParagraphe("Date        : ", facture.getDate().format(FORMATTER)));
        document.add(creerParagraphe("Statut      : ", facture.getStatut().toString()));
        document.add(new Paragraph(" "));

        document.add(new Paragraph("INFORMATIONS PATIENT", SOUS_TITRE));
        document.add(new Chunk(ls));
        document.add(creerParagraphe("Patient     : ", facture.getPatient().toString()));
        document.add(creerParagraphe("Téléphone   : ", facture.getPatient().getTelephone()));
        document.add(new Paragraph(" "));

        document.add(new Paragraph("DÉTAILS PAIEMENT", SOUS_TITRE));
        document.add(new Chunk(ls));

        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(60);
        table.setHorizontalAlignment(Element.ALIGN_LEFT);
        ajouterCelluleTable(table, "Description",           true);
        ajouterCelluleTable(table, "Montant",               true);
        ajouterCelluleTable(table, "Consultation médicale", false);
        ajouterCelluleTable(table, facture.getMontant() + " DH", false);
        document.add(table);
        document.add(new Paragraph(" "));

        document.add(creerParagraphe("Mode paiement : ",
                facture.getModePaiement() != null ?
                        facture.getModePaiement() : "Non spécifié"));

        document.add(new Paragraph(" "));
        Paragraph total = new Paragraph(
                "TOTAL : " + facture.getMontant() + " DH",
                new Font(Font.FontFamily.HELVETICA, 14, Font.BOLD));
        total.setAlignment(Element.ALIGN_RIGHT);
        document.add(total);

        ajouterPiedDePage(document);
        document.close();
        System.out.println(" Facture PDF générée : " + nomFichier);
    }

    // ORDONNANCE PDF
    public static void genererOrdonnance(Consultation consultation) throws Exception {
        String nomFichier = "Ordonnance_" + consultation.getId() + ".pdf";
        Document document = new Document();
        PdfWriter.getInstance(document, new FileOutputStream(nomFichier));
        document.open();

        ajouterEntete(document, "ORDONNANCE MÉDICALE");

        document.add(new Paragraph(" "));
        LineSeparator ls = new LineSeparator();
        document.add(new Chunk(ls));
        document.add(new Paragraph(" "));

        document.add(new Paragraph("MÉDECIN", SOUS_TITRE));
        document.add(creerParagraphe("Dr. ", consultation.getMedecin().toString()));
        document.add(new Paragraph(" "));

        document.add(new Paragraph("PATIENT", SOUS_TITRE));
        document.add(new Chunk(ls));
        document.add(creerParagraphe("Nom       : ", consultation.getPatient().toString()));
        document.add(creerParagraphe("Téléphone : ", consultation.getPatient().getTelephone()));
        document.add(creerParagraphe("Date      : ", consultation.getDate().format(FORMATTER)));
        document.add(new Paragraph(" "));

        document.add(new Paragraph("DIAGNOSTIC", SOUS_TITRE));
        document.add(new Chunk(ls));
        document.add(new Paragraph(consultation.getDiagnostic(), NORMAL));
        document.add(new Paragraph(" "));

        document.add(new Paragraph("PRESCRIPTION", SOUS_TITRE));
        document.add(new Chunk(ls));
        document.add(new Paragraph(
                consultation.getPrescription() != null ?
                        consultation.getPrescription() : "Aucune prescription", NORMAL));
        document.add(new Paragraph(" "));

        if (consultation.getObservations() != null &&
                !consultation.getObservations().isEmpty()) {
            document.add(new Paragraph("OBSERVATIONS", SOUS_TITRE));
            document.add(new Chunk(ls));
            document.add(new Paragraph(consultation.getObservations(), NORMAL));
            document.add(new Paragraph(" "));
        }

        document.add(new Paragraph(" "));
        Paragraph signature = new Paragraph(
                "Signature du médecin : ___________________", NORMAL);
        signature.setAlignment(Element.ALIGN_RIGHT);
        document.add(signature);

        ajouterPiedDePage(document);
        document.close();
        System.out.println(" Ordonnance PDF générée : " + nomFichier);
    }

    // ===================== MÉTHODES UTILITAIRES =====================
    private static void ajouterEntete(Document document,
                                      String titre) throws Exception {
        Paragraph clinique = new Paragraph(" CLINIQUE MÉDICALE", TITRE);
        clinique.setAlignment(Element.ALIGN_CENTER);
        document.add(clinique);

        Paragraph adresse = new Paragraph(
                "123 Rue de la Santé — Tél: 05 22 00 00 00",
                new Font(Font.FontFamily.HELVETICA, 10));
        adresse.setAlignment(Element.ALIGN_CENTER);
        document.add(adresse);

        document.add(new Paragraph(" "));

        Paragraph titreParagraph = new Paragraph(titre, SOUS_TITRE);
        titreParagraph.setAlignment(Element.ALIGN_CENTER);
        document.add(titreParagraph);
    }

    private static void ajouterPiedDePage(Document document) throws Exception {
        document.add(new Paragraph(" "));
        LineSeparator ls = new LineSeparator();
        document.add(new Chunk(ls));
        Paragraph piedDePage = new Paragraph(
                "Document généré automatiquement — Clinique Médicale",
                new Font(Font.FontFamily.HELVETICA, 9, Font.ITALIC));
        piedDePage.setAlignment(Element.ALIGN_CENTER);
        document.add(piedDePage);
    }

    private static Paragraph creerParagraphe(String label, String valeur) {
        Paragraph p = new Paragraph();
        p.add(new Chunk(label, BOLD));
        p.add(new Chunk(valeur, NORMAL));
        return p;
    }

    private static void ajouterCelluleTable(PdfPTable table,
                                            String texte,
                                            boolean estEntete) {
        PdfPCell cell = new PdfPCell(new Phrase(texte,
                estEntete ? BOLD : NORMAL));
        cell.setPadding(8);
        if (estEntete) {
            cell.setBackgroundColor(BaseColor.LIGHT_GRAY);
        }
        table.addCell(cell);
    }
}