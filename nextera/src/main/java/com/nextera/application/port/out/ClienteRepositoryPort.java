package com.nextera.application.port.out;

import com.nextera.domain.model.Cliente;

public interface ClienteRepositoryPort {
    Cliente cadastrarCliente(Cliente cliente);
}
