package com.nextera.domain.model;

import com.nextera.domain.enums.StatusCliente;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;
import java.util.regex.Pattern;

public class Cliente {

    private final UUID id;
    private String nome;
    private String email;
    private String telefone;
    private StatusCliente statusCliente;
    private final Instant criadoEm;
    private Instant atualizadoEm;

    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$"
    );

    public Cliente(String nome, String email, String telefone) {
        validarNome(nome);
        validarEmail(email);

        this.id = UUID.randomUUID();
        this.nome = nome;
        this.email = email;
        this.telefone = telefone;
        this.statusCliente = StatusCliente.ATIVO;
        this.criadoEm = Instant.now();
        this.atualizadoEm = null;
    }

    private Cliente(
            UUID id,
            String nome,
            String email,
            String telefone,
            StatusCliente statusCliente,
            Instant criadoEm,
            Instant atualizadoEm
    ) {
        this.id = Objects.requireNonNull(id, "ID do cliente não pode ser nulo.");
        validarNome(nome);
        validarEmail(email);

        this.nome = nome;
        this.email = email;
        this.telefone = telefone;
        this.statusCliente = Objects.requireNonNull(statusCliente, "Status do cliente não pode ser nulo.");
        this.criadoEm = Objects.requireNonNull(criadoEm, "Data de criação não pode ser nula.");
        this.atualizadoEm = atualizadoEm;
    }

    public static Cliente reconstruir(
            UUID id,
            String nome,
            String email,
            String telefone,
            StatusCliente statusCliente,
            Instant criadoEm,
            Instant atualizadoEm
    ) {
        return new Cliente(
                id,
                nome,
                email,
                telefone,
                statusCliente,
                criadoEm,
                atualizadoEm
        );
    }

    public void alterarNome(String nome) {
        validarNome(nome);
        this.nome = nome;
        this.atualizadoEm = Instant.now();
    }

    public void alterarEmail(String email) {
        validarEmail(email);
        this.email = email;
        this.atualizadoEm = Instant.now();
    }

    public void alterarTelefone(String telefone) {
        this.telefone = telefone;
        this.atualizadoEm = Instant.now();
    }

    public void bloquear() {
        if (this.statusCliente == StatusCliente.DESLIGADO) {
            throw new IllegalStateException("Cliente desligado não pode ser bloqueado.");
        }
        if (this.statusCliente != StatusCliente.BLOQUEADO) {
            this.statusCliente = StatusCliente.BLOQUEADO;
            this.atualizadoEm = Instant.now();
        }
    }

    public void desligar() {
        if (this.statusCliente != StatusCliente.DESLIGADO) {
            this.statusCliente = StatusCliente.DESLIGADO;
            this.atualizadoEm = Instant.now();
        }
    }

    public void ativar() {
        if (this.statusCliente == StatusCliente.DESLIGADO) {
            throw new IllegalStateException("Cliente desligado não pode ser reativado.");
        }
        if (this.statusCliente != StatusCliente.ATIVO) {
            this.statusCliente = StatusCliente.ATIVO;
            this.atualizadoEm = Instant.now();
        }
    }

    public UUID getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getEmail() {
        return email;
    }

    public String getTelefone() {
        return telefone;
    }

    public StatusCliente getStatusCliente() {
        return statusCliente;
    }

    public Instant getCriadoEm() {
        return criadoEm;
    }

    public Instant getAtualizadoEm() {
        return atualizadoEm;
    }

    private void validarNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("Nome não pode ser nulo ou vazio.");
        }
    }

    private void validarEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email não pode ser nulo ou vazio.");
        }
        if (!EMAIL_PATTERN.matcher(email).matches()) {
            throw new IllegalArgumentException("Formato de email inválido.");
        }
    }
}