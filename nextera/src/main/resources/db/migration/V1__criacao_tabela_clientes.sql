CREATE TABLE clientes (
    id UUID PRIMARY KEY,
    nome VARCHAR(150) NOT NULL,
    email VARCHAR(255) NOT NULL,
    telefone VARCHAR(20),
    status_cliente VARCHAR(20) NOT NULL,
    CONSTRAINT chk_clientes_status
        CHECK (status_cliente IN ('ATIVO', 'BLOQUEADO', 'DESLIGADO')),
    criado_em TIMESTAMPTZ NOT NULL,
    atualizado_em TIMESTAMPTZ
);