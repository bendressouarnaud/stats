package com.cnmci.stats.controller;

import com.cnmci.core.enums.StatutType;
import com.cnmci.core.model.*;
import com.cnmci.stats.repository.*;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.web.bind.annotation.RestController;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.OffsetDateTime;
import java.util.Objects;

@RestController
@RequiredArgsConstructor
public class FileProcessingController {

    private final CommuneRepository communeRepository;
    private final ArtisanOldRepository artisanOldRepository;
    // A T T R I B U T E S :
    @Value("classpath:artisans_complet.csv")
    private Resource csvResource;


    // M E T H O D S :
    private String convertStringToDate(String date){
        try {
            System.out.println("Date : " + date);
            //String[] tpDAte = date.split("/");
            return date + "T00:00:00+00:00";
        }
        catch (Exception exc){
            System.out.println("EXCEPTION DATE : " + exc.getMessage());
            return null;
        }
    }


    @PostConstruct
    private void initialize(){
        if(artisanOldRepository.findAll().isEmpty()) {
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(csvResource.getInputStream(), StandardCharsets.UTF_8))) {

                String line;
                int cpt_i = 0;

                while ((line = reader.readLine()) != null) {
                    cpt_i++;
                    if (cpt_i >= 2) {
                        String[] tableau = line.split(",");
                        String nom = tableau[3];
                        String prenom = tableau[4];
                        String dateNaissance = tableau[5];
                        String lieuNaissance = tableau[6];
                        String genre = tableau[7]; // Sexe : Feminin
                        String statutMatrimonial = tableau[9]; // Statut MAtrimonial
                        String communeActivite = tableau[10]; // Adresse Géographique
                        String contact1 = tableau[11];
                        String email = tableau[12];
                        // 14 Photo :
                        String photoIdentite = tableau[14];
                        String numeroPieceIdentite = tableau[15];
                        String specialite = tableau[18];
                        // 31 Date_creation
                        //String dateCreation = tableau[31];
                        String raisonSociale = tableau[33];
                        String dateCreationEntreprise = tableau[35];
                        String commune_du_Quartier = tableau[37];
                        String numeroRegistre = tableau[76];
                        // 91
                        String sigle = tableau[91];
                        //String activite = tableau[169];

                        //activite = activite.replace(" ", "");

                        // String dateTimeString = "2024-04-11T10:15:30+01:00";
                        OffsetDateTime dNai = null;
                        try{
                            dNai = convertStringToDate(dateNaissance.replaceAll("\"", "")) != null ?
                                    OffsetDateTime.parse(convertStringToDate(dateNaissance.replaceAll("\"", ""))) : null;
                        }
                        catch (Exception ex){}

                        OffsetDateTime dCreationEntreprise = null;
                        try{
                            dCreationEntreprise = convertStringToDate(dateCreationEntreprise.replaceAll("\"", "")) != null ?
                                    OffsetDateTime.parse(convertStringToDate(dateCreationEntreprise.replaceAll("\"", ""))) : null;
                        }
                        catch (Exception ex){}


                        System.out.println("Insertion : " + cpt_i);

                        artisanOldRepository.save(
                                ArtisanOld.builder()
                                        .nom(nom.replaceAll("\"", ""))
                                        .prenom(prenom.replaceAll("\"", ""))
                                        .dateNaissance(dNai)
                                        .lieuNaissance(lieuNaissance.replaceAll("\"", ""))
                                        .contact1(contact1.replaceAll("\"", ""))
                                        .email("")
                                        .numeroPieceIdentite(numeroPieceIdentite.replaceAll("\"", ""))
                                        .specialite(specialite.replaceAll("\"", ""))
                                        .raisonSociale(raisonSociale.replaceAll("\"", ""))
                                        .numeroRegistre(numeroRegistre.replaceAll("\"", ""))
                                        .dateFinValidite(null)
                                        .communeActivite(communeActivite.replaceAll("\"", ""))
                                        .dateCreationEntreprise(dCreationEntreprise)
                                        .build()
                        );
                    }
                }
            } catch (Exception e) {
                System.out.println("Exception : " + e.toString());
            }
        }
    }
}
