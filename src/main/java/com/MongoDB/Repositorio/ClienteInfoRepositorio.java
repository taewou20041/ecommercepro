package com.MongoDB.Repositorio;

import com.MongoDB.Documento.ClienteInfo;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface ClienteInfoRepositorio extends MongoRepository<ClienteInfo, String> {
    Optional<ClienteInfo> findByIdCliente(Long idCliente);
    boolean existsByIdCliente(Long idCliente);
}