package com.sasx.sascoa_jax.repository;

import com.sasx.sascoa_jax.model.VeiculoOS;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.Optional;

public interface VeiculoRepository extends MongoRepository<VeiculoOS, String> {
    Optional<VeiculoOS> findByPlacaIgnoreCase(String placa);
}
