package com.cnmci.stats.repository;

import com.cnmci.core.model.HistoriqueVie;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface HistoriqueVieRepository extends CrudRepository<HistoriqueVie, Long> {

}
