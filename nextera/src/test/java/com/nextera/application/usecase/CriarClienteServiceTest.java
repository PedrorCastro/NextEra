package com.nextera.application.usecase;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.nextera.application.port.out.ClienteRepositoryPort;
import com.nextera.domain.model.Cliente;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CriarClienteServiceTest {

    private static final String NOME_VALIDO = "João da Silva";
    private static final String TELEFONE_VALIDO = "123456789";
    private static final String EMAIL_VALIDO = "joao@teste.com";

    @Mock
    private ClienteRepositoryPort repository;

    @InjectMocks
    private CriarClienteService service;

    private Cliente clientePersistido;

    @BeforeEach
    void setUp() {
        clientePersistido = new Cliente(NOME_VALIDO, TELEFONE_VALIDO, EMAIL_VALIDO);
    }

    @Test
    void deveRepassarClienteComDadosCorretosAoRepositorio() {
        when(repository.cadastrarCliente(any(Cliente.class))).thenReturn(clientePersistido);
        ArgumentCaptor<Cliente> captor = ArgumentCaptor.forClass(Cliente.class);

        service.executar(NOME_VALIDO, TELEFONE_VALIDO, EMAIL_VALIDO);

        verify(repository, times(1)).cadastrarCliente(captor.capture());
        Cliente enviado = captor.getValue();
        assertNotNull(enviado.getId());
        assertEquals(NOME_VALIDO, enviado.getNome());
        assertEquals(TELEFONE_VALIDO, enviado.getTelefone());
        assertEquals(EMAIL_VALIDO, enviado.getEmail());
    }

    @Test
    void deveRetornarOClienteDevolvidoPeloRepositorio() {
        when(repository.cadastrarCliente(any(Cliente.class))).thenReturn(clientePersistido);

        Cliente resultado = service.executar(NOME_VALIDO, TELEFONE_VALIDO, EMAIL_VALIDO);

        assertSame(clientePersistido, resultado);
    }

    @Test
    void naoDeveCadastrarQuandoNomeInvalido() {
        assertThrows(IllegalArgumentException.class, () ->
                service.executar("   ", TELEFONE_VALIDO, EMAIL_VALIDO)
        );

        verifyNoInteractions(repository);
    }

    @Test
    void naoDeveCadastrarQuandoEmailInvalido() {
        assertThrows(IllegalArgumentException.class, () ->
                service.executar(NOME_VALIDO, TELEFONE_VALIDO, "email-invalido")
        );

        verifyNoInteractions(repository);
    }
}