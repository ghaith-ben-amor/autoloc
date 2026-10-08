package tn.esprit.autoloc.service;

import tn.esprit.autoloc.domain.Paiement;
import java.util.List;

public interface IPaiementService {
    List<Paiement> retrieveAllPaiements();
    Paiement addPaiement(Paiement e);
    Paiement updatePaiement(Paiement e);
    Paiement retrievePaiement(Long idPaiement);
    void removePaiement(Long idPaiement);
}
