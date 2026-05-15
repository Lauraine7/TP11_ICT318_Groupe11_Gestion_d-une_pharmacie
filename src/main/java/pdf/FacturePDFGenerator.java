package pdf;

import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.colors.DeviceRgb;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.*;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import model.LigneVentePharma;
import model.VentePharmacie;

import java.io.OutputStream;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class FacturePDFGenerator {

    // Couleurs
    private static final DeviceRgb VERT_PHARMACIE = new DeviceRgb(46, 125, 50);
    private static final DeviceRgb GRIS_CLAIR     = new DeviceRgb(240, 240, 240);

    public void generer(VentePharmacie vente,
                        List<LigneVentePharma> lignes,
                        OutputStream out) {
        try {
            PdfWriter   writer   = new PdfWriter(out);
            PdfDocument pdf      = new PdfDocument(writer);
            Document    document = new Document(pdf);
            document.setMargins(30, 40, 30, 40);

            // ====== EN-TÊTE ======
            Paragraph entete = new Paragraph("💊 PHARMACIE TP11")
                .setFontSize(22)
                .setBold()
                .setFontColor(VERT_PHARMACIE)
                .setTextAlignment(TextAlignment.CENTER);
            document.add(entete);

            document.add(new Paragraph("Yaoundé, Cameroun | Tel: +237 699 000 000")
                .setFontSize(10)
                .setTextAlignment(TextAlignment.CENTER)
                .setFontColor(ColorConstants.GRAY));

            document.add(new Paragraph(" "));

            // ====== TITRE FACTURE ======
            document.add(new Paragraph("FACTURE DE VENTE")
                .setFontSize(16)
                .setBold()
                .setTextAlignment(TextAlignment.CENTER)
                .setBackgroundColor(VERT_PHARMACIE)
                .setFontColor(ColorConstants.WHITE)
                .setPadding(8));

            document.add(new Paragraph(" "));

            // ====== INFOS FACTURE ======
            Table infoTable = new Table(UnitValue.createPercentArray(new float[]{1, 1}))
                .setWidth(UnitValue.createPercentValue(100));

            // Colonne gauche
            Cell gauche = new Cell()
                .setBorder(null)
                .add(new Paragraph("N° Facture : " + vente.getNumeroFacture()).setBold())
                .add(new Paragraph("Date : " + vente.getDateHeure()
                    .format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))))
                .add(new Paragraph("Pharmacien : " + nvl(vente.getPharmacienNom())));

            // Colonne droite
            Cell droite = new Cell()
                .setBorder(null)
                .setTextAlignment(TextAlignment.RIGHT)
                .add(new Paragraph("Patient : " + nvl(vente.getPatientNom(), "Anonyme")))
                .add(new Paragraph("Médecin : " + nvl(vente.getMedecinNom(), "/")));

            infoTable.addCell(gauche);
            infoTable.addCell(droite);
            document.add(infoTable);

            document.add(new Paragraph(" "));

            // ====== TABLEAU DES LIGNES ======
            Table table = new Table(UnitValue.createPercentArray(new float[]{3, 1, 2, 2}))
                .setWidth(UnitValue.createPercentValue(100));

            // En-têtes colonnes
            ajouterEnTete(table, "Médicament");
            ajouterEnTete(table, "Qté");
            ajouterEnTete(table, "Prix Unitaire");
            ajouterEnTete(table, "Sous-Total");

            // Lignes de vente
            boolean ligneAlternee = false;
            for (LigneVentePharma ligne : lignes) {
                DeviceRgb bg = ligneAlternee ? GRIS_CLAIR : null;

                ajouterCellule(table, nvl(ligne.getMedicamentNom()), bg, TextAlignment.LEFT);
                ajouterCellule(table, String.valueOf(ligne.getQuantite()), bg, TextAlignment.CENTER);
                ajouterCellule(table, formatFCFA(ligne.getPrixUnitaire()), bg, TextAlignment.RIGHT);
                ajouterCellule(table, formatFCFA(ligne.getSousTotal()), bg, TextAlignment.RIGHT);

                ligneAlternee = !ligneAlternee;
            }

            document.add(table);

            // ====== TOTAL ======
            document.add(new Paragraph(" "));

            Table totalTable = new Table(UnitValue.createPercentArray(new float[]{3, 1}))
                .setWidth(UnitValue.createPercentValue(100));

            Cell labelTotal = new Cell()
                .add(new Paragraph("TOTAL À PAYER").setBold().setFontSize(13))
                .setTextAlignment(TextAlignment.RIGHT)
                .setBackgroundColor(VERT_PHARMACIE)
                .setFontColor(ColorConstants.WHITE)
                .setPadding(8)
                .setBorderRight(null);

            Cell montantTotal = new Cell()
                .add(new Paragraph(formatFCFA(vente.getTotalFcfa())).setBold().setFontSize(13))
                .setTextAlignment(TextAlignment.CENTER)
                .setBackgroundColor(VERT_PHARMACIE)
                .setFontColor(ColorConstants.WHITE)
                .setPadding(8)
                .setBorderLeft(null);

            totalTable.addCell(labelTotal);
            totalTable.addCell(montantTotal);
            document.add(totalTable);

            // ====== PIED DE PAGE ======
            document.add(new Paragraph(" "));
            document.add(new Paragraph("Merci pour votre confiance. Conservez cette facture.")
                .setFontSize(9)
                .setTextAlignment(TextAlignment.CENTER)
                .setFontColor(ColorConstants.GRAY));

            document.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ====== Helpers ======
    private void ajouterEnTete(Table table, String texte) {
        table.addHeaderCell(new Cell()
            .add(new Paragraph(texte).setBold().setFontColor(ColorConstants.WHITE))
            .setBackgroundColor(VERT_PHARMACIE)
            .setTextAlignment(TextAlignment.CENTER)
            .setPadding(6));
    }

    private void ajouterCellule(Table table, String texte,
                                 DeviceRgb bg, TextAlignment align) {
        Cell cell = new Cell()
            .add(new Paragraph(texte))
            .setTextAlignment(align)
            .setPadding(5);
        if (bg != null) cell.setBackgroundColor(bg);
        table.addCell(cell);
    }

    private String formatFCFA(BigDecimal montant) {
        if (montant == null) return "0 FCFA";
        return String.format("%,.0f FCFA", montant);
    }

    private String nvl(String val) {
        return val != null ? val : "";
    }

    private String nvl(String val, String defaut) {
        return (val != null && !val.isEmpty()) ? val : defaut;
    }
}