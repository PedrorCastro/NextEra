package com.nextera.application.usecase;

import com.nextera.application.port.in.CriarClienteUseCase;
import com.nextera.application.port.out.ClienteRepositoryPort;
import com.nextera.domain.model.Cliente;

public class CriarClienteService implements CriarClienteUseCase {

    private final ClienteRepositoryPort clienteRepositoryPort;

    public CriarClienteService(ClienteRepositoryPort clienteRepositoryPort) {
        this.clienteRepositoryPort = clienteRepositoryPort;
    }

    @Override
    public Cliente executar(String nome, String telefone, String email) {
        Cliente cliente = new Cliente(nome, telefone, email);
        return this.clienteRepositoryPort.cadastrarCliente(cliente);
    }


}
