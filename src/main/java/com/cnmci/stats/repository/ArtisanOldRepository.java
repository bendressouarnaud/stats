package com.cnmci.stats.repository;

import com.cnmci.core.model.ArtisanOld;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ArtisanOldRepository extends CrudRepository<ArtisanOld, Long> {
    List<ArtisanOld> findAll();
}
