package com.cnmci.stats.repository;

import com.cnmci.core.model.Apprenti;
import com.cnmci.core.model.Artisan;
import com.cnmci.core.model.Utilisateur;
import jakarta.persistence.Tuple;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ApprentiRepository extends CrudRepository<Apprenti, Long> {
    List<Apprenti> findAllByStatutKycAndStatutPaiement(int kyc, int paiement, Pageable pageable);
    List<Apprenti> findAllByStatutKycOrStatutPaiement(int kyc, int paiement, Pageable pageable);
    List<Apprenti> findAllByStatutPaiement(int paiement, Pageable pageable);
    List<Apprenti> findAllByStatutPaiement(int paiement);
    List<Apprenti> findAllByStatutKyc(int kyc, Pageable pageable);
    List<Apprenti> findAll(Pageable pageable);
    List<Apprenti> findAllByUtilisateur(Utilisateur user);
    List<Apprenti> findAllByOrderByNomAsc();
    Apprenti findByNumeroImmatriculation(String numero);
    List<Apprenti> findByContact1(String contact);
    Optional<Apprenti> findByIdAndStatutPaiement(long id, int statutPaiement);
    Apprenti findByEmailIgnoreCaseOrContact1(String email, String contact);
    List<Apprenti> findAllByNomIgnoreCaseContainingOrPrenomIgnoreCaseContainingOrContact1Containing(String nom, String prenom, String contact);

    @Query(value = "select * from apprenti where concat(lower(nom),' ', lower(prenom)) like %:wordToSearch% or " +
            "contact1 like %:wordToSearch%",
            nativeQuery = true)
    List<Apprenti> findAllApprentiByNomPrenomOrContact(String wordToSearch);

    @Query(value = "select * from apprenti a where (a.statut_kyc = 0 and a.statut_paiement in (0,1,2)) or " +
            "(a.statut_kyc = 1 and a.statut_paiement in (0,1))",
            nativeQuery = true)
    List<Apprenti> findAllApprentiEnAttente(Pageable pageable);

    @Query(value = "select * from apprenti a where a.statut_kyc = 1 and a.statut_paiement = 2",
            nativeQuery = true)
    List<Apprenti> findAllApprentiValidate(Pageable pageable);

    @Query(value = "select * from apprenti a where a.statut_kyc = :statutKyc and " +
            "a.statut_paiement = :statutPaiement and " +
            "date(a.created_at) between date(:dateDebut) AND date(:dateFin)",
            nativeQuery = true)
    List<Apprenti> findAllApprentiFromReporting(int statutKyc, int statutPaiement,
                                              LocalDate dateDebut, LocalDate dateFin);

    @Query(value = "select distinct a.* from apprenti a inner join artisan_apprenti b on " +
            "a.id = b.apprenti_id inner join artisan c on c.id = b.artisan_id " +
            "inner join activite d on c.activite_id = d.id " +
            "inner join quartier e on e.id = d.quartier_siege_id " +
            "where e.id = :quartierId and a.statut_paiement = :statutPaiement and " +
            "date(a.created_at) between date(:dateDebut) AND date(:dateFin) " +
            "union " +
            "select distinct a.* from apprenti a inner join entreprise_apprenti b on " +
            "a.id = b.apprenti_id inner join entreprise c on c.id = b.entreprise_id " +
            "inner join quartier d on d.id = c.quartier_siege_id " +
            "where d.id = :quartierId and a.statut_paiement = :statutPaiement and " +
            "date(a.created_at) between date(:dateDebut) AND date(:dateFin)",
            nativeQuery = true)
    List<Apprenti> findAllApprentiFromAgentAsserment(long quartierId, int statutPaiement,
                                                   LocalDate dateDebut, LocalDate dateFin);


    @Query(value = "select a.* from apprenti a inner join artisan_apprenti b on a.id = b.apprenti_id " +
            "inner join artisan c on c.id = b.artisan_id where c.crm_id = :crmId " +
            "union " +
            "select a.* from apprenti a inner join entreprise_apprenti b on a.id = b.apprenti_id " +
            "inner join entreprise c on c.id = b.entreprise_id where c.crm_id = :crmId",
            nativeQuery = true)
    List<Apprenti> findAllApprentiFromCrm(long crmId);


    // Données de la CRM :
    @Query(value = "select sum(tot) as total from (" +
            "select count(distinct a.id) as tot from apprenti a inner join artisan_apprenti b on a.id = b.apprenti_id " +
            "inner join artisan c on c.id = b.artisan_id " +
            "where c.crm_id = :crmId and a.statut_type = :statutType " +
            "union all " +
            "select count(distinct a.id) as tot from apprenti a inner join entreprise_apprenti b on a.id = b.apprenti_id " +
            "inner join entreprise c on c.id = b.entreprise_id " +
            "where c.crm_id = :crmId and a.statut_type = :statutType " +
            ") a",
            nativeQuery = true)
    Tuple findTotalFromCrm(long crmId, int statutType);
    // Global
    @Query(value = "select count(*) as total from apprenti",
            nativeQuery = true)
    Tuple findTotal();

    List<Apprenti> findAllByRappelSmsAndStatutPaiementIn(int rappelSms, List<Integer> statutPaiement);

    @Query(value = "select a.* from apprenti a where a.statut_kyc = 1 and a.statut_paiement = 2 and " +
            "date(a.date_expiration) = date(now())",
            nativeQuery = true)
    List<Apprenti> getWhoseCardsExpireToday();
}
