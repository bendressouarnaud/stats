package com.cnmci.stats.controller;

import com.cnmci.core.model.FraisDossier;
import com.cnmci.core.model.FraisTransaction;
import com.cnmci.core.model.Parametres;
import com.cnmci.core.model.Partenaire;
import com.cnmci.stats.beans.*;
import com.cnmci.stats.beans.chart.bubble.BubbleChartData;
import com.cnmci.stats.beans.chart.polar.PolarChartData;
import com.cnmci.stats.repository.*;
import com.cnmci.stats.service.ActionService;
import com.cnmci.stats.service.PaiementService;
import com.cnmci.stats.service.StatistiqueService;
import io.jsonwebtoken.security.Keys;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.PostConstruct;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.security.Key;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Objects;

@RestController
@RequiredArgsConstructor
@Tag(name="StatGen")
public class AccueilController {

    // Attributes :
    public static Key SECRET_KEY;
    private final ParametresRepository parametresRepository;
    private final ArtisanRepository artisanRepository;
    private final ApprentiRepository apprentiRepository;
    private final CompagnonRepository compagnonRepository;
    private final EntrepriseRepository entrepriseRepository;
    private final PartenaireRepository partenaireRepository;
    private final FraisDossierRepository fraisDossierRepository;
    private final FraisTransactionRepository fraisTransactionRepository;
    private final StatistiqueService statistiqueService;
    private final ActionService actionService;
    private final PaiementService paiementService;


    // M E T H O D S :
    @PostConstruct
    private void initialize(){
        /*try {
            FirebaseOptions options = new FirebaseOptions.Builder()
                    .setCredentials(GoogleCredentials.fromStream(
                            new ClassPathResource(firebaseConfig).
                                    getInputStream())).build();
            if (FirebaseApp.getApps().isEmpty()) {
                this.firebaseApp = FirebaseApp.initializeApp(options);
                //System.out.println("initializeApp");
            } else {
                this.firebaseApp = FirebaseApp.getInstance();
                //System.out.println("getInstance");
            }
        } catch (IOException e) {
        }*/

        if(parametresRepository.findById(1L).isEmpty()){
            // Create parameters :
            Parametres parametres = new Parametres();
            parametres.setId(1L);
            parametres.setEnvoiMail(false);
            parametres.setByteArray(Keys.secretKeyFor(io.jsonwebtoken.SignatureAlgorithm.HS256).getEncoded());
            // Persist :
            parametresRepository.save(parametres);
        }
        //
        SECRET_KEY = Keys.hmacShaKeyFor(Objects.requireNonNull(parametresRepository.findById(1L)
                .map(
                        Parametres::getByteArray
                ).orElse(null))
        );

        // From there
        /*Partenaire partenaire = partenaireRepository.findById(1L).get();
        artisanRepository.findAllByStatutPaiement(1)
                .stream()
                .filter(artisan -> artisan.getCreatedAt().toLocalDate().isAfter(
                        OffsetDateTime.now().minusDays(3).toLocalDate()))
                .forEach(artisan -> {
                // Hit FRAIS TABLES :
                fraisDossierRepository.save(
                        FraisDossier.builder()
                                .partenaire(partenaire)
                                .montant(200)
                                .build()
                );

                fraisTransactionRepository.save(
                        FraisTransaction.builder()
                                .partenaire(partenaire)
                                .montant(150)
                                .build()
                );
            });

        // Apprenti
        apprentiRepository.findAllByStatutPaiement(1)
                .stream()
                .filter(artisan -> artisan.getCreatedAt().toLocalDate().isAfter(
                        OffsetDateTime.now().minusDays(3).toLocalDate()))
                .forEach(artisan -> {
                    // Hit FRAIS TABLES :
                    fraisDossierRepository.save(
                            FraisDossier.builder()
                                    .partenaire(partenaire)
                                    .montant(200)
                                    .build()
                    );

                    fraisTransactionRepository.save(
                            FraisTransaction.builder()
                                    .partenaire(partenaire)
                                    .montant(150)
                                    .build()
                    );
                });

        // Compagnon
        compagnonRepository.findAllByStatutPaiement(1)
                .stream()
                .filter(artisan -> artisan.getCreatedAt().toLocalDate().isAfter(
                        OffsetDateTime.now().minusDays(3).toLocalDate()))
                .forEach(artisan -> {
                    // Hit FRAIS TABLES :
                    fraisDossierRepository.save(
                            FraisDossier.builder()
                                    .partenaire(partenaire)
                                    .montant(200)
                                    .build()
                    );

                    fraisTransactionRepository.save(
                            FraisTransaction.builder()
                                    .partenaire(partenaire)
                                    .montant(150)
                                    .build()
                    );
                });

        // Entreprise
        entrepriseRepository.findAllByStatutPaiement(1)
                .stream()
                .filter(artisan -> artisan.getCreatedAt().toLocalDate().isAfter(
                        OffsetDateTime.now().minusDays(3).toLocalDate()))
                .forEach(artisan -> {
                    // Hit FRAIS TABLES :
                    fraisDossierRepository.save(
                            FraisDossier.builder()
                                    .partenaire(partenaire)
                                    .montant(200)
                                    .build()
                    );

                    fraisTransactionRepository.save(
                            FraisTransaction.builder()
                                    .partenaire(partenaire)
                                    .montant(150)
                                    .build()
                    );
                });
        */
    }

    @Operation(summary = "Récupérer les agrégats de paiement des derniers jours")
    @GetMapping(value="/get-daily-payment")
    private List<DailyPaymentLineChart> getLatestDailyPayments() {
        return statistiqueService.getLatestDailyPayments();
    }

    @Operation(summary = "Récupérer les STATISTIQUES globales des entités")
    @GetMapping(value="/get-entities-stats")
    private List<StatsBean> processApprentiMobile(HttpServletRequest httpServletRequest) {
        return statistiqueService.getEntitiesStatistiques(httpServletRequest);
    }

    @Operation(summary = "Récupérer les STATISTIQUES globales des entités")
    @GetMapping(value="/get-entities-stats-crm/{id}")
    private List<StatsBean> processApprentiMobileCrm(@PathVariable long id) {
        return statistiqueService.getEntitiesStatistiquesCrm(id);
    }

    @Operation(summary = "Récupérer les entités dont le nom ou le contact correspond au paramètre")
    @GetMapping(value="/look-for-any-entity/{search}")
    private List<EntitySearchResponse> lookForAnyEntity(@PathVariable String search) {
        return statistiqueService.lookForAnyEntity(search);
    }

    @Operation(summary = "Récupérer les entités dont les critères de recherche ont été passés en paramètre")
    @PostMapping(value="/agent-asserment-request")
    private List<EntitySearchResponse> processAgentAssermenteRequest(@RequestBody ControleAgentSermenteRequest request) {
        return statistiqueService.processAgentAssermenteRequest(request);
    }

    @Operation(summary = "Pour gérer une Amende (création - Modification)")
    @PostMapping("/manage-amende")
    @Parameter(name = "id", description = "Id de l'amende")
    @Parameter(name = "montant", description = "montant de l'amende")
    @Parameter(name = "commentaire", description = "commentaire l'agent enrôleur")
    @Parameter(name = "entity_id", description = "Id de l'entité (Artisan, Apprenti, etc.)")
    @Parameter(name = "entity_type",
            description = "Type de l'entité (ART : Artisan, APP : Apprenti, COM : Compagnon, ENT : Entreprise")
    public MessageResponse manageAmende(@RequestBody AmendeRequest data,
                                        HttpServletRequest httpServletRequest){
        return actionService.manageAmende(data, httpServletRequest);
    }

    @Operation(summary = "Récupérer les 10 métiers d'artisans les plus représentés dans UNE commune")
    @GetMapping(value="/get-ten-biggest-activities-by-commune/{id}")
    private List<StatsData> getRepartitionMetierByCommune(@PathVariable long id) {
        return statistiqueService.getRepartitionMetierByCommune(id);
    }

    @Operation(summary = "Récupérer les 10 communes d'origine de naissance d'artisans les plus en vue dans UNE COMMUNE")
    @GetMapping(value="/get-ten-biggest-birthplace-by-commune/{id}")
    private List<StatsData> getArtisanFromBirthPlaceByCommune(@PathVariable long id) {
        return statistiqueService.getArtisanFromBirthPlaceByCommune(id);
    }

    @Operation(summary = "Récupérer les 10 métiers desquels proviennent les ARTISANS qui PAIENT le PLUS")
    @GetMapping(value="/get-ten-biggest-payers-by-commune/{id}")
    private List<StatsData> getPaymentByActivite(@PathVariable long id) {
        return statistiqueService.getPaymentByActivite(id);
    }

    @Operation(summary = "Récupérer les statistiques d'enrôlement des ARTISANS et ENTREPRISES" +
            " en fonction de la commune de d'activité")
    @GetMapping(value="/get-entities-from-quartier-ville/{id}")
    private List<EntityFromQuartier> getEntitiesByQuartier(@PathVariable long id) {
        return statistiqueService.getEntitiesByQuartier(id);
    }

    @Operation(summary = "Pour générer le lien de paiement souhaité par tout utilisateur")
    @PostMapping("/generate-user-payment-with-amount-link")
    @Parameter(name = "telephone", description = "Contact de l'entité")
    @Parameter(name = "montant", description = "Montant fixé par l'entité")
    public WavePaymentResponse generateWavePaymentWithAmountRequestedLink(
            @RequestBody PaymentWaveContactAmountRequest data,
                                        HttpServletRequest httpServletRequest){
        return paiementService.generateWavePaymentWithAmountRequestedLink(data, httpServletRequest);
    }

    @Operation(summary = "Pour générer le lien de paiement souhaité par tout utilisateur")
    @PostMapping("/generate-user-payment-link")
    @Parameter(name = "telephone", description = "Contact de l'entité")
    public WavePaymentResponse generateWavePaymentLink(@RequestBody PaymentWaveContactRequest data,
                                                       HttpServletRequest httpServletRequest){
        return paiementService.generateWavePaymentLink(data, httpServletRequest);
    }

    // generateWavePaymentLinkFromCallCenter
    @Operation(summary = "Pour générer le lien de paiement souhaité par tout utilisateur")
    @PostMapping("/generate-payment-link-call-center")
    @Parameter(name = "telephone", description = "Contact de l'entité")
    public WavePaymentResponse generateWavePaymentLinkFromCallCenter(@RequestBody PaymentWaveContactRequest data,
                                                       HttpServletRequest httpServletRequest){
        return paiementService.generateWavePaymentLinkFromCallCenter(data, httpServletRequest);
    }

    @Operation(summary = "Récupérer les artisans d'une commune")
    @GetMapping(value="/get-entities-from-commune/{idCommune}/{artisanId}")
    private List<ArtisanFromMairieResponse> getArtisanByCommuneIdAndArtisanId(@PathVariable long idCommune,
        @PathVariable long artisanId) {
        return statistiqueService.getArtisanByCommuneIdAndArtisanId(idCommune,artisanId);
    }

    @Operation(summary = "Pour gérer une action terrain (création - Modification)")
    @PostMapping("/manage-action-terrain")
    @Parameter(name = "id", description = "Id de l'action")
    @Parameter(name = "commune", description = "Id de la commune")
    @Parameter(name = "quartier", description = "Id du Quartier")
    @Parameter(name = "choix", description = "Choix")
    public MessageResponse manageActionTerrain(@RequestBody ActionTerrainRequest data,
                                        HttpServletRequest httpServletRequest){
        return actionService.processActionTerrain(data, httpServletRequest);
    }

    @Operation(summary = "Récupérer les artisans d'une CRM créés le jour courant")
    @GetMapping(value="/get-daily-artisan-stats-from-crm/{idCrm}")
    private List<ArtisanDailyCreatedUser> getUserStatsByCrm(@PathVariable long idCrm) {
        return statistiqueService.getUserStatsByCrm(idCrm);
    }

    @Operation(summary = "Récupérer les artisans qui ont été assignés à un Agent assermenté")
    @GetMapping(value="/get-artisan-list-action-terrain")
    private List<EntitySearchResponse> getArtisanTrackedListFromAgentAssermente(HttpServletRequest httpServletRequest) {
        return statistiqueService.getArtisanTrackedListFromAgentAssermente(httpServletRequest);
    }

    // GLOBAL STATS for MONTH - TOTAL
    @Operation(summary = "Récupérer le nombre GLOBAL d'enrôlés par mois")
    @GetMapping(value="/get-global-entite-enrolement")
    private List<BeanMonthData> getGlobalTotalEnroleByMonth() {
        return statistiqueService.getGlobalTotalEnroleByMonth();
    }

    @Operation(summary = "Récupérer le nombre GLOBAL de paiement par mois")
    @GetMapping(value="/get-global-entite-payment")
    private List<BeanMonthData> getGlobalTotalPaymentByMonth() {
        return statistiqueService.getGlobalTotalPaymentByMonth();
    }

    // CRM STATS for MONTH - TOTAL
    @Operation(summary = "Récupérer le nombre d'enrôlés d'une CRM par mois")
    @GetMapping(value="/get-crm-entite-enrolement/{idCrm}")
    private List<BeanMonthData> getCrmTotalEnorleByMonth(@PathVariable long idCrm) {
        return statistiqueService.getCrmTotalEnorleByMonth(idCrm);
    }

    @Operation(summary = "Récupérer le nombre de paiement d'une CRM par mois")
    @GetMapping(value="/get-crm-entite-payment/{idCrm}")
    private List<BeanMonthData> getCrmTotalPaymentByMonth(@PathVariable long idCrm) {
        return statistiqueService.getCrmTotalPaymentByMonth(idCrm);
    }

    @Operation(summary = "Récupérer le montant GLOBAL des 'RECOUVREMENTS effectués' par les AGENTS ASSERMENTés")
    @GetMapping(value="/get-global-recouvrement-assermente")
    private List<BeanMonthData> getGlobalTotalRecouvrementByMonth() {
        return statistiqueService.getGlobalTotalRecouvrementByMonth();
    }

    @Operation(summary = "Récupérer le montant GLOBAL des 'RECOUVREMENTS' et des 'ENRÔLEMENTS' effectués par les AGENTS ASSERMENTés")
    @GetMapping(value="/get-global-recouvrement-enrolement-assermente")
    private List<BeanMonthDataDuo> getGlobalTotalEquipeControleByMonth() {
        return statistiqueService.getGlobalTotalEquipeControleByMonth();
    }

    @Operation(summary = "Récupérer le total d'artisans/CRM ayant reçu ou non leur numéro CNPS")
    @GetMapping(value={"/get-polar-chart-artisan-cnps/{tag}",
        "/get-polar-chart-artisan-cnps/{tag}/{crmId}"})
    @Parameter(name = "tag", description = "1 : Artisans immatriculés par la CNPS, 0 : Artisans en attente d'immatriculation")
    private PolarChartData getPolarAreaForArtisanFromCrmTaggedByCnps(
            @PathVariable int tag, @PathVariable(required = false) Long crmId) {
        return statistiqueService.getPolarAreaForArtisanFromCrmTaggedByCnps(tag, 1, crmId);
    }

    @Operation(summary = "Récupérer le nombre de personnes enrolées et ayant payé par mois et par CRM")
    @GetMapping(value={"/get-bubble-chart-data",
            "/get-bubble-chart-data/{crmId}"
    })
    private BubbleChartData getBubbleChartData(@PathVariable(required = false) Long crmId) {
        return crmId == null ? statistiqueService.getStatsForBubbleChart() :
            statistiqueService.getStatsForBubbleChart(crmId);
    }

    @Operation(summary = "Récupérer le nombre de personnes enrolées par mois et devant s'acquiter des frais d'enrôlement par mois et par CRM")
    @GetMapping(value={"/get-bubble-data-artisan-to-pay",
            "/get-bubble-data-artisan-to-pay/{crmId}"})
    private BubbleChartData getBubbleChartDataForArtisanToPay(@PathVariable(required = false) Long crmId) {
        return crmId == null ? statistiqueService.getBubbleChartDataForArtisanToPay() :
            statistiqueService.getBubbleChartDataForArtisanToPay(crmId);
    }

    @Operation(summary = "Récupérer le nombre journalier d'enrôlement et de paiement associé sur les 7 derniers jours par CRM")
    @GetMapping(value= {"/get-bubble-data-payment-last-seven-days",
            "/get-bubble-data-payment-last-seven-days/{crmId}"})
    private BubbleChartData getBubbleDataEnrolementAndPaymentForLastSevenDays(@PathVariable(required = false) Long crmId) {
        return crmId == null ? statistiqueService.getBubbleDataEnrolementAndPaymentForLastSevenDays() :
                statistiqueService.getBubbleDataEnrolementAndPaymentForLastSevenDays(crmId);
    }

    @Operation(summary = "Récupérer les statistiques d'enrôlement et de paiement pour un mois donné de l'année")
    @GetMapping(value="/get-statistics-enrolement-paiement-agent/{month}/{year}")
    private List<AgentMonthlyStatistics> getAgentEnroleurMonthlyStatistics(
            @PathVariable int month, @PathVariable int year, HttpServletRequest httpServletRequest) {
        return statistiqueService.getAgentEnroleurMonthlyStatistics(month, year, httpServletRequest);
    }
}
