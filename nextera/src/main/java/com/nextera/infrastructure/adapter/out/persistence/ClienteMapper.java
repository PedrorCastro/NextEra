package com.nextera.infrastructure.adapter.out.persistence;

import com.nextera.domain.model.Cliente;
import java.util.UUID;
import com.nextera.domain.enums.StatusCliente;
import java.time.Instant;

public class ClienteMapper {

    public static ClienteEntity toEntity(Cliente cliente) {
        if (cliente == null) {
            return null;
        }        

        return new ClienteEntity(
                cliente.getId(),
                cliente.getNome(),
                cliente.getTelefone(),
                cliente.getEmail(),
                cliente.getStatusCliente(),
                cliente.getCriadoEm(),
                cliente.getAtualizadoEm()
        );
    }

    public static Cliente toDomain(ClienteEntity entity) {
        if (entity == null) {
            return null;
        }

        return Cliente.reconstruir(
                entity.getId(),
                entity.getNome(),
                entity.getTelefone(),
                entity.getEmail(),
                entity.getStatusCliente(),
                entity.getCriadoEm(),
                entity.getAtualizadoEm()
        );
    }
}
