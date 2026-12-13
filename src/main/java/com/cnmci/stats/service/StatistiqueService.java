package com.cnmci.stats.service;

import com.cnmci.core.enums.StatutType;
import com.cnmci.core.model.*;
import com.cnmci.stats.beans.*;
import com.cnmci.stats.beans.chart.bubble.BubbleChartData;
import com.cnmci.stats.beans.chart.bubble.DataSet;
import com.cnmci.stats.beans.chart.bubble.Point;
import com.cnmci.stats.beans.chart.polar.DataSetPolar;
import com.cnmci.stats.beans.chart.polar.PolarChartData;
import com.cnmci.stats.repository.*;
import jakarta.persistence.Tuple;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

import static java.lang.Math.round;

@Service
@RequiredArgsConstructor
@Slf4j
public class StatistiqueService {

    // A T T R I B U T E S :
    private static final int MONTANT_ARTISAN = 15000;
    private static final int MONTANT_ARTISAN_RENOUVELLEMENT = 5000;
    private static final int MONTANT_APPRENTI_COMPAGNON = 5000;
    private static final int MONTANT_ENTREPRISE = 25000;
    private final ArtisanRepository artisanRepository;
    private final ApprentiRepository apprentiRepository;
    private final CompagnonRepository compagnonRepository;
    private final EntrepriseRepository entrepriseRepository;
    private final PaiementEnrolementRepository paiementEnrolementRepository;
    private final OutilService outilService;
    private final UtilisateurRepository utilisateurRepository;
    private final ProcesVerbalRepository procesVerbalRepository;
    private List<String> colorList = List.of(
            "#213AA6", "#21A683", "#C25F9D", "#C2AB5F", "#C27B5F", "#82C25F"
            , "#5FC2BA", "#5FABC2", "#C25F71", "#827444", "#44827F", "#454482",
            "#CF5942", "#2F8727", "#273E87");


    // M E T H O D S :
    private double roundValue(double value){
        BigDecimal initialDecimal = new BigDecimal(value);
        BigDecimal valueRounded = initialDecimal.setScale(2, RoundingMode.HALF_UP);
        return valueRounded.doubleValue();
    }

    private String getImageIfExists(String image){
        return image != null ? image : "";
    }

    private double processGeoData(Double data){
        return data != null ? data : 0.0;
    }

    public List<DailyPaymentLineChart> getLatestDailyPayments(){
        return paiementEnrolementRepository.findLatestDailyPayments().stream().map(
                p -> DailyPaymentLineChart.builder()
                        .day((p.get("dte", Date.class).toString()).substring(5))
                        .total((p.get("total", Long.class)).doubleValue() / 1000000)
                        .build()
        ).toList();
    }

    public List<StatsBean> getEntitiesStatistiques(HttpServletRequest httpServletRequest){

        List<StatsBean> retour = new ArrayList<>();

        String userMail = outilService.getBackUserConnectedName(httpServletRequest);
        Utilisateur utilisateur = utilisateurRepository.findByEmail(userMail.trim()).get();

        switch (utilisateur.getProfil().getCode()){
            case "ROLE_FORMALITE_CRM":
            case "ROLE_PRESIDENT_CRM":
                // ARTISAN :
                Tuple totalArtisanNew = artisanRepository.findTotalArtisanFromCrm(
                        utilisateur.getCrm().getId(), 0);
                Tuple totalArtisanReNew = artisanRepository.findTotalArtisanFromCrm(
                        utilisateur.getCrm().getId(), 3);
                int populationArtisan = (totalArtisanNew.get("tot", Long.class)).intValue();
                int populationArtisanRenew = (totalArtisanReNew.get("tot", Long.class)).intValue();
                long attenduArtisan = (15000L * populationArtisan) + (5000L * populationArtisanRenew);
                // En cours
                Tuple encoursTupleArtisan = paiementEnrolementRepository.
                        findAmountPaidByArtisanFromCrm(utilisateur.getCrm().getId());
                long encoursArtisan = encoursTupleArtisan != null ?
                        encoursTupleArtisan.get("total", Long.class) : 0;
                double pourcentageArtisan = (double) (encoursArtisan * 100) / attenduArtisan;
                retour.add(new StatsBean("Artisans", (populationArtisan + populationArtisanRenew), attenduArtisan, encoursArtisan,
                        pourcentageArtisan > 0 ? roundValue(pourcentageArtisan) : 0));

                // APPRENTI :
                Tuple totalApprenti = apprentiRepository.findTotalFromCrm(utilisateur.getCrm().getId(), 0);
                Tuple totalApprentiRenew = apprentiRepository.findTotalFromCrm(utilisateur.getCrm().getId(), 3);
                int populationApprenti = (totalApprenti.get("total", BigDecimal.class)).intValue();
                int populationApprentiRenew = (totalApprentiRenew.get("total", BigDecimal.class)).intValue();
                long attenduApprenti = 5000L * (populationApprenti + populationApprentiRenew);
                // En cours
                //System.out.println("Id : "+ String.valueOf(utilisateur.getCrm().getId()));
                Tuple encoursTupleApprenti = paiementEnrolementRepository.
                        findAmountPaidByApprentiFromCrm(utilisateur.getCrm().getId());
                long encoursApprenti = encoursTupleApprenti != null ?
                        encoursTupleApprenti.get("total", Long.class) : 0;
                double pourcentageApprenti = (double) (encoursApprenti * 100) / attenduApprenti;
                retour.add(new StatsBean("Apprentis", (populationApprenti + populationApprentiRenew), attenduApprenti, encoursApprenti,
                        pourcentageApprenti > 0 ? roundValue(pourcentageApprenti) : 0));

                // C O M P A G N O N :
                Tuple totalCompagnon = compagnonRepository.findTotalFromCrm(utilisateur.getCrm().getId(), 0);
                Tuple totalCompagnonRenew = compagnonRepository.findTotalFromCrm(utilisateur.getCrm().getId(), 3);
                int populationCompagnon = (totalCompagnon.get("total", BigDecimal.class)).intValue();
                int populationCompagnonRenew = (totalCompagnonRenew.get("total", BigDecimal.class)).intValue();
                long attenduCompagnon = 5000L * (populationCompagnon + populationCompagnonRenew);
                // En cours
                Tuple encoursTupleCompagnon = paiementEnrolementRepository.
                        findAmountPaidByCompagnonFromCrm(utilisateur.getCrm().getId());
                long encoursCompagnon = encoursTupleCompagnon != null ?
                        encoursTupleCompagnon.get("total", Long.class) : 0;
                double pourcentageCompagnon = (double) (encoursCompagnon * 100) / attenduCompagnon;
                retour.add(new StatsBean("Compagnons", (populationCompagnon + populationCompagnonRenew), attenduCompagnon, encoursCompagnon,
                        pourcentageCompagnon > 0 ? roundValue(pourcentageCompagnon) : 0));

                // E N T R E P R I S E :
                Tuple totalEntreprise = entrepriseRepository.findTotalEntrepriseFromCrm(utilisateur.getCrm().getId());
                int populationEntreprise = (totalEntreprise.get("tot", Long.class)).intValue();
                long attenduEntreprise = 25000L * populationEntreprise;
                // En cours
                Tuple encoursTupleEntreprise = paiementEnrolementRepository.
                        findAmountPaidByEntrepriseFromCrm(utilisateur.getCrm().getId());
                long encoursEntreprise = encoursTupleEntreprise != null ?
                        encoursTupleEntreprise.get("total", Long.class) : 0;
                double pourcentageEntreprise = (double) (encoursEntreprise * 100) / attenduEntreprise;
                retour.add(new StatsBean("Entreprises", populationEntreprise, attenduEntreprise, encoursEntreprise,
                        pourcentageEntreprise > 0 ? roundValue(pourcentageEntreprise) : 0));
                break;

            default:
                // ARTISAN :
                Tuple totalArtisanDef = artisanRepository.findTotalArtisan(0);
                Tuple totalArtisanDefOld = artisanRepository.findTotalArtisanOld();
                Tuple totalArtisanDefRenew = artisanRepository.findTotalArtisan(3);
                int populationArtisanDef = (totalArtisanDef.get("tot", Long.class)).intValue();
                int populationArtisanDefOld = (totalArtisanDefOld.get("tot", Long.class)).intValue();
                int populationArtisanDefRenew = (totalArtisanDefRenew.get("tot", Long.class)).intValue();
                long attenduArtisanDef = (15000L * populationArtisanDef) + (5000L * populationArtisanDefRenew)
                        + (5000L * populationArtisanDefOld);
                // En cours
                Tuple encoursTupleArtisanDef = paiementEnrolementRepository.
                        findAmountPaidByArtisan();
                long encoursArtisanDef = encoursTupleArtisanDef.get("total", Long.class);
                double pourcentageArtisanDef = (double) (encoursArtisanDef * 100) / attenduArtisanDef;
                retour.add(new StatsBean("Artisans",
                        (populationArtisanDef + populationArtisanDefRenew + populationArtisanDefOld),
                        attenduArtisanDef, encoursArtisanDef, roundValue(pourcentageArtisanDef)));

                // APPRENTI :
                Tuple totalApprentiDef = apprentiRepository.findTotal();
                int populationApprentiDef = (totalApprentiDef.get("total", Long.class)).intValue();
                long attenduApprentiDef = 5000L * populationApprentiDef;
                // En cours
                Tuple encoursTupleApprentiDef = paiementEnrolementRepository.
                        findAmountPaidByApprenti();
                long encoursApprentiDef = encoursTupleApprentiDef.get("total", Long.class);
                double pourcentageApprentiDef = (double) (encoursApprentiDef * 100) / attenduApprentiDef;
                retour.add(new StatsBean("Apprentis", populationApprentiDef, attenduApprentiDef, encoursApprentiDef, roundValue(pourcentageApprentiDef)));

                // C O M P A G N O N :
                Tuple totalCompagnonDef = compagnonRepository.findTotal();
                int populationCompagnonDef = (totalCompagnonDef.get("total", Long.class)).intValue();
                long attenduCompagnonDef = 5000L * populationCompagnonDef;
                // En cours
                Tuple encoursTupleCompagnonDef = paiementEnrolementRepository.
                        findAmountPaidByCompagnon();
                long encoursCompagnonDef = encoursTupleCompagnonDef.get("total", Long.class);
                double pourcentageCompagnonDef = (double) (encoursCompagnonDef * 100) / attenduCompagnonDef;
                retour.add(new StatsBean("Compagnons", populationCompagnonDef, attenduCompagnonDef, encoursCompagnonDef, roundValue(pourcentageCompagnonDef)));

                // E N T R E P R I S E :
                Tuple totalEntrepriseDef = entrepriseRepository.findTotalEntreprise();
                int populationEntrepriseDef = (totalEntrepriseDef.get("tot", Long.class)).intValue();
                long attenduEntrepriseDef = 25000L * populationEntrepriseDef;
                // En cours
                Tuple encoursTupleEntrepriseDef = paiementEnrolementRepository.
                        findAmountPaidByEntreprise();
                long encoursEntrepriseDef = encoursTupleEntrepriseDef.get("total", Long.class);
                double pourcentageEntrepriseDef = (double) (encoursEntrepriseDef * 100) / attenduEntrepriseDef;
                retour.add(new StatsBean("Entreprises", populationEntrepriseDef, attenduEntrepriseDef, encoursEntrepriseDef, roundValue(pourcentageEntrepriseDef)));
                break;
        }
        return retour;
    }

    public List<StatsBean> getEntitiesStatistiquesCrm(long idCrm){
        List<StatsBean> retour = new ArrayList<>();
        // ARTISAN :
        Tuple totalArtisanNew = artisanRepository.findTotalArtisanFromCrm(
                idCrm, 0);
        Tuple totalArtisanReNew = artisanRepository.findTotalArtisanFromCrm(
                idCrm, 3);
        int populationArtisan = (totalArtisanNew.get("tot", Long.class)).intValue();
        int populationArtisanRenew = (totalArtisanReNew.get("tot", Long.class)).intValue();
        long attenduArtisan = (15000L * populationArtisan) + (5000L * populationArtisanRenew);
        // En cours
        Tuple encoursTupleArtisan = paiementEnrolementRepository.
                findAmountPaidByArtisanFromCrm(idCrm);
        long encoursArtisan = encoursTupleArtisan != null ?
                encoursTupleArtisan.get("total", Long.class) : 0;
        double pourcentageArtisan = (double) (encoursArtisan * 100) / attenduArtisan;
        retour.add(new StatsBean("Artisans", (populationArtisan + populationArtisanRenew), attenduArtisan, encoursArtisan,
                pourcentageArtisan > 0 ? roundValue(pourcentageArtisan) : 0));

        // APPRENTI :
        Tuple totalApprenti = apprentiRepository.findTotalFromCrm(idCrm, 0);
        Tuple totalApprentiRenew = apprentiRepository.findTotalFromCrm(idCrm, 3);
        int populationApprenti = (totalApprenti.get("total", BigDecimal.class)).intValue();
        int populationApprentiRenew = (totalApprentiRenew.get("total", BigDecimal.class)).intValue();
        long attenduApprenti = 5000L * (populationApprenti + populationApprentiRenew);
        // En cours
        //System.out.println("Id : "+ String.valueOf(utilisateur.getCrm().getId()));
        Tuple encoursTupleApprenti = paiementEnrolementRepository.
                findAmountPaidByApprentiFromCrm(idCrm);
        long encoursApprenti = encoursTupleApprenti != null ?
                encoursTupleApprenti.get("total", Long.class) : 0;
        double pourcentageApprenti = (double) (encoursApprenti * 100) / attenduApprenti;
        retour.add(new StatsBean("Apprentis", (populationApprenti + populationApprentiRenew), attenduApprenti, encoursApprenti,
                pourcentageApprenti > 0 ? roundValue(pourcentageApprenti) : 0));

        // C O M P A G N O N :
        Tuple totalCompagnon = compagnonRepository.findTotalFromCrm(idCrm, 0);
        Tuple totalCompagnonRenew = compagnonRepository.findTotalFromCrm(idCrm, 3);
        int populationCompagnon = (totalCompagnon.get("total", BigDecimal.class)).intValue();
        int populationCompagnonRenew = (totalCompagnonRenew.get("total", BigDecimal.class)).intValue();
        long attenduCompagnon = 5000L * (populationCompagnon + populationCompagnonRenew);
        // En cours
        Tuple encoursTupleCompagnon = paiementEnrolementRepository.
                findAmountPaidByCompagnonFromCrm(idCrm);
        long encoursCompagnon = encoursTupleCompagnon != null ?
                encoursTupleCompagnon.get("total", Long.class) : 0;
        double pourcentageCompagnon = (double) (encoursCompagnon * 100) / attenduCompagnon;
        retour.add(new StatsBean("Compagnons", (populationCompagnon + populationCompagnonRenew), attenduCompagnon, encoursCompagnon,
                pourcentageCompagnon > 0 ? roundValue(pourcentageCompagnon) : 0));

        // E N T R E P R I S E :
        Tuple totalEntreprise = entrepriseRepository.findTotalEntrepriseFromCrm(idCrm);
        int populationEntreprise = (totalEntreprise.get("tot", Long.class)).intValue();
        long attenduEntreprise = 25000L * populationEntreprise;
        // En cours
        Tuple encoursTupleEntreprise = paiementEnrolementRepository.
                findAmountPaidByEntrepriseFromCrm(idCrm);
        long encoursEntreprise = encoursTupleEntreprise != null ?
                encoursTupleEntreprise.get("total", Long.class) : 0;
        double pourcentageEntreprise = (double) (encoursEntreprise * 100) / attenduEntreprise;
        retour.add(new StatsBean("Entreprises", populationEntreprise, attenduEntreprise, encoursEntreprise,
                pourcentageEntreprise > 0 ? roundValue(pourcentageEntreprise) : 0));
        return retour;
    }

    public List<EntitySearchResponse> processAgentAssermenteRequest(ControleAgentSermenteRequest request){
        List<EntitySearchResponse> retour = new ArrayList<>();
        DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        // ARTISAN
        List<Artisan> artisans = artisanRepository.findAllArtisanFromAgentAsserment(request.getQuartier(), request.getEtat(),
                request.getDebut(), request.getFin());
        retour.addAll(artisans.stream().map(
                a -> EntitySearchResponse.builder()
                        .id(a.getId())
                        .nom(a.getNom() + " " +a.getPrenom())
                        .contact(a.getContact1())
                        .datenaissance(a.getDateNaissance().format(dateTimeFormatter))
                        .metier(a.getMetier().getLibelle())
                        .paiement(a.getStatutPaiement())
                        .commune(a.getCommuneResidence().getLibelle())
                        .type("Artisans")
                        .image(getImageIfExists(a.getPhotoArtisan()))
                        .datenrolement(a.getCreatedAt().format(dateTimeFormatter))
                        .quartier(a.getActivite().getQuartierSiegeId().getLibelle()) // Quartier de l'ACTIVITE
                        .amende(a.getAmendes().size())
                        .latitude(processGeoData(a.getLatitude()))
                        .longitude(processGeoData(a.getLongitude()))

                        .montant((a.getStatutType() == StatutType.ENROLE ? MONTANT_ARTISAN : MONTANT_ARTISAN_RENOUVELLEMENT) -
                                (paiementEnrolementRepository.findAllByArtisan(a).stream().mapToInt(
                                        PaiementEnrolement::getMontant).sum()))
                        .statutLivraison(a.getStatutLivraison())
                        .confirmationLivraison(a.isConfirmationLivraison() ? 1 : 0)
                        .livraisonCarte(a.isLivraisonCarte() ? 1 : 0)
                        .totalApprenti(a.getArtisanApprentis().size())
                        .totalCompagnon(a.getArtisanCompagnons().size())

                        .build()
        ).toList());

        // APPRENTI
        List<Apprenti> apprentis = apprentiRepository.findAllApprentiFromAgentAsserment(request.getQuartier(), request.getEtat(),
                request.getDebut(), request.getFin());
        retour.addAll(apprentis.stream().map(
                a -> EntitySearchResponse.builder()
                        .id(a.getId())
                        .nom(a.getNom() + " " +a.getPrenom())
                        .contact(a.getContact1())
                        .datenaissance(a.getDateNaissance().format(dateTimeFormatter))
                        .metier(a.getMetier().getLibelle())
                        .paiement(a.getStatutPaiement())
                        .commune(a.getCommuneResidence().getLibelle())
                        .type("Apprentis")
                        .image(getImageIfExists(a.getPhotoApprenti()))
                        .datenrolement(a.getCreatedAt().format(dateTimeFormatter))
                        .quartier(
                                a.getArtisanApprentis().isEmpty() ?
                                        a.getEntrepriseApprentis().stream().findFirst().get().getEntreprise().getQuartierSiegeId().getLibelle() :
                                        a.getArtisanApprentis().stream().findFirst().get().getArtisan().getActivite().getQuartierSiegeId().getLibelle()
                        )
                        .amende(a.getAmendes().size())
                        .latitude(processGeoData(a.getLatitude()))
                        .longitude(processGeoData(a.getLongitude()))
                        .montant(MONTANT_APPRENTI_COMPAGNON -
                                (paiementEnrolementRepository.findAllByApprenti(a).stream().mapToInt(
                                        PaiementEnrolement::getMontant).sum()))
                        .statutLivraison(a.getStatutLivraison())
                        .confirmationLivraison(a.isConfirmationLivraison() ? 1 : 0)
                        .livraisonCarte(a.isLivraisonCarte() ? 1 : 0)
                        .totalApprenti(0)
                        .totalCompagnon(0)
                        .build()
        ).toList());

        // COMPAGNON
        List<Compagnon> compagnons = compagnonRepository.findAllCompagnonFromAgentAsserment(request.getQuartier(), request.getEtat(),
                request.getDebut(), request.getFin());
        retour.addAll(compagnons.stream().map(
                a -> EntitySearchResponse.builder()
                        .id(a.getId())
                        .nom(a.getNom() + " " +a.getPrenom())
                        .contact(a.getContact1())
                        .datenaissance(a.getDateNaissance().format(dateTimeFormatter))
                        .metier(a.getMetier().getLibelle())
                        .paiement(a.getStatutPaiement())
                        .commune(a.getCommuneResidence().getLibelle())
                        .type("Compagnons")
                        .image(getImageIfExists(a.getPhotoCompagnon()))
                        .datenrolement(a.getCreatedAt().format(dateTimeFormatter))
                        .quartier(
                                a.getArtisanCompagnons().isEmpty() ?
                                        a.getEntrepriseCompagnons().stream().findFirst().get().getEntreprise().getQuartierSiegeId().getLibelle() :
                                        a.getArtisanCompagnons().stream().findFirst().get().getArtisan().getActivite().getQuartierSiegeId().getLibelle()
                        )
                        .amende(a.getAmendes().size())
                        .latitude(processGeoData(a.getLatitude()))
                        .longitude(processGeoData(a.getLongitude()))
                        .montant(MONTANT_APPRENTI_COMPAGNON -
                                (paiementEnrolementRepository.findAllByCompagnon(a).stream().mapToInt(
                                        PaiementEnrolement::getMontant).sum()))
                        .statutLivraison(a.getStatutLivraison())
                        .confirmationLivraison(a.isConfirmationLivraison() ? 1 : 0)
                        .livraisonCarte(a.isLivraisonCarte() ? 1 : 0)
                        .totalApprenti(0)
                        .totalCompagnon(0)

                        .build()
        ).toList());

        // ENTREPRISE :
        List<Entreprise> entreprises = entrepriseRepository.findAllEntrepriseFromAgentAsserment(request.getQuartier(), request.getEtat(),
                request.getDebut(), request.getFin());
        retour.addAll(entreprises.stream().map(
                a -> EntitySearchResponse.builder()
            .id(a.getId())
            .nom(a.getRaisonSociale())
            .contact(a.getContact())
            .datenaissance(a.getDateCreation().format(dateTimeFormatter))
            .metier(a.getActivitePrincipale().getLibelle())
            .paiement(a.getStatutPaiement())
            .commune(a.getCommune().getLibelle())
            .type("Entreprises")
            .image("")
            .datenrolement(a.getCreatedAt().format(dateTimeFormatter))
            .quartier(a.getQuartierSiegeId().getLibelle())
            .amende(a.getAmendes().size())
            .latitude(processGeoData(a.getLatitude()))
            .longitude(processGeoData(a.getLongitude()))

            .montant(MONTANT_ENTREPRISE -
                    (paiementEnrolementRepository.findAllByEntreprise(a).stream().mapToInt(
                            PaiementEnrolement::getMontant).sum()))
            .statutLivraison(a.getStatutLivraison())
            .confirmationLivraison(a.isConfirmationLivraison() ? 1 : 0)
            .livraisonCarte(a.isLivraisonDocument() ? 1 : 0)
            .totalApprenti(a.getEntrepriseApprentis().size())
            .totalCompagnon(a.getEntrepriseCompagnons().size())

            .build()
        ).toList());
        return retour;
    }


    //private int getAmountAlreadyPaid()


    public List<EntitySearchResponse> lookForAnyEntity(String search){
        List<EntitySearchResponse> retour = new ArrayList<>();
        DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        // ARTISAN
        List<Artisan> artisans = artisanRepository.
                findAllArtisanByNomPrenomOrContact(search.trim().toLowerCase());
        retour.addAll(artisans.stream().map(
        a -> EntitySearchResponse.builder()
            .id(a.getId())
            .nom(a.getNom() + " " +a.getPrenom())
            .contact(a.getContact1())
            .datenaissance(a.getDateNaissance().format(dateTimeFormatter))
            .metier(a.getMetier().getLibelle())
            .paiement(a.getStatutPaiement())
            .commune(a.getCommuneResidence().getLibelle())
            .type("Artisans")
            .image(getImageIfExists(a.getPhotoArtisan()))
            .datenrolement(a.getCreatedAt().format(dateTimeFormatter))
            .quartier(a.getQuartierResidence()) // Quartier de l'ACTIVITE
            .amende(a.getAmendes().size())
            .latitude(processGeoData(a.getLatitude()))
            .longitude(processGeoData(a.getLongitude()))
            .montant((a.getStatutType() == StatutType.ENROLE ? MONTANT_ARTISAN : MONTANT_ARTISAN_RENOUVELLEMENT) -
                    (paiementEnrolementRepository.findAllByArtisan(a).stream().mapToInt(
                        PaiementEnrolement::getMontant).sum()))
            .statutLivraison(a.getStatutLivraison())
            .confirmationLivraison(a.isConfirmationLivraison() ? 1 : 0)
                .livraisonCarte(a.isLivraisonCarte() ? 1 : 0)
                .totalApprenti(a.getArtisanApprentis().size())
                .totalCompagnon(a.getArtisanCompagnons().size())
                .totalProcesVerbal(procesVerbalRepository.findAllByArtisanAndActif(a, true).size())
            .build()
        ).toList());

        // ApPRENTI
        List<Apprenti> apprentis = apprentiRepository.
                findAllApprentiByNomPrenomOrContact(search.trim().toLowerCase());
        retour.addAll(apprentis.stream().map(
                a -> EntitySearchResponse.builder()
                        .id(a.getId())
                        .nom(a.getNom() + " " +a.getPrenom())
                        .contact(a.getContact1())
                        .datenaissance(a.getDateNaissance() != null ?
                                a.getDateNaissance().format(dateTimeFormatter) : "")
                        .metier(a.getMetier().getLibelle())
                        .paiement(a.getStatutPaiement())
                        .commune(a.getCommuneResidence().getLibelle())
                        .type("Apprentis")
                        .image(getImageIfExists(a.getPhotoApprenti()))
                        .datenrolement(a.getCreatedAt().format(dateTimeFormatter))
                        .quartier(a.getQuartierResidence())
                        .amende(a.getAmendes().size())
                        .latitude(processGeoData(a.getLatitude()))
                        .longitude(processGeoData(a.getLongitude()))
                        .montant(MONTANT_APPRENTI_COMPAGNON - (paiementEnrolementRepository.findAllByApprenti(a).stream().mapToInt(
                                PaiementEnrolement::getMontant).sum()))
                        .statutLivraison(a.getStatutLivraison())
                        .confirmationLivraison(a.isConfirmationLivraison() ? 1 : 0)
                        .livraisonCarte(a.isLivraisonCarte() ? 1 : 0)
                        .totalApprenti(0)
                        .totalCompagnon(0)
                        .totalProcesVerbal(procesVerbalRepository.findAllByApprentiAndActif(a, true).size())
                        .build()
        ).toList());

        // COMPAGNON
        List<Compagnon> compagnons = compagnonRepository.
                findAllCompagnonByNomPrenomOrContact(search.trim().toLowerCase());
        retour.addAll(compagnons.stream().map(
                a -> EntitySearchResponse.builder()
                        .id(a.getId())
                        .nom(a.getNom() + " " +a.getPrenom())
                        .contact(a.getContact1())
                        .datenaissance(a.getDateNaissance().format(dateTimeFormatter))
                        .metier(a.getMetier().getLibelle())
                        .paiement(a.getStatutPaiement())
                        .commune(a.getCommuneResidence().getLibelle())
                        .type("Compagnons")
                        .image(getImageIfExists(a.getPhotoCompagnon()))
                        .datenrolement(a.getCreatedAt().format(dateTimeFormatter))
                        .quartier(a.getQuartierResidence())
                        .amende(a.getAmendes().size())
                        .latitude(processGeoData(a.getLatitude()))
                        .longitude(processGeoData(a.getLongitude()))
                        .montant(MONTANT_APPRENTI_COMPAGNON - (paiementEnrolementRepository.findAllByCompagnon(a).stream().mapToInt(
                                PaiementEnrolement::getMontant).sum()))
                        .statutLivraison(a.getStatutLivraison())
                        .confirmationLivraison(a.isConfirmationLivraison() ? 1 : 0)
                        .livraisonCarte(a.isLivraisonCarte() ? 1 : 0)
                        .totalApprenti(0)
                        .totalCompagnon(0)
                        .totalProcesVerbal(procesVerbalRepository.findAllByCompagnonAndActif(a, true).size())
                        .build()
        ).toList());

        // ENTREPRISES
        List<Entreprise> entreprises = entrepriseRepository.
                findAllEntrepriseByRaisonSocialeOrContact(search.trim().toLowerCase());
        retour.addAll(entreprises.stream().map(
                        a -> EntitySearchResponse.builder()
                                .id(a.getId())
                                .nom(a.getRaisonSociale())
                                .contact(a.getContact())
                                .datenaissance(a.getDateCreation() != null ?
                                        a.getDateCreation().format(dateTimeFormatter) : "")
                                .metier(a.getActivitePrincipale().getLibelle())
                                .paiement(a.getStatutPaiement())
                                .commune(a.getCommune().getLibelle())
                                .type("Entreprises")
                                .image("")
                                .datenrolement(a.getCreatedAt().format(dateTimeFormatter))
                                .quartier(a.getQuartierSiegeId().getLibelle())
                                .amende(a.getAmendes().size())
                                .latitude(processGeoData(a.getLatitude()))
                                .longitude(processGeoData(a.getLongitude()))
                                .montant(MONTANT_ENTREPRISE - (paiementEnrolementRepository.findAllByEntreprise(a).stream().mapToInt(
                                        PaiementEnrolement::getMontant).sum()))
                                .statutLivraison(a.getStatutLivraison())
                                .confirmationLivraison(a.isConfirmationLivraison() ? 1 : 0)
                                .livraisonCarte(a.isLivraisonDocument() ? 1 : 0)
                                .totalApprenti(a.getEntrepriseApprentis().size())
                                .totalCompagnon(a.getEntrepriseCompagnons().size())
                                .totalProcesVerbal(procesVerbalRepository.findAllByEntrepriseAndActif(a, true).size())
                                .build()
                ).toList());
        return retour;
    }

    private double processDouble(double valeur){
        BigDecimal startValue = new BigDecimal(valeur);
        return startValue.setScale(2, RoundingMode.HALF_UP).doubleValue();
    }

    // Les métiers les plus représentés :
    public List<StatsData> getRepartitionMetierByCommune(long communeId){
        List<Tuple> liste = artisanRepository.getMetierByCommune(communeId);
        var totalDonnee =  liste.stream().mapToLong(l -> l.get("total", Long.class)).sum();
        // Now compute in PERCENTAGE :
        return liste.stream()
                .map(
                        l -> new StatsData(
                                l.get("libelle", String.class),
                                processDouble(((double)(l.get("total", Long.class) * 100) / totalDonnee))
                        )
                ).toList();
    }

    // Population d'ARTISAN par COMMUNE de NAISSANCE
    public List<StatsData> getArtisanFromBirthPlaceByCommune(long communeId){
        List<Tuple> liste = artisanRepository.getArtisanFromBirthPlaceByCommune(communeId);
        var totalDonnee =  liste.stream().mapToLong(l -> l.get("total", Long.class)).sum();
        // Now compute in PERCENTAGE :
        return liste.stream()
                .map(
                        l -> new StatsData(
                                l.get("libelle", String.class),
                                processDouble(((double)(l.get("total", Long.class) * 100) / totalDonnee))
                        )
                ).toList();
    }

    // Repartition de paiement par secteur d’activité
    public List<StatsData> getPaymentByActivite(long communeId){
        List<Tuple> liste = artisanRepository.getPaymentByActivite(communeId);
        var totalDonnee =  liste.stream().mapToLong(l -> l.get("total", Long.class)).sum();
        // Now compute in PERCENTAGE :
        return liste.stream()
                .map(
                        l -> new StatsData(
                                l.get("libelle", String.class),
                                processDouble(((double)(l.get("total", Long.class) * 100) / totalDonnee))
                        )
                ).toList();
    }

    // Display per TOWN, the number of ENTITIES BY NEIGHBORHOOD :
    public List<EntityFromQuartier> getEntitiesByQuartier(long idCommune){
        return artisanRepository.findAllEntitiesFromTown(idCommune).stream()
                .map(a -> EntityFromQuartier.builder()
                        .quartier(a.get("libelle", String.class))
                        .date(a.get("date", Date.class).toString())
                        .total(a.get("total", Long.class))
                        .build()
                ).toList();

    }

    public List<ArtisanFromMairieResponse> getArtisanByCommuneIdAndArtisanId(long idCommune, long artisanId){
        return artisanRepository.getArtisanByCommuneIdAndArtisanId(idCommune, artisanId).stream()
                .map(a -> ArtisanFromMairieResponse.builder()
                        .id(a.get("id", Long.class))
                        .nom(a.get("nomartisan", String.class))
                        .date((a.get("date", Date.class)).toString())//.toLocalDateTime().format(dateTimeFormatter))
                        .contact1(a.get("contact1", String.class))
                        .contact2(a.get("contact2", String.class))
                        .quartier(a.get("quartier_affaire", String.class))
                        .metier(a.get("job", String.class))
                        .longitude(a.get("lon", Double.class))
                        .latitude(a.get("lat", Double.class))
                        .build()
                ).toList();

    }

    // Afficher les STATS UTILISATEUR PAR CRM
    public List<ArtisanDailyCreatedUser> getUserStatsByCrm(long idCrm){
        return artisanRepository.getArtisanCreatedDailyByUserAndFromCrm(idCrm).stream()
                .map(a -> new ArtisanDailyCreatedUser(
                        a.get("id", Long.class),
                        a.get("agent", String.class),
                        a.get("tot_artisan", Long.class),
                        a.get("somme_recouvree", Long.class)
                        )
                ).toList();
    }

    @Transactional
    public List<EntitySearchResponse> getArtisanTrackedListFromAgentAssermente(HttpServletRequest httpServletRequest) {
        DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        String userMail = outilService.getBackUserConnectedName(httpServletRequest);
        Utilisateur utilisateur = utilisateurRepository.findByEmail(userMail.trim()).get();
        List<Artisan> artisans = artisanRepository.
                findAllByUtilisateurAgentAssermenteAndStatutPaiementIn(utilisateur, List.of(0, 1));
        return artisans.stream().map(
                a -> EntitySearchResponse.builder()
                        .id(a.getId())
                        .nom(a.getNom() + " " +a.getPrenom())
                        .contact(a.getContact1())
                        .datenaissance(a.getDateNaissance().format(dateTimeFormatter))
                        .metier(a.getMetier().getLibelle())
                        .paiement(a.getStatutPaiement())
                        .commune(a.getCommuneResidence().getLibelle())
                        .type("Artisans")
                        .image(getImageIfExists(a.getPhotoArtisan()))
                        .datenrolement(a.getCreatedAt().format(dateTimeFormatter))
                        .quartier(a.getQuartierResidence()) // Quartier de l'ACTIVITE
                        .amende(a.getAmendes().size())
                        .latitude(processGeoData(a.getLatitude()))
                        .longitude(processGeoData(a.getLongitude()))
                        .montant(15000 - (paiementEnrolementRepository.findAllByArtisan(a).stream().mapToInt(
                                PaiementEnrolement::getMontant).sum()))
                        .build()
        ).toList();
    }

    private List<BeanMonthData> fillMonthForData(List<Tuple> donnee, int... choice){
        List<BeanMonthData> retour = new ArrayList<>();
        List.of(1, 2, 3, 4, 5, 6, 7, 8, 9 , 10, 11, 12).forEach(
                mois -> {
                    Optional<BeanMonthData> optionalMois = donnee.stream().map(
                            tuple -> new BeanMonthData(
                                    (tuple.get("mois", BigDecimal.class)).intValue(),
                                    choice.length == 0 ?
                                            (tuple.get("tot", BigDecimal.class)).longValue() :
                                            tuple.get("tot", Long.class)
                            )
                    )
                    .filter(beanMonthData -> beanMonthData.mois() == mois)
                            .findFirst();
                    if(optionalMois.isEmpty()){
                        retour.add(
                                new BeanMonthData(mois, 0)
                        );
                    }
                    else {
                        retour.add(optionalMois.get());
                    }
                }
        );
        return retour;
    }

    // GLOBAL :
    public List<BeanMonthData> getGlobalTotalEnroleByMonth(){
        return fillMonthForData(artisanRepository.getGlobalTotalEnroleByMonth());
    }

    public List<BeanMonthData> getGlobalTotalPaymentByMonth(){
        return fillMonthForData(artisanRepository.getGlobalTotalPaymentByMonth(), 0);
    }

    // CRM :
    public List<BeanMonthData> getCrmTotalEnorleByMonth(long idCrm){
        return fillMonthForData(artisanRepository.getCrmTotalEnroleByMonth(idCrm));
    }

    public List<BeanMonthData> getCrmTotalPaymentByMonth(long idCrm){
        return fillMonthForData(artisanRepository.getCrmTotalPaymentByMonth(idCrm));
    }

    // CONTROLE :
    public List<BeanMonthData> getGlobalTotalRecouvrementByMonth(){
        return fillMonthForData(artisanRepository.getGlobalTotalRecouvrementByMonth());
    }

    public List<BeanMonthDataDuo> getGlobalTotalEquipeControleByMonth(){
        List<BeanMonthDataDuo> retour = new ArrayList<>();
        // Donnée de controle
        retour.add(new BeanMonthDataDuo(0, fillMonthForData(artisanRepository.getGlobalTotalRecouvrementByMonth())));
        // DOnnée d'enrôlement
        retour.add(new BeanMonthDataDuo(1, fillMonthForData(artisanRepository.getGlobalTotalEnrolementEquipeControleByMonth())));
        // DOnnée de RECOUVREMENT | Equipe CALL CENTER
        retour.add(new BeanMonthDataDuo(2, fillMonthForData(artisanRepository.getGlobalTotalRecouvrementFromCallCenterTeamByMonth(), 0)));
        return retour;
    }

    private String getColor(int index){
        return colorList.get(index);
    }

    public BubbleChartData getStatsForBubbleChart(long... crmId){
        List<Tuple> listeTuple =
            crmId.length == 0 ?
            artisanRepository.getBubbleChartData(OffsetDateTime.now().getYear()) :
            artisanRepository.getBubbleChartArtisanFromDepartmentWhoPaid(
                OffsetDateTime.now().getYear(), crmId[0]);
        BubbleChartData bubbleChartData = BubbleChartData.builder()
                .dataSet(new ArrayList<>())
                .build();
        List<Integer> lesMois = List.of(1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12);
        int indexColor = 0;
        for(Tuple tuple : listeTuple){
            if(bubbleChartData.getDataSet().stream()
                    .filter(dataSet -> dataSet.getLabel().equals(
                            tuple.get(crmId.length == 0 ? "label" : "libelle", String.class)))
                    .findFirst().isEmpty()){
                // Add new
                Point point = new Point((tuple.get("mois", BigDecimal.class)).intValue(), tuple.get("total_enrole", Long.class),
                        tuple.get("total_paiement", Long.class));
                List<Point> liste = new ArrayList<>();
                liste.add(point);
                DataSet dataSet = DataSet.builder()
                        .label(tuple.get(crmId.length == 0 ? "label" : "libelle", String.class))
                        .backgroundColor(getColor(indexColor++))
                        .data(liste)
                        .build();
                bubbleChartData.getDataSet().add(dataSet);
            }
            else{
                // Add new POINTs :
                DataSet currentDataSet = bubbleChartData.getDataSet().stream()
                        .filter(dataSet -> dataSet.getLabel().equals(tuple.get(crmId.length == 0 ? "label" : "libelle", String.class)))
                        .findFirst().get();
                List<Point> newListe = new ArrayList<>(currentDataSet.getData());
                newListe.add(
                        new Point((tuple.get("mois", BigDecimal.class)).intValue(), tuple.get("total_enrole", Long.class),
                                tuple.get("total_paiement", Long.class))
                );
                // Find and replace :
                bubbleChartData.getDataSet().stream()
                        .filter(dataSet -> dataSet.getLabel().equals(tuple.get(crmId.length == 0 ? "label" : "libelle", String.class)))
                        .findFirst().get().setData(newListe);
            }
        }

        // Try to ADD the MONTHS that are not part of the DATA
        for(DataSet dataSet : bubbleChartData.getDataSet()){
            List<Point> liste = dataSet.getData();
            boolean updatedList = false;
            for(Integer mois : lesMois){
                if(liste.stream()
                        .noneMatch(point -> point.x() == mois)
                ){
                    liste.add(new Point(mois, 0, 0));
                    updatedList = true;
                }
            }
            // Order the LIST :
            if(updatedList) {
                liste = new ArrayList<>(liste.stream()
                        .sorted(
                                Comparator.comparing(Point::x)
                        ).toList());
            }
        }
        return bubbleChartData;
    }

    public PolarChartData getPolarAreaForArtisanFromCrmTaggedByCnps(int taggedByCnps, int statutKyc, Long crmId) {
        List<Tuple> listeTuple = crmId == null ?
            artisanRepository.getPolarAreaForArtisanTaggedByCnpsOrNot(taggedByCnps == 1, statutKyc) :
            artisanRepository.getPolarAreaForArtisanFromDepartmentTaggedByCnpsOrNot(taggedByCnps == 1,
                statutKyc, crmId);
        List<String> labels = new ArrayList<>();
        List<Long> data = new ArrayList<>();
        List<String> backgroundColor = new ArrayList<>();
        int indexColor = 0;
        for(Tuple tuple : listeTuple){
            labels.add(tuple.get(crmId == null ? "label" : "libelle", String.class));
            data.add(tuple.get("total", Long.class));
            backgroundColor.add(getColor(indexColor++));
        }
        return PolarChartData.builder()
            .labels(labels)
            .dataSetPolars(
                List.of(DataSetPolar.builder()
                    .label(crmId == null ?
                            (taggedByCnps == 1 ? "Artisans des CRMs ayant obtenu leur numéro CNPS" :
                            "Artisans des CRMs en attente d'attribution de numéro CNPS") :
                            (taggedByCnps == 1 ? "Artisans des Départements ayant obtenu leur numéro CNPS" :
                                "Artisans des Départements en attente d'attribution de numéro CNPS")
                            )
                    .data(data)
                    .backgroundColor(backgroundColor)
                    .build()
                )
            ).build();
    }

    public BubbleChartData getBubbleChartDataForArtisanToPay(long... crmId){
        List<Tuple> listeTuple = crmId.length == 0 ?
                artisanRepository.getBubbleDataForArtisanAmountToRecover(OffsetDateTime.now().getYear()) :
                artisanRepository.getBubbleDataForArtisanAmountToRecoverDepartement(OffsetDateTime.now().getYear(),
                        crmId[0]);
        BubbleChartData bubbleChartData = BubbleChartData.builder()
                .dataSet(new ArrayList<>())
                .build();
        List<Integer> lesMois = List.of(1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12);
        int indexColor = 0;
        for(Tuple tuple : listeTuple){
            if(bubbleChartData.getDataSet().stream()
                    .filter(dataSet -> dataSet.getLabel().equals(
                            tuple.get(crmId.length == 0 ? "label" : "libelle", String.class)))
                    .findFirst().isEmpty()){
                // Add new
                Point point = new Point(
                        (tuple.get("mois", BigDecimal.class)).intValue(),
                        (tuple.get("total_enrole", BigDecimal.class)).longValue(),
                        (tuple.get("somme_a_encaisser", BigDecimal.class)).longValue()
                );
                List<Point> liste = new ArrayList<>();
                // Add the new ONE :
                liste.add(point);
                DataSet dataSet = DataSet.builder()
                        .label(tuple.get(crmId.length == 0 ? "label" : "libelle", String.class))
                        .backgroundColor(getColor(indexColor++))
                        .data(liste)
                        .build();
                bubbleChartData.getDataSet().add(dataSet);
            }
            else{
                // Add new POINTs :
                DataSet currentDataSet = bubbleChartData.getDataSet().stream()
                        .filter(dataSet -> dataSet.getLabel().equals(
                                tuple.get(crmId.length == 0 ? "label" : "libelle", String.class)))
                        .findFirst().get();
                List<Point> newListe = new ArrayList<>(currentDataSet.getData());
                newListe.add(
                        new Point((tuple.get("mois", BigDecimal.class)).intValue(),
                                (tuple.get("total_enrole", BigDecimal.class)).longValue(),
                                (tuple.get("somme_a_encaisser", BigDecimal.class)).longValue()
                        )
                );
                // Find and replace :
                bubbleChartData.getDataSet().stream()
                        .filter(dataSet -> dataSet.getLabel().equals(
                                tuple.get(crmId.length == 0 ? "label" : "libelle", String.class)))
                        .findFirst().get().setData(newListe);
            }
        }

        // Try to ADD the MONTHS that are not part of the DATA
        for(DataSet dataSet : bubbleChartData.getDataSet()){
            List<Point> liste = dataSet.getData();
            boolean updatedList = false;
            for(Integer mois : lesMois){
                if(liste.stream()
                        .noneMatch(point -> point.x() == mois)
                ){
                    liste.add(new Point(mois, 0, 0));
                    updatedList = true;
                }
            }
            // Order the LIST :
            if(updatedList) {
                liste = new ArrayList<>(liste.stream()
                        .sorted(
                                Comparator.comparing(Point::x)
                        ).toList());
            }
        }
        return bubbleChartData;
    }

    private List<Point> populateIfNeeded(int moisCourant, Set<Integer> lesMois, List<Point> liste){
        if(lesMois.contains(moisCourant - 1)){
            liste.add(new Point(moisCourant -1, 0, 0));
            return populateIfNeeded(moisCourant - 1, lesMois, liste);
        }
        else{
            return liste;
        }
    }

    public BubbleChartData getBubbleDataEnrolementAndPaymentForLastSevenDays(long... crmId){
        List<Tuple> listeTuple = crmId.length == 0 ?
                artisanRepository.getBubbleDataEnrolementAndPaymentForLastSevenDays() :
                artisanRepository.getBubbleDataEnrolementAndPaymentForLastSevenDaysDepartement(crmId[0]);
        BubbleChartData bubbleChartData = BubbleChartData.builder()
                .dataSet(new ArrayList<>())
                .build();
        Set<Integer> lesJours = new HashSet<>();
        int indexColor = 0;
        for(Tuple tuple : listeTuple){
            if(bubbleChartData.getDataSet().stream()
                    .filter(dataSet -> dataSet.getLabel().equals(
                            tuple.get(crmId.length == 0 ? "label" : "libelle", String.class)))
                    .findFirst().isEmpty()){
                // Pick the DAY :
                lesJours.add((tuple.get("jour", BigDecimal.class)).intValue());
                // Add new
                Point point = new Point(
                        (tuple.get("jour", BigDecimal.class)).intValue(),
                        (tuple.get("nombre_enrole", BigDecimal.class)).longValue(),
                        (tuple.get("total_encaisse", BigDecimal.class)).longValue()
                );
                List<Point> liste = new ArrayList<>();
                // Add the new ONE :
                liste.add(point);
                DataSet dataSet = DataSet.builder()
                        .label(tuple.get(crmId.length == 0 ? "label" : "libelle", String.class))
                        .backgroundColor(getColor(indexColor++))
                        .data(liste)
                        .build();
                bubbleChartData.getDataSet().add(dataSet);
            }
            else{
                // Add new POINTs :
                DataSet currentDataSet = bubbleChartData.getDataSet().stream()
                        .filter(dataSet -> dataSet.getLabel().equals(
                                tuple.get(crmId.length == 0 ? "label" : "libelle", String.class)))
                        .findFirst().get();
                List<Point> newListe = new ArrayList<>(currentDataSet.getData());
                // Pick the DAY :
                lesJours.add((tuple.get("jour", BigDecimal.class)).intValue());
                newListe.add(
                        new Point(
                                (tuple.get("jour", BigDecimal.class)).intValue(),
                                (tuple.get("nombre_enrole", BigDecimal.class)).longValue(),
                                (tuple.get("total_encaisse", BigDecimal.class)).longValue()
                        )
                );
                // Find and replace :
                bubbleChartData.getDataSet().stream()
                        .filter(dataSet -> dataSet.getLabel().equals(
                                tuple.get(crmId.length == 0 ? "label" : "libelle", String.class)))
                        .findFirst().get().setData(newListe);
            }
        }

        // Try to ADD the MONTHS that are not part of the DATA
        for(DataSet dataSet : bubbleChartData.getDataSet()){
            List<Point> liste = dataSet.getData();
            boolean updatedList = false;
            for(Integer jour : lesJours){
                if(liste.stream()
                        .noneMatch(point -> point.x() == jour)
                ){
                    liste.add(new Point(jour, 0, 0));
                    updatedList = true;
                }
            }
            // Order the LIST :
            if(updatedList) {
                liste = new ArrayList<>(liste.stream()
                        .sorted(
                                Comparator.comparing(Point::x)
                        ).toList());
            }
        }
        return bubbleChartData;
    }

    public List<AgentMonthlyStatistics> getAgentEnroleurMonthlyStatistics(int month, int year,
                                                                          HttpServletRequest httpServletRequest) {

        String userMail = outilService.getBackUserConnectedName(httpServletRequest);
        Utilisateur utilisateur = utilisateurRepository.findByEmail(userMail.trim()).get();

        List<Tuple> listeTuple = utilisateur.getPartenaire().getId() == 3 ?
                artisanRepository.getAgentEnroleurMonthlyStatisticsFromDlek(month, year) :
                artisanRepository.getAgentEnroleurMonthlyStatistics(month, year);
        return listeTuple.stream()
                .map(tuple -> new AgentMonthlyStatistics(
                        tuple.get("id", Long.class),
                        tuple.get("nom", String.class),
                        tuple.get("prenom", String.class),
                        tuple.get("contact", String.class),
                        tuple.get("profil", String.class),
                        tuple.get("crm", String.class),
                        tuple.get("artisan_identifie", Long.class),
                        tuple.get("entreprise_identifie", Long.class),
                        tuple.get("compagnon_identifie", Long.class),
                        tuple.get("apprenti_identifie", Long.class),
                        tuple.get("artisan_renouvellement", Long.class),
                        tuple.get("artisan_15000", Long.class),
                        tuple.get("artisan_10000", Long.class),
                        tuple.get("artisan_5000", Long.class),
                        tuple.get("artisan_3000", Long.class),
                        tuple.get("entreprise_25000", Long.class),
                        tuple.get("compagnon_5000", Long.class),
                        tuple.get("apprenti_5000", Long.class)
                )).toList();
    }
}
