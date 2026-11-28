package com.nextera.application.port.in;

import com.nextera.domain.model.Cliente;

public interface CriarClienteUseCase {
    Cliente executar(String nome, String telefone, String email);
}