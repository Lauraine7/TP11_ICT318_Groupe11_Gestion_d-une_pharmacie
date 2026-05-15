package service;

import model.Fournisseur;
import model.Medicament;

import java.time.format.DateTimeFormatter;
import java.util.logging.Logger;

/**
 * SMSService — version simulée (sans modem physique).
 * Les messages sont loggés dans la console.
 * Pour activer l'envoi réel, installer SMSLib et décommenter le code modem.
 */
public class SMSService {

    private static final Logger LOGGER = Logger.getLogger(SMSService.class.getName());
    private static final String NUMERO_ADMIN = "+237699000000";

    // ================================================================
    // ALERTE RUPTURE DE STOCK
    // ================================================================
    public void envoyerAlerteRupture(Medicament medicament, Fournisseur fournisseur) {
        String message = "Stock critique : " + medicament.getDenomination()
                + " -- " + medicament.getStockActuel() + " unites."
                + " Commander chez " + fournisseur.getNom();

        String destinataire = formaterNumero(fournisseur.getTelephone());
        envoyerSMS(destinataire, message);
    }

    // ================================================================
    // ALERTE PÉREMPTION
    // ================================================================
    public void envoyerAlertePeremption(Medicament medicament) {
        if (medicament.getDatePeremption() == null) return;

        String dateFormatee = medicament.getDatePeremption()
                .format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));

        String message = "ATTENTION : " + medicament.getDenomination()
                + " expire dans 30 jours (" + dateFormatee + ")";

        envoyerSMS(NUMERO_ADMIN, message);
    }

    // ================================================================
    // ENVOI SMS (simulé — logger uniquement)
    // ================================================================
    private void envoyerSMS(String destinataire, String message) {
        if (destinataire == null || destinataire.trim().isEmpty()) {
            LOGGER.warning("[SMS] Numero manquant — SMS non envoye.");
            return;
        }

        // ---- Simulation : afficher dans la console ----
        LOGGER.info("[SMS] --> " + destinataire + " : " + message);
        System.out.println("[SMS SIMULE] A: " + destinataire + " | Message: " + message);

        /*
         * ---- Pour activer l'envoi réel avec SMSLib ----
         * Ajouter SMSLib dans pom.xml puis décommenter :
         *
         * SerialModemGateway gateway = new SerialModemGateway(
         *     "modem.com1", "COM3", 19200, "Huawei", "E1550");
         * gateway.setOutbound(true);
         * Service smsService = Service.getInstance();
         * smsService.addGateway(gateway);
         * smsService.startService();
         * OutboundMessage msg = new OutboundMessage(destinataire, message);
         * smsService.sendMessage(msg);
         * smsService.stopService();
         */
    }

    // ================================================================
    // FORMATER LE NUMÉRO
    // ================================================================
    private String formaterNumero(String numero) {
        if (numero == null) return "";
        numero = numero.trim().replaceAll("\\s+", "");
        if (numero.startsWith("+")) return numero;
        if (numero.startsWith("6") && numero.length() == 9) return "+237" + numero;
        if (numero.startsWith("237")) return "+" + numero;
        return numero;
    }
}