package tn.esprit.autoloc.service;

import tn.esprit.autoloc.domain.Contrat;
import java.util.List;

public interface IContratService {
    List<Contrat> retrieveAllContrats();
    Contrat addContrat(Contrat e);
    Contrat updateContrat(Contrat e);
    Contrat retrieveContrat(Long idContrat);
    void removeContrat(Long idContrat);
}
