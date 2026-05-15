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
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

public class InventairePDFGenerator {

    private static final DeviceRgb VIOLET_INVENTAIRE = new DeviceRgb(74, 20, 140);
    private static final DeviceRgb GRIS_CLAIR        = new DeviceRgb(240, 240, 240);
    private static final DeviceRgb ROUGE_PEREMPTION  = new DeviceRgb(183, 28, 28);
    private static final DeviceRgb ORANGE_ALERTE     = new DeviceRgb(230, 81, 0);
    private static final DeviceRgb VERT_OK           = new DeviceRgb(46, 125, 50);

    public void generer(List<Medicament> tous,
                        double valeurTotale,
                        OutputStream out) {
        try {
            PdfWriter   writer   = new PdfWriter(out);
            PdfDocument pdf      = new PdfDocument(writer);
            Document    document = new Document(pdf);
            document.setMargins(30, 40, 30, 40);

            String dateMois = LocalDate.now()
                .format(DateTimeFormatter.ofPattern("MMMM yyyy"));
            String dateAujourdhui = LocalDate.now()
                .format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));

            // ====== EN-TÊTE ======
            document.add(new Paragraph("💊 PHARMACIE TP11")
                .setFontSize(20).setBold()
                .setFontColor(VIOLET_INVENTAIRE)
                .setTextAlignment(TextAlignment.CENTER));

            document.add(new Paragraph("Yaoundé, Cameroun | Tel: +237 699 000 000")
                .setFontSize(10)
                .setTextAlignment(TextAlignment.CENTER)
                .setFontColor(ColorConstants.GRAY));

            document.add(new Paragraph(" "));

            // ====== TITRE ======
            document.add(new Paragraph("INVENTAIRE MENSUEL — " + dateMois.toUpperCase())
                .setFontSize(14).setBold()
                .setTextAlignment(TextAlignment.CENTER)
                .setBackgroundColor(VIOLET_INVENTAIRE)
                .setFontColor(ColorConstants.WHITE)
                .setPadding(8));

            document.add(new Paragraph("Édité le : " + dateAujourdhui)
                .setFontSize(9)
                .setTextAlignment(TextAlignment.RIGHT)
                .setFontColor(ColorConstants.GRAY));

            document.add(new Paragraph(" "));

            // ====== RÉSUMÉ GLOBAL ======
            Table resumeTable = new Table(UnitValue.createPercentArray(new float[]{1, 1, 1}))
                .setWidth(UnitValue.createPercentValue(100));

            // Calculs
            List<Medicament> enRupture = tous.stream()
                .filter(Medicament::isStockCritique).collect(Collectors.toList());
            List<Medicament> perimesOuProches = tous.stream()
                .filter(Medicament::isProchePremption).collect(Collectors.toList());

            ajouterCardResume(resumeTable, "Total médicaments",
                String.valueOf(tous.size()), VIOLET_INVENTAIRE);
            ajouterCardResume(resumeTable, "En rupture de stock",
                String.valueOf(enRupture.size()), ROUGE_PEREMPTION);
            ajouterCardResume(resumeTable, "Proches péremption",
                String.valueOf(perimesOuProches.size()), ORANGE_ALERTE);

            document.add(resumeTable);
            document.add(new Paragraph(" "));

            // ====== VALEUR TOTALE DU STOCK ======
            document.add(new Paragraph(
                "💰 Valeur totale du stock : " + String.format("%,.0f FCFA", valeurTotale))
                .setFontSize(13).setBold()
                .setFontColor(VERT_OK)
                .setTextAlignment(TextAlignment.RIGHT));

            document.add(new Paragraph(" "));

            // ====== TABLEAU COMPLET DES MÉDICAMENTS ======
            document.add(new Paragraph("📋 Liste complète des médicaments")
                .setFontSize(12).setBold()
                .setFontColor(VIOLET_INVENTAIRE));

            Table table = new Table(
                UnitValue.createPercentArray(new float[]{1.5f, 3, 1, 1, 1.5f, 2, 1.5f}))
                .setWidth(UnitValue.createPercentValue(100));

            // En-têtes
            ajouterEnTete(table, "Code");
            ajouterEnTete(table, "Médicament");
            ajouterEnTete(table, "Stock");
            ajouterEnTete(table, "Min.");
            ajouterEnTete(table, "Prix vente");
            ajouterEnTete(table, "Péremption");
            ajouterEnTete(table, "Valeur stock");

            boolean alt = false;
            for (Medicament m : tous) {
                DeviceRgb bg = alt ? GRIS_CLAIR : null;

                // Valeur stock de ce médicament
                BigDecimal valeurMedicament = m.getPrixVente() != null
                    ? m.getPrixVente().multiply(BigDecimal.valueOf(m.getStockActuel()))
                    : BigDecimal.ZERO;

                ajouterCellule(table, m.getCode(), bg, TextAlignment.CENTER);
                ajouterCellule(table, m.getDenomination(), bg, TextAlignment.LEFT);

                // Stock coloré
                ajouterCelluleColoree(table,
                    String.valueOf(m.getStockActuel()),
                    bg,
                    m.isStockCritique() ? ROUGE_PEREMPTION : VERT_OK);

                ajouterCellule(table, String.valueOf(m.getStockMinimum()), bg, TextAlignment.CENTER);
                ajouterCellule(table,
                    m.getPrixVente() != null
                        ? String.format("%,.0f", m.getPrixVente()) : "—",
                    bg, TextAlignment.RIGHT);

                // Date péremption colorée
                String datePer = m.getDatePeremption() != null
                    ? m.getDatePeremption().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
                    : "—";
                ajouterCelluleColoree(table, datePer, bg,
                    m.isProchePremption() ? ORANGE_ALERTE : null);

                ajouterCellule(table,
                    String.format("%,.0f", valeurMedicament),
                    bg, TextAlignment.RIGHT);

                alt = !alt;
            }

            document.add(table);
            document.add(new Paragraph(" "));

            // ====== SECTION ALERTES ======
            if (!perimesOuProches.isEmpty()) {
                document.add(new Paragraph("⚠ Médicaments périmés ou proches de la péremption")
                    .setFontSize(12).setBold()
                    .setFontColor(ORANGE_ALERTE)
                    .setMarginTop(15));

                Table alerteTable = new Table(
                    UnitValue.createPercentArray(new float[]{2, 4, 2, 2}))
                    .setWidth(UnitValue.createPercentValue(100));

                ajouterEnTeteRouge(alerteTable, "Code");
                ajouterEnTeteRouge(alerteTable, "Médicament");
                ajouterEnTeteRouge(alerteTable, "Date péremption");
                ajouterEnTeteRouge(alerteTable, "Stock restant");

                for (Medicament m : perimesOuProches) {
                    String datePer = m.getDatePeremption() != null
                        ? m.getDatePeremption().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
                        : "—";
                    boolean estPerime = m.getDatePeremption() != null
                        && m.getDatePeremption().isBefore(LocalDate.now());

                    DeviceRgb couleur = estPerime ? ROUGE_PEREMPTION : ORANGE_ALERTE;
                    alerteTable.addCell(cellAlerte(m.getCode(), couleur));
                    alerteTable.addCell(cellAlerte(m.getDenomination(), couleur));
                    alerteTable.addCell(cellAlerte(datePer, couleur));
                    alerteTable.addCell(cellAlerte(String.valueOf(m.getStockActuel()), couleur));
                }

                document.add(alerteTable);
            }

            // ====== TOTAL FINAL ======
            document.add(new Paragraph(" "));
            document.add(new Paragraph(
                "VALEUR TOTALE DU STOCK : " + String.format("%,.0f FCFA", valeurTotale))
                .setFontSize(14).setBold()
                .setTextAlignment(TextAlignment.RIGHT)
                .setBackgroundColor(VIOLET_INVENTAIRE)
                .setFontColor(ColorConstants.WHITE)
                .setPadding(10));

            // ====== PIED DE PAGE ======
            document.add(new Paragraph(" "));
            document.add(new Paragraph(
                "Document généré automatiquement par le système de gestion — " + dateAujourdhui)
                .setFontSize(8)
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
            .add(new Paragraph(texte).setBold().setFontColor(ColorConstants.WHITE).setFontSize(9))
            .setBackgroundColor(VIOLET_INVENTAIRE)
            .setTextAlignment(TextAlignment.CENTER)
            .setPadding(5));
    }

    private void ajouterEnTeteRouge(Table table, String texte) {
        table.addHeaderCell(new Cell()
            .add(new Paragraph(texte).setBold().setFontColor(ColorConstants.WHITE).setFontSize(9))
            .setBackgroundColor(ORANGE_ALERTE)
            .setTextAlignment(TextAlignment.CENTER)
            .setPadding(5));
    }

    private void ajouterCellule(Table table, String texte,
                                 DeviceRgb bg, TextAlignment align) {
        Cell cell = new Cell()
            .add(new Paragraph(texte != null ? texte : "").setFontSize(9))
            .setTextAlignment(align)
            .setPadding(4);
        if (bg != null) cell.setBackgroundColor(bg);
        table.addCell(cell);
    }

    private void ajouterCelluleColoree(Table table, String texte,
                                        DeviceRgb bg, DeviceRgb couleurTexte) {
        Paragraph p = new Paragraph(texte != null ? texte : "").setFontSize(9).setBold();
        if (couleurTexte != null) p.setFontColor(couleurTexte);
        Cell cell = new Cell().add(p).setTextAlignment(TextAlignment.CENTER).setPadding(4);
        if (bg != null) cell.setBackgroundColor(bg);
        table.addCell(cell);
    }

    private void ajouterCardResume(Table table, String label,
                                    String valeur, DeviceRgb couleur) {
        table.addCell(new Cell()
            .add(new Paragraph(label).setFontSize(10).setFontColor(ColorConstants.GRAY))
            .add(new Paragraph(valeur).setFontSize(20).setBold().setFontColor(couleur))
            .setTextAlignment(TextAlignment.CENTER)
            .setPadding(10)
            .setBackgroundColor(GRIS_CLAIR));
    }

    private Cell cellAlerte(String texte, DeviceRgb couleur) {
        return new Cell()
            .add(new Paragraph(texte != null ? texte : "")
                .setFontSize(9).setFontColor(couleur).setBold())
            .setTextAlignment(TextAlignment.CENTER)
            .setPadding(4);
    }
}