package com.cnmci.stats.repository;

import com.cnmci.core.model.Apprenti;
import com.cnmci.core.model.Compagnon;
import com.cnmci.core.model.Utilisateur;
import jakarta.persistence.Tuple;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface CompagnonRepository extends CrudRepository<Compagnon, Long> {
    List<Compagnon> findAll(Pageable pageable);
    List<Compagnon> findAllByStatutKycAndStatutPaiement(int kyc, int paiement, Pageable pageable);
    List<Compagnon> findAllByStatutPaiement(int paiement, Pageable pageable);
    List<Compagnon> findAllByStatutPaiement(int paiement);
    List<Compagnon> findAllByStatutKyc(int kyc, Pageable pageable);
    List<Compagnon> findAllByOrderByNomAsc();
    List<Compagnon> findAllByUtilisateur(Utilisateur user);
    Compagnon findByNumeroImmatriculation(String numero);
    Compagnon findByEmailIgnoreCaseOrContact1(String email, String contact);
    List<Compagnon> findByContact1(String contact);
    Optional<Compagnon> findByIdAndStatutPaiement(long id, int statutPaiement);
    List<Compagnon> findAllByNomIgnoreCaseContainingOrPrenomIgnoreCaseContainingOrContact1Containing(String nom, String prenom, String contact);

    @Query(value = "select * from compagnon where concat(lower(nom),' ', lower(prenom)) like %:wordToSearch% or " +
            "contact1 like %:wordToSearch%",
            nativeQuery = true)
    List<Compagnon> findAllCompagnonByNomPrenomOrContact(String wordToSearch);

    @Query(value = "select * from compagnon a where (a.statut_kyc = 0 and a.statut_paiement in (0,1,2)) or " +
            "(a.statut_kyc = 1 and a.statut_paiement in (0,1))",
            nativeQuery = true)
    List<Compagnon> findAllCompagnonEnAttente(Pageable pageable);

    @Query(value = "select * from compagnon a where a.statut_kyc = 1 and a.statut_paiement = 2",
            nativeQuery = true)
    List<Compagnon> findAllCompagnonValidate(Pageable pageable);

    @Query(value = "select * from compagnon a where a.statut_kyc = :statutKyc and " +
            "a.statut_paiement = :statutPaiement and " +
            "date(a.created_at) between date(:dateDebut) AND date(:dateFin)",
            nativeQuery = true)
    List<Compagnon> findAllCompagnonFromReporting(int statutKyc, int statutPaiement,
                                                LocalDate dateDebut, LocalDate dateFin);

    @Query(value = "select distinct a.* from compagnon a inner join artisan_compagnon b on " +
            "a.id = b.compagnon_id inner join artisan c on c.id = b.artisan_id " +
            "inner join activite d on c.activite_id = d.id " +
            "inner join quartier e on e.id = d.quartier_siege_id " +
            "where e.id = :quartierId and a.statut_paiement = :statutPaiement and " +
            "date(a.created_at) between date(:dateDebut) AND date(:dateFin) " +
            "union " +
            "select distinct a.* from compagnon a inner join entreprise_compagnon b on " +
            "a.id = b.compagnon_id inner join entreprise c on c.id = b.entreprise_id " +
            "inner join quartier d on d.id = c.quartier_siege_id " +
            "where d.id = :quartierId and a.statut_paiement = :statutPaiement and " +
            "date(a.created_at) between date(:dateDebut) AND date(:dateFin)",
            nativeQuery = true)
    List<Compagnon> findAllCompagnonFromAgentAsserment(long quartierId, int statutPaiement,
                                                     LocalDate dateDebut, LocalDate dateFin);

    @Query(value = "select a.* from compagnon a inner join artisan_compagnon b on a.id = b.compagnon_id " +
            "inner join artisan c on c.id = b.artisan_id where c.crm_id = :crmId " +
            "union " +
            "select a.* from compagnon a inner join entreprise_compagnon b on a.id = b.compagnon_id " +
            "inner join entreprise c on c.id = b.entreprise_id where c.crm_id = :crmId",
            nativeQuery = true)
    List<Compagnon> findAllCompagnonFromCrm(long crmId);

    // Données de la CRM :
    @Query(value = "select sum(tot) as total from (" +
            "select count(distinct a.id) as tot from compagnon a inner join artisan_compagnon b on a.id = b.compagnon_id " +
            "inner join artisan c on c.id = b.artisan_id " +
            "where c.crm_id = :crmId and a.statut_type = :statutType " +
            "union all " +
            "select count(distinct a.id) as tot from compagnon a inner join entreprise_compagnon b on a.id = b.compagnon_id " +
            "inner join entreprise c on c.id = b.entreprise_id " +
            "where c.crm_id = :crmId and a.statut_type = :statutType " +
            ") a",
            nativeQuery = true)
    Tuple findTotalFromCrm(long crmId, int statutType);
    // Global
    @Query(value = "select count(*) as total from compagnon",
            nativeQuery = true)
    Tuple findTotal();

    List<Compagnon> findAllByRappelSmsAndStatutPaiementIn(int rappelSms, List<Integer> statutPaiement);

    @Query(value = "select a.* from compagnon a where a.statut_kyc = 1 and a.statut_paiement = 2 and " +
            "date(a.date_expiration) = date(now())",
            nativeQuery = true)
    List<Compagnon> getWhoseCardsExpireToday();
}
