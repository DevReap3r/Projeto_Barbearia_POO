-- =============================================================
--  GBR Barbearia – Script de Criação do Banco de Dados
--  Banco: SQLite  (arquivo barbearia.db gerado automaticamente)
--  5 tabelas relacionadas
-- =============================================================

-- 1. SERVICOS (entidade FORTE – sem dependência)
CREATE TABLE IF NOT EXISTS servicos (
    id        INTEGER PRIMARY KEY AUTOINCREMENT,
    codigo    TEXT    NOT NULL UNIQUE,        -- ex: OBBR-001
    nome      TEXT    NOT NULL,
    descricao TEXT,
    valor     REAL    NOT NULL CHECK(valor >= 0),
    duracao   INTEGER NOT NULL DEFAULT 30     -- minutos
);

-- 2. FUNCIONARIOS (entidade FORTE)
CREATE TABLE IF NOT EXISTS funcionarios (
    id        INTEGER PRIMARY KEY AUTOINCREMENT,
    codigo    TEXT    NOT NULL UNIQUE,        -- ex: GBR-001
    nome      TEXT    NOT NULL,
    telefone  TEXT,
    email     TEXT,
    cargo     TEXT    NOT NULL DEFAULT 'Barbeiro'
);

-- 3. CLIENTES (entidade FORTE)
CREATE TABLE IF NOT EXISTS clientes (
    id        INTEGER PRIMARY KEY AUTOINCREMENT,
    nome      TEXT    NOT NULL,
    telefone  TEXT    NOT NULL,
    email     TEXT,
    cpf       TEXT    UNIQUE,
    data_nasc TEXT
);

-- 4. RESERVAS (entidade FRACA – depende de clientes, funcionarios e servicos  →  1:N)
CREATE TABLE IF NOT EXISTS reservas (
    id             INTEGER PRIMARY KEY AUTOINCREMENT,
    cliente_id     INTEGER NOT NULL,
    funcionario_id INTEGER NOT NULL,
    servico_id     INTEGER NOT NULL,
    data_reserva   TEXT    NOT NULL,   -- formato YYYY-MM-DD
    hora_reserva   TEXT    NOT NULL,   -- formato HH:MM
    status         TEXT    NOT NULL DEFAULT 'Agendado'
                           CHECK(status IN ('Agendado','Confirmado','Cancelado','Concluido')),
    observacao     TEXT,
    FOREIGN KEY (cliente_id)     REFERENCES clientes(id)     ON DELETE RESTRICT,
    FOREIGN KEY (funcionario_id) REFERENCES funcionarios(id) ON DELETE RESTRICT,
    FOREIGN KEY (servico_id)     REFERENCES servicos(id)     ON DELETE RESTRICT
);

-- 5. PAGAMENTOS (depende de reservas  →  1:1)
CREATE TABLE IF NOT EXISTS pagamentos (
    id          INTEGER PRIMARY KEY AUTOINCREMENT,
    reserva_id  INTEGER NOT NULL UNIQUE,
    forma       TEXT    NOT NULL CHECK(forma IN ('Dinheiro','Cartao','Pix')),
    valor_pago  REAL    NOT NULL CHECK(valor_pago >= 0),
    data_pag    TEXT    NOT NULL,
    FOREIGN KEY (reserva_id) REFERENCES reservas(id) ON DELETE CASCADE
);

-- =============================================================
--  Dados iniciais (seed)
-- =============================================================
INSERT OR IGNORE INTO servicos (codigo, nome, descricao, valor, duracao) VALUES
    ('OBBR-001', 'Barba',           'Aparo e hidratação de barba', 50.00, 30),
    ('OBBR-002', 'Cabelo',          'Corte masculino',             60.00, 45),
    ('OBBR-003', 'Barba + Cabelo',  'Combo corte e barba',        100.00, 70),
    ('OBBR-004', 'Sobrancelha',     'Design de sobrancelha',       40.00, 20);

INSERT OR IGNORE INTO funcionarios (codigo, nome, telefone, email, cargo) VALUES
    ('GBR-001', 'Edward',    '(11) 91111-0001', 'edward@gbr.com',    'Barbeiro'),
    ('GBR-002', 'José',      '(11) 91111-0002', 'jose@gbr.com',      'Barbeiro'),
    ('GBR-003', 'Matheus',   '(11) 91111-0003', 'matheus@gbr.com',   'Barbeiro'),
    ('GBR-005', 'Clodoaldo', '(11) 91111-0005', 'clodoaldo@gbr.com', 'Gerente');

INSERT OR IGNORE INTO clientes (nome, telefone, email, cpf) VALUES
    ('Victor Hugo',   '(11) 99000-0001', 'victor@email.com',  '111.111.111-01'),
    ('Gustavo',       '(11) 99000-0002', 'gustavo@email.com', '111.111.111-02'),
    ('Carlos Manuel', '(11) 99000-0003', 'carlos@email.com',  '111.111.111-03'),
    ('Dante',         '(11) 99000-0004', 'dante@email.com',   '111.111.111-04'),
    ('Rafael Xavier', '(11) 99000-0005', 'rafael@email.com',  '111.111.111-05');
