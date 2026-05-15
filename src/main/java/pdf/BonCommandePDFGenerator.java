package pdf;

import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.colors.DeviceRgb;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.*;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import model.Medicament;

import java.io.OutputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class BonCommandePDFGenerator {

    private static final DeviceRgb BLEU_COMMANDE = new DeviceRgb(13, 71, 161);
    private static final DeviceRgb GRIS_CLAIR    = new DeviceRgb(240, 240, 240);
    private static final DeviceRgb ROUGE_ALERTE  = new DeviceRgb(183, 28, 28);

    public void generer(List<Medicament> medicamentsEnRupture, OutputStream out) {
        try {
            PdfWriter   writer   = new PdfWriter(out);
            PdfDocument pdf      = new PdfDocument(writer);
            Document    document = new Document(pdf);
            document.setMargins(30, 40, 30, 40);

            // ====== EN-TÊTE PHARMACIE ======
            document.add(new Paragraph("💊 PHARMACIE TP11")
                .setFontSize(20).setBold()
                .setFontColor(BLEU_COMMANDE)
                .setTextAlignment(TextAlignment.CENTER));

            document.add(new Paragraph("Yaoundé, Cameroun | Tel: +237 699 000 000")
                .setFontSize(10)
                .setTextAlignment(TextAlignment.CENTER)
                .setFontColor(ColorConstants.GRAY));

            document.add(new Paragraph(" "));

            // ====== TITRE BON DE COMMANDE ======
            document.add(new Paragraph("BON DE COMMANDE FOURNISSEUR")
                .setFontSize(15).setBold()
                .setTextAlignment(TextAlignment.CENTER)
                .setBackgroundColor(BLEU_COMMANDE)
                .setFontColor(ColorConstants.WHITE)
                .setPadding(8));

            document.add(new Paragraph(" "));

            // ====== DATE ET INFO ======
            String dateAujourdhui = LocalDate.now()
                .format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));

            document.add(new Paragraph("Date de commande : " + dateAujourdhui)
                .setBold().setFontSize(11));

            document.add(new Paragraph(
                "⚠ Les médicaments ci-dessous sont en rupture de stock et nécessitent un réapprovisionnement urgent.")
                .setFontSize(10)
                .setFontColor(ROUGE_ALERTE)
                .setItalic());

            document.add(new Paragraph(" "));

            if (medicamentsEnRupture == null || medicamentsEnRupture.isEmpty()) {
                document.add(new Paragraph("✅ Aucun médicament en rupture de stock.")
                    .setFontSize(12)
                    .setFontColor(new DeviceRgb(46, 125, 50))
                    .setTextAlignment(TextAlignment.CENTER));
            } else {

                // ====== GROUPER PAR FOURNISSEUR ======
                Map<String, List<Medicament>> parFournisseur = medicamentsEnRupture.stream()
                    .collect(Collectors.groupingBy(m ->
                        m.getFournisseurNom() != null ? m.getFournisseurNom() : "Fournisseur inconnu"
                    ));

                for (Map.Entry<String, List<Medicament>> entry : parFournisseur.entrySet()) {

                    // Titre fournisseur
                    document.add(new Paragraph("Fournisseur : " + entry.getKey())
                        .setBold().setFontSize(12)
                        .setFontColor(BLEU_COMMANDE)
                        .setMarginTop(10));

                    // Tableau médicaments du fournisseur
                    Table table = new Table(UnitValue.createPercentArray(new float[]{2, 3, 1, 1, 2}))
                        .setWidth(UnitValue.createPercentValue(100));

                    // En-têtes
                    ajouterEnTete(table, "Code");
                    ajouterEnTete(table, "Médicament");
                    ajouterEnTete(table, "Stock actuel");
                    ajouterEnTete(table, "Stock min.");
                    ajouterEnTete(table, "Qté à commander");

                    boolean alt = false;
                    for (Medicament m : entry.getValue()) {
                        DeviceRgb bg = alt ? GRIS_CLAIR : null;
                        int qteACommander = (m.getStockMinimum() * 2) - m.getStockActuel();

                        ajouterCellule(table, m.getCode(),              bg, TextAlignment.CENTER);
                        ajouterCellule(table, m.getDenomination(),      bg, TextAlignment.LEFT);
                        ajouterCelluleRouge(table, String.valueOf(m.getStockActuel()),  bg);
                        ajouterCellule(table, String.valueOf(m.getStockMinimum()),      bg, TextAlignment.CENTER);
                        ajouterCellule(table, String.valueOf(qteACommander),            bg, TextAlignment.CENTER);
                        alt = !alt;
                    }

                    document.add(table);
                    document.add(new Paragraph(" "));
                }
            }

            // ====== SIGNATURES ======
            document.add(new Paragraph(" "));
            document.add(new Paragraph(" "));

            Table sigTable = new Table(UnitValue.createPercentArray(new float[]{1, 1}))
                .setWidth(UnitValue.createPercentValue(100));

            sigTable.addCell(new Cell().setBorder(null)
                .add(new Paragraph("Signature Responsable Pharmacie").setBold())
                .add(new Paragraph(" "))
                .add(new Paragraph("________________________")));

            sigTable.addCell(new Cell().setBorder(null)
                .setTextAlignment(TextAlignment.RIGHT)
                .add(new Paragraph("Signature Fournisseur").setBold())
                .add(new Paragraph(" "))
                .add(new Paragraph("________________________")));

            document.add(sigTable);

            document.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ====== Helpers ======
    private void ajouterEnTete(Table table, String texte) {
        table.addHeaderCell(new Cell()
            .add(new Paragraph(texte).setBold().setFontColor(ColorConstants.WHITE))
            .setBackgroundColor(BLEU_COMMANDE)
            .setTextAlignment(TextAlignment.CENTER)
            .setPadding(6));
    }

    private void ajouterCellule(Table table, String texte,
                                 DeviceRgb bg, TextAlignment align) {
        Cell cell = new Cell()
            .add(new Paragraph(texte != null ? texte : ""))
            .setTextAlignment(align)
            .setPadding(5);
        if (bg != null) cell.setBackgroundColor(bg);
        table.addCell(cell);
    }

    private void ajouterCelluleRouge(Table table, String texte, DeviceRgb bg) {
        Cell cell = new Cell()
            .add(new Paragraph(texte).setFontColor(ROUGE_ALERTE).setBold())
            .setTextAlignment(TextAlignment.CENTER)
            .setPadding(5);
        if (bg != null) cell.setBackgroundColor(bg);
        table.addCell(cell);
    }
}